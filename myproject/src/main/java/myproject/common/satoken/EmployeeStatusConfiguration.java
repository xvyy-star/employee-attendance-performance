package myproject.common.satoken;

import cn.dev33.satoken.stp.StpUtil;
import lombok.AllArgsConstructor;
import myproject.common.exception.ServerException;
import myproject.common.utils.GloabUtils;
import myproject.common.utils.TokenEntity;
import myproject.dao.UsersDao;
import myproject.entity.UsersEntity;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@AllArgsConstructor
public class EmployeeStatusConfiguration implements WebMvcConfigurer {
    private final UsersDao usersDao;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(javax.servlet.http.HttpServletRequest request,
                                     javax.servlet.http.HttpServletResponse response, Object handler) {
                if (StpUtil.isLogin()) {
                    TokenEntity token = GloabUtils.getUserInfo();
                    UsersEntity user = token == null ? null : usersDao.selectById(token.getUserid());
                    if (user == null || Boolean.FALSE.equals(user.getAccountEnabled()) || "离职".equals(user.getEmployeestatus())) {
                        StpUtil.logout();
                        throw new ServerException("账号已停用，请重新登录");
                    }
                }
                return true;
            }
        }).addPathPatterns("/**").excludePathPatterns("/upload/**", "/favicon.ico");
    }
}
