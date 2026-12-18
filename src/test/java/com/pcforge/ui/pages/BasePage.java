package com.pcforge.ui.pages;

import com.pcforge.ui.utils.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/** Lớp cha của mọi Page Object: gom các thao tác chờ + click + nhập liệu dùng chung. */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Config.waitSeconds()));
    }

    protected void type(By locator, String text) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        el.clear();
        if (text != null && !text.isEmpty()) {
            el.sendKeys(text);
        }
        Config.pause(); // chỉ dừng khi mở Chrome thật để xem bằng mắt
    }

    protected void click(By locator) {
        Config.pause();
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    /** Chờ phần tử có nội dung rồi trả về text (dùng cho thông báo lỗi/thành công xuất hiện sau khi submit). */
    protected String textOf(By locator) {
        wait.until((ExpectedCondition<Boolean>) d -> !d.findElement(locator).getText().trim().isEmpty());
        return driver.findElement(locator).getText().trim();
    }

    /** Lấy text ngay lập tức, không chờ (dùng khi muốn khẳng định "không có lỗi"). */
    protected String textNow(By locator) {
        return driver.findElement(locator).getText().trim();
    }

    public String currentUrl() {
        return driver.getCurrentUrl();
    }
}
