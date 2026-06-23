package test.tests.web.vi;

import org.testng.Assert;
import org.testng.annotations.Test;
import test.base.BaseTest;
import test.locale.Keyword;
import test.locale.LocaleManager;

public class LocaleVerifyTest extends BaseTest {

    @Test
    public void verifyViLocale() {
        Assert.assertEquals(LocaleManager.getCurrent(), LocaleManager.Lang.VI,
                "LocaleManager phải là VI khi test nằm trong package .vi");

        Assert.assertEquals(LocaleManager.get(Keyword.LOG_IN), "Đăng nhập",
                "LOG_IN text sai khi locale = VI");

        Assert.assertEquals(LocaleManager.get(Keyword.CONFIRM), "Xác nhận",
                "CONFIRM text sai khi locale = VI");

        System.out.println("✓ Locale: " + LocaleManager.getCurrent());
        System.out.println("✓ LOG_IN  : " + LocaleManager.get(Keyword.LOG_IN));
        System.out.println("✓ CONFIRM : " + LocaleManager.get(Keyword.CONFIRM));
    }
}
