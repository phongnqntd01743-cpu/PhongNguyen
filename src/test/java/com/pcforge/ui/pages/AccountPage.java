package com.pcforge.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** Trang tài khoản sau khi đăng nhập thành công. */
public class AccountPage extends BasePage {

    private final By title = By.id("homeTitle");
    private final By welcome = By.id("welcomeUser");
    private final By profileName = By.id("profileName");
    private final By profileEmail = By.id("profileEmail");
    private final By logout = By.id("btnLogout");

    public AccountPage(WebDriver driver) {
        super(driver);
    }

    public AccountPage open(String baseUrl) {
        driver.get(baseUrl + "account.html");
        return this;
    }

    public void waitUntilLoaded() {
        wait.until(ExpectedConditions.urlContains("account.html"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(title));
    }

    public String welcomeText() { return textOf(welcome); }
    public String profileName() { return textOf(profileName); }
    public String profileEmail() { return textOf(profileEmail); }

    public void logout() { click(logout); }
}
