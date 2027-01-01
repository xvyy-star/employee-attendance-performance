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
import myproject.common.utils.GloabUtils;
import myproject.common.utils.Result;
import myproject.convert.ZhinengdayiConvert;
import myproject.entity.ZhinengdayiEntity;
import myproject.query.ZhinengdayiQuery;
import myproject.service.ZhinengdayiService;
import myproject.vo.ZhinengdayiVO;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 智能答疑
 */
@RestController
@RequestMapping("zhinengdayi")
@Tag(name = "智能答疑")
@AllArgsConstructor
public class ZhinengdayiController {
    private final ZhinengdayiService zhinengdayiService;
    private final BackendPermissionService backendPermissionService;

    @PostMapping("page")
    @Operation(summary = "分页")
    public Result<PageResult<ZhinengdayiVO>> page(@RequestBody @Valid ZhinengdayiQuery query) {
        Long currentUserId = GloabUtils.getUserId();
        if (currentUserId == null) {
            return Result.ok(new PageResult<>(Collections.emptyList(), 0));
        }
        query.setUserid(currentUserId);
        PageResult<ZhinengdayiVO> page = zhinengdayiService.page(query);
        return Result.ok(page);
    }

    @PostMapping("list")
    @Operation(summary = "列表")
    @SaIgnore
    public Result<List<ZhinengdayiVO>> list(@RequestBody @Valid ZhinengdayiQuery query) {
        Long currentUserId = GloabUtils.getUserId();
        if (currentUserId == null) {
            return Result.ok(Collections.emptyList());
        }
        query.setUserid(currentUserId);
        List<ZhinengdayiVO> list = zhinengdayiService.queryList(query);
        return Result.ok(list);
    }

    @PostMapping("/info")
    @Operation(summary = "信息")
    public Result<ZhinengdayiVO> get(@RequestSingleParam(value = "id") Long id) {
        ZhinengdayiEntity entity = zhinengdayiService.getById(id);
        if (entity == null) {
            return Result.ok();
        }
        backendPermissionService.ensureCanOperateOwnApplicant(entity.getUserid());
        return Result.ok(ZhinengdayiConvert.INSTANCE.convert(entity));
    }

    @PostMapping("save")
    @Operation(summary = "保存")
    public Result<String> save(@RequestBody ZhinengdayiVO vo) {
        Long currentUserId = GloabUtils.getUserId();
        if (currentUserId == null) {
            return Result.error("请先登录");
        }
        vo.setUserid(currentUserId);
        if (GloabUtils.getUserInfo() != null) {
            vo.setUsername(GloabUtils.getUserInfo().getName());
            vo.setAvatarurl(GloabUtils.getUserInfo().getAvatarurl());
        }
        String answer = zhinengdayiService.save(vo);
        return Result.ok(answer);
    }

    @PostMapping("update")
    @Operation(summary = "修改")
    public Result<String> update(@RequestBody @Valid ZhinengdayiVO vo) {
        ZhinengdayiEntity origin = zhinengdayiService.getById(vo.getId());
        if (origin == null) {
            return Result.error("问答记录不存在");
        }
        backendPermissionService.ensureCanOperateOwnApplicant(origin.getUserid());
        vo.setUserid(origin.getUserid());
        zhinengdayiService.update(vo);
        return Result.ok();
    }

    @PostMapping("delete")
    @Operation(summary = "删除")
    public Result<String> delete(@RequestBody List<Long> idList) {
        for (Long id : idList) {
            ZhinengdayiEntity origin = zhinengdayiService.getById(id);
            if (origin != null) {
                backendPermissionService.ensureCanOperateOwnApplicant(origin.getUserid());
            }
        }
        zhinengdayiService.delete(idList);
        return Result.ok();
    }

    @PostMapping("export")
    @Operation(summary = "导出")
    public void export(@RequestBody @Valid ZhinengdayiQuery query) {
        Long currentUserId = GloabUtils.getUserId();
        if (currentUserId == null) {
            return;
        }
        query.setUserid(currentUserId);
        zhinengdayiService.export(query);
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
        LambdaQueryWrapper<ZhinengdayiEntity> wrapper = Wrappers.lambdaQuery();
        List<Map<String, Object>> result = zhinengdayiService.selectValue(params, wrapper);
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
        LambdaQueryWrapper<ZhinengdayiEntity> wrapper = Wrappers.lambdaQuery();
        List<Map<String, Object>> result = zhinengdayiService.selectTimeStatValue(params, wrapper);
        formatDateColumns(result);
        return Result.ok(result);
    }

    @SaIgnore
    @RequestMapping("/group/{columnName}")
    public Result group(@PathVariable("columnName") String columnName, HttpServletRequest request) {
        backendPermissionService.ensureBackendUser();
        Map<String, Object> params = new HashMap<>();
        params.put("column", columnName);
        LambdaQueryWrapper<ZhinengdayiEntity> wrapper = Wrappers.lambdaQuery();
        List<Map<String, Object>> result = zhinengdayiService.selectGroup(params, wrapper);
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
