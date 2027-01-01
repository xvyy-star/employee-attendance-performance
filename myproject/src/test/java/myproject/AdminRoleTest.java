package myproject;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import myproject.common.exception.ServerException;
import myproject.common.permission.BackendPermissionService;
import myproject.common.permission.SystemAccessPolicy;
import myproject.dao.UsersDao;
import myproject.entity.UsersEntity;
import myproject.service.AccountService;
import myproject.vo.AccountCommand;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class AdminRoleTest {
    @BeforeAll
    static void metadata() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), "admin-tests"), UsersEntity.class);
    }

    @Test
    void hrAndManagerCannotUseSystemManagement() {
        for (String role : Arrays.asList("HR", "DEPT_MANAGER", "EMPLOYEE")) {
            BackendPermissionService permissions = mock(BackendPermissionService.class);
            doThrow(new ServerException(role)).when(permissions).ensureAdmin();
            SystemAccessPolicy policy = new SystemAccessPolicy(permissions);
            for (String controller : Arrays.asList("AccountsController", "SysLogController", "NewsController", "ConfigController", "AboutusController")) {
                assertThrows(ServerException.class, () -> policy.check(controller, "update", true));
            }
        }
    }

    @Test
    void adminCanManageSystemAndReadButNotWriteBusiness() {
        BackendPermissionService permissions = mock(BackendPermissionService.class);
        when(permissions.isAdmin()).thenReturn(true);
        SystemAccessPolicy policy = new SystemAccessPolicy(permissions);
        assertDoesNotThrow(() -> policy.check("AccountsController", "update", true));
        assertDoesNotThrow(() -> policy.check("SysLogController", "page", true));
        assertDoesNotThrow(() -> policy.check("UsersController", "info", true));
        for (String controller : Arrays.asList("SalarycheckController", "PerformanceEvaluationController", "LeaverequestController", "TaskviewController")) {
            for (String read : Arrays.asList("page", "list", "get", "export", "value", "group")) {
                assertDoesNotThrow(() -> policy.check(controller, read, true));
            }
            for (String write : Arrays.asList("save", "update", "delete", "import", "confirm", "appeal", "review", "analyze")) {
                assertThrows(ServerException.class, () -> policy.check(controller, write, true));
            }
        }
        assertDoesNotThrow(() -> policy.check("DashboardController", "attendance", true));
        assertThrows(ServerException.class, () -> policy.check("UnknownController", "page", true));
    }

    @Test
    void adminBusinessReadsHaveGlobalScopeButHrWritesRemainRestricted() {
        BackendPermissionService permissions = spy(new BackendPermissionService(mock(UsersDao.class)));
        doReturn("ADMIN").when(permissions).getCurrentBackendRole();
        doReturn(1L).when(permissions).getCurrentUserId();
        myproject.common.query.Query query = new myproject.common.query.Query();
        permissions.applyDeptUserScope(query);
        assertNull(query.getUserIds());
        assertDoesNotThrow(() -> permissions.ensureCanReadApplicant(99L));
        assertDoesNotThrow(permissions::ensureHrOrAdminRead);
        assertThrows(ServerException.class, permissions::ensureHr);
        assertThrows(ServerException.class, () -> permissions.ensureCanApproveApplicant(99L));
    }

    @Test
    void adminPlanReadDoesNotPersistDerivedStatus() {
        BackendPermissionService permissions = mock(BackendPermissionService.class);
        when(permissions.isAdmin()).thenReturn(true);
        myproject.dao.PerformancePlanDao plans = mock(myproject.dao.PerformancePlanDao.class);
        myproject.dao.PerformanceEvaluationDao evaluations = mock(myproject.dao.PerformanceEvaluationDao.class);
        myproject.entity.PerformancePlanEntity plan = new myproject.entity.PerformancePlanEntity();
        plan.setId(1L); plan.setStatus("草稿"); plan.setEmployeeconfirm("是"); plan.setManagerconfirm("是");
        when(plans.selectById(1L)).thenReturn(plan);
        when(evaluations.selectCount(any())).thenReturn(0);
        myproject.service.impl.PerformancePlanServiceImpl service = new myproject.service.impl.PerformancePlanServiceImpl(evaluations, permissions);
        org.springframework.test.util.ReflectionTestUtils.setField(service, "baseMapper", plans);
        assertEquals("已确认", service.getAndSyncById(1L).getStatus());
        verify(plans, never()).updateById(any());
    }

    @Test
    void publicHomeContentStillWorksWithoutSession() {
        BackendPermissionService permissions = mock(BackendPermissionService.class);
        SystemAccessPolicy policy = new SystemAccessPolicy(permissions);
        assertDoesNotThrow(() -> policy.check("NewsController", "list", false));
        assertDoesNotThrow(() -> policy.check("ConfigController", "list", false));
        assertDoesNotThrow(() -> policy.check("AboutusController", "list", false));
        verifyNoInteractions(permissions);
    }

    @Test
    void nonAdminCannotAssignRolesEvenThroughService() {
        BackendPermissionService permissions = mock(BackendPermissionService.class);
        doThrow(new ServerException("forbidden")).when(permissions).ensureAdmin();
        UsersDao users = mock(UsersDao.class);
        AccountService service = new AccountService(users, permissions);
        assertThrows(ServerException.class, () -> service.update(new AccountCommand()));
        assertThrows(ServerException.class, () -> service.create(new AccountCommand()));
        assertThrows(ServerException.class, () -> service.resetPassword(new AccountCommand()));
        verifyNoInteractions(users);
    }

    @Test
    void lastAdminCannotBeDisabledOrDemoted() {
        UsersDao users = mock(UsersDao.class);
        UsersEntity admin = admin(1L);
        when(users.selectList(any())).thenReturn(Collections.singletonList(admin));
        when(users.selectById(1L)).thenReturn(admin);
        AccountService service = new AccountService(users, mock(BackendPermissionService.class));
        AccountCommand command = new AccountCommand();
        command.setId(1L);
        command.setBackendrole("EMPLOYEE");
        command.setAccountEnabled(true);
        assertThrows(ServerException.class, () -> service.update(command));
        command.setBackendrole("ADMIN");
        command.setAccountEnabled(false);
        assertThrows(ServerException.class, () -> service.update(command));
        verify(users, never()).updateById(any());
    }

    @Test
    void roleUpdateWritesOnlyAccountFields() {
        UsersDao users = mock(UsersDao.class);
        when(users.selectList(any())).thenReturn(Arrays.asList(admin(1L), admin(2L)));
        when(users.selectById(1L)).thenReturn(admin(1L));
        AccountService service = new AccountService(users, mock(BackendPermissionService.class));
        AccountCommand command = new AccountCommand();
        command.setId(1L); command.setBackendrole("HR"); command.setAccountEnabled(true);
        command.setName("unexpected change"); command.setPassword("unexpected-password");
        service.update(command);
        ArgumentCaptor<UsersEntity> written = ArgumentCaptor.forClass(UsersEntity.class);
        verify(users).updateById(written.capture());
        assertEquals("HR", written.getValue().getBackendrole());
        assertNull(written.getValue().getPassword());
        assertNull(written.getValue().getName());
        assertNull(written.getValue().getEmployeestatus());
    }

    private UsersEntity admin(Long id) {
        UsersEntity user = new UsersEntity();
        user.setId(id); user.setBackendrole("ADMIN"); user.setAccountEnabled(true); user.setEmployeestatus("在职");
        return user;
    }
}
