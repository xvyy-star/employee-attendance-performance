package myproject.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import myproject.common.page.PageResult;
import myproject.common.permission.BackendPermissionService;
import myproject.common.utils.Result;
import myproject.convert.DepartmentConvert;
import myproject.entity.DepartmentEntity;
import myproject.service.DepartmentService;
import myproject.query.DepartmentQuery;
import myproject.vo.DepartmentVO;
import org.springframework.web.bind.annotation.*;
import myproject.common.request.RequestSingleParam;
import myproject.common.sysLog.SysLog;
import javax.validation.Valid;
import java.util.List;

/**
 * 部门管理
 */
@RestController
@RequestMapping("department")
@Tag(name = "部门管理")
@AllArgsConstructor
public class DepartmentController {
    private final DepartmentService departmentService;
    private final BackendPermissionService backendPermissionService;

    @PostMapping("page")
    @Operation(summary = "分页")
    @SysLog(title = "查看部门管理分页")
    public Result<PageResult<DepartmentVO>> page(@RequestBody @Valid DepartmentQuery query) {
        backendPermissionService.ensureHrOrAdminRead();
        PageResult<DepartmentVO> page = departmentService.page(query);
        return Result.ok(page);
    }

    @PostMapping("list")
    @Operation(summary = "列表")
    @SaIgnore
    @SysLog(title = "查看部门管理列表")
    public Result<List<DepartmentVO>> list(@RequestBody @Valid DepartmentQuery query) {
        backendPermissionService.ensureHrOrAdminRead();
        List<DepartmentVO> list = departmentService.queryList(query);
        return Result.ok(list);
    }

    @PostMapping("/info")
    @Operation(summary = "信息")
    @SysLog(title = "查看部门管理信息")
    public Result<DepartmentVO> get(@RequestSingleParam(value = "id") Long id) {
        backendPermissionService.ensureHrOrAdminRead();
        DepartmentEntity entity = departmentService.getById(id);
        return Result.ok(DepartmentConvert.INSTANCE.convert(entity));
    }

    @PostMapping("save")
    @Operation(summary = "保存")
    @SysLog(title = "保存部门管理信息")
    public Result<String> save(@RequestBody DepartmentVO vo) {
        backendPermissionService.ensureHr();
        departmentService.save(vo);
        return Result.ok();
    }

    @PostMapping("update")
    @Operation(summary = "修改")
    @SysLog(title = "修改部门管理信息")
    public Result<String> update(@RequestBody @Valid DepartmentVO vo) {
        backendPermissionService.ensureHr();
        departmentService.update(vo);
        return Result.ok();
    }

    @PostMapping("delete")
    @Operation(summary = "删除")
    @SysLog(title = "删除部门管理信息")
    public Result<String> delete(@RequestBody List<Long> idList) {
        backendPermissionService.ensureHr();
        departmentService.delete(idList);
        return Result.ok();
    }
}
