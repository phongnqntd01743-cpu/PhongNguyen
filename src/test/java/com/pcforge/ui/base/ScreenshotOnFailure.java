package com.pcforge.ui.base;

import com.pcforge.ui.utils.ScreenshotUtil;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.openqa.selenium.WebDriver;

import java.util.function.Supplier;

/** Chụp ảnh màn hình khi test FAIL (chạy trước @AfterEach nên trình duyệt chưa đóng). Ảnh lưu ở target/screenshots/. */
public class ScreenshotOnFailure implements AfterTestExecutionCallback {
    private final Supplier<WebDriver> driver;

    public ScreenshotOnFailure(Supplier<WebDriver> driver) { this.driver = driver; }

    @Override
    public void afterTestExecution(ExtensionContext context) {
        if (context.getExecutionException().isPresent() && driver.get() != null) {
            ScreenshotUtil.capture(driver.get(), "FAIL_" + context.getRequiredTestMethod().getName());
        }
    }
}
