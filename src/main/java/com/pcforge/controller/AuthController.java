package com.pcforge.controller;

import com.pcforge.model.LoginResult;
import com.pcforge.model.User;
import com.pcforge.model.ValidationResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Logic đăng ký / đăng nhập / đăng xuất của PCForge, chuyển từ js/auth.js sang Java để kiểm thử đơn vị.
 * Danh sách người dùng và phiên đăng nhập giữ trong bộ nhớ (thay cho LocalStorage).
 */
public class AuthController {
    private static final Pattern EMAIL_RE = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final List<User> users = new ArrayList<>();
    private User session;

    /** Validate form đăng ký: mỗi trường lỗi một thông báo riêng. */
    public ValidationResult validateRegister(String name, String email, String password, String confirm) {
        name = name == null ? "" : name.trim();
        email = email == null ? "" : email.trim();
        password = password == null ? "" : password;
        confirm = confirm == null ? "" : confirm;

        ValidationResult r = new ValidationResult();
        if (name.isEmpty()) r.add("errName", "Họ tên không được để trống.");
        else if (name.length() < 2) r.add("errName", "Họ tên phải có ít nhất 2 ký tự.");

        if (email.isEmpty()) r.add("errEmail", "Email không được để trống.");
        else if (!EMAIL_RE.matcher(email).matches()) r.add("errEmail", "Email không hợp lệ.");

        if (password.isEmpty()) r.add("errPassword", "Mật khẩu không được để trống.");
        else if (password.length() < 6) r.add("errPassword", "Mật khẩu phải có ít nhất 6 ký tự.");

        if (!password.isEmpty() && !confirm.equals(password)) r.add("errConfirm", "Mật khẩu xác nhận không khớp.");
        return r;
    }

    /** Đăng ký: validate, chặn email trùng (không phân biệt hoa thường), rồi lưu tài khoản. */
    public ValidationResult register(String name, String email, String password, String confirm) {
        ValidationResult r = validateRegister(name, email, password, confirm);
        if (!r.isValid()) return r;
        String e = email.trim().toLowerCase();
        if (findByEmail(e).isPresent()) {
            r.add("regMessage", "Email đã được đăng ký.");
            return r;
        }
        users.add(new User(name.trim(), e, password));
        return r;
    }

    /** Đăng nhập: bỏ trống, sai thông tin hoặc thành công (tạo phiên). */
    public LoginResult login(String email, String password) {
        String e = email == null ? "" : email.trim().toLowerCase();
        String p = password == null ? "" : password;
        if (e.isEmpty() || p.isEmpty()) return new LoginResult(false, "Vui lòng nhập email và mật khẩu.");
        Optional<User> u = findByEmail(e).filter(x -> x.password().equals(p));
        if (u.isEmpty()) return new LoginResult(false, "Email hoặc mật khẩu không đúng.");
        session = u.get();
        return new LoginResult(true, "");
    }

    public void logout() { session = null; }
    public boolean isLoggedIn() { return session != null; }
    public Optional<User> getCurrentUser() { return Optional.ofNullable(session); }

    /** Trang account.html chỉ truy cập được khi đã đăng nhập; nếu chưa thì phải chuyển về login.html. */
    public String openAccountPage() { return isLoggedIn() ? "account.html" : "login.html"; }

    /** Lời chào trên trang tài khoản. */
    public String welcomeText() { return session == null ? "" : "Xin chào, " + session.name(); }

    public int countUsers() { return users.size(); }

    private Optional<User> findByEmail(String email) {
        return users.stream().filter(u -> u.email().equals(email)).findFirst();
    }
}
