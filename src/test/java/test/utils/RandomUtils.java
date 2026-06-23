package test.utils;

import java.security.SecureRandom;
import java.util.Random;
import java.util.UUID;

public class RandomUtils {

    private static final String NUMBERS       = "0123456789";
    private static final String ALPHANUMERIC  = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    // ── UUID ──────────────────────────────────────────────────────────────────

    public static String uuid() {
        return UUID.randomUUID().toString();
    }

    // ── Numeric ───────────────────────────────────────────────────────────────

    public static String numbers(int length) {
        return random(NUMBERS, length);
    }

    public static String alphanumeric(int length) {
        return random(ALPHANUMERIC, length);
    }

    // ── Common data ───────────────────────────────────────────────────────────

    public static String phoneNumber() {
        return "09" + numbers(8);
    }

    public static String refNumber(String prefix, int length) {
        return prefix + numbers(length);
    }

    public static String stanId(String channel) {
        String prefix = (channel == null || channel.isEmpty()) ? "OCI" : channel;
        SecureRandom sr = new SecureRandom();
        StringBuilder sb = new StringBuilder(9);
        for (int i = 0; i < 9; i++) {
            sb.append(ALPHANUMERIC.charAt(sr.nextInt(ALPHANUMERIC.length())));
        }
        return prefix + sb;
    }

    // ── Internal ──────────────────────────────────────────────────────────────

    private static String random(String chars, int length) {
        Random rand = new Random();
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(rand.nextInt(chars.length())));
        }
        return sb.toString();
    }
}
