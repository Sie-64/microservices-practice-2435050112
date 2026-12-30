package com.zjgsu.zxy.userservice.controller;

import com.zjgsu.zxy.common.Api;
import com.zjgsu.zxy.userservice.service.UserService;
import com.zjgsu.zxy.userservice.service.UserService.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class AuthController {
    private final UserService users;

    public AuthController(UserService users) { this.users = users; }

    @PostMapping("/register")
    @ResponseStatus(org.springframework.http.HttpStatus.CREATED)
    public Api<Profile> register(@RequestBody Credentials input) { return Api.ok(users.register(input)); }

    @PostMapping("/login")
    public Api<Login> login(@RequestBody Credentials input) { return Api.ok(users.login(input)); }
}
