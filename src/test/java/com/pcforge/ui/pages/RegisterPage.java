package com.pcforge.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class RegisterPage extends BasePage {

    private final By fullName = By.id("regFullName");
    private final By email = By.id("regEmail");
    private final By password = By.id("regPassword");
    private final By confirm = By.id("regConfirm");
    private final By submit = By.id("btnRegister");

    private final By errName = By.id("errName");
    private final By errEmail = By.id("errEmail");
    private final By errPassword = By.id("errPassword");
    private final By errConfirm = By.id("errConfirm");
    private final By message = By.id("regMessage");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    public RegisterPage open(String baseUrl) {
        driver.get(baseUrl + "register.html");
        return this;
    }

    public RegisterPage fillForm(String name, String mail, String pass, String confirmPass) {
        type(fullName, name);
        type(email, mail);
        type(password, pass);
        type(confirm, confirmPass);
        return this;
    }

    public void submit() {
        click(submit);
    }

    public void register(String name, String mail, String pass, String confirmPass) {
        fillForm(name, mail, pass, confirmPass);
        submit();
    }

    public String nameError() { return textOf(errName); }
    public String emailError() { return textOf(errEmail); }
    public String passwordError() { return textOf(errPassword); }
    public String confirmError() { return textOf(errConfirm); }
    public String formMessage() { return textOf(message); }

    public boolean noFieldErrors() {
        return textNow(errName).isEmpty() && textNow(errEmail).isEmpty()
                && textNow(errPassword).isEmpty() && textNow(errConfirm).isEmpty();
    }
}
