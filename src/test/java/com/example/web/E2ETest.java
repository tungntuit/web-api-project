package com.example.web;

import com.example.base.BaseWebTest;
import com.example.base.RetryAnalyzer;
import com.example.config.ConfigReader;
import com.example.pages.CartPage;
import com.example.pages.CheckoutPage;
import com.example.pages.InventoryPage;
import com.example.pages.LoginPage;
import io.qameta.allure.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("Web Automation – Swag Labs (saucedemo.com)")
@Feature("Luồng mua hàng / Shopping Flow")
public class E2ETest extends BaseWebTest {

    private static final Logger log = LogManager.getLogger(E2ETest.class);

    @Test(retryAnalyzer = RetryAnalyzer.class)
    @Story("Người dùng đăng nhập và hoàn tất đơn hàng")
    @Description("""
            ═══════════════════════════════════════════
            [TIẾNG VIỆT] Mô tả kịch bản kiểm thử
            ═══════════════════════════════════════════
            Mục tiêu : Xác nhận luồng mua hàng cơ bản hoạt động đúng
            Dữ liệu  : username = standard_user | password = secret_sauce

            Bước 1 : Mở trình duyệt, truy cập https://www.saucedemo.com
            Bước 2 : Nhập tên đăng nhập và mật khẩu hợp lệ → nhấn LOGIN
            Bước 3 : Xác nhận trang "Products" hiển thị sau khi đăng nhập
            Bước 4 : Thêm sản phẩm "Sauce Labs Backpack" vào giỏ hàng
            Bước 5 : Xác nhận badge giỏ hàng hiển thị số "1"
            Bước 6 : Mở giỏ hàng → xác nhận có 1 sản phẩm
            Bước 7 : Nhấn Checkout → điền thông tin giao hàng → Continue
            Bước 8 : Nhấn Finish để hoàn tất đơn hàng
            Bước 9 : Xác nhận thông báo thành công
            Bước 10: Logout khỏi hệ thống
            Kết quả : Hiển thị "Thank you for your order!" → Logout thành công

            ═══════════════════════════════════════════
            [ENGLISH] Test Case Description
            ═══════════════════════════════════════════
            Goal     : Verify the basic purchase flow works correctly
            Data     : username = standard_user | password = secret_sauce

            Step 1 : Open browser, navigate to https://www.saucedemo.com
            Step 2 : Enter valid credentials → click LOGIN
            Step 3 : Verify "Products" page is displayed after login
            Step 4 : Add "Sauce Labs Backpack" to cart
            Step 5 : Verify cart badge shows "1"
            Step 6 : Open cart → verify 1 item in cart
            Step 7 : Click Checkout → fill shipping info → Continue
            Step 8 : Click Finish to complete the order
            Step 9 : Verify success message is displayed
            Step 10: Logout from the system
            Expected: Display "Thank you for your order!" → Logout success
            """)
    @Severity(SeverityLevel.BLOCKER)
    @Link(name = "Swag Labs", url = "https://www.saucedemo.com")
    public void testHappyCaseE2E() {
        log.info("╔══════════════════════════════════════╗");
        log.info("║  BẮT ĐẦU: Happy Case E2E             ║");
        log.info("╚══════════════════════════════════════╝");

        String url      = ConfigReader.get("web.url");
        String username = ConfigReader.get("web.username");
        String password = ConfigReader.get("web.password");

        // ── Bước 1 & 2: Đăng nhập ───────────────────────────────────────────
        InventoryPage inventoryPage = new LoginPage(getDriver())
                .open(url)
                .enterUsername(username)
                .enterPassword(password)
                .clickLogin();

        // ── Bước 3: Verify trang Products ───────────────────────────────────
        Assert.assertTrue(inventoryPage.isLoaded(),
                "[FAIL] Trang Products không hiển thị sau khi đăng nhập");
        screenshot("Đăng nhập thành công – Trang Products");

        // ── Bước 4 & 5: Thêm giỏ hàng ───────────────────────────────────────
        inventoryPage.addBackpackToCart();
        Assert.assertEquals(inventoryPage.getCartBadgeText(), "1",
                "[FAIL] Badge giỏ hàng phải là '1' sau khi thêm 1 sản phẩm");
        screenshot("Thêm sản phẩm vào giỏ hàng thành công");

        // ── Bước 6: Mở giỏ hàng ─────────────────────────────────────────────
        CartPage cartPage = inventoryPage.openCart();
        Assert.assertTrue(cartPage.isLoaded(),
                "[FAIL] Trang Cart không hiển thị");
        Assert.assertEquals(cartPage.getItemCount(), 1,
                "[FAIL] Giỏ hàng phải có đúng 1 sản phẩm");
        screenshot("Giỏ hàng có 1 sản phẩm");

        // ── Bước 7 & 8: Thanh toán ──────────────────────────────────────────
        CheckoutPage checkoutPage = cartPage.clickCheckout()
                .fillShippingInfo("Nguyen", "Van A", "70000")
                .clickContinue()
                .clickFinish();

        // ── Bước 9: Verify thành công ────────────────────────────────────────
        String successMsg = checkoutPage.getSuccessMessage();
        Assert.assertEquals(successMsg, "Thank you for your order!",
                "[FAIL] Thông báo thành công không đúng. Actual: " + successMsg);
        screenshot("Đặt hàng thành công – Thank you for your order!");

        // ── Bước 10: Logout ──────────────────────────────────────────────────
        logout();
        screenshot("Logout thành công – Quay về trang đăng nhập");

        log.info("╔══════════════════════════════════════╗");
        log.info("║  THÀNH CÔNG ✓  Happy Case E2E        ║");
        log.info("╚══════════════════════════════════════╝");
    }
}
