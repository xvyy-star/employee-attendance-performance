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
import myproject.convert.TousufankuiConvert;
import myproject.entity.TousufankuiEntity;
import myproject.query.TousufankuiQuery;
import myproject.service.TousufankuiService;
import myproject.vo.TousufankuiVO;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 投诉反馈
 */
@RestController
@RequestMapping("tousufankui")
@Tag(name = "投诉反馈")
@AllArgsConstructor
public class TousufankuiController {
    private final TousufankuiService tousufankuiService;
    private final BackendPermissionService backendPermissionService;

    @PostMapping("page")
    @Operation(summary = "分页")
    @SysLog(title = "查看投诉反馈分页")
    public Result<PageResult<TousufankuiVO>> page(@RequestBody @Valid TousufankuiQuery query) {
        backendPermissionService.applyDeptUserScope(query);
        PageResult<TousufankuiVO> page = tousufankuiService.page(query);
        return Result.ok(page);
    }

    @PostMapping("list")
    @Operation(summary = "列表")
    @SaIgnore
    @SysLog(title = "查看投诉反馈列表")
    public Result<List<TousufankuiVO>> list(@RequestBody @Valid TousufankuiQuery query) {
        backendPermissionService.applyDeptUserScope(query);
        List<TousufankuiVO> list = tousufankuiService.queryList(query);
        return Result.ok(list);
    }

    @PostMapping("/info")
    @Operation(summary = "信息")
    @SysLog(title = "查看投诉反馈信息")
    public Result<TousufankuiVO> get(@RequestSingleParam(value = "id") Long id) {
        TousufankuiEntity entity = tousufankuiService.getById(id);
        if (entity != null) {
            backendPermissionService.ensureCanReadApplicant(entity.getUserid());
        }
        return Result.ok(TousufankuiConvert.INSTANCE.convert(entity));
    }

    @PostMapping("save")
    @Operation(summary = "保存")
    @SysLog(title = "保存投诉反馈")
    public Result<String> save(@RequestBody TousufankuiVO vo) {
        Long currentUserId = GloabUtils.getUserId();
        if (currentUserId == null) {
            return Result.error("请先登录");
        }
        if (backendPermissionService.isBackendUser()) {
            return Result.error("后台不允许直接新增投诉反馈");
        }
        vo.setUserid(currentUserId);
        vo.setUsername(GloabUtils.getUserInfo().getUsername());
        vo.setStatus("未解决");
        tousufankuiService.save(vo);
        return Result.ok();
    }

    @PostMapping("update")
    @Operation(summary = "修改")
    @SysLog(title = "修改投诉反馈")
    public Result<String> update(@RequestBody @Valid TousufankuiVO vo) {
        TousufankuiEntity origin = tousufankuiService.getById(vo.getId());
        if (origin == null) {
            return Result.error("投诉反馈不存在");
        }
        if (backendPermissionService.isBackendUser()) {
            backendPermissionService.ensureHr();
        } else {
            backendPermissionService.ensureCanOperateOwnApplicant(origin.getUserid());
            vo.setUserid(origin.getUserid());
            vo.setUsername(origin.getUsername());
            vo.setStatus(origin.getStatus());
            vo.setFankuijieguo(origin.getFankuijieguo());
        }
        tousufankuiService.update(vo);
        return Result.ok();
    }

    @PostMapping("delete")
    @Operation(summary = "删除")
    @SysLog(title = "删除投诉反馈")
    public Result<String> delete(@RequestBody List<Long> idList) {
        if (backendPermissionService.isBackendUser()) {
            backendPermissionService.ensureHr();
        }
        for (Long id : idList) {
            TousufankuiEntity origin = tousufankuiService.getById(id);
            if (origin != null && !backendPermissionService.isBackendUser()) {
                backendPermissionService.ensureCanOperateOwnApplicant(origin.getUserid());
            }
        }
        tousufankuiService.delete(idList);
        return Result.ok();
    }

    @PostMapping("export")
    @Operation(summary = "导出")
    @SysLog(title = "导出投诉反馈")
    public void export(@RequestBody @Valid TousufankuiQuery query) {
        backendPermissionService.applyDeptUserScope(query);
        tousufankuiService.export(query);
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
        LambdaQueryWrapper<TousufankuiEntity> wrapper = Wrappers.lambdaQuery();
        List<Map<String, Object>> result = tousufankuiService.selectValue(params, wrapper);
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
        LambdaQueryWrapper<TousufankuiEntity> wrapper = Wrappers.lambdaQuery();
        List<Map<String, Object>> result = tousufankuiService.selectTimeStatValue(params, wrapper);
        formatDateColumns(result);
        return Result.ok(result);
    }

    @SaIgnore
    @RequestMapping("/group/{columnName}")
    public Result group(@PathVariable("columnName") String columnName, HttpServletRequest request) {
        backendPermissionService.ensureBackendUser();
        Map<String, Object> params = new HashMap<>();
        params.put("column", columnName);
        LambdaQueryWrapper<TousufankuiEntity> wrapper = Wrappers.lambdaQuery();
        List<Map<String, Object>> result = tousufankuiService.selectGroup(params, wrapper);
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
