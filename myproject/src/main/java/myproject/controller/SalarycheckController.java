package myproject.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import myproject.common.page.PageResult;
import myproject.common.permission.BackendPermissionService;
import myproject.common.request.RequestSingleParam;
import myproject.common.sysLog.SysLog;
import myproject.common.utils.Result;
import myproject.convert.SalarycheckConvert;
import myproject.entity.SalarycheckEntity;
import myproject.query.SalarycheckQuery;
import myproject.service.SalarycheckService;
import myproject.vo.SalarycheckVO;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 薪资查看
 */
@RestController
@RequestMapping("salarycheck")
@Tag(name = "薪资查看")
@lombok.RequiredArgsConstructor
public class SalarycheckController {
    @org.springframework.beans.factory.annotation.Autowired
    private myproject.common.storage.properties.LocalStorageProperties importStorage;
    private final SalarycheckService salarycheckService;
    private final BackendPermissionService backendPermissionService;

    @PostMapping("page")
    @Operation(summary = "分页")
    @SysLog(title = "查看薪资查看分页")
    public Result<PageResult<SalarycheckVO>> page(@RequestBody @Valid SalarycheckQuery query) {
        backendPermissionService.applyDeptUserScope(query);
        PageResult<SalarycheckVO> page = salarycheckService.page(query);
        return Result.ok(page);
    }

    @PostMapping("list")
    @Operation(summary = "列表")
    @SaIgnore
    @SysLog(title = "查看薪资查看列表")
    public Result<List<SalarycheckVO>> list(@RequestBody @Valid SalarycheckQuery query) {
        backendPermissionService.applyDeptUserScope(query);
        List<SalarycheckVO> list = salarycheckService.queryList(query);
        return Result.ok(list);
    }

    @PostMapping("/info")
    @Operation(summary = "信息")
    @SysLog(title = "查看薪资查看信息")
    public Result<SalarycheckVO> get(@RequestSingleParam(value = "id") Long id) {
        SalarycheckEntity entity = salarycheckService.getById(id);
        if (entity != null) {
            backendPermissionService.ensureCanReadApplicant(entity.getUserid());
        }
        return Result.ok(SalarycheckConvert.INSTANCE.convert(entity));
    }

    @PostMapping("save")
    @Operation(summary = "保存")
    @SysLog(title = "保存薪资查看信息")
    public Result<String> save(@RequestBody SalarycheckVO vo) {
        backendPermissionService.ensureHr();
        if (backendPermissionService.isBackendUser()) {
            backendPermissionService.ensureHr();
        } else if (vo.getUserid() != null) {
            backendPermissionService.ensureCanOperateOwnApplicant(vo.getUserid());
        }
        salarycheckService.save(vo);
        return Result.ok();
    }

    @PostMapping("update")
    @Operation(summary = "修改")
    @SysLog(title = "修改薪资查看信息")
    public Result<String> update(@RequestBody @Valid SalarycheckVO vo) {
        backendPermissionService.ensureHr();
        SalarycheckEntity origin = salarycheckService.getById(vo.getId());
        if (origin == null) {
            return Result.error("工资记录不存在");
        }
        if (backendPermissionService.isBackendUser()) {
            backendPermissionService.ensureHr();
        } else {
            backendPermissionService.ensureCanOperateOwnApplicant(origin.getUserid());
        }
        salarycheckService.update(vo);
        return Result.ok();
    }

    @PostMapping("delete")
    @Operation(summary = "删除")
    @SysLog(title = "删除薪资查看信息")
    public Result<String> delete(@RequestBody List<Long> idList) {
        backendPermissionService.ensureHr();
        if (backendPermissionService.isBackendUser()) {
            backendPermissionService.ensureHr();
        }
        for (Long id : idList) {
            SalarycheckEntity origin = salarycheckService.getById(id);
            if (origin != null && !backendPermissionService.isBackendUser()) {
                backendPermissionService.ensureCanOperateOwnApplicant(origin.getUserid());
            }
        }
        salarycheckService.delete(idList);
        return Result.ok();
    }

    @PostMapping("export")
    @Operation(summary = "导出")
    @SysLog(title = "导出薪资查看列表")
    public void export(@RequestBody @Valid SalarycheckQuery query) {
        backendPermissionService.applyDeptUserScope(query);
        salarycheckService.export(query);
    }

    @PostMapping("import")
    @Operation(summary = "导入")
    public Result<String> importsalarycheck(@RequestSingleParam(value = "file") String file) {
        backendPermissionService.ensureHr();
        if (file == null || file.trim().isEmpty()) {
            return Result.error("请选择需要上传的文件");
        }
        File importFile = importStorage.resolveImportFile(file);
        salarycheckService.importsalarycheck(importFile);
        return Result.ok();
    }

    @SaIgnore
    @RequestMapping("/value/{xColumnName}/{yColumnName}")
    public Result value(@PathVariable("yColumnName") String yColumnName,
                        @PathVariable("xColumnName") String xColumnName,
                        HttpServletRequest request) {
        backendPermissionService.ensureBackendUser();
        Map<String, Object> params = new HashMap<>();
        params.put("xColumn", xColumnName);
        params.put("yColumn", yColumnName);
        LambdaQueryWrapper<SalarycheckEntity> wrapper = Wrappers.lambdaQuery();
        List<Map<String, Object>> result = salarycheckService.selectValue(params, wrapper);
        formatDateColumns(result);
        return Result.ok(result);
    }

    @SaIgnore
    @RequestMapping("/value/{xColumnName}/{yColumnName}/{timeStatType}")
    public Result valueDay(@PathVariable("yColumnName") String yColumnName,
                           @PathVariable("xColumnName") String xColumnName,
                           @PathVariable("timeStatType") String timeStatType,
                           HttpServletRequest request) {
        backendPermissionService.ensureBackendUser();
        Map<String, Object> params = new HashMap<>();
        params.put("xColumn", xColumnName);
        params.put("yColumn", yColumnName);
        params.put("timeStatType", timeStatType);
        LambdaQueryWrapper<SalarycheckEntity> wrapper = Wrappers.lambdaQuery();
        List<Map<String, Object>> result = salarycheckService.selectTimeStatValue(params, wrapper);
        formatDateColumns(result);
        return Result.ok(result);
    }

    @SaIgnore
    @RequestMapping("/group/{columnName}")
    public Result group(@PathVariable("columnName") String columnName, HttpServletRequest request) {
        backendPermissionService.ensureBackendUser();
        Map<String, Object> params = new HashMap<>();
        params.put("column", columnName);
        LambdaQueryWrapper<SalarycheckEntity> wrapper = Wrappers.lambdaQuery();
        List<Map<String, Object>> result = salarycheckService.selectGroup(params, wrapper);
        formatDateColumns(result);
        return Result.ok(result);
    }

    private void formatDateColumns(List<Map<String, Object>> result) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        for (Map<String, Object> item : result) {
            for (String key : item.keySet()) {
                if (item.get(key) instanceof Date) {
                    item.put(key, sdf.format((Date) item.get(key)));
                }
            }
        }
    }
}
