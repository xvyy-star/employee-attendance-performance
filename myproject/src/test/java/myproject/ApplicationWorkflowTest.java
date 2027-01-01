package myproject;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import myproject.common.exception.ServerException;
import myproject.common.permission.ApplicationWorkflow;
import myproject.common.permission.BackendPermissionService;
import myproject.controller.DashboardController;
import myproject.dao.*;
import myproject.entity.*;
import myproject.query.ClaimsQuery;
import myproject.service.*;
import myproject.service.impl.*;
import myproject.vo.*;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.file.Path;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ApplicationWorkflowTest {
    @BeforeAll
    static void metadata() {
        for (Class<?> type : Arrays.asList(UsersEntity.class, ClaimsEntity.class, OvertimeEntity.class,
                AttendanceExceptionEntity.class, PerformanceEvaluationEntity.class)) {
            TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), "workflow-test"), type);
        }
    }

    private static class Actor {
        final UsersDao users = mock(UsersDao.class);
        final BackendPermissionService permissions = spy(new BackendPermissionService(users));
        final ApplicationWorkflow workflow = new ApplicationWorkflow(permissions, users);
        Actor(String role) {
            doReturn(10L).when(permissions).getCurrentUserId();
            when(users.selectById(10L)).thenReturn(user(10L, role, 2L));
            when(users.selectById(20L)).thenReturn(user(20L, "EMPLOYEE", 2L));
            when(users.selectById(30L)).thenReturn(user(30L, "EMPLOYEE", 3L));
        }
    }

    private static UsersEntity user(Long id, String role, Long department) {
        UsersEntity user = new UsersEntity();
        user.setId(id); user.setName("user-" + id); user.setBackendrole(role);
        user.setDepartmentId(department); user.setEmployeestatus("在职"); user.setAccountEnabled(true);
        return user;
    }

    private ClaimsEntity claim(Long owner, String status) {
        ClaimsEntity entity = new ClaimsEntity();
        entity.setId(1L); entity.setUserid(owner); entity.setUsername("original");
        entity.setShenhe(status); entity.setAmount(100F); entity.setAddtime(new Date(1000));
        return entity;
    }

    @Test
    void employeeEditsCannotForgeOwnershipOrApproval() {
        Actor actor = new Actor("EMPLOYEE");
        ClaimsDao dao = mock(ClaimsDao.class);
        when(dao.selectOne(any())).thenReturn(claim(10L, "待审核"));
        ClaimsServiceImpl service = new ClaimsServiceImpl(actor.workflow, actor.permissions);
        ReflectionTestUtils.setField(service, "baseMapper", dao);
        ClaimsVO input = new ClaimsVO();
        input.setId(1L); input.setUserid(30L); input.setShenhe("通过");
        input.setAdduserid(99L); input.setAddusername("forged"); input.setShenhehuifu("forged");
        input.setAddtime(new Date());
        service.update(input);
        ArgumentCaptor<ClaimsEntity> captured = ArgumentCaptor.forClass(ClaimsEntity.class);
        verify(dao).updateById(captured.capture());
        ClaimsEntity saved = captured.getValue();
        assertEquals(10L, saved.getUserid());
        assertEquals("待审核", saved.getShenhe());
        assertNull(saved.getAdduserid()); assertNull(saved.getShenhehuifu());
        assertEquals(new Date(1000), saved.getAddtime());
    }

    @Test
    void employeeCannotUseReviewEvenWithReviewerFields() {
        Actor actor = new Actor("EMPLOYEE");
        OvertimeDao dao = mock(OvertimeDao.class);
        OvertimeEntity origin = new OvertimeEntity();
        origin.setId(1L); origin.setUserid(10L); origin.setShenhe("待审核");
        when(dao.selectOne(any())).thenReturn(origin);
        OvertimeServiceImpl service = new OvertimeServiceImpl(actor.workflow, actor.permissions);
        ReflectionTestUtils.setField(service, "baseMapper", dao);
        OvertimeVO input = new OvertimeVO();
        input.setId(1L); input.setShenhe("通过"); input.setAdduserid(99L); input.setAddusername("forged");
        assertThrows(ServerException.class, () -> service.review(input));
        verify(dao, never()).updateById(any());
    }

    @Test
    void managerReviewWritesOnlyDecisionAndRealReviewer() {
        Actor actor = new Actor("DEPT_MANAGER");
        ClaimsDao dao = mock(ClaimsDao.class);
        when(dao.selectOne(any())).thenReturn(claim(20L, "待审核"));
        ClaimsServiceImpl service = new ClaimsServiceImpl(actor.workflow, actor.permissions);
        ReflectionTestUtils.setField(service, "baseMapper", dao);
        ClaimsVO input = new ClaimsVO();
        input.setId(1L); input.setShenhe("通过"); input.setAmount(999F); input.setUserid(30L);
        input.setAdduserid(99L); input.setAddusername("forged");
        service.review(input);
        ArgumentCaptor<ClaimsEntity> captured = ArgumentCaptor.forClass(ClaimsEntity.class);
        verify(dao).updateById(captured.capture());
        assertEquals("通过", captured.getValue().getShenhe());
        assertEquals(10L, captured.getValue().getAdduserid());
        assertEquals("user-10", captured.getValue().getAddusername());
        assertNull(captured.getValue().getAmount()); assertNull(captured.getValue().getUserid());
    }

    @Test
    void selfCrossDepartmentAndRepeatedReviewsAreRejected() {
        Actor actor = new Actor("DEPT_MANAGER");
        assertThrows(ServerException.class, () -> actor.workflow.reviewStatus(10L, "待审核", "通过"));
        assertThrows(ServerException.class, () -> actor.workflow.reviewStatus(30L, "待审核", "通过"));
        assertThrows(ServerException.class, () -> actor.workflow.reviewStatus(20L, "通过", "拒绝"));
        assertThrows(ServerException.class, () -> actor.workflow.reviewStatus(20L, "待审核", "待审核"));
    }

    @Test
    void hrAndManagerCanCreateOwnRequestsButAdminCannot() {
        for (String role : Arrays.asList("HR", "DEPT_MANAGER")) {
            Actor actor = new Actor(role);
            ClaimsDao dao = mock(ClaimsDao.class);
            ClaimsServiceImpl service = new ClaimsServiceImpl(actor.workflow, actor.permissions);
            ReflectionTestUtils.setField(service, "baseMapper", dao);
            ClaimsVO input = new ClaimsVO();
            input.setUserid(30L); input.setAmount(12F); input.setShenhe("通过");
            service.save(input);
            ArgumentCaptor<ClaimsEntity> captured = ArgumentCaptor.forClass(ClaimsEntity.class);
            verify(dao).insert(captured.capture());
            assertEquals(10L, captured.getValue().getUserid());
            assertEquals("待审核", captured.getValue().getShenhe());
            assertNull(captured.getValue().getAdduserid());
        }
        assertThrows(ServerException.class, () -> new Actor("ADMIN").workflow.currentApplicant());
    }

    @Test
    void reviewedOrOtherUsersRequestsCannotBeEditedOrDeleted() {
        Actor actor = new Actor("EMPLOYEE");
        assertThrows(ServerException.class, () -> actor.workflow.ensureEditable(20L, "待审核"));
        assertThrows(ServerException.class, () -> actor.workflow.ensureEditable(10L, "通过"));
        assertDoesNotThrow(() -> actor.workflow.ensureEditable(10L, "待审核"));
    }

    @Test
    void claimsQueryOverridesClientScope() {
        Actor actor = new Actor("EMPLOYEE");
        ClaimsServiceImpl service = new ClaimsServiceImpl(actor.workflow, actor.permissions);
        ClaimsQuery query = new ClaimsQuery(); query.setUserIds(Arrays.asList(20L, 30L));
        LambdaQueryWrapper<ClaimsEntity> wrapper = ReflectionTestUtils.invokeMethod(service, "getWrapper", query);
        assertEquals(Collections.singletonList(10L), query.getUserIds());
        assertTrue(wrapper.getSqlSegment().contains("userid"));
        assertTrue(wrapper.getParamNameValuePairs().containsValue(10L));
    }

    @Test
    void dashboardEmployeeAndDepartmentScopesAreApplied() {
        for (String role : Arrays.asList("EMPLOYEE", "DEPT_MANAGER", "HR", "ADMIN")) {
            Actor actor = new Actor(role);
            when(actor.users.selectList(any())).thenReturn(Arrays.asList(user(10L, role, 2L), user(20L, "EMPLOYEE", 2L)));
            OvertimeService overtime = mock(OvertimeService.class);
            when(overtime.list(any(Wrapper.class))).thenReturn(Collections.emptyList());
            DashboardController controller = new DashboardController(actor.permissions, mock(AttendanceExceptionService.class), overtime, mock(PerformanceEvaluationService.class));
            controller.overtime();
            ArgumentCaptor<Wrapper<OvertimeEntity>> captured = ArgumentCaptor.forClass(Wrapper.class);
            verify(overtime).list(captured.capture());
            LambdaQueryWrapper<OvertimeEntity> wrapper = (LambdaQueryWrapper<OvertimeEntity>) captured.getValue();
            String sql = wrapper.getSqlSegment();
            if (role.equals("HR") || role.equals("ADMIN")) assertEquals("", sql);
            else {
                assertTrue(sql.contains("userid"));
                assertTrue(wrapper.getParamNameValuePairs().containsValue(10L));
                assertEquals(role.equals("DEPT_MANAGER"), wrapper.getParamNameValuePairs().containsValue(20L));
                assertFalse(wrapper.getParamNameValuePairs().containsValue(30L));
            }
        }
    }

    @Test
    void nonHrImportIsRejectedBeforeOpeningFile() {
        for (String role : Arrays.asList("EMPLOYEE", "DEPT_MANAGER", "ADMIN")) {
            Actor actor = new Actor(role);
            ClaimsServiceImpl service = new ClaimsServiceImpl(actor.workflow, actor.permissions);
            assertThrows(ServerException.class, () -> service.importclaims(new java.io.File("missing.xlsx")));
        }
    }

    @Test
    void importedClaimsIgnoreApprovalAndUseAuthoritativeApplicant(@TempDir Path temp) {
        Actor actor = new Actor("HR");
        ClaimsDao dao = mock(ClaimsDao.class);
        ClaimsServiceImpl service = new ClaimsServiceImpl(actor.workflow, actor.permissions);
        ReflectionTestUtils.setField(service, "baseMapper", dao);
        ClaimsVO row = new ClaimsVO();
        row.setUserid(20L); row.setAmount(20F); row.setShenhe("通过"); row.setAdduserid(999L);
        java.io.File file = temp.resolve("claims.xlsx").toFile();
        com.alibaba.excel.EasyExcel.write(file, ClaimsVO.class).sheet().doWrite(Collections.singletonList(row));
        service.importclaims(file);
        ArgumentCaptor<ClaimsEntity> captured = ArgumentCaptor.forClass(ClaimsEntity.class);
        verify(dao).insert(captured.capture());
        assertEquals("待审核", captured.getValue().getShenhe());
        assertNull(captured.getValue().getAdduserid());
        assertEquals("user-20", captured.getValue().getUsername());
    }
}
