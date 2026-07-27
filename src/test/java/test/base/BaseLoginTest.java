package test.base;

import org.testng.annotations.BeforeMethod;
import test.config.ConfigReader;
import test.pages.LoginPage;

public class BaseLoginTest extends BaseTest {

    @BeforeMethod
    public void login() {
        navigateTo(ConfigReader.get("web.base.url"));
        LoginPage loginPage = new LoginPage();
        loginPage.login(ConfigReader.get("username"), ConfigReader.get("password"));
    }
}
