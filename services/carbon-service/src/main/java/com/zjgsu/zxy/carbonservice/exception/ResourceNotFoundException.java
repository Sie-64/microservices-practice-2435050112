package com.zjgsu.zxy.carbonservice.exception;

public class ResourceNotFoundException extends org.springframework.web.server.ResponseStatusException {

    public ResourceNotFoundException(String message) {
        super(org.springframework.http.HttpStatus.NOT_FOUND, message);
    }
}
