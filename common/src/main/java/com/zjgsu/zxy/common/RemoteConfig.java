package com.zjgsu.zxy.common;

import feign.*;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class RemoteConfig {
    @Bean
    RequestInterceptor propagateIdentity() {
        return template -> {
            Actor actor = Actor.current();
            template.header("X-User-Id", Long.toString(actor.id()));
            template.header("X-User-Role", actor.role());
        };
    }

    @Bean
    feign.codec.ErrorDecoder downstreamErrors() {
        return (method, response) -> switch (response.status()) {
            case 400 -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "请求参数错误");
            case 403 -> new ResponseStatusException(HttpStatus.FORBIDDEN, "无权访问车辆");
            case 404 -> new ResponseStatusException(HttpStatus.NOT_FOUND, "车辆或报告不存在");
            default -> new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "依赖服务不可用");
        };
    }

    @Bean
    Request.Options timeouts() {
        return new Request.Options(2, java.util.concurrent.TimeUnit.SECONDS,
                5, java.util.concurrent.TimeUnit.SECONDS, true);
    }
}
