package com.zjgsu.zxy.common;

import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class RemoteErrors {
    @ExceptionHandler(feign.FeignException.class)
    @ResponseStatus(org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE)
    Api<Void> unavailable() {
        return new Api<>("SERVICE_UNAVAILABLE", "依赖服务不可用", null);
    }
}
