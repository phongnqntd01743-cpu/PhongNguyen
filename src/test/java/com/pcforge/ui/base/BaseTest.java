package com.pcforge.ui.base;

import com.pcforge.ui.utils.Config;
import com.pcforge.ui.utils.StaticServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

/** Mỗi test method dùng 1 trình duyệt mới -> các test độc lập, không dính LocalStorage của nhau. */
public abstract class BaseTest {

    protected WebDriver driver;
    protected String baseUrl;

    @RegisterExtension
    final ScreenshotOnFailure screenshotOnFailure = new ScreenshotOnFailure(() -> driver);

    @BeforeEach
    void setUp() {
        ChromeOptions options = new ChromeOptions();
        // EAGER: không chờ ảnh/font ngoài (Google Fonts) tải xong; phần còn lại do explicit wait lo
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);
        if (Config.headless()) {
            options.addArguments("--headless=new", "--window-size=1366,900");
        } else {
            options.addArguments("--start-maximized"); // mở Chrome thật, phóng to để dễ quan sát
        }
        options.addArguments("--no-sandbox", "--disable-dev-shm-usage", "--lang=vi");
        driver = new ChromeDriver(options); // Selenium Manager tự tải đúng chromedriver
        baseUrl = Config.baseUrl();
    }

    @AfterEach
    void tearDown() {
        Config.pause(); // giữ màn hình kết quả một nhịp trước khi đóng Chrome
        Config.pause();
        if (driver != null) {
            driver.quit();
        }
    }

    @AfterAll
    static void stopServer() {
        StaticServer.stop();
    }

    /** Tạo sẵn 1 tài khoản trong LocalStorage để test đăng nhập không phải đăng ký lại bằng giao diện. */
    protected void seedUser(String name, String email, String password) {
        driver.get(baseUrl + "login.html");
        ((JavascriptExecutor) driver).executeScript(
                "localStorage.setItem('pcforge_users', JSON.stringify([{name: arguments[0], email: arguments[1], password: arguments[2]}]));",
                name, email, password);
    }
}
