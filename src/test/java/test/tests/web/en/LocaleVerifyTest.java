package test.tests.web.en;

import org.testng.Assert;
import org.testng.annotations.Test;
import test.base.BaseTest;
import test.locale.Keyword;
import test.locale.LocaleManager;

public class LocaleVerifyTest extends BaseTest {

    @Test
    public void verifyEnLocale() {
        Assert.assertEquals(LocaleManager.getCurrent(), LocaleManager.Lang.EN,
                "LocaleManager phải là EN khi test nằm trong package .en");

        Assert.assertEquals(LocaleManager.get(Keyword.LOG_IN), "Log in",
                "LOG_IN text sai khi locale = EN");

        Assert.assertEquals(LocaleManager.get(Keyword.CONFIRM), "Confirm",
                "CONFIRM text sai khi locale = EN");

        System.out.println("✓ Locale: " + LocaleManager.getCurrent());
        System.out.println("✓ LOG_IN  : " + LocaleManager.get(Keyword.LOG_IN));
        System.out.println("✓ CONFIRM : " + LocaleManager.get(Keyword.CONFIRM));
    }
}
