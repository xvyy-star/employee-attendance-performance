package myproject.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import myproject.common.page.PageResult;
import myproject.common.permission.BackendPermissionService;
import myproject.common.request.RequestSingleParam;
import myproject.common.sysLog.SysLog;
import myproject.common.utils.Result;
import myproject.convert.EmployeeChangeConvert;
import myproject.entity.EmployeeChangeEntity;
import myproject.query.EmployeeChangeQuery;
import myproject.service.EmployeeChangeService;
import myproject.vo.EmployeeChangeVO;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

/**
 * 员工异动
 */
@RestController
@RequestMapping("employeechange")
@Tag(name = "员工异动")
@AllArgsConstructor
public class EmployeeChangeController {
    private final EmployeeChangeService employeeChangeService;
    private final BackendPermissionService backendPermissionService;

    @PostMapping("page")
    @Operation(summary = "分页")
    @SysLog(title = "查看员工异动分页")
    public Result<PageResult<EmployeeChangeVO>> page(@RequestBody @Valid EmployeeChangeQuery query) {
        backendPermissionService.ensureHrOrAdminRead();
        PageResult<EmployeeChangeVO> page = employeeChangeService.page(query);
        return Result.ok(page);
    }

    @PostMapping("list")
    @Operation(summary = "列表")
    @SysLog(title = "查看员工异动列表")
    public Result<List<EmployeeChangeVO>> list(@RequestBody @Valid EmployeeChangeQuery query) {
        backendPermissionService.ensureHrOrAdminRead();
        List<EmployeeChangeVO> list = employeeChangeService.queryList(query);
        return Result.ok(list);
    }

    @PostMapping("/info")
    @Operation(summary = "信息")
    @SysLog(title = "查看员工异动信息")
    public Result<EmployeeChangeVO> get(@RequestSingleParam(value = "id") Long id) {
        backendPermissionService.ensureHrOrAdminRead();
        EmployeeChangeEntity entity = employeeChangeService.getById(id);
        return Result.ok(EmployeeChangeConvert.INSTANCE.convert(entity));
    }

    @PostMapping("save")
    @Operation(summary = "保存")
    @SysLog(title = "保存员工异动信息")
    public Result<String> save(@RequestBody EmployeeChangeVO vo) {
        backendPermissionService.ensureHr();
        employeeChangeService.save(vo);
        return Result.ok();
    }

    @PostMapping("update")
    @Operation(summary = "修改")
    @SysLog(title = "修改员工异动信息")
    public Result<String> update(@RequestBody @Valid EmployeeChangeVO vo) {
        backendPermissionService.ensureHr();
        employeeChangeService.update(vo);
        return Result.ok();
    }

    @PostMapping("delete")
    @Operation(summary = "删除")
    @SysLog(title = "删除员工异动信息")
    public Result<String> delete(@RequestBody List<Long> idList) {
        backendPermissionService.ensureHr();
        employeeChangeService.delete(idList);
        return Result.ok();
    }
}
