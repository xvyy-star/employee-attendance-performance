package myproject.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.AllArgsConstructor;
import myproject.common.captcha.CaptchaController;
import myproject.common.exception.ErrorCode;
import myproject.common.exception.ServerException;
import myproject.common.page.PageResult;
import myproject.common.permission.BackendPermissionService;
import myproject.common.permission.BackendRoleConstants;
import myproject.common.request.RequestSingleParam;
import myproject.common.sysLog.SysLog;
import myproject.common.utils.FaceCatchUtils;
import myproject.common.utils.GloabUtils;
import myproject.common.utils.PwdUtil;
import myproject.common.utils.Result;
import myproject.common.utils.TokenEntity;
import myproject.constants.Constants;
import myproject.entity.UsersEntity;
import myproject.query.UsersQuery;
import myproject.service.UsersService;
import myproject.vo.SysAccountLoginVO;
import myproject.vo.Userpassvo;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 登录相关
 */
@RequestMapping("user")
@RestController
@AllArgsConstructor
public class UsersController {

	private final UsersService userService;
	private final CaptchaController captchaController;
	private final BackendPermissionService backendPermissionService;
	private static final String StpPre = "user";

	/**
	 * 账号密码登录
	 */
	@SaIgnore
	@PostMapping(value = "/login")
	@SysLog(title = "用户登录", content = "系统日志")
	public Result<TokenEntity> login(@RequestBody SysAccountLoginVO sysAccountLoginVO) {
		captchaController.validateCaptcha(sysAccountLoginVO.getCaptcha(), sysAccountLoginVO.getKey());
		UsersEntity user = userService.getByUsername(sysAccountLoginVO.getUsername());
		if (user == null || !user.getPassword().equals(PwdUtil.encrypt(sysAccountLoginVO.getPassword()))) {
			return Result.error("账号或密码不正确");
		}
		if (Boolean.FALSE.equals(user.getAccountEnabled()) || "离职".equals(user.getEmployeestatus())) return Result.error("账号已停用");
		StpUtil.login(StpPre + user.getId());
		TokenEntity tokenEntity = buildFrontToken(user);
		StpUtil.getSession().set(Constants.CURRENT_USER, tokenEntity);
		return Result.ok(tokenEntity);
	}

	/**
	 * @return myproject.common.utils.Result<java.lang.Boolean>
	 * @title: sendEmail
	 * @Description //通过邮箱登录--发送邮件
	 * @Param [sysAccountLoginVO]
	 **/
	@SaIgnore
	@PostMapping(value = "/sendEmail")
	public Result<Boolean> sendEmail(@RequestBody SysAccountLoginVO sysAccountLoginVO) {
		UsersEntity user = userService.getByUsername(sysAccountLoginVO.getUsername());
		if (user == null) {
			return Result.error("用户不存在");
		}
		if (StrUtil.isBlank(user.getEmail())) {
			return Result.error("用户邮箱为空,无法登录");
		}
		captchaController.sendEmail(user.getEmail());
		return Result.ok(true);
	}

	/**
	 * @return myproject.common.utils.Result<myproject.common.utils.TokenEntity>
	 * @title: loginByEmail
	 * @Description //邮箱登录
	 * @Param [sysAccountLoginVO]
	 **/
	@SaIgnore
	@PostMapping(value = "/loginByEmail")
	@SysLog(title = "用户邮箱登录", content = "系统日志")
	public Result<TokenEntity> loginByEmail(@RequestBody SysAccountLoginVO sysAccountLoginVO) {
		UsersEntity user = userService.getByUsername(sysAccountLoginVO.getUsername());
		if (user == null) {
			return Result.error("用户不存在");
		}
		captchaController.validateEmailCaptcha(sysAccountLoginVO.getCaptcha(), user.getEmail());
		if (Boolean.FALSE.equals(user.getAccountEnabled()) || "离职".equals(user.getEmployeestatus())) return Result.error("账号已停用");
		StpUtil.login(StpPre + user.getId());
		TokenEntity tokenEntity = buildFrontToken(user);
		StpUtil.getSession().set(Constants.CURRENT_USER, tokenEntity);
		return Result.ok(tokenEntity);
	}

