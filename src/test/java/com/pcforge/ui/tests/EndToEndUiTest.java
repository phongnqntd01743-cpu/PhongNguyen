package com.pcforge.ui.tests;

import com.pcforge.ui.base.BaseTest;
import com.pcforge.ui.pages.AccountPage;
import com.pcforge.ui.pages.LoginPage;
import com.pcforge.ui.pages.RegisterPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Luồng đầy đủ: Đăng ký -> Đăng nhập -> Trang tài khoản -> Đăng xuất. TC_UI_11 */
public class EndToEndUiTest extends BaseTest {

    @Test
    @DisplayName("TC_UI_11: Luồng E2E đăng ký - đăng nhập - đăng xuất")
    @Tag("smoke")
    @Tag("regression")
    @Tag("e2e")
    @Tag("ui")
    void tcUi11_fullFlow() {
        // 1. Đăng ký
        new RegisterPage(driver).open(baseUrl).register("Lê Văn Test", "levantest@gmail.com", "matkhau1", "matkhau1");
        LoginPage login = new LoginPage(driver);
        login.waitUntilOnLoginPage();
        assertTrue(login.registeredNotice().contains("Đăng ký thành công"));

        // 2. Đăng nhập
        login.login("levantest@gmail.com", "matkhau1");
        AccountPage account = new AccountPage(driver);
        account.waitUntilLoaded();
        assertTrue(account.welcomeText().contains("Lê Văn Test"));
        assertEquals("levantest@gmail.com", account.profileEmail());

        // 3. Đăng xuất
        account.logout();
        login.waitUntilOnLoginPage();
    }
}
