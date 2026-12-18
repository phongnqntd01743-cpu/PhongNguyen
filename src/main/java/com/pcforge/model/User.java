package com.pcforge.model;

/** Tài khoản người dùng (tương ứng phần tử trong LocalStorage pcforge_users của js/auth.js). */
public record User(String name, String email, String password) { }
