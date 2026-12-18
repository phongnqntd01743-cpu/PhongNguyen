package com.pcforge.ui.tests;

import com.pcforge.ui.base.BaseTest;
import com.pcforge.ui.pages.AccountPage;
import com.pcforge.ui.pages.LoginPage;
import com.pcforge.ui.pages.RegisterPage;
import com.pcforge.ui.utils.Config;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Duration;

/** Đăng ký & Đăng nhập (JUnit 5). TC_UI_01..TC_UI_10 */
public class AuthUiTest extends BaseTest {

    private static final String NAME = "Nguyễn Quốc Nhật Phong";
    private static final String EMAIL = "phong@gmail.com";
    private static final String PASS = "123456";

    // ===================== ĐĂNG KÝ =====================

    @Test
    @DisplayName("TC_UI_01: Đăng ký thành công với dữ liệu hợp lệ -> chuyển sang trang đăng nhập kèm thông báo")
    @Tag("smoke")
    @Tag("regression")
    @Tag("register")
    @Tag("ui")
    void tcUi01_registerSuccess() {
        new RegisterPage(driver).open(baseUrl).register(NAME, EMAIL, PASS, PASS);
        LoginPage login = new LoginPage(driver);
        login.waitUntilOnLoginPage();
        assertTrue(login.registeredNotice().contains("Đăng ký thành công"),
                "Phải hiển thị thông báo đăng ký thành công ở trang đăng nhập");
    }

    static java.util.stream.Stream<org.junit.jupiter.params.provider.Arguments> invalidRegisterData() {
        // name, email, password, confirm, vị trí lỗi, thông báo mong đợi  (EP + BVA)
        return java.util.Arrays.stream(new Object[][]{
                {"", EMAIL, PASS, PASS, "name", "Họ tên không được để trống."},
                {"A", EMAIL, PASS, PASS, "name", "Họ tên phải có ít nhất 2 ký tự."},
                {NAME, "", PASS, PASS, "email", "Email không được để trống."},
                {NAME, "abc@", PASS, PASS, "email", "Email không hợp lệ."},
                {NAME, EMAIL, "", "", "password", "Mật khẩu không được để trống."},
                {NAME, EMAIL, "12345", "12345", "password", "Mật khẩu phải có ít nhất 6 ký tự."},
                {NAME, EMAIL, PASS, "1234567", "confirm", "Mật khẩu xác nhận không khớp."},
        }).map(org.junit.jupiter.params.provider.Arguments::of);
    }

    @ParameterizedTest(name = "TC_UI_02.{index}: {4} - {5}")
    @MethodSource("invalidRegisterData")
    @DisplayName("TC_UI_02: Kiểm tra validate form đăng ký (EP + BVA) - 7 bộ dữ liệu sai")
    @Tag("regression")
    @Tag("register")
    @Tag("ui")
    void tcUi02_registerValidation(String name, String email, String pass, String confirm,
                                          String field, String expected) {
        RegisterPage page = new RegisterPage(driver).open(baseUrl);
        page.register(name, email, pass, confirm);
        String actual;
        switch (field) {
            case "name":     actual = page.nameError(); break;
            case "email":    actual = page.emailError(); break;
            case "password": actual = page.passwordError(); break;
            default:         actual = page.confirmError(); break;
        }
        assertEquals(expected, actual, "Sai thông báo lỗi ở trường " + field);
        assertTrue(page.currentUrl().contains("register.html"), "Không được chuyển trang khi dữ liệu sai");
    }

    @Test
    @DisplayName("TC_UI_03: Biên mật khẩu đúng 6 ký tự được chấp nhận")
    @Tag("regression")
    @Tag("register")
    @Tag("ui")
    void tcUi03_passwordExactlySixCharsAccepted() {
        RegisterPage page = new RegisterPage(driver).open(baseUrl);
        page.register("An", "an@gmail.com", "abcdef", "abcdef");
        new LoginPage(driver).waitUntilOnLoginPage();
    }

