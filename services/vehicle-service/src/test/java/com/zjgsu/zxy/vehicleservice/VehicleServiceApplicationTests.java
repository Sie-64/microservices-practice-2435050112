package com.zjgsu.zxy.vehicleservice;

import com.zjgsu.zxy.vehicleservice.service.VehicleService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.*;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class VehicleServiceApplicationTests {
    @Autowired VehicleService vehicles;

    void signIn(String id) {
        var request = new MockHttpServletRequest();
        request.addHeader("X-User-Id", id);
        request.addHeader("X-User-Role", "ROLE_USER");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    @AfterEach
    void clear() { RequestContextHolder.resetRequestAttributes(); }

    @Test
    void onlyOwnerCanReadChangeOrArchiveVehicle() {
        signIn("1");
        var input = new VehicleService.Input("浙A12345", "Demo");
        var car = vehicles.save(null, input);
        assertEquals(1L, car.ownerId());
        signIn("2");
        assertTrue(vehicles.list().isEmpty());
        assertEquals(403, assertThrows(ResponseStatusException.class,
                () -> vehicles.detail(car.id())).getStatusCode().value());
        assertThrows(ResponseStatusException.class, () -> vehicles.save(car.id(), input));
        assertThrows(ResponseStatusException.class, () -> vehicles.archive(car.id()));
        signIn("1");
        vehicles.archive(car.id());
        assertEquals(404, assertThrows(ResponseStatusException.class,
                () -> vehicles.detail(car.id())).getStatusCode().value());
    }
}
