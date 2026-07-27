package test.locators;

import org.openqa.selenium.By;

public class LoginLocator {

    // ── Language selector ─────────────────────────────────────────────────────
    public static final By LANG_TOGGLE    = By.xpath(
            "//flt-semantics[@role='button'][normalize-space(.)='Tiếng Việt' or normalize-space(.)='English']");
    public static final By LANG_OPTION_VI = By.xpath(
            "//flt-semantics[@flt-semantics-identifier='option_0']");
    public static final By LANG_OPTION_EN = By.xpath(
            "//flt-semantics[@flt-semantics-identifier='option_1']");

    // ── Message ───────────────────────────────────────────────────────────────
    public static final By ERROR_MSG = By.xpath("");
}