	/**
	 * @return myproject.common.utils.Result<myproject.common.utils.TokenEntity>
	 * @title: loginByEmail
	 * @Description //人脸图片登录
	 * @Param [sysAccountLoginVO]
	 **/
	@SaIgnore
	@PostMapping(value = "/loginByFaceCatch")
	public Result<TokenEntity> loginByFaceCatch(@RequestBody SysAccountLoginVO sysAccountLoginVO) throws IOException {
		UsersEntity user = userService.getByUsername(sysAccountLoginVO.getUsername());
		if (user == null) {
			return Result.error("用户不存在，请重新登录");
		}
		if (StrUtil.isBlank(user.getAvatarurl()) || StrUtil.isBlank(sysAccountLoginVO.getAvatarurl())) {
			return Result.error("用户头像为空,无法登录");
		}
		if (Boolean.FALSE.equals(user.getAccountEnabled()) || "离职".equals(user.getEmployeestatus())) return Result.error("账号已停用");
		if (Boolean.FALSE.equals(FaceCatchUtils.isSimilar(user.getAvatarurl(), sysAccountLoginVO.getAvatarurl(), true))) {
			return Result.error("用户人脸不匹配,无法登录");
		}
		StpUtil.login(StpPre + user.getId());
		TokenEntity tokenEntity = buildFrontToken(user);
		StpUtil.getSession().set(Constants.CURRENT_USER, tokenEntity);
		return Result.ok(tokenEntity);
	}

	/**
	 * 注册
	 */
	@SaIgnore
	@PostMapping(value = "/register")
	@SysLog(title = "用户注册", content = "系统日志")
	public Result<Boolean> register(@RequestBody UsersEntity user) {
		if (StrUtil.isBlank(user.getUsername()) || StrUtil.isBlank(user.getPassword())) {
			return Result.error("请输入账号和密码");
		}
		user.setId(null);
		if (userService.getOne(new QueryWrapper<UsersEntity>().eq("username", user.getUsername())) != null) {
			return Result.error("用户已存在");
		}
		user.setPassword(PwdUtil.encrypt(user.getPassword()));
		user.setRole("10");
		user.setBackendrole(BackendRoleConstants.EMPLOYEE);
		user.setEmployeestatus("在职");
		user.setMoney(0D);
		userService.save(user);
		return Result.ok(true);
	}

	/**
	 * 密码重置
	 */
	@PostMapping(value = "/resetPass")
	@SysLog(title = "密码重置", content = "系统日志")
	public Result resetPass(@RequestBody Userpassvo userpassvo) {
		backendPermissionService.ensureAdmin();
		UsersEntity user = userService.getOne(new QueryWrapper<UsersEntity>().eq("username", userpassvo.getUsername()));
		if (user == null) {
			return Result.error("账号不存在");
		}
		user.setPassword(PwdUtil.encrypt(Constants.RESETPASS));
		userService.updateById(user);
		return Result.ok("密码已重置为：123456");
	}

	/**
	 * 列表
	 */
	@PostMapping("/page")
	@SysLog(title = "查看用户列表分页")
	public Result page(@RequestBody UsersQuery user) {
		if (backendPermissionService.isBackendUser()) {
			backendPermissionService.applyDeptScopeToUsers(user);
		} else {
			throw new ServerException(ErrorCode.FORBIDDEN);
		}
		PageResult<UsersEntity> page = userService.queryPage(user);
		return Result.ok(page);
	}

	/**
	 * 列表
	 */
	@PostMapping("/list")
	@SysLog(title = "查看用户列表")
	public Result list(@RequestBody UsersEntity user) {
		if (!backendPermissionService.isBackendUser()) return customerServiceList();
		if (backendPermissionService.isDeptManager()) {
			if (backendPermissionService.getCurrentDepartmentId() == null) return Result.ok(java.util.Collections.emptyList());
			user.setDepartmentId(backendPermissionService.getCurrentDepartmentId());
		}
		QueryWrapper<UsersEntity> ew = new QueryWrapper<>(user);
		return Result.ok(userService.selectListView(ew));
	}

