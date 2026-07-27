package test.tests.web.vi;

import org.testng.Assert;
import org.testng.annotations.Test;
import test.base.BaseTest;
import test.config.ConfigReader;
import test.pages.LoginPage;

public class LoginTest extends BaseTest {

    @Test(description = "Đăng nhập thành công")
    public void testLoginSuccess() {
        navigateTo(ConfigReader.get("web.base.url"));
        LoginPage loginPage = new LoginPage();
        loginPage.login(ConfigReader.get("username"), ConfigReader.get("password"));
        Assert.assertFalse(loginPage.isLoginPageDisplayed(), "Login thất bại");
    }

    @Test(description = "Đăng nhập sai mật khẩu")
    public void testLoginWrongPassword() {
        navigateTo(ConfigReader.get("web.base.url"));
        LoginPage loginPage = new LoginPage();
        loginPage.login(ConfigReader.get("username"), "wrongpass");
        Assert.assertTrue(loginPage.isLoginPageDisplayed(), "Vẫn phải ở trang Login");
    }
}
