package com.zjgsu.zxy.userservice.controller;

import com.zjgsu.zxy.common.Api;
import com.zjgsu.zxy.userservice.service.UserService;
import com.zjgsu.zxy.userservice.service.UserService.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService users;

    public UserController(UserService users) { this.users = users; }

    @GetMapping("/me")
    public Api<Profile> me() { return Api.ok(users.profile()); }

    @PutMapping("/me")
    public Api<Profile> rename(@RequestBody Rename input) { return Api.ok(users.rename(input)); }

    @PutMapping("/password")
    public Api<Void> password(@RequestBody Password input) {
        users.changePassword(input);
        return Api.ok(null);
    }

    @GetMapping("/notifications")
    public Api<?> notifications() { return Api.ok(users.notifications()); }
}
