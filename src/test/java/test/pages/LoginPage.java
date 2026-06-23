package test.pages;

import test.base.BasePage;
import test.locale.Keyword;
import test.locators.LoginLocator;

public class LoginPage extends BasePage {

    public void enterUsername(String username) {
        sendKeys(LoginLocator.USERNAME, username);
    }

    public void enterPassword(String password) {
        sendKeys(LoginLocator.PASSWORD, password);
    }

    public void clickLogin() {
        click(byButton(Keyword.LOG_IN));
    }

    public void login(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLogin();
    }

    public boolean isLoginPageDisplayed() {
        return isExisted(LoginLocator.USERNAME, 5);
    }

    public String getErrorMessage() {
        return getText(LoginLocator.ERROR_MSG);
    }
}
