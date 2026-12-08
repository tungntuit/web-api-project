package com.example.base;

import com.example.database.DatabaseHelper;
import io.qameta.allure.Allure;
import io.qameta.allure.Attachment;
import io.qameta.allure.Step;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import java.io.ByteArrayInputStream;
import java.time.Duration;
import java.util.Map;

public class BaseWebTest {

    private static final Logger log = LogManager.getLogger(BaseWebTest.class);

    // ThreadLocal đảm bảo mỗi thread (Chrome/Edge) có driver riêng → chạy song song an toàn
    private static final ThreadLocal<WebDriver> driverHolder = new ThreadLocal<>();

    public static WebDriver getDriver() {
        return driverHolder.get();
    }

    @Parameters("browser")
    @BeforeMethod(alwaysRun = true)
    public void setUp(@Optional("chrome") String browser) {
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "false"));
        log.info("Khởi tạo browser: {} | Headless: {}", browser, headless);

        WebDriver driver = switch (browser.toLowerCase()) {
            case "edge" -> {
                System.setProperty("webdriver.edge.driver", EdgeDriverResolver.resolve());
                EdgeOptions opts = new EdgeOptions();
                if (headless) opts.addArguments("--headless", "--disable-gpu");
                opts.addArguments("--no-sandbox", "--disable-dev-shm-usage", "--window-size=1920,1080");
                yield new EdgeDriver(opts);
            }
            default -> {
                ChromeOptions opts = new ChromeOptions();
                if (headless) opts.addArguments("--headless", "--disable-gpu");
                opts.addArguments("--no-sandbox", "--disable-dev-shm-usage", "--window-size=1920,1080");
                // Headed Chrome flags the demo password as breached and its "Change your password" dialog swallows the next click
                opts.addArguments("--disable-features=PasswordLeakDetection");
                opts.setExperimentalOption("prefs", Map.of(
                        "credentials_enable_service", false,
                        "profile.password_manager_enabled", false,
                        "profile.password_manager_leak_detection", false));
                yield new ChromeDriver(opts);
            }
        };

        driver.manage().window().maximize();
        driverHolder.set(driver);
        log.info("Browser {} đã sẵn sàng", browser);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        WebDriver driver = getDriver();
        if (driver == null) return;

        if (!result.isSuccess()) {
            log.warn("Test THẤT BẠI: {} – đang chụp màn hình", result.getName());
            attachFailureScreenshot();
        }

        long duration = result.getEndMillis() - result.getStartMillis();
        String status = result.isSuccess() ? "PASS" : "FAIL";
        DatabaseHelper.saveResult(result.getName(), status, duration);

        driver.quit();
        driverHolder.remove();
    }

    // Dùng Allure.addAttachment() trực tiếp → đáng tin cậy hơn @Attachment trên private method
    @Step("Screenshot: {stepName}")
    public void screenshot(String stepName) {
        byte[] png = ((TakesScreenshot) getDriver()).getScreenshotAs(OutputType.BYTES);
        Allure.addAttachment(stepName, "image/png", new ByteArrayInputStream(png), ".png");
        log.info("Chụp màn hình: {}", stepName);
    }

    @Attachment(value = "Screenshot khi thất bại", type = "image/png")
    public byte[] attachFailureScreenshot() {
        return ((TakesScreenshot) getDriver()).getScreenshotAs(OutputType.BYTES);
    }

    // Logout từ bất kỳ trang nào sau khi đăng nhập
    @Step("Logout")
    public void logout() {
        WebDriverWait wait = new WebDriverWait(getDriver(), Duration.ofSeconds(10));
        wait.until(ExpectedConditions.elementToBeClickable(By.id("react-burger-menu-btn"))).click();
        wait.until(ExpectedConditions.elementToBeClickable(By.id("logout_sidebar_link"))).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("login-button")));
        log.info("Đã logout thành công");
    }
}
