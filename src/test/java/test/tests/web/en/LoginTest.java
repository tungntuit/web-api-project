package test.tests.web.en;

import org.testng.Assert;
import org.testng.annotations.Test;
import test.base.BaseTest;
import test.config.ConfigReader;
import test.pages.LoginPage;

public class LoginTest extends BaseTest {

    @Test(description = "Login success")
    public void testLoginSuccess() {
        navigateTo(ConfigReader.get("web.base.url"));
        LoginPage loginPage = new LoginPage();
        loginPage.login(ConfigReader.get("username"), ConfigReader.get("password"));
        Assert.assertFalse(loginPage.isLoginPageDisplayed(), "Login failed");
    }

    @Test(description = "Login wrong password")
    public void testLoginWrongPassword() {
        navigateTo(ConfigReader.get("web.base.url"));
        LoginPage loginPage = new LoginPage();
        loginPage.login(ConfigReader.get("username"), "wrongpass");
        Assert.assertTrue(loginPage.isLoginPageDisplayed(), "Should stay on Login page");
    }
}
