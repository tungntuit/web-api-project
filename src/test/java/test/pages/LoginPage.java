package test.pages;

import test.base.BasePage;
import test.locale.Keyword;
import test.locale.LocaleManager;
import test.locators.LoginLocator;

public class LoginPage extends BasePage {

    public void enterUsername(String username) {
        sendKeys(byInput(Keyword.EMAIL_PHONE), username);
    }

    public void enterPassword(String password) {
        sendKeys(byInput(Keyword.PASSWORD), password);
    }

    public void clickLogin() {
        click(byButton(Keyword.LOG_IN));
    }

    public void selectLanguage() {
        clickJS(LoginLocator.LANG_TOGGLE);
        if (LocaleManager.isEnglish()) {
            clickJS(LoginLocator.LANG_OPTION_EN);
        } else {
            clickJS(LoginLocator.LANG_OPTION_VI);
        }
    }

    public void login(String username, String password) {
        selectLanguage();
        enterUsername(username);
        enterPassword(password);
        takeScreenshot("Trước khi login");
        clickLogin();
        takeScreenshot("Sau khi login");
    }

    public boolean isLoginPageDisplayed() {
        return isExisted(byInput(Keyword.EMAIL_PHONE), 5);
    }

    public String getErrorMessage() {
        return getText(LoginLocator.ERROR_MSG);
    }
}
