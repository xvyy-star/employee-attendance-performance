package myproject.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import myproject.common.page.PageResult;
import myproject.common.permission.BackendPermissionService;
import myproject.common.utils.Result;
import myproject.convert.PerformancePlanConvert;
import myproject.entity.PerformancePlanEntity;
import myproject.service.PerformancePlanService;
import myproject.query.PerformancePlanQuery;
import myproject.vo.PerformancePlanVO;
import org.springframework.web.bind.annotation.*;
import myproject.common.request.RequestSingleParam;
import myproject.common.sysLog.SysLog;
import javax.validation.Valid;
import java.util.List;

/**
 * 绩效计划
 */
@RestController
@RequestMapping("performanceplan")
@Tag(name = "绩效计划")
@AllArgsConstructor
public class PerformancePlanController {
    private final PerformancePlanService performancePlanService;
    private final BackendPermissionService backendPermissionService;

    @PostMapping("page")
    @Operation(summary = "分页")
    @SysLog(title = "查看绩效计划分页")
    public Result<PageResult<PerformancePlanVO>> page(@RequestBody @Valid PerformancePlanQuery query) {
        backendPermissionService.applyDeptUserScope(query);
        PageResult<PerformancePlanVO> page = performancePlanService.page(query);
        return Result.ok(page);
    }

    @PostMapping("list")
    @Operation(summary = "列表")
    @SaIgnore
    @SysLog(title = "查看绩效计划列表")
    public Result<List<PerformancePlanVO>> list(@RequestBody @Valid PerformancePlanQuery query) {
        backendPermissionService.applyDeptUserScope(query);
        List<PerformancePlanVO> list = performancePlanService.queryList(query);
        return Result.ok(list);
    }

    @PostMapping("/info")
    @Operation(summary = "信息")
    @SysLog(title = "查看绩效计划信息")
    public Result<PerformancePlanVO> get(@RequestSingleParam(value = "id") Long id) {
        PerformancePlanEntity entity = performancePlanService.getAndSyncById(id);
        if (entity != null) {
            backendPermissionService.ensureCanReadApplicant(entity.getUserid());
        }
        return Result.ok(PerformancePlanConvert.INSTANCE.convert(entity));
    }

    @PostMapping("save")
    @Operation(summary = "保存")
    @SysLog(title = "保存绩效计划信息")
    public Result<String> save(@RequestBody PerformancePlanVO vo) {
        performancePlanService.save(vo);
        return Result.ok();
    }

    @PostMapping("update")
    @Operation(summary = "修改")
    @SysLog(title = "修改绩效计划信息")
    public Result<String> update(@RequestBody @Valid PerformancePlanVO vo) {
        performancePlanService.update(vo);
        return Result.ok();
    }

    @PostMapping("confirm")
    public Result<String> confirm(@RequestSingleParam(value = "id") Long id) {
        performancePlanService.confirm(id);
        return Result.ok();
    }

    @PostMapping("delete")
    @Operation(summary = "删除")
    @SysLog(title = "删除绩效计划信息")
    public Result<String> delete(@RequestBody List<Long> idList) {
        performancePlanService.delete(idList);
        return Result.ok();
    }
}