    @Test
    @DisplayName("TC_UI_04: Đăng ký trùng email (không phân biệt hoa thường) bị từ chối")
    @Tag("regression")
    @Tag("register")
    @Tag("ui")
    void tcUi04_registerDuplicateEmail() {
        seedUser(NAME, EMAIL, PASS);
        RegisterPage page = new RegisterPage(driver).open(baseUrl);
        page.register("Người Khác", "PHONG@Gmail.com", PASS, PASS);
        assertEquals("Email đã được đăng ký.", page.formMessage());
    }

    // ===================== ĐĂNG NHẬP =====================

    @Test
    @DisplayName("TC_UI_05: Đăng nhập thành công -> vào trang tài khoản, hiển thị tên người dùng")
    @Tag("smoke")
    @Tag("regression")
    @Tag("login")
    @Tag("ui")
    void tcUi05_loginSuccess() {
        seedUser(NAME, EMAIL, PASS);
        new LoginPage(driver).open(baseUrl).login(EMAIL, PASS);
        AccountPage account = new AccountPage(driver);
        account.waitUntilLoaded();
        assertTrue(account.welcomeText().contains(NAME), "Phải chào đúng tên người dùng");
    }

    @Test
    @DisplayName("TC_UI_06: Đăng nhập sai mật khẩu bị từ chối")
    @Tag("regression")
    @Tag("login")
    @Tag("ui")
    void tcUi06_loginWrongPassword() {
        seedUser(NAME, EMAIL, PASS);
        LoginPage login = new LoginPage(driver).open(baseUrl);
        login.login(EMAIL, "saimatkhau");
        assertEquals("Email hoặc mật khẩu không đúng.", login.errorMessage());
        assertTrue(login.currentUrl().contains("login.html"));
    }

    @Test
    @DisplayName("TC_UI_07: Đăng nhập với tài khoản chưa tồn tại bị từ chối")
    @Tag("regression")
    @Tag("login")
    @Tag("ui")
    void tcUi07_loginUnknownAccount() {
        LoginPage login = new LoginPage(driver).open(baseUrl);
        login.login("khongco@gmail.com", PASS);
        assertEquals("Email hoặc mật khẩu không đúng.", login.errorMessage());
    }

    @Test
    @DisplayName("TC_UI_08: Để trống email/mật khẩu khi đăng nhập")
    @Tag("regression")
    @Tag("login")
    @Tag("ui")
    void tcUi08_loginEmptyFields() {
        LoginPage login = new LoginPage(driver).open(baseUrl);
        login.login("", "");
        assertEquals("Vui lòng nhập email và mật khẩu.", login.errorMessage());
    }

    @Test
    @DisplayName("TC_UI_09: Truy cập thẳng trang tài khoản khi chưa đăng nhập bị chuyển về trang đăng nhập")
    @Tag("regression")
    @Tag("login")
    @Tag("ui")
    void tcUi09_accountPageRequiresLogin() {
        new AccountPage(driver).open(baseUrl);
        new WebDriverWait(driver, Duration.ofSeconds(Config.waitSeconds())).until(ExpectedConditions.urlContains("login.html"));
        assertTrue(driver.getCurrentUrl().contains("login.html"));
    }

    @Test
    @DisplayName("TC_UI_10: Đăng xuất xong không vào lại được trang tài khoản")
    @Tag("regression")
    @Tag("login")
    @Tag("ui")
    void tcUi10_logout() {
        seedUser(NAME, EMAIL, PASS);
        new LoginPage(driver).open(baseUrl).login(EMAIL, PASS);
        AccountPage account = new AccountPage(driver);
        account.waitUntilLoaded();
        account.logout();
        LoginPage login = new LoginPage(driver);
        login.waitUntilOnLoginPage();
        account.open(baseUrl);
        login.waitUntilOnLoginPage();
    }
}
