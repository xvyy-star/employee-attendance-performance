package myproject.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import lombok.AllArgsConstructor;
import myproject.common.permission.BackendPermissionService;
import myproject.common.utils.Result;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("auth")
@RestController
@AllArgsConstructor
public class AuthController {
	private final BackendPermissionService backendPermissionService;

	@RequestMapping("/isLogin")
	public Result<String> isLogin() {
		return Result.ok("当前会话是否登录：" + StpUtil.isLogin());
	}

	@RequestMapping("/isAdminLogin")
	public Result<String> isAdminLogin() {
		if (StpUtil.isLogin() && !backendPermissionService.isBackendUser()) {
			StpUtil.logout();
		}
		return Result.ok("当前会话是否登录：" + StpUtil.isLogin());
	}

	@PostMapping(value = "logout")
	@SaCheckLogin
	public Result logout() {
		StpUtil.logout();
		return Result.ok("退出成功");
	}
}
