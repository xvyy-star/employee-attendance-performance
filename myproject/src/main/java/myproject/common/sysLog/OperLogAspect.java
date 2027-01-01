package myproject.common.sysLog;

import cn.dev33.satoken.stp.StpUtil;
import com.alibaba.fastjson.JSON;
import myproject.common.utils.GloabUtils;
import myproject.common.utils.Result;
import myproject.common.utils.TokenEntity;
import myproject.service.SysLogService;
import myproject.vo.SysLogVO;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Aspect
@Component
public class OperLogAspect {
    @Autowired
    private SysLogService sysLogService;

    private final ThreadLocal<Long> startTime = new ThreadLocal<>();

    @Pointcut("@annotation(myproject.common.sysLog.SysLog)")
    public void operLogPoinCut() {
    }

    @Pointcut("execution(* myproject.controller.*.*(..))")
    public void operExceptionLogPoinCut() {
    }

    @Before("operLogPoinCut()")
    public void beforeMethod(JoinPoint point) {
        startTime.set(System.currentTimeMillis());
    }

    @AfterReturning(value = "operLogPoinCut()", returning = "result")
    public void saveOperLog(JoinPoint joinPoint, Object result) {
        HttpServletRequest request = getRequest();
        SysLog sysLog = getAnnotation(joinPoint);
        if (sysLog == null) {
            startTime.remove();
            return;
        }
        try {
            saveSysLog(joinPoint, sysLog, request, result, null);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            startTime.remove();
        }
    }

    @AfterThrowing(pointcut = "operExceptionLogPoinCut()", throwing = "e")
    public void saveExceptionLog(JoinPoint joinPoint, Throwable e) {
        HttpServletRequest request = getRequest();
        SysLog sysLog = getAnnotation(joinPoint);
        if (sysLog == null) {
            startTime.remove();
            return;
        }
        try {
            saveSysLog(joinPoint, sysLog, request, null, e);
        } catch (Exception ex) {
            ex.printStackTrace();
        } finally {
            startTime.remove();
        }
    }

    private void saveSysLog(JoinPoint joinPoint, SysLog sysLog, HttpServletRequest request, Object result, Throwable throwable) {
        SysLogVO sysLogVO = new SysLogVO();
        TokenEntity currentUser = getCurrentUser();
        String fallbackOperationUser = resolveOperationUserFromArgs(joinPoint.getArgs());
        Long fallbackOperationUserId = resolveOperationUserIdFromArgs(joinPoint.getArgs());
        String operationUser = currentUser != null ? firstNotBlank(currentUser.getName(), currentUser.getUsername(), fallbackOperationUser) : fallbackOperationUser;
        Long operationUserId = currentUser != null && currentUser.getUserid() != null ? currentUser.getUserid() : fallbackOperationUserId;
        String title = sysLog.title();

        sysLogVO.setOperationuser(firstNotBlank(operationUser, "游客"));
        sysLogVO.setOperationuserid(operationUserId == null ? 0L : operationUserId);
        sysLogVO.setOperationtime(new Date());
        sysLogVO.setOperationmodule(resolveOperationModule(title, joinPoint.getTarget().getClass().getSimpleName()));
        sysLogVO.setOperationcontent(substring(buildOperationContent(title, request, result, throwable), 0, 500));
        sysLogVO.setOperationresult(resolveOperationResult(result, throwable));
        sysLogVO.setIpaddress(request == null ? "-" : getIp(request));
        sysLogVO.setLogtype(resolveLogType(sysLog, title, throwable));
        sysLogService.save(sysLogVO);
    }

    private SysLog getAnnotation(JoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        return method.getAnnotation(SysLog.class);
    }

    private HttpServletRequest getRequest() {
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        if (requestAttributes == null) {
            return null;
        }
        return (HttpServletRequest) requestAttributes.resolveReference(RequestAttributes.REFERENCE_REQUEST);
    }

