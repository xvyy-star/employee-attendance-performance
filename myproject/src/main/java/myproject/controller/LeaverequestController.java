package myproject.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import myproject.common.page.PageResult;
import myproject.common.permission.BackendPermissionService;
import myproject.common.utils.GloabUtils;
import myproject.common.utils.Result;
import myproject.convert.LeaverequestConvert;
import myproject.entity.LeaverequestEntity;
import myproject.service.LeaverequestService;
import myproject.query.LeaverequestQuery;
import myproject.vo.LeaverequestVO;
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
* 请假申请
*/
@RestController
@RequestMapping("leaverequest")
@Tag(name="请假申请")
@lombok.RequiredArgsConstructor
public class LeaverequestController {
@org.springframework.beans.factory.annotation.Autowired
private myproject.common.storage.properties.LocalStorageProperties importStorage;
private final LeaverequestService leaverequestService;
private final BackendPermissionService backendPermissionService;
    /**
     * 查看请假申请分页
     */
    @PostMapping("page")
    @Operation(summary = "分页")
    @SysLog(title = "查看请假申请分页")
    public Result<PageResult<LeaverequestVO>> page(@RequestBody @Valid LeaverequestQuery query){
        backendPermissionService.applyDeptUserScope(query);
        PageResult<LeaverequestVO> page = leaverequestService.page(query);
        return Result.ok(page);
    }
    /**
     * 查看请假申请列表
     */
    @PostMapping("list")
    @Operation(summary = "列表")
    @SaIgnore
    @SysLog(title = "查看请假申请列表")
    public Result<List<LeaverequestVO>> list(@RequestBody @Valid LeaverequestQuery query){
        backendPermissionService.applyDeptUserScope(query);
        List<LeaverequestVO> list = leaverequestService.queryList(query);
        return Result.ok(list);
    }
    /**
     * 查看请假申请信息
     */
    @PostMapping("/info")
    @Operation(summary = "信息")
    @SysLog(title = "查看请假申请信息")
    public Result<LeaverequestVO> get(@RequestSingleParam(value = "id") Long id){
        LeaverequestEntity entity = leaverequestService.getById(id);
        if (entity != null) {
            backendPermissionService.ensureCanReadApplicant(entity.getUserid());
        }
        return Result.ok(LeaverequestConvert.INSTANCE.convert(entity));
    }
    /**
     * 保存请假申请信息
     */
    @PostMapping("save")
    @Operation(summary = "保存")
    @SysLog(title = "保存请假申请信息")
    public Result<String> save(@RequestBody LeaverequestVO vo) {
        leaverequestService.save(vo);
        return Result.ok();
    }
    /**
     * 修改请假申请信息
     */
    @PostMapping("update")
    @Operation(summary = "修改")
    @SysLog(title = "修改请假申请信息")
    public Result<String> update(@RequestBody LeaverequestVO vo) {
        leaverequestService.update(vo);
        return Result.ok();
    }
    /**
     * 删除请假申请信息
     */
    @PostMapping("delete")
    @Operation(summary = "删除")
    @SysLog(title = "删除请假申请信息")
    public Result<String> delete(@RequestBody List<Long> idList) {
        leaverequestService.delete(idList);
        return Result.ok();
    }
    /**
     * 导出请假申请列表
     */
    @PostMapping("export")
    @Operation(summary = "导出")
    @SysLog(title = "导出请假申请列表")
    public void export(@RequestBody @Valid LeaverequestQuery query) {
        backendPermissionService.applyDeptUserScope(query);
        leaverequestService.export(query);
    }
    /**
     * 导入请假申请列表
     */
    @PostMapping("import")
    @Operation(summary = "导入")
    public Result<String> importleaverequest(@RequestSingleParam(value = "file") String file) {
        backendPermissionService.ensureHr();
        leaverequestService.importleaverequest(importStorage.resolveImportFile(file));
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
    LambdaQueryWrapper<LeaverequestEntity> wrapper = Wrappers.lambdaQuery();
    List<Map<String, Object>> result = leaverequestService.selectValue(params, wrapper);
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
    LambdaQueryWrapper<LeaverequestEntity> wrapper = Wrappers.lambdaQuery();
        List<Map<String, Object>> result = leaverequestService.selectTimeStatValue(params, wrapper);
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
    LambdaQueryWrapper<LeaverequestEntity> wrapper = Wrappers.lambdaQuery();
        //		wrapper.orderByDesc(LeaverequestEntity::getCount);
        List<Map<String, Object>> result = leaverequestService.selectGroup(params, wrapper);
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
    public Result<String> review(@RequestBody LeaverequestVO vo) {
        leaverequestService.review(vo);
        return Result.ok();
    }
}
