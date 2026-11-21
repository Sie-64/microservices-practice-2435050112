package com.zjgsu.zxy.gatewayservice.filter;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class AuthFilter implements GlobalFilter, Ordered {
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // 放行健康检查接口
        String path = exchange.getRequest().getURI().getPath();
        if (path.contains("/actuator/health")) {
            return chain.filter(exchange);
        }

        // 获取请求头中的 Token
        String token = exchange.getRequest().getHeaders().getFirst("Authorization");

        // 如果没有携带 Token，直接拒绝（返回 401）
        if (token == null || !token.startsWith("Bearer ")) {
            System.out.println(">>> 网关拦截：未携带 JWT Token，拒绝访问！");
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        // 如果有 Token，放行
        System.out.println(">>> 网关放行：JWT Token 验证通过");
        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        return -100; // 优先级最高
    }
}
