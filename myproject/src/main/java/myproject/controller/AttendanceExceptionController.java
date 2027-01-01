package myproject.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import myproject.common.page.PageResult;
import myproject.common.permission.BackendPermissionService;
import myproject.common.utils.Result;
import myproject.service.AttendanceExceptionService;
import myproject.query.AttendanceExceptionQuery;
import myproject.vo.AttendanceExceptionVO;
import org.springframework.web.bind.annotation.*;
import myproject.common.request.RequestSingleParam;
import myproject.common.sysLog.SysLog;
import javax.validation.Valid;
import java.util.List;

/**
 * 异常考勤
 */
@RestController
@RequestMapping("attendanceexception")
@Tag(name = "异常考勤")
@AllArgsConstructor
public class AttendanceExceptionController {
    private final AttendanceExceptionService attendanceExceptionService;
    private final BackendPermissionService backendPermissionService;

    @PostMapping("page")
    @Operation(summary = "分页")
    @SysLog(title = "查看异常考勤分页")
    public Result<PageResult<AttendanceExceptionVO>> page(@RequestBody @Valid AttendanceExceptionQuery query) {
        backendPermissionService.applyDeptUserScope(query);
        PageResult<AttendanceExceptionVO> page = attendanceExceptionService.page(query);
        return Result.ok(page);
    }

    @PostMapping("list")
    @Operation(summary = "列表")
    @SaIgnore
    @SysLog(title = "查看异常考勤列表")
    public Result<List<AttendanceExceptionVO>> list(@RequestBody @Valid AttendanceExceptionQuery query) {
        backendPermissionService.applyDeptUserScope(query);
        List<AttendanceExceptionVO> list = attendanceExceptionService.queryList(query);
        return Result.ok(list);
    }

    @PostMapping("/info")
    @Operation(summary = "信息")
    @SysLog(title = "查看异常考勤信息")
    public Result<AttendanceExceptionVO> get(@RequestSingleParam(value = "id") Long id) {
        AttendanceExceptionVO info = attendanceExceptionService.getInfo(id);
        if (info != null) {
            backendPermissionService.ensureCanReadApplicant(info.getUserid());
        }
        return Result.ok(info);
    }

    @PostMapping("save")
    @Operation(summary = "保存")
    @SysLog(title = "保存异常考勤信息")
    public Result<String> save(@RequestBody AttendanceExceptionVO vo) {
        attendanceExceptionService.save(vo);
        return Result.ok();
    }

    @PostMapping("update")
    @Operation(summary = "修改")
    @SysLog(title = "修改异常考勤信息")
    public Result<String> update(@RequestBody @Valid AttendanceExceptionVO vo) {
        attendanceExceptionService.update(vo);
        return Result.ok();
    }

    @PostMapping("appeal")
    @Operation(summary = "提交申诉")
    @SysLog(title = "提交异常考勤申诉")
    public Result<String> appeal(@RequestBody AttendanceExceptionVO vo) {
        attendanceExceptionService.appeal(vo);
        return Result.ok();
    }

    @PostMapping("review")
    @Operation(summary = "审核申诉")
    @SysLog(title = "审核异常考勤申诉")
    public Result<String> review(@RequestBody AttendanceExceptionVO vo) {
        attendanceExceptionService.review(vo);
        return Result.ok();
    }

    @PostMapping("delete")
    @Operation(summary = "删除")
    @SysLog(title = "删除异常考勤信息")
    public Result<String> delete(@RequestBody List<Long> idList) {
        attendanceExceptionService.delete(idList);
        return Result.ok();
    }

    @PostMapping("analyze")
    @Operation(summary = "一键分析/自动巡检当日异常考勤")
    @SysLog(title = "一键分析自动巡检异常考勤")
    public Result<String> analyze(@RequestBody java.util.Map<String, String> body) {
        String date = body.get("keyword");
        attendanceExceptionService.analyzeAttendance(date);
        return Result.ok("打卡数据分析完成");
    }
}
