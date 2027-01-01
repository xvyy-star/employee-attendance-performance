package myproject.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import myproject.common.sysLog.SysLog;
import myproject.common.utils.Result;
import myproject.entity.AttendanceExceptionEntity;
import myproject.entity.OvertimeEntity;
import myproject.entity.PerformanceEvaluationEntity;
import myproject.service.AttendanceExceptionService;
import myproject.service.OvertimeService;
import myproject.service.PerformanceEvaluationService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@RestController
@RequestMapping("dashboard")
@Tag(name = "统计分析")
@AllArgsConstructor
public class DashboardController {
    private final myproject.common.permission.BackendPermissionService permissions;

    private final AttendanceExceptionService attendanceExceptionService;
    private final OvertimeService overtimeService;
    private final PerformanceEvaluationService performanceEvaluationService;

    @PostMapping("attendance")
    @Operation(summary = "考勤统计分析")
    @SysLog(title = "查看考勤统计分析")
    public Result<Map<String, Object>> attendance() {
        List<AttendanceExceptionEntity> records = attendanceExceptionService.list(permissions.applyUserScope(
                com.baomidou.mybatisplus.core.toolkit.Wrappers.<AttendanceExceptionEntity>lambdaQuery(), AttendanceExceptionEntity::getUserid));
        List<Map<String, Object>> typeStats = buildCountStats(records, AttendanceExceptionEntity::getExceptiontype, "未分类");
        List<Map<String, Object>> statusStats = buildCountStats(records,
                item -> normalizeAttendanceStatus(item.getShenhe(), item.getAppealreason()), "待处理");
        List<Map<String, Object>> dailyTrend = buildAttendanceTrend(records);

        long pendingCount = records.stream()
                .filter(item -> "待处理".equals(normalizeAttendanceStatus(item.getShenhe(), item.getAppealreason())))
                .count();
        long appealingCount = records.stream()
                .filter(item -> "申诉中".equals(normalizeAttendanceStatus(item.getShenhe(), item.getAppealreason())))
                .count();

        Map<String, Object> overview = new HashMap<>();
        overview.put("totalCount", records.size());
        overview.put("pendingCount", pendingCount);
        overview.put("appealingCount", appealingCount);
        overview.put("processedCount", Math.max(records.size() - pendingCount - appealingCount, 0));

        Map<String, Object> result = new HashMap<>();
        result.put("overview", overview);
        result.put("typeStats", typeStats);
        result.put("statusStats", statusStats);
        result.put("dailyTrend", dailyTrend);
        return Result.ok(result);
    }

    @PostMapping("overtime")
    @Operation(summary = "加班统计分析")
    @SysLog(title = "查看加班统计分析")
    public Result<Map<String, Object>> overtime() {
        List<OvertimeEntity> records = overtimeService.list(permissions.applyUserScope(
                com.baomidou.mybatisplus.core.toolkit.Wrappers.<OvertimeEntity>lambdaQuery(), OvertimeEntity::getUserid));
        List<Map<String, Object>> typeStats = buildCountStats(records, OvertimeEntity::getOvertimetype, "未分类");
        List<Map<String, Object>> statusStats = buildCountStats(records,
                item -> normalizeOvertimeStatus(item.getShenhe()), "待审核");
        List<Map<String, Object>> durationTop = buildOvertimeDurationTop(records);

        long approvedCount = records.stream()
                .filter(item -> "通过".equals(normalizeOvertimeStatus(item.getShenhe())))
                .count();
        double approvedHours = records.stream()
                .filter(item -> "通过".equals(normalizeOvertimeStatus(item.getShenhe())))
                .map(OvertimeEntity::getDuration)
                .filter(item -> item != null)
                .mapToDouble(Float::doubleValue)
                .sum();

        Map<String, Object> overview = new HashMap<>();
        overview.put("totalCount", records.size());
        overview.put("approvedCount", approvedCount);
        overview.put("pendingCount", records.stream()
                .filter(item -> "待审核".equals(normalizeOvertimeStatus(item.getShenhe())))
                .count());
        overview.put("approvedHours", roundDouble(approvedHours));

        Map<String, Object> result = new HashMap<>();
        result.put("overview", overview);
        result.put("typeStats", typeStats);
        result.put("statusStats", statusStats);
        result.put("durationTop", durationTop);
        return Result.ok(result);
    }

    @PostMapping("performance")
    @Operation(summary = "绩效统计分析")
    @SysLog(title = "查看绩效统计分析")
    public Result<Map<String, Object>> performance() {
        List<PerformanceEvaluationEntity> records = performanceEvaluationService.list(permissions.applyUserScope(
                com.baomidou.mybatisplus.core.toolkit.Wrappers.<PerformanceEvaluationEntity>lambdaQuery(), PerformanceEvaluationEntity::getUserid));
        List<Map<String, Object>> levelStats = buildCountStats(records,
                item -> StringUtils.defaultIfBlank(item.getPerformancelevel(), "未评级"), "未评级");
        List<Map<String, Object>> statusStats = buildCountStats(records,
                item -> StringUtils.defaultIfBlank(item.getStatus(), "待评估"), "待评估");
        List<Map<String, Object>> scoreTop = buildPerformanceScoreTop(records);

        double avgScore = records.stream()
                .map(PerformanceEvaluationEntity::getTotalscore)
                .filter(item -> item != null)
                .mapToDouble(Float::doubleValue)
                .average()
                .orElse(0D);

        Map<String, Object> overview = new HashMap<>();
        overview.put("totalCount", records.size());
        overview.put("completedCount", records.stream()
                .filter(item -> "已完成".equals(StringUtils.defaultIfBlank(item.getStatus(), "待评估")))
                .count());
        overview.put("appealedCount", records.stream()
                .filter(item -> "已申诉".equals(StringUtils.defaultIfBlank(item.getStatus(), "待评估")))
                .count());
        overview.put("avgScore", roundDouble(avgScore));

        Map<String, Object> result = new HashMap<>();
        result.put("overview", overview);
        result.put("levelStats", levelStats);
        result.put("statusStats", statusStats);
        result.put("scoreTop", scoreTop);
        return Result.ok(result);
    }

