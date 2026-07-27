package test.base;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;
import test.config.ConfigReader;
import test.driver.DriverManager;
import test.locale.Keyword;
import test.locale.LocaleManager;
import test.utils.AllureUtils;

import java.time.Duration;

public class BasePage {

    protected WebDriver driver;
    protected WebDriverWait wait;
    private static final int WAIT = ConfigReader.getInt("wait.in.second");

    public BasePage() {
        this.driver = DriverManager.getDriver();
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(WAIT));
    }

    protected void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    protected void sendKeys(By locator, String text) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        el.clear();
        el.sendKeys(text);
    }

    protected String getText(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator)).getText();
    }

    protected boolean isExisted(By locator, int timeoutSec) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(timeoutSec))
                    .until(ExpectedConditions.visibilityOfElementLocated(locator));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    protected void clickIfExisted(By locator, int timeoutSec) {
        if (isExisted(locator, timeoutSec)) click(locator);
    }

    protected void waitForInvisible(By locator, int timeoutSec) {
        new WebDriverWait(driver, Duration.ofSeconds(timeoutSec))
                .until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    protected void clickJS(By locator) {
        WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
    }

    protected void navigateTo(String url) {
        driver.get(url);
    }

    // Flutter web: bật semantics tree trước khi get locator
    protected void enableFlutterSemantics() {
        ((JavascriptExecutor) driver).executeScript(
                "document.querySelector('flt-semantics-placeholder').click();"
        );
    }

    protected void waitForPageLoad() {
        wait.until(d -> ((JavascriptExecutor) d)
                .executeScript("return document.readyState").equals("complete"));
    }

    protected void scrollToElement(By locator) {
        WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", el);
    }

    protected void hoverOver(By locator) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        new org.openqa.selenium.interactions.Actions(driver).moveToElement(el).perform();
    }

    protected String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    protected String getTitle() {
        return driver.getTitle();
    }

    protected void takeScreenshot(String name) {
        AllureUtils.takeScreenshot(name);
    }

    // ── FluentWait — polling mỗi 500ms, bỏ qua NoSuchElement ────────────────────

    protected WebElement fluentWait(By locator, int timeoutSec) {
        return new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(timeoutSec))
                .pollingEvery(Duration.ofMillis(500))
                .ignoring(NoSuchElementException.class)
                .ignoring(StaleElementReferenceException.class)
                .until(d -> d.findElement(locator));
    }

    protected void fluentClick(By locator, int timeoutSec) {
        fluentWait(locator, timeoutSec).click();
    }

    protected void fluentSendKeys(By locator, int timeoutSec, String text) {
        WebElement el = fluentWait(locator, timeoutSec);
        el.clear();
        el.sendKeys(text);
    }

    // ── Dynamic locators — resolve EN/VI tự động ──────────────────────────────

    protected By byButton(Keyword keyword) {
        String text = LocaleManager.get(keyword);
        return By.xpath("//button[normalize-space(.)='" + text + "']" +
                        " | //button//span[normalize-space(.)='" + text + "']" +
                        " | //flt-semantics[normalize-space(.)='" + text + "']");
    }

    protected By byInput(Keyword keyword) {
        String text = LocaleManager.get(keyword);
        return By.xpath("//input[@aria-label='" + text + "']");
    }

    protected By byText(Keyword keyword) {
        String text = LocaleManager.get(keyword);
        return By.xpath("//*[normalize-space(.)='" + text + "']");
    }
}
