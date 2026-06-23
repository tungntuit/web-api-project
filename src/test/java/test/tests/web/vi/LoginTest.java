package test.tests.web.vi;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import test.base.BaseTest;
import test.config.ConfigReader;
import test.pages.LoginPage;
import test.utils.JsonReader;

import java.util.Map;

public class LoginTest extends BaseTest {

    @DataProvider(name = "loginData")
    public Object[][] loginData() {
        return JsonReader.toDataProvider("login/login.json");
    }

    @Test(description = "Đăng nhập thành công", dataProvider = "loginData")
    public void testLoginSuccess(Map<String, String> data) {
        navigateTo(ConfigReader.get("web.base.url"));
        LoginPage loginPage = new LoginPage();
        loginPage.login(data.get("username"), data.get("password"));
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
