package test.utils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

public class DateTimeUtils {

    // ── Formatted now ─────────────────────────────────────────────────────────

    public static String now(String format) {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern(format));
    }

    public static String nowDefault() {
        return now("yyyyMMddHHmmss.SSS");
    }

    public static String nowUTC() {
        return ZonedDateTime.now(ZoneId.of("UTC"))
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'"));
    }

    // ── ISO / Timestamp ───────────────────────────────────────────────────────

    public static String isoTimestamp(int dayPlus) {
        return ZonedDateTime.now().plusDays(dayPlus)
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSXXX"));
    }

    public static String isoTimestamp() {
        return isoTimestamp(0);
    }

    public static String timestamp() {
        return String.valueOf(System.currentTimeMillis() / 1000);
    }

    // ── Date only ─────────────────────────────────────────────────────────────

    public static String today(String format) {
        return LocalDate.now().format(DateTimeFormatter.ofPattern(format));
    }

    public static String futureDate(int dayPlus) {
        return LocalDate.now().plusDays(dayPlus)
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }
}
