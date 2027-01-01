package myproject.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import myproject.common.page.PageResult;
import myproject.common.permission.BackendPermissionService;
import myproject.common.utils.Result;
import myproject.convert.PerformanceEvaluationConvert;
import myproject.entity.PerformanceEvaluationEntity;
import myproject.service.PerformanceEvaluationService;
import myproject.query.PerformanceEvaluationQuery;
import myproject.vo.PerformanceEvaluationVO;
import org.springframework.web.bind.annotation.*;
import myproject.common.request.RequestSingleParam;
import myproject.common.sysLog.SysLog;
import javax.validation.Valid;
import java.util.List;

/**
 * 绩效评估
 */
@RestController
@RequestMapping("performanceevaluation")
@Tag(name = "绩效评估")
@AllArgsConstructor
public class PerformanceEvaluationController {
    private final PerformanceEvaluationService performanceEvaluationService;
    private final BackendPermissionService backendPermissionService;

    @PostMapping("page")
    @Operation(summary = "分页")
    @SysLog(title = "查看绩效评估分页")
    public Result<PageResult<PerformanceEvaluationVO>> page(@RequestBody @Valid PerformanceEvaluationQuery query) {
        backendPermissionService.applyDeptUserScope(query);
        PageResult<PerformanceEvaluationVO> page = performanceEvaluationService.page(query);
        return Result.ok(page);
    }

    @PostMapping("list")
    @Operation(summary = "列表")
    @SaIgnore
    @SysLog(title = "查看绩效评估列表")
    public Result<List<PerformanceEvaluationVO>> list(@RequestBody @Valid PerformanceEvaluationQuery query) {
        backendPermissionService.applyDeptUserScope(query);
        List<PerformanceEvaluationVO> list = performanceEvaluationService.queryList(query);
        return Result.ok(list);
    }

    @PostMapping("/info")
    @Operation(summary = "信息")
    @SysLog(title = "查看绩效评估信息")
    public Result<PerformanceEvaluationVO> get(@RequestSingleParam(value = "id") Long id) {
        PerformanceEvaluationEntity entity = performanceEvaluationService.getById(id);
        if (entity != null) {
            backendPermissionService.ensureCanReadApplicant(entity.getUserid());
        }
        return Result.ok(PerformanceEvaluationConvert.INSTANCE.convert(entity));
    }

    @PostMapping("save")
    @Operation(summary = "保存")
    @SysLog(title = "保存绩效评估信息")
    public Result<String> save(@RequestBody PerformanceEvaluationVO vo) {
        performanceEvaluationService.save(vo);
        return Result.ok();
    }

    @PostMapping("update")
    @Operation(summary = "修改")
    @SysLog(title = "修改绩效评估信息")
    public Result<String> update(@RequestBody @Valid PerformanceEvaluationVO vo) {
        performanceEvaluationService.update(vo);
        return Result.ok();
    }

    @PostMapping("appeal")
    public Result<String> appeal(@RequestBody PerformanceEvaluationVO vo) {
        performanceEvaluationService.appeal(vo);
        return Result.ok();
    }

    @PostMapping("delete")
    @Operation(summary = "删除")
    @SysLog(title = "删除绩效评估信息")
    public Result<String> delete(@RequestBody List<Long> idList) {
        performanceEvaluationService.delete(idList);
        return Result.ok();
    }
}
