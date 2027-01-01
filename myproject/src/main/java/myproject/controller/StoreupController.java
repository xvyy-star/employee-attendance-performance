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
import myproject.common.utils.GloabUtils;
import myproject.common.utils.Result;
import myproject.convert.StoreupConvert;
import myproject.entity.StoreupEntity;
import myproject.query.StoreupQuery;
import myproject.service.StoreupService;
import myproject.vo.StoreupVO;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 收藏表
 */
@RestController
@RequestMapping("storeup")
@Tag(name = "收藏表")
@AllArgsConstructor
public class StoreupController {
    private final StoreupService storeupService;
    private final BackendPermissionService backendPermissionService;

    @PostMapping("page")
    @Operation(summary = "分页")
    @SysLog(title = "查看收藏表分页")
    public Result<PageResult<StoreupVO>> page(@RequestBody @Valid StoreupQuery query) {
        Long currentUserId = GloabUtils.getUserId();
        if (currentUserId == null) {
            return Result.ok(new PageResult<>(Collections.emptyList(), 0));
        }
        query.setUserid(currentUserId);
        PageResult<StoreupVO> page = storeupService.page(query);
        return Result.ok(page);
    }

    @PostMapping("list")
    @Operation(summary = "列表")
    @SaIgnore
    @SysLog(title = "查看收藏表列表")
    public Result<List<StoreupVO>> list(@RequestBody @Valid StoreupQuery query) {
        Long currentUserId = GloabUtils.getUserId();
        if (currentUserId == null) {
            return Result.ok(Collections.emptyList());
        }
        query.setUserid(currentUserId);
        List<StoreupVO> list = storeupService.queryList(query);
        return Result.ok(list);
    }

    @PostMapping("/info")
    @Operation(summary = "信息")
    @SysLog(title = "查看收藏表信息")
    public Result<StoreupVO> get(@RequestSingleParam(value = "id") Long id) {
        StoreupEntity entity = storeupService.getById(id);
        if (entity == null) {
            return Result.ok();
        }
        backendPermissionService.ensureCanOperateOwnApplicant(entity.getUserid());
        return Result.ok(StoreupConvert.INSTANCE.convert(entity));
    }

    @PostMapping("save")
    @Operation(summary = "保存")
    @SysLog(title = "保存收藏表信息")
    public Result<String> save(@RequestBody StoreupVO vo) {
        Long currentUserId = GloabUtils.getUserId();
        if (currentUserId == null) {
            return Result.error("请先登录");
        }
        vo.setUserid(currentUserId);
        storeupService.save(vo);
        return Result.ok();
    }

    @PostMapping("update")
    @Operation(summary = "修改")
    @SysLog(title = "修改收藏表信息")
    public Result<String> update(@RequestBody @Valid StoreupVO vo) {
        StoreupEntity origin = storeupService.getById(vo.getId());
        if (origin == null) {
            return Result.error("收藏记录不存在");
        }
        backendPermissionService.ensureCanOperateOwnApplicant(origin.getUserid());
        vo.setUserid(origin.getUserid());
        storeupService.update(vo);
        return Result.ok();
    }

    @PostMapping("delete")
    @Operation(summary = "删除")
    @SysLog(title = "删除收藏表信息")
    public Result<String> delete(@RequestBody List<Long> idList) {
        for (Long id : idList) {
            StoreupEntity origin = storeupService.getById(id);
            if (origin != null) {
                backendPermissionService.ensureCanOperateOwnApplicant(origin.getUserid());
            }
        }
        storeupService.delete(idList);
        return Result.ok();
    }

    @PostMapping("export")
    @Operation(summary = "导出")
    @SysLog(title = "导出收藏表列表")
    public void export(@RequestBody @Valid StoreupQuery query) {
        Long currentUserId = GloabUtils.getUserId();
        if (currentUserId == null) {
            return;
        }
        query.setUserid(currentUserId);
        storeupService.export(query);
    }

    @PostMapping("import")
    @Operation(summary = "导入")
    public Result<String> importstoreup(@RequestSingleParam(value = "file") String file) {
        if (file.isEmpty()) {
            return Result.error("请选择需要上传的文件");
        }
        file = file.replace("api/", "");
        File importFile = new File(file);
        storeupService.importstoreup(importFile);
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
        LambdaQueryWrapper<StoreupEntity> wrapper = Wrappers.lambdaQuery();
        List<Map<String, Object>> result = storeupService.selectValue(params, wrapper);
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
        LambdaQueryWrapper<StoreupEntity> wrapper = Wrappers.lambdaQuery();
        List<Map<String, Object>> result = storeupService.selectTimeStatValue(params, wrapper);
        formatDateColumns(result);
        return Result.ok(result);
    }

    @SaIgnore
    @RequestMapping("/group/{columnName}")
    public Result group(@PathVariable("columnName") String columnName, HttpServletRequest request) {
        backendPermissionService.ensureBackendUser();
        Map<String, Object> params = new HashMap<>();
        params.put("column", columnName);
        LambdaQueryWrapper<StoreupEntity> wrapper = Wrappers.lambdaQuery();
        List<Map<String, Object>> result = storeupService.selectGroup(params, wrapper);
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
