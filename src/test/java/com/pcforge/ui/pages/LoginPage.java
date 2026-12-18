package com.pcforge.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class LoginPage extends BasePage {

    private final By email = By.id("loginEmail");
    private final By password = By.id("loginPassword");
    private final By submit = By.id("btnLogin");
    private final By message = By.id("loginMessage");
    private final By notice = By.id("loginNotice");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open(String baseUrl) {
        driver.get(baseUrl + "login.html");
        return this;
    }

    public void login(String mail, String pass) {
        type(email, mail);
        type(password, pass);
        click(submit);
    }

    public String errorMessage() { return textOf(message); }
    public String registeredNotice() { return textOf(notice); }

    public void waitUntilOnLoginPage() {
        wait.until(ExpectedConditions.urlContains("login.html"));
    }
}
