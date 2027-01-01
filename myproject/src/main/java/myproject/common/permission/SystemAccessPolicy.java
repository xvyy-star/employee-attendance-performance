package myproject.common.permission;

import lombok.AllArgsConstructor;
import myproject.common.exception.ErrorCode;
import myproject.common.exception.ServerException;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@Component
@AllArgsConstructor
public class SystemAccessPolicy {
    private final BackendPermissionService permissions;
    private static final Set<String> SYSTEM_CONTROLLERS = new HashSet<>(Arrays.asList(
            "AccountsController", "SysLogController", "ConfigController", "NewsController",
            "AboutusController", "SystemintroController"));
    private static final Set<String> PUBLIC_READS = new HashSet<>(Arrays.asList(
            "ConfigController.list", "NewsController.list", "NewsController.get",
            "AboutusController.list", "AboutusController.get", "SystemintroController.get"));
    private static final Set<String> ADMIN_SHARED = new HashSet<>(Arrays.asList(
            "AuthController", "SysFileUploadController", "CaptchaController"));
    private static final Set<String> BUSINESS_CONTROLLERS = new HashSet<>(Arrays.asList(
            "UsersController", "DepartmentController", "PostcategoriesController", "EmployeeChangeController",
            "AttendanceRuleController", "CheckinonattendanceController", "AttendanceExceptionController",
            "LeaverequestController", "OvertimeController", "TaskviewController", "SalarycheckController",
            "PerformanceIndicatorController", "PerformancePlanController", "PerformanceEvaluationController",
            "ClaimsController", "ClaimforsubsidyController", "FundapplicationController", "PersonnelrecruitmentController"));
    private static final Set<String> BUSINESS_READS = new HashSet<>(Arrays.asList(
            "page", "list", "get", "info", "export", "value", "valueDay", "group"));

    public void check(String controller, String method, boolean loggedIn) {
        String operation = controller + "." + method;
        if (SYSTEM_CONTROLLERS.contains(controller) && !PUBLIC_READS.contains(operation)) {
            permissions.ensureAdmin();
            return;
        }
        if (!loggedIn || !permissions.isAdmin()) return;
        if (SYSTEM_CONTROLLERS.contains(controller) || ADMIN_SHARED.contains(controller)) return;
        if (BUSINESS_CONTROLLERS.contains(controller) && BUSINESS_READS.contains(method)) return;
        if ("DashboardController".equals(controller) && Arrays.asList("attendance", "overtime", "performance").contains(method)) return;
        if (Arrays.asList("UsersController.info", "UsersController.update", "UsersController.getCurrUser",
                "AdminController.login").contains(operation)) return;
        throw new ServerException(ErrorCode.FORBIDDEN);
    }
}
