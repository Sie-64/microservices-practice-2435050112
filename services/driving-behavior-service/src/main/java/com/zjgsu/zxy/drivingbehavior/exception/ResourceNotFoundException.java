package com.zjgsu.zxy.drivingbehavior.exception;

public class ResourceNotFoundException extends org.springframework.web.server.ResponseStatusException {

    public ResourceNotFoundException(String message) {
        super(org.springframework.http.HttpStatus.NOT_FOUND, message);
    }
}
