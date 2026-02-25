package com.bird.fly.infrastructure.auth;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Sa-Token 配置
 *
 * @author coder-zrl@qq.com
 */
@Configuration
public class AuthConfiguration implements WebMvcConfigurer {
    // 注册拦截器
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册 Sa-Token 拦截器，校验规则为 StpUtil.checkLogin() 登录校验。
        registry.addInterceptor(new SaInterceptor(handle -> StpUtil.checkLogin()))
                .addPathPatterns("/**")
                .excludePathPatterns(
                        // 用户注册和登录接口无需鉴权
                        "/api/user/register", "/api/user/login",
                        // Swagger/Knife4j 相关
                        "/doc.html/**", "/webjars/**", "/swagger-resources/**", "/v3/api-docs/**", "/favicon.ico"
                );
    }
}
