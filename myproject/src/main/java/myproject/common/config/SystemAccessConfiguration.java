package myproject.common.config;

import cn.dev33.satoken.stp.StpUtil;
import lombok.AllArgsConstructor;
import myproject.common.permission.SystemAccessPolicy;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@AllArgsConstructor
public class SystemAccessConfiguration implements WebMvcConfigurer {
    private final SystemAccessPolicy policy;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(javax.servlet.http.HttpServletRequest request,
                                     javax.servlet.http.HttpServletResponse response, Object handler) {
                if (handler instanceof HandlerMethod) {
                    HandlerMethod method = (HandlerMethod) handler;
                    policy.check(method.getBeanType().getSimpleName(), method.getMethod().getName(), StpUtil.isLogin());
                }
                return true;
            }
        }).addPathPatterns("/**");
    }
}
