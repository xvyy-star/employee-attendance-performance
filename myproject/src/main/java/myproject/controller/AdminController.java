package myproject.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import myproject.common.page.PageResult;
import myproject.common.permission.BackendPermissionService;
import myproject.common.permission.BackendRoleConstants;
import myproject.common.request.RequestSingleParam;
import myproject.common.sysLog.SysLog;
import myproject.common.utils.PwdUtil;
import myproject.common.utils.Result;
import myproject.common.utils.TokenEntity;
import myproject.constants.Constants;
import myproject.convert.AdminConvert;
import myproject.entity.AdminEntity;
import myproject.entity.UsersEntity;
import myproject.query.AdminQuery;
import myproject.service.AdminService;
import myproject.service.UsersService;
import myproject.vo.AdminVO;
import myproject.vo.SysAccountLoginVO;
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
 * 后台账号表
 */
@RestController
@RequestMapping("admin")
@Tag(name = "后台账号表")
@AllArgsConstructor
public class AdminController {
    private static final String STP_PRE = "admin";

    private final AdminService adminService;
    private final UsersService usersService;
    private final BackendPermissionService backendPermissionService;

    @SaIgnore
    @PostMapping(value = "/login")
    @SysLog(title = "后台登录", content = "系统日志")
    public Result<TokenEntity> login(@RequestBody SysAccountLoginVO sysAccountLoginVO) {
        UsersEntity user = usersService.getOne(new QueryWrapper<UsersEntity>().eq("username", sysAccountLoginVO.getUsername()));
        if (user == null || !user.getPassword().equals(PwdUtil.encrypt(sysAccountLoginVO.getPassword()))) {
            return Result.error("Account or password is incorrect");
        }
        if (!org.apache.commons.lang3.StringUtils.equalsAny(user.getBackendrole(), BackendRoleConstants.ADMIN, BackendRoleConstants.HR, BackendRoleConstants.DEPT_MANAGER)) {
            return Result.error("This employee has no backend access");
        }
        if (Boolean.FALSE.equals(user.getAccountEnabled()) || "离职".equals(user.getEmployeestatus())) return Result.error("账号已停用");
        StpUtil.login(STP_PRE + user.getId());
        TokenEntity tokenEntity = new TokenEntity();
        tokenEntity.setUsername(user.getUsername());
        tokenEntity.setUserid(user.getId());
        tokenEntity.setRole("0");
        tokenEntity.setBackendrole(user.getBackendrole());
        tokenEntity.setDepartmentId(user.getDepartmentId());
        tokenEntity.setDepartmentname(user.getDepartmentname());
        tokenEntity.setTablename("user");
        tokenEntity.setAddtime(user.getAddtime());
        tokenEntity.setAvatarurl(user.getAvatarurl());
        tokenEntity.setName(user.getName());
        tokenEntity.setToken(StpUtil.getTokenValue());
        StpUtil.getSession().set(Constants.CURRENT_USER, tokenEntity);
        return Result.ok(tokenEntity);
    }

    @SaIgnore
    @PostMapping(value = "/register")
    @SysLog(title = "停用旧后台账号注册")
    public Result<Boolean> register(@RequestBody AdminEntity user) {
        return Result.error("旧后台账号体系已停用");
    }

    @PostMapping("page")
    @Operation(summary = "分页")
    @SysLog(title = "查看后台账号分页")
    public Result<PageResult<AdminVO>> page(@RequestBody @Valid AdminQuery query) {
        backendPermissionService.ensureHr();
        PageResult<AdminVO> page = adminService.page(query);
        return Result.ok(page);
    }

    @PostMapping("list")
    @Operation(summary = "列表")
    @SysLog(title = "查看后台账号列表")
    public Result<List<AdminVO>> list(@RequestBody @Valid AdminQuery query) {
        backendPermissionService.ensureHr();
        List<AdminVO> list = adminService.queryList(query);
        return Result.ok(list);
    }

    @PostMapping("/info")
    @Operation(summary = "信息")
    @SysLog(title = "查看后台账号信息")
    public Result<AdminVO> get(@RequestSingleParam(value = "id") Long id) {
        backendPermissionService.ensureHr();
        AdminEntity entity = adminService.getById(id);
        return Result.ok(AdminConvert.INSTANCE.convert(entity));
    }

    @PostMapping("save")
    @Operation(summary = "保存")
    @SysLog(title = "保存后台账号信息")
    public Result<String> save(@RequestBody AdminVO vo) {
        backendPermissionService.ensureHr();
        return Result.error("旧后台账号体系已停用");
    }

    @PostMapping("update")
    @Operation(summary = "修改")
    @SysLog(title = "修改后台账号信息")
    public Result<String> update(@RequestBody @Valid AdminVO vo) {
        backendPermissionService.ensureHr();
        return Result.error("旧后台账号体系已停用");
    }

    @PostMapping("delete")
    @Operation(summary = "删除")
    @SysLog(title = "删除后台账号信息")
    public Result<String> delete(@RequestBody List<Long> idList) {
        backendPermissionService.ensureHr();
        return Result.error("旧后台账号体系已停用");
    }

    @PostMapping("export")
    @Operation(summary = "导出")
    @SysLog(title = "导出后台账号列表")
    public void export(@RequestBody @Valid AdminQuery query) {
        backendPermissionService.ensureHr();
        adminService.export(query);
    }

    @PostMapping("import")
    @Operation(summary = "导入")
    public Result<String> importadmin(@RequestSingleParam(value = "file") String file) {
        backendPermissionService.ensureHr();
        if (file.isEmpty()) {
            return Result.error("请选择需要上传的文件");
        }
        return Result.error("旧后台账号体系已停用");
    }

    @RequestMapping("/value/{xColumnName}/{yColumnName}")
    public Result value(@PathVariable("yColumnName") String yColumnName,
                        @PathVariable("xColumnName") String xColumnName,
                        HttpServletRequest request) {
        backendPermissionService.ensureHr();
        Map<String, Object> params = new HashMap<>();
        params.put("xColumn", xColumnName);
        params.put("yColumn", yColumnName);
        LambdaQueryWrapper<AdminEntity> wrapper = Wrappers.lambdaQuery();
        List<Map<String, Object>> result = adminService.selectValue(params, wrapper);
        formatDateColumns(result);
        return Result.ok(result);
    }

    @RequestMapping("/value/{xColumnName}/{yColumnName}/{timeStatType}")
    public Result valueDay(@PathVariable("yColumnName") String yColumnName,
                           @PathVariable("xColumnName") String xColumnName,
                           @PathVariable("timeStatType") String timeStatType,
                           HttpServletRequest request) {
        backendPermissionService.ensureHr();
        Map<String, Object> params = new HashMap<>();
        params.put("xColumn", xColumnName);
        params.put("yColumn", yColumnName);
        params.put("timeStatType", timeStatType);
        LambdaQueryWrapper<AdminEntity> wrapper = Wrappers.lambdaQuery();
        List<Map<String, Object>> result = adminService.selectTimeStatValue(params, wrapper);
        formatDateColumns(result);
        return Result.ok(result);
    }

    @RequestMapping("/group/{columnName}")
    public Result group(@PathVariable("columnName") String columnName, HttpServletRequest request) {
        backendPermissionService.ensureHr();
        Map<String, Object> params = new HashMap<>();
        params.put("column", columnName);
        LambdaQueryWrapper<AdminEntity> wrapper = Wrappers.lambdaQuery();
        List<Map<String, Object>> result = adminService.selectGroup(params, wrapper);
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
