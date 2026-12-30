package com.zjgsu.zxy.common;

public record Api<T>(String code, String message, T data) {
    public static <T> Api<T> ok(T data) {
        return new Api<>("SUCCESS", "成功", data);
    }
}
