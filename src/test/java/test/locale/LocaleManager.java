package test.locale;

public class LocaleManager {

    public enum Lang { EN, VI }

    private static final ThreadLocal<Lang> currentLang = new ThreadLocal<>();

    public static void init(String lang) {
        if ("en".equals(lang))       currentLang.set(Lang.EN);
        else if ("vi".equals(lang))  currentLang.set(Lang.VI);
        else throw new RuntimeException("Unknown lang: " + lang + " — dùng: en / vi");
        System.out.println("LocaleManager init: " + currentLang.get());
    }

    public static String get(Keyword keyword) {
        Lang lang = currentLang.get();
        if (lang == null) throw new RuntimeException("LocaleManager chưa init — gọi LocaleManager.init() trong @BeforeMethod");
        return lang == Lang.EN ? keyword.en() : keyword.vi();
    }

    public static Lang getCurrent() { return currentLang.get(); }

    public static boolean isEnglish() { return currentLang.get() == Lang.EN; }

    public static void remove() { currentLang.remove(); }
}
