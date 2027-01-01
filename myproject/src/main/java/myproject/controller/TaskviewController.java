package myproject.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import myproject.common.page.PageResult;
import myproject.common.permission.BackendPermissionService;
import myproject.common.utils.Result;
import myproject.convert.TaskviewConvert;
import myproject.entity.TaskviewEntity;
import myproject.service.TaskviewService;
import myproject.query.TaskviewQuery;
import myproject.vo.TaskviewVO;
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
* 任务查看
*/
@RestController
@RequestMapping("taskview")
@Tag(name="任务查看")
@AllArgsConstructor
public class TaskviewController {
private final TaskviewService taskviewService;
private final BackendPermissionService backendPermissionService;
    /**
     * 查看任务查看分页
     */
    @PostMapping("page")
    @Operation(summary = "分页")
    @SysLog(title = "查看任务查看分页")
    public Result<PageResult<TaskviewVO>> page(@RequestBody @Valid TaskviewQuery query){
        PageResult<TaskviewVO> page = taskviewService.page(query);
        return Result.ok(page);
    }
    /**
     * 查看任务查看列表
     */
    @PostMapping("list")
    @Operation(summary = "列表")
    @SaIgnore
    @SysLog(title = "查看任务查看列表")
    public Result<List<TaskviewVO>> list(@RequestBody @Valid TaskviewQuery query){
        backendPermissionService.applyDeptUserScope(query);
        List<TaskviewVO> list = taskviewService.queryList(query);
        return Result.ok(list);
    }
    /**
     * 查看任务查看信息
     */
    @PostMapping("/info")
    @Operation(summary = "信息")
    @SysLog(title = "查看任务查看信息")
    public Result<TaskviewVO> get(@RequestSingleParam(value = "id") Long id){
        TaskviewEntity entity = taskviewService.getById(id);
        if (entity != null) {
            backendPermissionService.ensureCanReadApplicant(entity.getUserid());
        }
        return Result.ok(TaskviewConvert.INSTANCE.convert(entity));
    }
    /**
     * 保存任务查看信息
     */
    @PostMapping("save")
    @Operation(summary = "保存")
    @SysLog(title = "保存任务查看信息")
    public Result<String> save(@RequestBody TaskviewVO vo){
        if (!backendPermissionService.isBackendUser() && vo.getUserid() != null) {
            backendPermissionService.ensureCanOperateOwnApplicant(vo.getUserid());
        }
        taskviewService.save(vo);
        return Result.ok();
    }
    /**
     * 修改任务查看信息
     */
    @PostMapping("update")
    @Operation(summary = "修改")
    @SysLog(title = "修改任务查看信息")
    public Result<String> update(@RequestBody @Valid TaskviewVO vo){
        if (!backendPermissionService.isBackendUser()) {
            TaskviewEntity origin = taskviewService.getById(vo.getId());
            if (origin != null) {
                backendPermissionService.ensureCanOperateOwnApplicant(origin.getUserid());
            }
        }
        taskviewService.update(vo);
        return Result.ok();
    }
    /**
     * 删除任务查看信息
     */
    @PostMapping("delete")
    @Operation(summary = "删除")
    @SysLog(title = "删除任务查看信息")
    public Result<String> delete(@RequestBody List<Long> idList){
            if (!backendPermissionService.isBackendUser()) {
                for (Long id : idList) {
                    TaskviewEntity origin = taskviewService.getById(id);
                    if (origin != null) {
                        backendPermissionService.ensureCanOperateOwnApplicant(origin.getUserid());
                    }
                }
            }
            taskviewService.delete(idList);
            return Result.ok();
    }
    /**
     * 导出任务查看列表
     */
    @PostMapping("export")
    @Operation(summary = "导出")
    @SysLog(title = "导出任务查看列表")
    public void export(@RequestBody @Valid TaskviewQuery query) {
        taskviewService.export(query);
    }
    /**
     * 导入任务查看列表
     */
    @PostMapping("import")
    @Operation(summary = "导入")
    public Result<String> importtaskview(@RequestSingleParam(value = "file") String file) {
        if (file.isEmpty()) {
            return Result.error("请选择需要上传的文件");
        }
        file = file.replace("api/", "");
        File importFile = new File(file);
        taskviewService.importtaskview(importFile);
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
    LambdaQueryWrapper<TaskviewEntity> wrapper = Wrappers.lambdaQuery();
    List<Map<String, Object>> result = taskviewService.selectValue(params, wrapper);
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
    LambdaQueryWrapper<TaskviewEntity> wrapper = Wrappers.lambdaQuery();
        List<Map<String, Object>> result = taskviewService.selectTimeStatValue(params, wrapper);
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
    LambdaQueryWrapper<TaskviewEntity> wrapper = Wrappers.lambdaQuery();
        //		wrapper.orderByDesc(TaskviewEntity::getCount);
        List<Map<String, Object>> result = taskviewService.selectGroup(params, wrapper);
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
}
