package com.zjgsu.zxy.userservice.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users/config")
@RefreshScope
public class ConfigTestController {

    @Value("${app.jwt.expire-time:86400000}")
    private String expireTime;

    @GetMapping
    public String getConfig() {
        return "当前从 Nacos 读取的 JWT 过期时间为: " + expireTime;
    }
}
