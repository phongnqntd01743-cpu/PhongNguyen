package com.pcforge.controller;

import com.pcforge.model.LoginResult;
import com.pcforge.model.ValidationResult;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Kiểm thử đơn vị đăng ký / đăng nhập bằng JUnit 5.
 * 11 Test Case (TC_AUTH_01..11) tương ứng 11 TC giao diện TC_UI_01..11; TC_AUTH_02 chạy 7 bộ dữ liệu => 17 lượt.
 */
@DisplayName("AuthController - đăng ký, đăng nhập, đăng xuất")
class AuthControllerTest {

    private static final String NAME = "Nguyễn Quốc Nhật Phong";
    private static final String EMAIL = "phong@gmail.com";
    private static final String PASS = "123456";

    private AuthController auth;

    @BeforeEach
    void setUp() { auth = new AuthController(); }

    /** Tạo sẵn tài khoản phong@gmail.com / 123456 (tiền điều kiện của TC đăng nhập). */
    private void seedUser() {
        assertTrue(auth.register(NAME, EMAIL, PASS, PASS).isValid());
    }

    @Test
    @DisplayName("TC_AUTH_01 [EP] Đăng ký thành công")
    void tcAuth01_registerSuccess() {
        ValidationResult r = auth.register(NAME, EMAIL, PASS, PASS);
        assertTrue(r.isValid());
        assertEquals(1, auth.countUsers());
    }

    @ParameterizedTest(name = "TC_AUTH_02.{index} [EP/BVA] lỗi {4}: {5}")
    @DisplayName("TC_AUTH_02 Validate form đăng ký (7 bộ dữ liệu)")
    @CsvSource(value = {
            "'',phong@gmail.com,123456,123456,errName,Họ tên không được để trống.",
            "A,phong@gmail.com,123456,123456,errName,Họ tên phải có ít nhất 2 ký tự.",
            "Nguyễn Quốc Nhật Phong,'',123456,123456,errEmail,Email không được để trống.",
            "Nguyễn Quốc Nhật Phong,abc@,123456,123456,errEmail,Email không hợp lệ.",
            "Nguyễn Quốc Nhật Phong,phong@gmail.com,'','',errPassword,Mật khẩu không được để trống.",
            "Nguyễn Quốc Nhật Phong,phong@gmail.com,12345,12345,errPassword,Mật khẩu phải có ít nhất 6 ký tự.",
            "Nguyễn Quốc Nhật Phong,phong@gmail.com,123456,1234567,errConfirm,Mật khẩu xác nhận không khớp."
    })
    void tcAuth02_registerValidation(String name, String email, String pass, String confirm,
                                     String field, String expected) {
        ValidationResult r = auth.register(name, email, pass, confirm);
        assertFalse(r.isValid());
        assertEquals(expected, r.get(field));
        assertEquals(0, auth.countUsers(), "Dữ liệu sai thì không được lưu tài khoản");
    }

    @Test
    @DisplayName("TC_AUTH_03 [BVA] Mật khẩu đúng 6 ký tự được chấp nhận")
    void tcAuth03_passwordBoundary6() {
        assertTrue(auth.register("An", "an@gmail.com", "abcdef", "abcdef").isValid());
    }

    @Test
    @DisplayName("TC_AUTH_04 [Error Guessing] Đăng ký trùng email khác hoa thường")
    void tcAuth04_duplicateEmailCaseInsensitive() {
        seedUser();
        ValidationResult r = auth.register("Người Khác", "PHONG@Gmail.com", PASS, PASS);
        assertFalse(r.isValid());
        assertEquals("Email đã được đăng ký.", r.get("regMessage"));
        assertEquals(1, auth.countUsers());
    }

    @Test
    @DisplayName("TC_AUTH_05 [EP] Đăng nhập thành công")
    void tcAuth05_loginSuccess() {
        seedUser();
        LoginResult r = auth.login(EMAIL, PASS);
        assertTrue(r.success());
        assertTrue(auth.isLoggedIn());
        assertEquals("Xin chào, " + NAME, auth.welcomeText());
        assertEquals("account.html", auth.openAccountPage());
    }

    @Test
    @DisplayName("TC_AUTH_06 [EP] Đăng nhập sai mật khẩu")
    void tcAuth06_wrongPassword() {
        seedUser();
        LoginResult r = auth.login(EMAIL, "saimatkhau");
        assertFalse(r.success());
        assertEquals("Email hoặc mật khẩu không đúng.", r.message());
        assertFalse(auth.isLoggedIn());
    }

    @Test
    @DisplayName("TC_AUTH_07 [EP] Đăng nhập tài khoản không tồn tại")
    void tcAuth07_unknownAccount() {
        LoginResult r = auth.login("khongco@gmail.com", PASS);
        assertFalse(r.success());
        assertEquals("Email hoặc mật khẩu không đúng.", r.message());
    }

    @Test
    @DisplayName("TC_AUTH_08 [BVA] Đăng nhập bỏ trống")
    void tcAuth08_emptyFields() {
        LoginResult r = auth.login("", "");
        assertFalse(r.success());
        assertEquals("Vui lòng nhập email và mật khẩu.", r.message());
    }

    @Test
    @DisplayName("TC_AUTH_09 [State Transition] Chưa đăng nhập thì account.html chuyển về login.html")
    void tcAuth09_accountPageRequiresLogin() {
        assertEquals("login.html", auth.openAccountPage());
    }

    @Test
    @DisplayName("TC_AUTH_10 [State Transition] Đăng xuất rồi không vào lại được account.html")
    void tcAuth10_logout() {
        seedUser();
        auth.login(EMAIL, PASS);
        auth.logout();
        assertFalse(auth.isLoggedIn());
        assertEquals("login.html", auth.openAccountPage());
    }

    @Test
    @DisplayName("TC_AUTH_11 [State Transition] Luồng đăng ký - đăng nhập - đăng xuất")
    void tcAuth11_endToEnd() {
        assertTrue(auth.register("Lê Văn Test", "levantest@gmail.com", "matkhau1", "matkhau1").isValid());
        assertTrue(auth.login("levantest@gmail.com", "matkhau1").success());
        assertEquals("Xin chào, Lê Văn Test", auth.welcomeText());
        assertEquals("levantest@gmail.com", auth.getCurrentUser().orElseThrow().email());
        auth.logout();
        assertEquals("login.html", auth.openAccountPage());
    }
}
