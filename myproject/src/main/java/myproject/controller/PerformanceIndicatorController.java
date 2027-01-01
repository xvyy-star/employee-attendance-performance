package myproject.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import myproject.common.page.PageResult;
import myproject.common.permission.BackendPermissionService;
import myproject.common.utils.Result;
import myproject.convert.PerformanceIndicatorConvert;
import myproject.entity.PerformanceIndicatorEntity;
import myproject.service.PerformanceIndicatorService;
import myproject.query.PerformanceIndicatorQuery;
import myproject.vo.PerformanceIndicatorVO;
import org.springframework.web.bind.annotation.*;
import myproject.common.request.RequestSingleParam;
import myproject.common.sysLog.SysLog;
import javax.validation.Valid;
import java.util.List;

/**
 * 绩效指标
 */
@RestController
@RequestMapping("performanceindicator")
@Tag(name = "绩效指标")
@AllArgsConstructor
public class PerformanceIndicatorController {
    private final PerformanceIndicatorService performanceIndicatorService;
    private final BackendPermissionService backendPermissionService;

    @PostMapping("page")
    @Operation(summary = "分页")
    @SysLog(title = "查看绩效指标分页")
    public Result<PageResult<PerformanceIndicatorVO>> page(@RequestBody @Valid PerformanceIndicatorQuery query) {
        backendPermissionService.ensureBackendUser();
        PageResult<PerformanceIndicatorVO> page = performanceIndicatorService.page(query);
        return Result.ok(page);
    }

    @PostMapping("list")
    @Operation(summary = "列表")
    @SaIgnore
    @SysLog(title = "查看绩效指标列表")
    public Result<List<PerformanceIndicatorVO>> list(@RequestBody @Valid PerformanceIndicatorQuery query) {
        backendPermissionService.ensureBackendUser();
        List<PerformanceIndicatorVO> list = performanceIndicatorService.queryList(query);
        return Result.ok(list);
    }

    @PostMapping("/info")
    @Operation(summary = "信息")
    @SysLog(title = "查看绩效指标信息")
    public Result<PerformanceIndicatorVO> get(@RequestSingleParam(value = "id") Long id) {
        backendPermissionService.ensureBackendUser();
        PerformanceIndicatorEntity entity = performanceIndicatorService.getById(id);
        return Result.ok(PerformanceIndicatorConvert.INSTANCE.convert(entity));
    }

    @PostMapping("save")
    @Operation(summary = "保存")
    @SysLog(title = "保存绩效指标信息")
    public Result<String> save(@RequestBody PerformanceIndicatorVO vo) {
        backendPermissionService.ensureHr();
        performanceIndicatorService.save(vo);
        return Result.ok();
    }

    @PostMapping("update")
    @Operation(summary = "修改")
    @SysLog(title = "修改绩效指标信息")
    public Result<String> update(@RequestBody @Valid PerformanceIndicatorVO vo) {
        backendPermissionService.ensureHr();
        performanceIndicatorService.update(vo);
        return Result.ok();
    }

    @PostMapping("delete")
    @Operation(summary = "删除")
    @SysLog(title = "删除绩效指标信息")
    public Result<String> delete(@RequestBody List<Long> idList) {
        backendPermissionService.ensureHr();
        performanceIndicatorService.delete(idList);
        return Result.ok();
    }
}
