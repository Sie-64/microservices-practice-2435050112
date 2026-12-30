package com.zjgsu.zxy.common;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class ApiErrors {
    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<Api<Void>> status(ResponseStatusException ex) {
        var status = HttpStatus.valueOf(ex.getStatusCode().value());
        return ResponseEntity.status(status).body(new Api<>(status.name(), ex.getReason(), null));
    }

    @ExceptionHandler({IllegalArgumentException.class, HttpMessageNotReadableException.class})
    ResponseEntity<Api<Void>> invalid(Exception ex) {
        return ResponseEntity.badRequest().body(new Api<>("INVALID_REQUEST",
                ex instanceof IllegalArgumentException ? ex.getMessage() : "请求格式错误", null));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<Api<Void>> conflict() {
        return ResponseEntity.status(409).body(new Api<>("CONFLICT", "数据约束冲突", null));
    }
}
