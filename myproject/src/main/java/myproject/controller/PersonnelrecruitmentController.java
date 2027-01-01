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
import myproject.convert.PersonnelrecruitmentConvert;
import myproject.entity.PersonnelrecruitmentEntity;
import myproject.query.PersonnelrecruitmentQuery;
import myproject.service.PersonnelrecruitmentService;
import myproject.vo.PersonnelrecruitmentVO;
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
 * 人员招聘
 */
@RestController
@RequestMapping("personnelrecruitment")
@Tag(name = "人员招聘")
@AllArgsConstructor
public class PersonnelrecruitmentController {
    private final PersonnelrecruitmentService personnelrecruitmentService;
    private final BackendPermissionService backendPermissionService;

    @PostMapping("page")
    @Operation(summary = "分页")
    @SysLog(title = "查看人员招聘分页")
    public Result<PageResult<PersonnelrecruitmentVO>> page(@RequestBody @Valid PersonnelrecruitmentQuery query) {
        backendPermissionService.applyDeptUserScope(query);
        PageResult<PersonnelrecruitmentVO> page = personnelrecruitmentService.page(query);
        return Result.ok(page);
    }

    @PostMapping("list")
    @Operation(summary = "列表")
    @SaIgnore
    @SysLog(title = "查看人员招聘列表")
    public Result<List<PersonnelrecruitmentVO>> list(@RequestBody @Valid PersonnelrecruitmentQuery query) {
        backendPermissionService.applyDeptUserScope(query);
        List<PersonnelrecruitmentVO> list = personnelrecruitmentService.queryList(query);
        return Result.ok(list);
    }

    @PostMapping("/info")
    @Operation(summary = "信息")
    @SysLog(title = "查看人员招聘信息")
    public Result<PersonnelrecruitmentVO> get(@RequestSingleParam(value = "id") Long id) {
        PersonnelrecruitmentEntity entity = personnelrecruitmentService.getById(id);
        if (entity != null) {
            backendPermissionService.ensureCanReadApplicant(entity.getUserid());
        }
        return Result.ok(PersonnelrecruitmentConvert.INSTANCE.convert(entity));
    }

    @PostMapping("save")
    @Operation(summary = "保存")
    @SysLog(title = "保存人员招聘信息")
    public Result<String> save(@RequestBody PersonnelrecruitmentVO vo) {
        if (backendPermissionService.isBackendUser()) {
            return Result.error("后台不允许直接新增招聘申请");
        }
        if (vo.getUserid() != null) {
            backendPermissionService.ensureCanOperateOwnApplicant(vo.getUserid());
        }
        personnelrecruitmentService.save(vo);
        return Result.ok();
    }

    @PostMapping("update")
    @Operation(summary = "修改")
    @SysLog(title = "修改人员招聘信息")
    public Result<String> update(@RequestBody @Valid PersonnelrecruitmentVO vo) {
        PersonnelrecruitmentEntity origin = personnelrecruitmentService.getById(vo.getId());
        if (origin == null) {
            return Result.error("招聘申请不存在");
        }
        if (backendPermissionService.isBackendUser()) {
            backendPermissionService.ensureHr();
            PersonnelrecruitmentVO reviewVo = new PersonnelrecruitmentVO();
            reviewVo.setId(vo.getId());
            reviewVo.setShenhe(vo.getShenhe());
            reviewVo.setShenhehuifu(vo.getShenhehuifu());
            reviewVo.setAdduserid(GloabUtils.getUserId());
            reviewVo.setAddusername(GloabUtils.getUserInfo() != null ? GloabUtils.getUserInfo().getName() : null);
            personnelrecruitmentService.update(reviewVo);
            return Result.ok();
        }
        backendPermissionService.ensureCanOperateOwnApplicant(origin.getUserid());
        personnelrecruitmentService.update(vo);
        return Result.ok();
    }

    @PostMapping("delete")
    @Operation(summary = "删除")
    @SysLog(title = "删除人员招聘信息")
    public Result<String> delete(@RequestBody List<Long> idList) {
        if (backendPermissionService.isBackendUser()) {
            return Result.error("后台不允许删除招聘申请");
        }
        for (Long id : idList) {
            PersonnelrecruitmentEntity origin = personnelrecruitmentService.getById(id);
            if (origin != null) {
                backendPermissionService.ensureCanOperateOwnApplicant(origin.getUserid());
            }
        }
        personnelrecruitmentService.delete(idList);
        return Result.ok();
    }

    @PostMapping("export")
    @Operation(summary = "导出")
    @SysLog(title = "导出人员招聘列表")
    public void export(@RequestBody @Valid PersonnelrecruitmentQuery query) {
        backendPermissionService.applyDeptUserScope(query);
        personnelrecruitmentService.export(query);
    }

    @PostMapping("import")
    @Operation(summary = "导入")
    public Result<String> importpersonnelrecruitment(@RequestSingleParam(value = "file") String file) {
        if (file.isEmpty()) {
            return Result.error("请选择需要上传的文件");
        }
        file = file.replace("api/", "");
        File importFile = new File(file);
        personnelrecruitmentService.importpersonnelrecruitment(importFile);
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
        LambdaQueryWrapper<PersonnelrecruitmentEntity> wrapper = Wrappers.lambdaQuery();
        List<Map<String, Object>> result = personnelrecruitmentService.selectValue(params, wrapper);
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
        LambdaQueryWrapper<PersonnelrecruitmentEntity> wrapper = Wrappers.lambdaQuery();
        List<Map<String, Object>> result = personnelrecruitmentService.selectTimeStatValue(params, wrapper);
        formatDateColumns(result);
        return Result.ok(result);
    }

    @SaIgnore
    @RequestMapping("/group/{columnName}")
    public Result group(@PathVariable("columnName") String columnName, HttpServletRequest request) {
        backendPermissionService.ensureBackendUser();
        Map<String, Object> params = new HashMap<>();
        params.put("column", columnName);
        LambdaQueryWrapper<PersonnelrecruitmentEntity> wrapper = Wrappers.lambdaQuery();
        List<Map<String, Object>> result = personnelrecruitmentService.selectGroup(params, wrapper);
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
