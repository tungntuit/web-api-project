package com.example.pages;

import io.qameta.allure.Step;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class CartPage {

    private static final Logger log = LogManager.getLogger(CartPage.class);
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By cartTitle   = By.className("title");
    private final By checkoutBtn = By.cssSelector("[data-test='checkout']");
    private final By cartItems   = By.className("cart_item");

    public CartPage(WebDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @Step("Xác nhận trang Cart đã load")
    public boolean isLoaded() {
        // Chờ URL chứa "cart" trước, sau đó mới chờ title text
        wait.until(ExpectedConditions.urlContains("cart"));
        wait.until(ExpectedConditions.textToBePresentInElementLocated(cartTitle, "Your Cart"));
        log.info("Cart page loaded – OK");
        return true;
    }

    @Step("Nhấn Checkout")
    public CheckoutPage clickCheckout() {
        wait.until(ExpectedConditions.elementToBeClickable(checkoutBtn)).click();
        log.info("Đã nhấn Checkout");
        return new CheckoutPage(driver);
    }

    public int getItemCount() {
        return driver.findElements(cartItems).size();
    }
}
