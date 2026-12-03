package com.example.pages;

import io.qameta.allure.Step;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class CheckoutPage {

    private static final Logger log = LogManager.getLogger(CheckoutPage.class);
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By firstNameInput = By.cssSelector("[data-test='firstName']");
    private final By lastNameInput  = By.cssSelector("[data-test='lastName']");
    private final By zipInput       = By.cssSelector("[data-test='postalCode']");
    private final By continueBtn    = By.cssSelector("[data-test='continue']");
    private final By finishBtn      = By.cssSelector("[data-test='finish']");
    private final By successHeader  = By.className("complete-header");

    public CheckoutPage(WebDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @Step("Điền thông tin giao hàng: {firstName} {lastName} | ZIP: {zip}")
    public CheckoutPage fillShippingInfo(String firstName, String lastName, String zip) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(firstNameInput)).sendKeys(firstName);
        driver.findElement(lastNameInput).sendKeys(lastName);
        driver.findElement(zipInput).sendKeys(zip);
        log.info("Điền thông tin: {} {} - {}", firstName, lastName, zip);
        return this;
    }

    @Step("Nhấn Continue")
    public CheckoutPage clickContinue() {
        driver.findElement(continueBtn).click();
        return this;
    }

    @Step("Hoàn tất đặt hàng – nhấn Finish")
    public CheckoutPage clickFinish() {
        wait.until(ExpectedConditions.elementToBeClickable(finishBtn)).click();
        log.info("Đã nhấn Finish");
        return this;
    }

    @Step("Lấy thông báo đặt hàng thành công")
    public String getSuccessMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(successHeader)).getText();
    }
}
