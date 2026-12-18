package com.pcforge.model;

/** Kết quả đăng nhập: success hoặc thông báo lỗi (loginMessage). */
public record LoginResult(boolean success, String message) { }
