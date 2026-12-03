package com.example.pages;

import io.qameta.allure.Step;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class InventoryPage {

    private static final Logger log = LogManager.getLogger(InventoryPage.class);
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By pageTitle    = By.className("title");
    private final By addBackpack  = By.cssSelector("[data-test='add-to-cart-sauce-labs-backpack']");
    private final By cartLink     = By.className("shopping_cart_link");
    private final By cartBadge    = By.className("shopping_cart_badge");

    public InventoryPage(WebDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @Step("Xác nhận trang Products đã load")
    public boolean isLoaded() {
        String title = wait.until(ExpectedConditions.visibilityOfElementLocated(pageTitle)).getText();
        log.info("Page title: {}", title);
        return "Products".equals(title);
    }

    @Step("Thêm 'Sauce Labs Backpack' vào giỏ hàng")
    public InventoryPage addBackpackToCart() {
        wait.until(ExpectedConditions.elementToBeClickable(addBackpack)).click();
        log.info("Đã thêm Backpack vào giỏ hàng");
        return this;
    }

    @Step("Mở giỏ hàng")
    public CartPage openCart() {
        wait.until(ExpectedConditions.elementToBeClickable(cartLink)).click();
        log.info("Đã mở giỏ hàng");
        return new CartPage(driver);
    }

    public String getCartBadgeText() {
        return driver.findElement(cartBadge).getText();
    }
}