	@PostMapping("/customerServiceList")
	@SysLog(title = "查看在线沟通员工列表")
	public Result<List<UsersEntity>> customerServiceList() {
		Long currentUserId = GloabUtils.getUserId();
		if (currentUserId == null) {
			return Result.error("请先登录");
		}
		List<UsersEntity> serviceUsers = userService.list(
				Wrappers.<UsersEntity>lambdaQuery()
						.eq(UsersEntity::getEmployeestatus, "在职")
						.ne(UsersEntity::getId, currentUserId)
						.orderByAsc(UsersEntity::getDepartmentId)
						.orderByAsc(UsersEntity::getId)
		);
		List<UsersEntity> result = new ArrayList<>();
		for (UsersEntity entity : serviceUsers) {
			UsersEntity item = new UsersEntity();
			item.setId(entity.getId());
			item.setUsername(entity.getUsername());
			item.setName(entity.getName());
			item.setAvatarurl(entity.getAvatarurl());
			item.setDepartmentId(entity.getDepartmentId());
			item.setDepartmentname(entity.getDepartmentname());
			item.setBackendrole(entity.getBackendrole());
			result.add(item);
		}
		return Result.ok(result);
	}

	/**
	 * 信息
	 */
	@RequestMapping("/info")
	@SysLog(title = "查看用户信息")
	public Result<UsersEntity> info(@RequestSingleParam(value = "id", required = false) String id) {
		if (StrUtil.isBlank(id)) {
			Long currentUserId = GloabUtils.getUserId();
			if (currentUserId == null) {
				return Result.error("请先登录");
			}
			id = String.valueOf(currentUserId);
		}
		UsersEntity user = userService.getById(id);
		backendPermissionService.ensureCanReadUserRecord(user);
		return Result.ok(user);
	}

	/**
	 * 获取用户的session用户信息
	 */
	@RequestMapping("/session")
	public Result getCurrUser(HttpServletRequest request) {
		return Result.ok(StpUtil.getSession().get(Constants.CURRENT_USER));
	}

	/**
	 * 保存
	 */
	@PostMapping("/save")
	@SysLog(title = "保存用户")
	public Result save(@RequestBody UsersEntity user) {
		backendPermissionService.ensureHr();
		user.setId(null);
		if (userService.getOne(new QueryWrapper<UsersEntity>().eq("username", user.getUsername())) != null) {
			return Result.error("用户已存在");
		}
		user.setPassword(PwdUtil.encrypt(java.util.UUID.randomUUID().toString()));
		user.setRole("10");
		user.setBackendrole(BackendRoleConstants.EMPLOYEE);
		user.setAccountEnabled(false);
		userService.save(user);
		return Result.ok(true);
	}

	/**
	 * 修改
	 */
	@RequestMapping("/update")
	@SysLog(title = "更新用户")
	public Result update(@RequestBody UsersEntity user) {
		Long currentUserId = GloabUtils.getUserId();
		boolean isSelfUpdate = user.getId() == null || Objects.equals(currentUserId, user.getId());
		if (backendPermissionService.isBackendUser() && !isSelfUpdate) {
			backendPermissionService.ensureHr();
			if (user.getId() == null) {
				throw new ServerException("缺少员工ID");
			}
			UsersEntity origin = userService.getById(user.getId());
			if (origin == null) {
				throw new ServerException("员工不存在");
			}
			if (BackendRoleConstants.ADMIN.equals(origin.getBackendrole())) throw new ServerException(ErrorCode.FORBIDDEN);
			user.setPassword(null);
			user.setUsername(origin.getUsername());
			user.setRole(origin.getRole());
			user.setBackendrole(origin.getBackendrole());
			user.setAccountEnabled(origin.getAccountEnabled());
			userService.updateById(user);
			return Result.ok();
		}

		if (user.getId() != null && !Objects.equals(currentUserId, user.getId())) {
			throw new ServerException(ErrorCode.FORBIDDEN);
		}
		UsersEntity updateEntity = new UsersEntity();
		updateEntity.setId(currentUserId);
		updateEntity.setName(user.getName());
		updateEntity.setGender(user.getGender());
		updateEntity.setIdcard(user.getIdcard());
		updateEntity.setBirthday(user.getBirthday());
		updateEntity.setPhone(user.getPhone());
		updateEntity.setEmail(user.getEmail());
		updateEntity.setAvatarurl(user.getAvatarurl());
		updateEntity.setEducation(user.getEducation());
		updateEntity.setMajor(user.getMajor());
		updateEntity.setWorkexperience(user.getWorkexperience());
		if (StrUtil.isNotBlank(user.getPassword())) {
			updateEntity.setPassword(PwdUtil.encrypt(user.getPassword()));
		}
		userService.updateById(updateEntity);
		return Result.ok();
	}

