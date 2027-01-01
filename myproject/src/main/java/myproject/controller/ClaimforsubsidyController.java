package myproject.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import myproject.common.page.PageResult;
import myproject.common.permission.BackendPermissionService;
import myproject.common.utils.GloabUtils;
import myproject.common.utils.Result;
import myproject.convert.ClaimforsubsidyConvert;
import myproject.entity.ClaimforsubsidyEntity;
import myproject.service.ClaimforsubsidyService;
import myproject.query.ClaimforsubsidyQuery;
import myproject.vo.ClaimforsubsidyVO;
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
* 补助申领
*/
@RestController
@RequestMapping("claimforsubsidy")
@Tag(name="补助申领")
@lombok.RequiredArgsConstructor
public class ClaimforsubsidyController {
    @org.springframework.beans.factory.annotation.Autowired
    private myproject.common.storage.properties.LocalStorageProperties importStorage;
private final ClaimforsubsidyService claimforsubsidyService;
private final BackendPermissionService backendPermissionService;
    /**
     * 查看补助申领分页
     */
    @PostMapping("page")
    @Operation(summary = "分页")
    @SysLog(title = "查看补助申领分页")
    public Result<PageResult<ClaimforsubsidyVO>> page(@RequestBody @Valid ClaimforsubsidyQuery query){
        backendPermissionService.applyDeptUserScope(query);
        PageResult<ClaimforsubsidyVO> page = claimforsubsidyService.page(query);
        return Result.ok(page);
    }
    /**
     * 查看补助申领列表
     */
    @PostMapping("list")
    @Operation(summary = "列表")
    @SaIgnore
    @SysLog(title = "查看补助申领列表")
    public Result<List<ClaimforsubsidyVO>> list(@RequestBody @Valid ClaimforsubsidyQuery query){
        backendPermissionService.applyDeptUserScope(query);
        List<ClaimforsubsidyVO> list = claimforsubsidyService.queryList(query);
        return Result.ok(list);
    }
    /**
     * 查看补助申领信息
     */
    @PostMapping("/info")
    @Operation(summary = "信息")
    @SysLog(title = "查看补助申领信息")
    public Result<ClaimforsubsidyVO> get(@RequestSingleParam(value = "id") Long id){
        ClaimforsubsidyEntity entity = claimforsubsidyService.getById(id);
        if (entity != null) {
            backendPermissionService.ensureCanReadApplicant(entity.getUserid());
        }
        return Result.ok(ClaimforsubsidyConvert.INSTANCE.convert(entity));
    }
    /**
     * 保存补助申领信息
     */
    @PostMapping("save")
    @Operation(summary = "保存")
    @SysLog(title = "保存补助申领信息")
    public Result<String> save(@RequestBody ClaimforsubsidyVO vo) {
        claimforsubsidyService.save(vo);
        return Result.ok();
    }
    /**
     * 修改补助申领信息
     */
    @PostMapping("update")
    @Operation(summary = "修改")
    @SysLog(title = "修改补助申领信息")
    public Result<String> update(@RequestBody ClaimforsubsidyVO vo) {
        claimforsubsidyService.update(vo);
        return Result.ok();
    }
    /**
     * 删除补助申领信息
     */
    @PostMapping("delete")
    @Operation(summary = "删除")
    @SysLog(title = "删除补助申领信息")
    public Result<String> delete(@RequestBody List<Long> idList) {
        claimforsubsidyService.delete(idList);
        return Result.ok();
    }
    /**
     * 导出补助申领列表
     */
    @PostMapping("export")
    @Operation(summary = "导出")
    @SysLog(title = "导出补助申领列表")
    public void export(@RequestBody @Valid ClaimforsubsidyQuery query) {
        claimforsubsidyService.export(query);
    }
    /**
     * 导入补助申领列表
     */
    @PostMapping("import")
    @Operation(summary = "导入")
    public Result<String> importclaimforsubsidy(@RequestSingleParam(value = "file") String file) {
        backendPermissionService.ensureHr();
        claimforsubsidyService.importclaimforsubsidy(importStorage.resolveImportFile(file));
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
    LambdaQueryWrapper<ClaimforsubsidyEntity> wrapper = Wrappers.lambdaQuery();
    List<Map<String, Object>> result = claimforsubsidyService.selectValue(params, wrapper);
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
    LambdaQueryWrapper<ClaimforsubsidyEntity> wrapper = Wrappers.lambdaQuery();
        List<Map<String, Object>> result = claimforsubsidyService.selectTimeStatValue(params, wrapper);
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
    LambdaQueryWrapper<ClaimforsubsidyEntity> wrapper = Wrappers.lambdaQuery();
        //		wrapper.orderByDesc(ClaimforsubsidyEntity::getCount);
        List<Map<String, Object>> result = claimforsubsidyService.selectGroup(params, wrapper);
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
    public Result<String> review(@RequestBody ClaimforsubsidyVO vo) {
        claimforsubsidyService.review(vo);
        return Result.ok();
    }
}
