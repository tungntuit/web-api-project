package com.example.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigReader {

    private static final Properties props = new Properties();

    static {
        try (InputStream is = ConfigReader.class.getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (is == null) throw new RuntimeException("Không tìm thấy config.properties trong classpath");
            props.load(is);
        } catch (IOException e) {
            throw new RuntimeException("Lỗi đọc file config.properties", e);
        }
    }

    public static String get(String key) {
        // System property ưu tiên hơn file (hữu ích khi chạy qua Maven -Dkey=value)
        String value = System.getProperty(key, props.getProperty(key));
        if (value == null) throw new RuntimeException("Thiếu config key: " + key);
        return value.trim();
    }

    public static String get(String key, String defaultValue) {
        return System.getProperty(key, props.getProperty(key, defaultValue)).trim();
    }
}
