package myproject;

import com.fasterxml.jackson.databind.ObjectMapper;
import myproject.common.exception.ServerException;
import myproject.common.permission.BackendPermissionService;
import myproject.common.storage.properties.LocalStorageProperties;
import myproject.controller.UsersController;
import myproject.controller.SalarycheckController;
import myproject.dao.*;
import myproject.entity.*;
import myproject.service.*;
import myproject.service.impl.*;
import myproject.vo.*;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.file.Paths;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class BusinessRegressionTest {
    @org.junit.jupiter.api.BeforeAll
    static void initializeMapperMetadata() {
        for (Class<?> entity : new Class<?>[]{PerformancePlanEntity.class, PerformanceEvaluationEntity.class}) {
            com.baomidou.mybatisplus.core.metadata.TableInfoHelper.initTableInfo(
                    new org.apache.ibatis.builder.MapperBuilderAssistant(new com.baomidou.mybatisplus.core.MybatisConfiguration(), "test"), entity);
        }
    }
    @Test
    void registrationAlwaysCreatesEmployee() {
        UsersService users = mock(UsersService.class);
        UsersController controller = new UsersController(users, null, mock(BackendPermissionService.class));
        UsersEntity input = new UsersEntity();
        input.setUsername("regression");
        input.setPassword("test-password");
        input.setBackendrole("HR");
        input.setId(123L);
        controller.register(input);
        ArgumentCaptor<UsersEntity> saved = ArgumentCaptor.forClass(UsersEntity.class);
        verify(users).save(saved.capture());
        assertEquals("EMPLOYEE", saved.getValue().getBackendrole());
        assertNull(saved.getValue().getId());
    }

    @Test
    void passwordIsAcceptedButNeverSerialized() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        UsersEntity user = mapper.readValue("{\"password\":\"secret\"}", UsersEntity.class);
        assertEquals("secret", user.getPassword());
        assertFalse(mapper.writeValueAsString(user).contains("password"));
    }

    @Test
    void storagePathIsSameForRootAndModuleLaunch() {
        String before = System.getProperty("user.dir");
        try {
            java.nio.file.Path module = Paths.get(before).toAbsolutePath();
            if (!module.endsWith("myproject")) module = module.resolve("myproject");
            LocalStorageProperties storage = new LocalStorageProperties();
            storage.setPath("upload");
            System.setProperty("user.dir", module.toString());
            String expected = storage.getPath();
            System.setProperty("user.dir", module.getParent().toString());
            assertEquals(expected, storage.getPath());
            assertTrue(Paths.get(expected).isAbsolute());
        } finally {
            System.setProperty("user.dir", before);
        }
    }

    @Test
    void employeeCannotWriteSalary() {
        BackendPermissionService permissions = mock(BackendPermissionService.class);
        doThrow(new ServerException("forbidden")).when(permissions).ensureHr();
        SalarycheckService service = mock(SalarycheckService.class);
        SalarycheckController controller = new SalarycheckController(service, permissions);
        assertThrows(ServerException.class, () -> controller.save(new SalarycheckVO()));
        assertThrows(ServerException.class, () -> controller.update(new SalarycheckVO()));
        assertThrows(ServerException.class, () -> controller.delete(Collections.singletonList(1L)));
        assertThrows(ServerException.class, () -> controller.importsalarycheck("upload/test.xlsx"));
        verifyNoInteractions(service);
    }

    @Test
    void planUpdateChecksOriginalOwner() {
        BackendPermissionService permissions = mock(BackendPermissionService.class);
        PerformancePlanDao dao = mock(PerformancePlanDao.class);
        PerformancePlanEntity origin = new PerformancePlanEntity();
        origin.setUserid(99L);
        when(dao.selectById(1L)).thenReturn(origin);
        doThrow(new ServerException("forbidden")).when(permissions).ensureCanApproveApplicant(99L);
        PerformancePlanServiceImpl service = new PerformancePlanServiceImpl(mock(PerformanceEvaluationDao.class), permissions);
        ReflectionTestUtils.setField(service, "baseMapper", dao);
        PerformancePlanVO input = new PerformancePlanVO();
        input.setId(1L);
        input.setUserid(2L);
        assertThrows(ServerException.class, () -> service.update(input));
        verify(dao, never()).updateById(any());
    }

    @Test
    void evaluationUpdateChecksOriginalOwner() {
        BackendPermissionService permissions = mock(BackendPermissionService.class);
        PerformanceEvaluationDao dao = mock(PerformanceEvaluationDao.class);
        PerformanceEvaluationEntity origin = new PerformanceEvaluationEntity();
        origin.setUserid(99L);
        when(dao.selectById(1L)).thenReturn(origin);
        doThrow(new ServerException("forbidden")).when(permissions).ensureCanApproveApplicant(99L);
        PerformanceEvaluationServiceImpl service = new PerformanceEvaluationServiceImpl(mock(PerformancePlanDao.class), permissions);
        ReflectionTestUtils.setField(service, "baseMapper", dao);
        PerformanceEvaluationVO input = new PerformanceEvaluationVO();
        input.setId(1L);
        input.setPlanid(2L);
        assertThrows(ServerException.class, () -> service.update(input));
        verify(dao, never()).updateById(any());
    }

    @Test
    void employeeConfirmationUsesOwnerNotManagerRole() {
        BackendPermissionService permissions = mock(BackendPermissionService.class);
        PerformancePlanDao dao = mock(PerformancePlanDao.class);
        PerformancePlanEntity origin = new PerformancePlanEntity();
        origin.setId(1L);
        origin.setUserid(2L);
        origin.setStatus("草稿");
        when(dao.selectById(1L)).thenReturn(origin);
        PerformancePlanServiceImpl service = new PerformancePlanServiceImpl(mock(PerformanceEvaluationDao.class), permissions);
        ReflectionTestUtils.setField(service, "baseMapper", dao);
        service.confirm(1L);
        verify(permissions).ensureCanOperateOwnApplicant(2L);
        verify(permissions, never()).ensureDeptManager();
        verify(dao).update(isNull(), any());
    }

    @Test
    void employeeAppealUsesDedicatedFieldUpdate() {
        BackendPermissionService permissions = mock(BackendPermissionService.class);
        PerformanceEvaluationDao dao = mock(PerformanceEvaluationDao.class);
        when(dao.update(isNull(), any())).thenReturn(1);
        PerformanceEvaluationEntity origin = new PerformanceEvaluationEntity();
        origin.setId(1L);
        origin.setUserid(2L);
        origin.setStatus("已完成");
        when(dao.selectById(1L)).thenReturn(origin);
        PerformanceEvaluationServiceImpl service = new PerformanceEvaluationServiceImpl(mock(PerformancePlanDao.class), permissions);
        ReflectionTestUtils.setField(service, "baseMapper", dao);
        PerformanceEvaluationVO input = new PerformanceEvaluationVO();
        input.setId(1L);
        input.setAppealreason("review score");
        input.setTotalscore(100F);
        service.appeal(input);
        verify(permissions).ensureCanOperateOwnApplicant(2L);
        verify(permissions, never()).ensureDeptManager();
        verify(dao, never()).updateById(any());
        verify(dao).update(isNull(), any());
    }

    @Test
    void exceptionAppealChecksSessionOwnerEvenWithoutBodyUserId() {
        BackendPermissionService permissions = mock(BackendPermissionService.class);
        AttendanceExceptionServiceImpl service = new AttendanceExceptionServiceImpl(null, null, null, null, permissions);
        AttendanceExceptionDao dao = mock(AttendanceExceptionDao.class);
        ReflectionTestUtils.setField(service, "baseMapper", dao);
        AttendanceExceptionEntity origin = new AttendanceExceptionEntity();
        origin.setId(1L);
        origin.setUserid(99L);
        when(dao.selectById(1L)).thenReturn(origin);
        doThrow(new ServerException("forbidden")).when(permissions).ensureCanOperateOwnApplicant(99L);
        AttendanceExceptionVO input = new AttendanceExceptionVO();
        input.setId(1L);
        input.setAppealreason("review");
        assertThrows(ServerException.class, () -> service.appeal(input));
        verify(dao, never()).updateById(any());
    }

    @Test
    void invalidScoresAreRejected() {
        PerformanceEvaluationServiceImpl service = new PerformanceEvaluationServiceImpl(null, null);
        PerformanceEvaluationVO input = new PerformanceEvaluationVO();
        input.setSupervisorscore(101F);
        assertThrows(ServerException.class, () -> ReflectionTestUtils.invokeMethod(service, "fillScoreSummary", new PerformanceEvaluationEntity(), input));
        input.setSupervisorscore(80F);
        PerformanceEvaluationEntity output = new PerformanceEvaluationEntity();
        ReflectionTestUtils.invokeMethod(service, "fillScoreSummary", output, input);
        assertEquals(80F, output.getTotalscore());
    }
}
