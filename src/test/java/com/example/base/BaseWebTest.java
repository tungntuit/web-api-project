package com.example.base;

import com.example.database.DatabaseHelper;
import io.qameta.allure.Attachment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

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
                EdgeOptions opts = new EdgeOptions();
                if (headless) opts.addArguments("--headless", "--disable-gpu");
                opts.addArguments("--no-sandbox", "--disable-dev-shm-usage", "--window-size=1920,1080");
                yield new EdgeDriver(opts);
            }
            default -> {
                ChromeOptions opts = new ChromeOptions();
                if (headless) opts.addArguments("--headless", "--disable-gpu");
                opts.addArguments("--no-sandbox", "--disable-dev-shm-usage", "--window-size=1920,1080");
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
            captureScreenshot();
        }

        long duration = result.getEndMillis() - result.getStartMillis();
        String status = result.isSuccess() ? "PASS" : "FAIL";
        DatabaseHelper.saveResult(result.getName(), status, duration);

        driver.quit();
        driverHolder.remove();
    }

    @Attachment(value = "Screenshot khi thất bại", type = "image/png")
    private byte[] captureScreenshot() {
        return ((TakesScreenshot) getDriver()).getScreenshotAs(OutputType.BYTES);
    }
}