    private List<Map<String, Object>> buildAttendanceTrend(List<AttendanceExceptionEntity> records) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date endDate = records.stream()
                .map(AttendanceExceptionEntity::getExceptiondate)
                .filter(item -> item != null)
                .max(Date::compareTo)
                .orElse(new Date());

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(endDate);
        LinkedHashMap<String, Long> trendMap = new LinkedHashMap<>();
        for (int i = 6; i >= 0; i--) {
            Calendar current = (Calendar) calendar.clone();
            current.add(Calendar.DAY_OF_MONTH, -i);
            trendMap.put(sdf.format(current.getTime()), 0L);
        }

        for (AttendanceExceptionEntity record : records) {
            if (record.getExceptiondate() == null) {
                continue;
            }
            String key = sdf.format(record.getExceptiondate());
            if (trendMap.containsKey(key)) {
                trendMap.put(key, trendMap.get(key) + 1);
            }
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, Long> entry : trendMap.entrySet()) {
            result.add(buildNameValue(entry.getKey(), entry.getValue()));
        }
        return result;
    }

    private List<Map<String, Object>> buildOvertimeDurationTop(List<OvertimeEntity> records) {
        Map<String, Double> grouped = records.stream()
                .filter(item -> "通过".equals(normalizeOvertimeStatus(item.getShenhe())))
                .filter(item -> StringUtils.isNotBlank(item.getUsername()) && item.getDuration() != null)
                .collect(Collectors.groupingBy(OvertimeEntity::getUsername,
                        Collectors.summingDouble(item -> item.getDuration().doubleValue())));

        return grouped.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue(Comparator.reverseOrder()))
                .limit(10)
                .map(item -> buildNameValue(item.getKey(), roundDouble(item.getValue())))
                .collect(Collectors.toList());
    }

    private List<Map<String, Object>> buildPerformanceScoreTop(List<PerformanceEvaluationEntity> records) {
        Map<String, Double> grouped = records.stream()
                .filter(item -> StringUtils.isNotBlank(item.getUsername()) && item.getTotalscore() != null)
                .collect(Collectors.groupingBy(PerformanceEvaluationEntity::getUsername,
                        Collectors.averagingDouble(item -> item.getTotalscore().doubleValue())));

        return grouped.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue(Comparator.reverseOrder()))
                .limit(10)
                .map(item -> buildNameValue(item.getKey(), roundDouble(item.getValue())))
                .collect(Collectors.toList());
    }

    private <T> List<Map<String, Object>> buildCountStats(List<T> records, Function<T, String> classifier, String defaultName) {
        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }
        Map<String, Long> grouped = records.stream()
                .collect(Collectors.groupingBy(item -> {
                    String value = StringUtils.trimToNull(classifier.apply(item));
                    return value == null ? defaultName : value;
                }, LinkedHashMap::new, Collectors.counting()));

        return grouped.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder()))
                .map(item -> buildNameValue(item.getKey(), item.getValue()))
                .collect(Collectors.toList());
    }

    private Map<String, Object> buildNameValue(String name, Object value) {
        Map<String, Object> map = new HashMap<>();
        map.put("name", name);
        map.put("value", value);
        return map;
    }

    private String normalizeAttendanceStatus(String status, String appealReason) {
        String currentStatus = StringUtils.trimToNull(status);
        if (currentStatus == null || "待处理".equals(currentStatus) || "未审核".equals(currentStatus) || "待审核".equals(currentStatus)) {
            return StringUtils.isNotBlank(appealReason) ? "申诉中" : "待处理";
        }
        if ("申诉中".equals(currentStatus)) {
            return "申诉中";
        }
        if ("通过".equals(currentStatus) || "审核通过".equals(currentStatus)) {
            return "通过";
        }
        if ("驳回".equals(currentStatus) || "审核不通过".equals(currentStatus) || "拒绝".equals(currentStatus)) {
            return "驳回";
        }
        return currentStatus;
    }

    private String normalizeOvertimeStatus(String status) {
        String currentStatus = StringUtils.trimToNull(status);
        if (currentStatus == null || "待审核".equals(currentStatus)) {
            return "待审核";
        }
        if ("通过".equals(currentStatus) || "审核通过".equals(currentStatus) || "同意".equals(currentStatus) || "已通过".equals(currentStatus)) {
            return "通过";
        }
        if ("驳回".equals(currentStatus) || "拒绝".equals(currentStatus) || "审核不通过".equals(currentStatus)) {
            return "驳回";
        }
        return currentStatus;
    }

    private double roundDouble(double value) {
        return Math.round(value * 100D) / 100D;
    }
}
