package test.locators;

import org.openqa.selenium.By;

public class CommonLocator {

    // ── Loading ───────────────────────────────────────────────────────────────
    public static final By LOADING_SPINNER = By.xpath("");

    // ── Toast / Notification ──────────────────────────────────────────────────
    public static final By TOAST_SUCCESS   = By.xpath("");
    public static final By TOAST_ERROR     = By.xpath("");
    public static final By TOAST_MESSAGE   = By.xpath("");

    // ── Modal ─────────────────────────────────────────────────────────────────
    public static final By MODAL_CONTAINER = By.xpath("");
    public static final By MODAL_TITLE     = By.xpath("");
    public static final By MODAL_CONFIRM   = By.xpath("");
    public static final By MODAL_CANCEL    = By.xpath("");
    public static final By MODAL_CLOSE     = By.xpath("");
    public static final By MODAL_OVERLAY   = By.xpath("");

    // ── Header ────────────────────────────────────────────────────────────────
    public static final By HEADER_LOGO     = By.xpath("");
    public static final By HEADER_USERNAME = By.xpath("");
    public static final By HEADER_LOGOUT   = By.xpath("");

    // ── Navigation ────────────────────────────────────────────────────────────
    public static final By NAV_HOME        = By.xpath("");
    public static final By NAV_PROFILE     = By.xpath("");
}
