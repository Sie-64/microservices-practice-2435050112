package com.zjgsu.zxy.common;

import org.springframework.web.context.request.*;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;

public record Actor(long id, String role) {
    public static Actor current() {
        var request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
        try {
            long id = Long.parseLong(request.getHeader("X-User-Id"));
            if (id > 0) return new Actor(id, request.getHeader("X-User-Role"));
        } catch (NumberFormatException ignored) {
            // Missing or invalid identity is never treated as a guest account.
        }
        throw new ResponseStatusException(UNAUTHORIZED, "缺少身份信息");
    }

    public boolean admin() { return "ROLE_ADMIN".equals(role); }
}
