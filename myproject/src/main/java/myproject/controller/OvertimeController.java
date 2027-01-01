package myproject.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import myproject.common.page.PageResult;
import myproject.common.permission.BackendPermissionService;
import myproject.common.utils.Result;
import myproject.convert.OvertimeConvert;
import myproject.entity.OvertimeEntity;
import myproject.service.OvertimeService;
import myproject.query.OvertimeQuery;
import myproject.vo.OvertimeVO;
import org.springframework.web.bind.annotation.*;
import myproject.common.request.RequestSingleParam;
import myproject.common.sysLog.SysLog;
import javax.validation.Valid;
import java.util.List;

/**
 * 加班管理
 */
@RestController
@RequestMapping("overtime")
@Tag(name = "加班管理")
@AllArgsConstructor
public class OvertimeController {
    private final OvertimeService overtimeService;
    private final BackendPermissionService backendPermissionService;

    @PostMapping("page")
    @Operation(summary = "分页")
    @SysLog(title = "查看加班管理分页")
    public Result<PageResult<OvertimeVO>> page(@RequestBody @Valid OvertimeQuery query) {
        backendPermissionService.applyDeptUserScope(query);
        PageResult<OvertimeVO> page = overtimeService.page(query);
        return Result.ok(page);
    }

    @PostMapping("list")
    @Operation(summary = "列表")
    @SaIgnore
    @SysLog(title = "查看加班管理列表")
    public Result<List<OvertimeVO>> list(@RequestBody @Valid OvertimeQuery query) {
        backendPermissionService.applyDeptUserScope(query);
        List<OvertimeVO> list = overtimeService.queryList(query);
        return Result.ok(list);
    }

    @PostMapping("/info")
    @Operation(summary = "信息")
    @SysLog(title = "查看加班管理信息")
    public Result<OvertimeVO> get(@RequestSingleParam(value = "id") Long id) {
        OvertimeEntity entity = overtimeService.getById(id);
        if (entity != null) {
            backendPermissionService.ensureCanReadApplicant(entity.getUserid());
        }
        return Result.ok(OvertimeConvert.INSTANCE.convert(entity));
    }

    @PostMapping("save")
    @Operation(summary = "保存")
    @SysLog(title = "保存加班管理信息")
    public Result<String> save(@RequestBody OvertimeVO vo) {
        overtimeService.save(vo);
        return Result.ok();
    }

    @PostMapping("update")
    @Operation(summary = "修改")
    @SysLog(title = "修改加班管理信息")
    public Result<String> update(@RequestBody OvertimeVO vo) {
        overtimeService.update(vo);
        return Result.ok();
    }

    @PostMapping("delete")
    @Operation(summary = "删除")
    @SysLog(title = "删除加班管理信息")
    public Result<String> delete(@RequestBody List<Long> idList) {
        overtimeService.delete(idList);
        return Result.ok();
    }
    @PostMapping("review")
    @SysLog(title = "审核业务申请")
    public Result<String> review(@RequestBody OvertimeVO vo) {
        overtimeService.review(vo);
        return Result.ok();
    }
}
