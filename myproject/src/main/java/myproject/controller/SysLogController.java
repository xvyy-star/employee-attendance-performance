package myproject.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import myproject.common.page.PageResult;
import myproject.common.permission.BackendPermissionService;
import myproject.common.request.RequestSingleParam;
import myproject.common.sysLog.SysLog;
import myproject.common.utils.Result;
import myproject.convert.SysLogConvert;
import myproject.entity.SysLogEntity;
import myproject.query.SysLogQuery;
import myproject.service.SysLogService;
import myproject.vo.SysLogVO;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

/**
 * 操作日志
 */
@RestController
@RequestMapping("syslog")
@Tag(name = "操作日志")
@AllArgsConstructor
public class SysLogController {
    private final SysLogService sysLogService;
    private final BackendPermissionService backendPermissionService;

    @PostMapping("page")
    @Operation(summary = "分页")
    @SysLog(title = "查看操作日志分页")
    public Result<PageResult<SysLogVO>> page(@RequestBody @Valid SysLogQuery query) {
        backendPermissionService.ensureAdmin();
        PageResult<SysLogVO> page = sysLogService.page(query);
        return Result.ok(page);
    }

    @PostMapping("list")
    @Operation(summary = "列表")
    @SysLog(title = "查看操作日志列表")
    public Result<List<SysLogVO>> list(@RequestBody @Valid SysLogQuery query) {
        backendPermissionService.ensureAdmin();
        List<SysLogVO> list = sysLogService.queryList(query);
        return Result.ok(list);
    }

    @PostMapping("/info")
    @Operation(summary = "信息")
    @SysLog(title = "查看操作日志信息")
    public Result<SysLogVO> get(@RequestSingleParam(value = "id") Long id) {
        backendPermissionService.ensureAdmin();
        SysLogEntity entity = sysLogService.getById(id);
        return Result.ok(SysLogConvert.INSTANCE.convert(entity));
    }

    @PostMapping("delete")
    @Operation(summary = "删除")
    @SysLog(title = "删除操作日志")
    public Result<String> delete(@RequestBody List<Long> idList) {
        backendPermissionService.ensureAdmin();
        sysLogService.delete(idList);
        return Result.ok();
    }

    @PostMapping("export")
    @Operation(summary = "导出")
    @SysLog(title = "导出操作日志")
    public void export(@RequestBody @Valid SysLogQuery query) {
        backendPermissionService.ensureAdmin();
        sysLogService.export(query);
    }
}
