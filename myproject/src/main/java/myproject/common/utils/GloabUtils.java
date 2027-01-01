package myproject.common.utils;

import cn.dev33.satoken.stp.StpUtil;
import myproject.common.permission.BackendRoleConstants;
import myproject.constants.Constants;
import org.apache.commons.lang3.StringUtils;

public class GloabUtils {

	// 角色值小于 10 视为后台角色
	public static final int ROLE_ADMIN_Limit = 10;

	public static TokenEntity getUserInfo() {
		return (TokenEntity) StpUtil.getSession().get(Constants.CURRENT_USER);
	}

	public static Long getUserId() {
		TokenEntity tokenEntity = (TokenEntity) StpUtil.getSession().get(Constants.CURRENT_USER);
		if (null != tokenEntity) {
			return tokenEntity.getUserid();
		} else {
			return null;
		}
	}

	/**
	 * @return boolean
	 * @title: isAdmin
	 * @Description //判断是否是admin
	 * @Param []
	 **/
	public static boolean isAdmin() {
		if (null != getUserInfo()) {
			return Integer.parseInt(getUserInfo().getRole()) < ROLE_ADMIN_Limit;
		} else {
			return false;
		}
	}

	/**
	 * @return boolean
	 * @title: isNotAdmin
	 * @Description //判断是否不是admin用户
	 * @Param []
	 **/
	public static boolean isNotAdmin() {
		if (null != getUserInfo()) {
			boolean isAdmin = Integer.parseInt(getUserInfo().getRole()) < ROLE_ADMIN_Limit;
			return !isAdmin;
		} else {
			return false;
		}
	}

	public static boolean hasBackendAccess() {
		TokenEntity tokenEntity = getUserInfo();
		return tokenEntity != null && StringUtils.equalsAny(
				tokenEntity.getBackendrole(),
				BackendRoleConstants.ADMIN,
				BackendRoleConstants.HR,
				BackendRoleConstants.DEPT_MANAGER
		);
	}

	public static boolean isHr() {
		TokenEntity tokenEntity = getUserInfo();
		return tokenEntity != null && StringUtils.equals(tokenEntity.getBackendrole(), BackendRoleConstants.HR);
	}

	public static boolean isDeptManager() {
		TokenEntity tokenEntity = getUserInfo();
		return tokenEntity != null && StringUtils.equals(tokenEntity.getBackendrole(), BackendRoleConstants.DEPT_MANAGER);
	}

	public static Long getDepartmentId() {
		TokenEntity tokenEntity = getUserInfo();
		return tokenEntity != null ? tokenEntity.getDepartmentId() : null;
	}
}
