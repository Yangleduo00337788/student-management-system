package com.student.gateway.filter;

import cn.dev33.satoken.stp.StpUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Slf4j
@Component
public class AuthGlobalFilter implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        if (path.contains("/auth/login") || path.contains("/auth/register")
                || path.contains("/doc.html") || path.contains("/v3/")
                || path.contains("/swagger") || path.contains("/webjars")
                || path.contains("/favicon.ico") || path.contains("/monitor/health")) {
            return chain.filter(exchange);
        }

        try {
            if (StpUtil.isLogin()) {
                String loginId = StpUtil.getLoginIdAsString();
                String username = String.valueOf(StpUtil.getExtra("username"));
                ServerHttpRequest mutated = exchange.getRequest().mutate()
                        .header("X-User-Id", loginId)
                        .header("X-User-Name", username)
                        .build();
                return chain.filter(exchange.mutate().request(mutated).build());
            }
        } catch (Exception e) {
            log.warn("Gateway auth filter error for path: {}", path);
        }

        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        return -200;
    }
}
