package com.student.gateway.config;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.exception.NotRoleException;
import cn.dev33.satoken.jwt.StpLogicJwtForSimple;
import cn.dev33.satoken.reactor.filter.SaReactorFilter;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpLogic;
import cn.dev33.satoken.stp.StpUtil;
import com.student.common.core.base.Result;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

@Configuration
public class GatewaySaTokenConfig {

    @Bean
    public StpLogic getStpLogicJwt() {
        return new StpLogicJwtForSimple();
    }

    @Bean
    @Order(-100)
    public SaReactorFilter saReactorFilter() {
        return new SaReactorFilter()
                .addInclude("/**")
                .addExclude("/auth/login", "/auth/register", "/auth/captcha",
                        "/file/public/**", "/monitor/health",
                        "/doc.html", "/v3/**", "/swagger**", "/webjars/**",
                        "/favicon.ico")
                .setAuth(obj -> {
                    SaRouter.match("/**")
                            .check(r -> StpUtil.checkLogin());
                })
                .setError(e -> {
                    if (e instanceof NotLoginException) {
                        return Result.unauthorized();
                    } else if (e instanceof NotRoleException || e instanceof NotPermissionException) {
                        return Result.forbidden();
                    }
                    return Result.error(e.getMessage());
                });
    }
}