	/**
	 * 删除
	 */
	@RequestMapping("/delete")
	@SysLog(title = "删除用户")
	public Result delete(@RequestBody List<Long> idList) {
		backendPermissionService.ensureHr();
		return Result.error("员工档案应保留，请修改在职状态；账号停用由系统管理员处理");
	}

	/**
	 * 导出用户档案
	 */
	@PostMapping("/export")
	@SysLog(title = "导出用户档案")
	public void export(@RequestBody UsersQuery user) {
		backendPermissionService.ensureHrOrAdminRead();
		userService.export(user);
	}

	/**
	 * 导入用户档案
	 */
	@PostMapping("/importuser")
	@SysLog(title = "导入用户档案")
	public Result importUser(@RequestSingleParam(value = "file") String file) {
		backendPermissionService.ensureHr();
		if (StrUtil.isBlank(file)) {
			return Result.error("请选择需要导入的文件");
		}
		file = file.replace("api/", "");
		userService.importuser(new File(file));
		return Result.ok();
	}

	/**
	 * （按值统计）
	 */
	@SaIgnore
	@RequestMapping("/value/{xColumnName}/{yColumnName}")
	public Result value(@PathVariable("yColumnName") String yColumnName, @PathVariable("xColumnName") String xColumnName, HttpServletRequest request) {
		backendPermissionService.ensureHrOrAdminRead();
		validateStatisticColumn(xColumnName);
		validateStatisticColumn(yColumnName);
		Map<String, Object> params = new HashMap<>();
		params.put("xColumn", xColumnName);
		params.put("yColumn", yColumnName);
		LambdaQueryWrapper<UsersEntity> wrapper = Wrappers.lambdaQuery();
		List<Map<String, Object>> result = userService.selectValue(params, wrapper);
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
		backendPermissionService.ensureHrOrAdminRead();
		validateStatisticColumn(xColumnName);
		validateStatisticColumn(yColumnName);
		if (!java.util.Arrays.asList("日", "月", "年").contains(timeStatType)) throw new ServerException("统计周期无效");
		Map<String, Object> params = new HashMap<>();
		params.put("xColumn", xColumnName);
		params.put("yColumn", yColumnName);
		params.put("timeStatType", timeStatType);
		LambdaQueryWrapper<UsersEntity> wrapper = Wrappers.lambdaQuery();
		List<Map<String, Object>> result = userService.selectTimeStatValue(params, wrapper);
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
		backendPermissionService.ensureHrOrAdminRead();
		validateStatisticColumn(columnName);
		Map<String, Object> params = new HashMap<>();
		params.put("column", columnName);
		LambdaQueryWrapper<UsersEntity> wrapper = Wrappers.lambdaQuery();
		List<Map<String, Object>> result = userService.selectGroup(params, wrapper);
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

	private void validateStatisticColumn(String column) {
		if (!java.util.Arrays.asList("id", "gender", "departmentid", "departmentname", "position", "joblevel", "education", "employeestatus", "entrydate", "addtime").contains(column)) {
			throw new ServerException("统计字段无效");
		}
	}

	private TokenEntity buildFrontToken(UsersEntity user) {
		TokenEntity tokenEntity = new TokenEntity();
		tokenEntity.setUsername(user.getUsername());
		tokenEntity.setUserid(user.getId());
		tokenEntity.setRole(String.valueOf(user.getRole()));
		tokenEntity.setBackendrole(user.getBackendrole());
		tokenEntity.setDepartmentId(user.getDepartmentId());
		tokenEntity.setDepartmentname(user.getDepartmentname());
		tokenEntity.setTablename("user");
		tokenEntity.setAddtime(user.getAddtime());
		tokenEntity.setAvatarurl(user.getAvatarurl());
		tokenEntity.setMoney(user.getMoney());
		tokenEntity.setName(user.getName());
		tokenEntity.setToken(StpUtil.getTokenValue());
		return tokenEntity;
	}
}