    private TokenEntity getCurrentUser() {
        try {
            if (StpUtil.isLogin()) {
                return GloabUtils.getUserInfo();
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private String resolveOperationUserFromArgs(Object[] args) {
        if (args == null) {
            return "游客";
        }
        for (Object arg : args) {
            String candidate = resolveFieldValue(arg, "getName");
            if (isNotBlank(candidate)) {
                return candidate;
            }
            candidate = resolveFieldValue(arg, "getUsername");
            if (isNotBlank(candidate)) {
                return candidate;
            }
            if (arg instanceof Map) {
                Object name = ((Map<?, ?>) arg).get("name");
                if (name != null && isNotBlank(String.valueOf(name))) {
                    return String.valueOf(name);
                }
                Object username = ((Map<?, ?>) arg).get("username");
                if (username != null && isNotBlank(String.valueOf(username))) {
                    return String.valueOf(username);
                }
            }
        }
        return "游客";
    }

    private Long resolveOperationUserIdFromArgs(Object[] args) {
        if (args == null) {
            return 0L;
        }
        for (Object arg : args) {
            String candidate = resolveFieldValue(arg, "getUserid");
            if (isNotBlank(candidate) && isNumeric(candidate)) {
                return Long.parseLong(candidate);
            }
            candidate = resolveFieldValue(arg, "getId");
            if (isNotBlank(candidate) && isNumeric(candidate)) {
                return Long.parseLong(candidate);
            }
            if (arg instanceof Map) {
                Object userid = ((Map<?, ?>) arg).get("userid");
                if (userid != null && isNumeric(String.valueOf(userid))) {
                    return Long.parseLong(String.valueOf(userid));
                }
                Object id = ((Map<?, ?>) arg).get("id");
                if (id != null && isNumeric(String.valueOf(id))) {
                    return Long.parseLong(String.valueOf(id));
                }
            }
        }
        return 0L;
    }

    private String resolveFieldValue(Object arg, String getterName) {
        if (arg == null) {
            return null;
        }
        try {
            Method method = arg.getClass().getMethod(getterName);
            Object value = method.invoke(arg);
            return value == null ? null : String.valueOf(value);
        } catch (Exception ignored) {
            return null;
        }
    }

    private String resolveOperationModule(String title, String controllerName) {
        if (!isNotBlank(title)) {
            return resolveModuleByController(controllerName);
        }
        if (containsAny(title, "登录", "注册", "密码", "轮播图", "关于我们", "操作日志", "后台管理用户表")) {
            return "系统管理";
        }
        if (containsAny(title, "用户")) {
            return "用户管理";
        }
        if (containsAny(title, "部门")) {
            return "部门管理";
        }
        if (containsAny(title, "岗位", "帖子分类")) {
            return "岗位分类管理";
        }
        if (containsAny(title, "异动")) {
            return "员工异动管理";
        }
        if (containsAny(title, "公告")) {
            return "公告管理";
        }
        if (containsAny(title, "考勤", "加班")) {
            return "考勤打卡管理";
        }
        if (containsAny(title, "请假")) {
            return "请假申请管理";
        }
        if (containsAny(title, "任务")) {
            return "任务查看管理";
        }
        if (containsAny(title, "出差")) {
            return "出差申请管理";
        }
        if (containsAny(title, "报销")) {
            return "报销申请管理";
        }
        if (containsAny(title, "补助")) {
            return "补助申领管理";
        }
        if (containsAny(title, "薪资")) {
            return "薪资查看管理";
        }
        if (containsAny(title, "绩效")) {
            return "绩效管理";
        }
        if (containsAny(title, "统计分析", "可视化")) {
            return "可视化";
        }
        if (containsAny(title, "评论", "帖子", "附件", "在线")) {
            return "在线沟通管理";
        }
        return resolveModuleByController(controllerName);
    }

    private String resolveModuleByController(String controllerName) {
        if (controllerName == null) {
            return "系统管理";
        }
        switch (controllerName) {
            case "UsersController":
                return "用户管理";
            case "DepartmentController":
                return "部门管理";
            case "PostcategoriesController":
                return "岗位分类管理";
            case "EmployeeChangeController":
                return "员工异动管理";
            case "AttendanceRuleController":
            case "CheckinonattendanceController":
            case "AttendanceExceptionController":
            case "OvertimeController":
                return "考勤打卡管理";
            case "LeaverequestController":
                return "请假申请管理";
            case "TaskviewController":
                return "任务查看管理";
            case "FundapplicationController":
                return "出差申请管理";
            case "ClaimsController":
                return "报销申请管理";
            case "ClaimforsubsidyController":
                return "补助申领管理";
            case "SalarycheckController":
                return "薪资查看管理";
            case "PerformanceIndicatorController":
            case "PerformancePlanController":
            case "PerformanceEvaluationController":
                return "绩效管理";
            case "DashboardController":
                return "可视化";
            case "DiscussController":
            case "PostsController":
            case "SysAttachmentController":
                return "在线沟通管理";
            case "AnnouncementController":
            case "NewsController":
                return "公告管理";
            default:
                return "系统管理";
        }
    }

    private String buildOperationContent(String title, HttpServletRequest request, Object result, Throwable throwable) {
        StringBuilder contentBuilder = new StringBuilder();
        contentBuilder.append(isNotBlank(title) ? title : "系统操作");
        if (request != null) {
            contentBuilder.append(" [").append(request.getMethod()).append(" ").append(request.getRequestURI()).append("]");
        }
        if (throwable != null) {
            String message = firstNotBlank(throwable.getMessage(), throwable.getClass().getSimpleName());
            contentBuilder.append("，异常原因：").append(message);
            return contentBuilder.toString();
        }
        if (result instanceof Result) {
            Result<?> res = (Result<?>) result;
            if (res.getCode() != 0 && isNotBlank(res.getMsg())) {
                contentBuilder.append("，处理结果：").append(res.getMsg());
            }
        }
        return contentBuilder.toString();
    }

    private String resolveOperationResult(Object result, Throwable throwable) {
        if (throwable != null) {
            return "失败";
        }
        if (result instanceof Result) {
            return ((Result<?>) result).getCode() == 0 ? "成功" : "失败";
        }
        return "成功";
    }

    private String resolveLogType(SysLog sysLog, String title, Throwable throwable) {
        if (containsAny(title, "登录", "注册", "密码重置", "退出")) {
            return "登录日志";
        }
        if (throwable != null) {
            return "系统日志";
        }
        if ("系统日志".equals(sysLog.content())) {
            return "系统日志";
        }
        return "操作日志";
    }

    private boolean containsAny(String text, String... keywords) {
        if (!isNotBlank(text) || keywords == null) {
            return false;
        }
        for (String keyword : keywords) {
            if (isNotBlank(keyword) && text.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private boolean isNumeric(String value) {
        if (!isNotBlank(value)) {
            return false;
        }
        try {
            Long.parseLong(value);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private String firstNotBlank(String... values) {
        if (values == null) {
            return null;
        }
        for (String value : values) {
            if (isNotBlank(value)) {
                return value;
            }
        }
        return null;
    }

    public String stackTraceToString(String exceptionName, String exceptionMessage, StackTraceElement[] elements) {
        StringBuffer strbuff = new StringBuffer();
        for (StackTraceElement stet : elements) {
            strbuff.append(stet).append("\n");
        }
        String message = exceptionName + ":" + exceptionMessage + "\n\t" + strbuff;
        return substring(message, 0, 2000);
    }

    private String argsArrayToString(Object[] paramsArray) {
        String params = "";
        if (paramsArray != null) {
            for (Object o : paramsArray) {
                if (o != null) {
                    try {
                        Object jsonObj = JSON.toJSON(o);
                        params += jsonObj.toString() + " ";
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }
        return params.trim();
    }

    public static String substring(String str, int start, int end) {
        if (str == null) {
            return null;
        }
        if (end < 0) {
            end += str.length();
        }
        if (start < 0) {
            start += str.length();
        }
        if (end > str.length()) {
            end = str.length();
        }
        if (start > end) {
            return "";
        }
        if (start < 0) {
            start = 0;
        }
        if (end < 0) {
            end = 0;
        }
        return str.substring(start, end);
    }

    public Map<String, String> converMap(Map<String, String[]> paramMap) {
        Map<String, String> returnMap = new HashMap<>();
        for (String key : paramMap.keySet()) {
            returnMap.put(key, paramMap.get(key)[0]);
        }
        return returnMap;
    }

    public static String getIp(HttpServletRequest request) {
        String ip = request.getHeader("x-forwarded-for");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
