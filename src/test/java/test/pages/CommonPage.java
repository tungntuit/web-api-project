package test.pages;

import test.base.BasePage;
import test.constants.AppConstants;
import test.locators.CommonLocator;

public class CommonPage extends BasePage {

    public void waitForLoadingDone() {
        waitForInvisible(CommonLocator.LOADING_SPINNER, AppConstants.WAIT_LONG);
    }

    public String getToastMessage() {
        return getText(CommonLocator.TOAST_MESSAGE);
    }

    public void dismissModalIfShown() {
        clickIfExisted(CommonLocator.MODAL_OVERLAY, AppConstants.WAIT_SHORT);
    }
}
