package myproject.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import myproject.common.request.RequestSingleParam;
import myproject.common.sysLog.SysLog;
import myproject.common.permission.BackendPermissionService;
import myproject.common.utils.GloabUtils;
import myproject.common.utils.Result;
import myproject.convert.AttendanceRuleConvert;
import myproject.entity.AttendanceRuleEntity;
import myproject.query.AttendanceRuleQuery;
import myproject.service.AttendanceRuleService;
import myproject.vo.AttendanceRuleVO;
import myproject.common.page.PageResult;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 考勤规则
 */
@RestController
@RequestMapping("attendancerule")
@Tag(name = "考勤规则")
@AllArgsConstructor
public class AttendanceRuleController {
    private final AttendanceRuleService attendanceRuleService;
    private final BackendPermissionService backendPermissionService;

    @PostMapping("page")
    @Operation(summary = "分页")
    @SysLog(title = "查看考勤规则分页")
    public Result<PageResult<AttendanceRuleVO>> page(@RequestBody @Valid AttendanceRuleQuery query) {
        backendPermissionService.ensureHrOrAdminRead();
        return Result.ok(attendanceRuleService.page(query));
    }

    @PostMapping("list")
    @Operation(summary = "列表")
    @SysLog(title = "查看考勤规则列表")
    public Result<List<AttendanceRuleVO>> list(@RequestBody @Valid AttendanceRuleQuery query) {
        backendPermissionService.ensureHrOrAdminRead();
        return Result.ok(attendanceRuleService.queryList(query));
    }

    @PostMapping("current")
    @Operation(summary = "当前生效规则")
    @SysLog(title = "查看当前生效考勤规则")
    public Result<AttendanceRuleVO> current(@RequestSingleParam(value = "userid", required = false) Long userId) {
        Long currentUserId = userId != null ? userId : GloabUtils.getUserId();
        return Result.ok(attendanceRuleService.getCurrentRule(currentUserId));
    }

    @PostMapping("/info")
    @Operation(summary = "信息")
    @SysLog(title = "查看考勤规则信息")
    public Result<AttendanceRuleVO> get(@RequestSingleParam(value = "id") Long id) {
        backendPermissionService.ensureHrOrAdminRead();
        AttendanceRuleEntity entity = attendanceRuleService.getById(id);
        return Result.ok(AttendanceRuleConvert.INSTANCE.convert(entity));
    }

    @PostMapping("save")
    @Operation(summary = "保存")
    @SysLog(title = "保存考勤规则信息")
    public Result<String> save(@RequestBody AttendanceRuleVO vo) {
        backendPermissionService.ensureHr();
        attendanceRuleService.save(vo);
        return Result.ok();
    }

    @PostMapping("update")
    @Operation(summary = "修改")
    @SysLog(title = "修改考勤规则信息")
    public Result<String> update(@RequestBody @Valid AttendanceRuleVO vo) {
        backendPermissionService.ensureHr();
        attendanceRuleService.update(vo);
        return Result.ok();
    }

    @PostMapping("delete")
    @Operation(summary = "删除")
    @SysLog(title = "删除考勤规则信息")
    public Result<String> delete(@RequestBody List<Long> idList) {
        backendPermissionService.ensureHr();
        attendanceRuleService.delete(idList);
        return Result.ok();
    }
}
