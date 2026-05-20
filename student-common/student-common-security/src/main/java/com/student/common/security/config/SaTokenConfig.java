package com.student.common.security.config;

import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.filter.SaServletFilter;
import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.jwt.StpLogicJwtForSimple;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpLogic;
import cn.dev33.satoken.stp.StpUtil;
import com.student.common.core.base.Result;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class SaTokenConfig implements WebMvcConfigurer {

    @Bean
    public StpLogic getStpLogicJwt() {
        return new StpLogicJwtForSimple();
    }

    @Bean
    public SaServletFilter saServletFilter() {
        return new SaServletFilter()
                .addInclude("/**")
                .addExclude("/favicon.ico", "/doc.html*", "/swagger**", "/v3/api-docs**", "/webjars/**")
                .setAuth(obj -> {
                    SaRouter.match("/**")
                            .notMatch(
                                    "/auth/login",
                                    "/auth/register",
                                    "/auth/captcha",
                                    "/auth/refresh",
                                    "/file/public/**",
                                    "/ai/chat/stream",
                                    "/monitor/health",
                                    "/doc.html",
                                    "/swagger-resources/**",
                                    "/v3/**",
                                    "/webjars/**"
                            )
                            .check(r -> StpUtil.checkLogin());
                })
                .setError(e -> Result.unauthorized());
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new SaInterceptor())
                .addPathPatterns("/**");
    }

}
