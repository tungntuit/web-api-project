package test.locale;

public enum Keyword {

    // ── Button ────────────────────────────────────────────────────────────────────
    CONTINUE            ("Continue",            "Tiếp tục"),
    NEXT                ("Next",                "Tiếp theo"),
    CLOSE               ("Close",               "Đóng"),
    CONFIRM             ("Confirm",             "Xác nhận"),
    AGREE               ("Agree",               "Đồng ý"),
    BACK                ("Back",                "Quay lại"),
    SAVE                ("Save",                "Lưu"),
    LOG_IN              ("Sign in",             "Đăng nhập"),
    EMAIL_PHONE         ("Email address/Mobile number", "Email / Số Điện Thoại"),
    PASSWORD            ("Enter Password",      "Mật khẩu"),
    SIGN_OUT            ("Sign out",            "Đăng xuất"),
    OK                  ("OK",                  "OK"),
    CANCEL              ("Cancel",              "Hủy"),
    SEARCH              ("Search",              "Tìm kiếm"),
    SUBMIT              ("Submit",              "Gửi"),

    // ── Navigation ────────────────────────────────────────────────────────────────
    HOME                ("Home",                "Trang chủ"),
    BACK_TO_HOME        ("Back to Home",        "Quay lại trang chủ"),

    // ── Message / Alert ───────────────────────────────────────────────────────────
    SUCCESS             ("Successful",          "Thành công"),
    ERROR               ("Error",               "Lỗi"),
    ;

    private final String en;
    private final String vi;

    Keyword(String en, String vi) {
        this.en = en;
        this.vi = vi;
    }

    public String en() { return en; }
    public String vi() { return vi; }
}
