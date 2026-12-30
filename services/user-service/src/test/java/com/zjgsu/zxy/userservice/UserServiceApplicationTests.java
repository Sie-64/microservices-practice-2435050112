package com.zjgsu.zxy.userservice;

import com.zjgsu.zxy.userservice.repository.Accounts;
import com.zjgsu.zxy.userservice.service.UserService;
import com.zjgsu.zxy.userservice.service.UserService.Credentials;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class UserServiceApplicationTests {
    @Autowired UserService users;
    @Autowired Accounts accounts;

    @Test
    void registrationPersistsHashAndRejectsDuplicate() {
        var input = new Credentials("demo_test", "demo_password");
        var profile = users.register(input);
        assertEquals("ROLE_USER", profile.role());
        var account = accounts.findById(profile.id()).orElseThrow();
        assertNotEquals(input.password(), account.hash());
        assertFalse(users.login(input).token().isEmpty());
        assertEquals(409, assertThrows(ResponseStatusException.class,
                () -> users.register(input)).getStatusCode().value());
    }

    @Test
    void invalidCredentialsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> users.register(new Credentials("bad", "123")));
        assertEquals(401, assertThrows(ResponseStatusException.class,
                () -> users.login(new Credentials("absent", "password"))).getStatusCode().value());
    }
}
