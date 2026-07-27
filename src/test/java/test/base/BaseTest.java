package test.base;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.*;
import test.config.ConfigReader;
import test.driver.DriverManager;
import test.listeners.AllureListener;
import test.locale.LocaleManager;

import java.lang.reflect.Method;
import java.time.Duration;

@Listeners(AllureListener.class)
public class BaseTest {

    @BeforeMethod
    public void setUp(Method method) {
        defineEnv(method);

        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--disable-notifications");

        if (ConfigReader.getBoolean("headless")) {
            options.addArguments("--headless=new");
            options.addArguments("--window-size=1920,1080");
        }

        WebDriver driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(3));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        DriverManager.setDriver(driver);
    }

    private void defineEnv(Method method) {
        String pkg = method.getDeclaringClass().getPackage().getName();
        String lang = pkg.endsWith(".en") ? "en" : "vi";
        System.setProperty("lang", lang);
        LocaleManager.init(lang);
        System.out.println("Language: " + lang + " (" + pkg + ")");
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        WebDriver driver = DriverManager.getDriver();
        if (driver != null) {
            driver.quit();
            DriverManager.removeDriver();
        }
        LocaleManager.remove();
    }

    protected void navigateTo(String url) {
        WebDriver driver = DriverManager.getDriver();
        driver.get(url);
        new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.presenceOfElementLocated(
                        By.cssSelector("flt-semantics-placeholder")));
        ((JavascriptExecutor) driver).executeScript(
                "document.querySelector('flt-semantics-placeholder').click();"
        );
    }

    protected void hardWait(int seconds) {
        try { Thread.sleep(seconds * 1000L); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
