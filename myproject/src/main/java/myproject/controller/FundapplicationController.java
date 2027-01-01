package myproject.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import myproject.common.page.PageResult;
import myproject.common.permission.BackendPermissionService;
import myproject.common.utils.GloabUtils;
import myproject.common.utils.Result;
import myproject.convert.FundapplicationConvert;
import myproject.entity.FundapplicationEntity;
import myproject.service.FundapplicationService;
import myproject.query.FundapplicationQuery;
import myproject.vo.FundapplicationVO;
import org.springframework.web.bind.annotation.*;
import myproject.common.request.RequestSingleParam;
import myproject.common.sysLog.SysLog;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.List;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.io.File;
/**
* 出差申请
*/
@RestController
@RequestMapping("fundapplication")
@Tag(name="出差申请")
@lombok.RequiredArgsConstructor
public class FundapplicationController {
    @org.springframework.beans.factory.annotation.Autowired
    private myproject.common.storage.properties.LocalStorageProperties importStorage;
private final FundapplicationService fundapplicationService;
private final BackendPermissionService backendPermissionService;
    /**
     * 查看出差申请分页
     */
    @PostMapping("page")
    @Operation(summary = "分页")
    @SysLog(title = "查看出差申请分页")
    public Result<PageResult<FundapplicationVO>> page(@RequestBody @Valid FundapplicationQuery query){
        backendPermissionService.applyDeptUserScope(query);
        PageResult<FundapplicationVO> page = fundapplicationService.page(query);
        return Result.ok(page);
    }
    /**
     * 查看出差申请列表
     */
    @PostMapping("list")
    @Operation(summary = "列表")
    @SaIgnore
    @SysLog(title = "查看出差申请列表")
    public Result<List<FundapplicationVO>> list(@RequestBody @Valid FundapplicationQuery query){
        backendPermissionService.applyDeptUserScope(query);
        List<FundapplicationVO> list = fundapplicationService.queryList(query);
        return Result.ok(list);
    }
    /**
     * 查看出差申请信息
     */
    @PostMapping("/info")
    @Operation(summary = "信息")
    @SysLog(title = "查看出差申请信息")
    public Result<FundapplicationVO> get(@RequestSingleParam(value = "id") Long id){
        FundapplicationEntity entity = fundapplicationService.getById(id);
        if (entity != null) {
            backendPermissionService.ensureCanReadApplicant(entity.getUserid());
        }
        return Result.ok(FundapplicationConvert.INSTANCE.convert(entity));
    }
    /**
     * 保存出差申请信息
     */
    @PostMapping("save")
    @Operation(summary = "保存")
    @SysLog(title = "保存出差申请信息")
    public Result<String> save(@RequestBody FundapplicationVO vo) {
        fundapplicationService.save(vo);
        return Result.ok();
    }
    /**
     * 修改出差申请信息
     */
    @PostMapping("update")
    @Operation(summary = "修改")
    @SysLog(title = "修改出差申请信息")
    public Result<String> update(@RequestBody FundapplicationVO vo) {
        fundapplicationService.update(vo);
        return Result.ok();
    }
    /**
     * 删除出差申请信息
     */
    @PostMapping("delete")
    @Operation(summary = "删除")
    @SysLog(title = "删除出差申请信息")
    public Result<String> delete(@RequestBody List<Long> idList) {
        fundapplicationService.delete(idList);
        return Result.ok();
    }
    /**
     * 导出出差申请列表
     */
    @PostMapping("export")
    @Operation(summary = "导出")
    @SysLog(title = "导出出差申请列表")
    public void export(@RequestBody @Valid FundapplicationQuery query) {
        fundapplicationService.export(query);
    }
    /**
     * 导入出差申请列表
     */
    @PostMapping("import")
    @Operation(summary = "导入")
    public Result<String> importfundapplication(@RequestSingleParam(value = "file") String file) {
        backendPermissionService.ensureHr();
        fundapplicationService.importfundapplication(importStorage.resolveImportFile(file));
        return Result.ok();
    }
    /**
    * （按值统计）
    */
    @SaIgnore
    @RequestMapping("/value/{xColumnName}/{yColumnName}")
    public Result value(@PathVariable("yColumnName") String yColumnName, @PathVariable("xColumnName") String xColumnName, HttpServletRequest request) {
    backendPermissionService.ensureBackendUser();
    Map<String, Object> params = new HashMap<>();
    params.put("xColumn", xColumnName);
    params.put("yColumn", yColumnName);
    LambdaQueryWrapper<FundapplicationEntity> wrapper = Wrappers.lambdaQuery();
    List<Map<String, Object>> result = fundapplicationService.selectValue(params, wrapper);
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
    for (Map<String, Object> m : result) {
        for (String k : m.keySet()) {
            if (m.get(k) instanceof Date) {
                m.put(k, sdf.format((Date) m.get(k)));
            }
        }
    }
    return Result.ok(result);
    }

    /**
    * （按值统计）时间统计类型
    */
    @SaIgnore
    @RequestMapping("/value/{xColumnName}/{yColumnName}/{timeStatType}")
    public Result valueDay(@PathVariable("yColumnName") String yColumnName, @PathVariable("xColumnName") String xColumnName, @PathVariable("timeStatType") String timeStatType, HttpServletRequest request) {
    backendPermissionService.ensureBackendUser();
    Map<String, Object> params = new HashMap<>();
    params.put("xColumn", xColumnName);
    params.put("yColumn", yColumnName);
    params.put("timeStatType", timeStatType);
    LambdaQueryWrapper<FundapplicationEntity> wrapper = Wrappers.lambdaQuery();
        List<Map<String, Object>> result = fundapplicationService.selectTimeStatValue(params, wrapper);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        for (Map<String, Object> m : result) {
            for (String k : m.keySet()) {
                if (m.get(k) instanceof Date) {
                    m.put(k, sdf.format((Date) m.get(k)));
                }
            }
        }
    return Result.ok(result);
    }

    /**
    * 分组统计
    */
    @SaIgnore
    @RequestMapping("/group/{columnName}")
    public Result group(@PathVariable("columnName") String columnName, HttpServletRequest request) {
    backendPermissionService.ensureBackendUser();
    Map<String, Object> params = new HashMap<>();
    params.put("column", columnName);
    LambdaQueryWrapper<FundapplicationEntity> wrapper = Wrappers.lambdaQuery();
        //		wrapper.orderByDesc(FundapplicationEntity::getCount);
        List<Map<String, Object>> result = fundapplicationService.selectGroup(params, wrapper);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        for (Map<String, Object> m : result) {
            for (String k : m.keySet()) {
                if (m.get(k) instanceof Date) {
                    m.put(k, sdf.format((Date) m.get(k)));
                }
            }
        }
    return Result.ok(result);
    }
    @PostMapping("review")
    @SysLog(title = "审核业务申请")
    public Result<String> review(@RequestBody FundapplicationVO vo) {
        fundapplicationService.review(vo);
        return Result.ok();
    }
}
