package com.example.todolist.util;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * 用户名与密码的统一校验规则。
 */
public final class AuthValidator {

    public static final int MIN_USERNAME_LENGTH = 2;
    public static final int MAX_USERNAME_LENGTH = 20;
    public static final int MIN_PASSWORD_LENGTH = 6;
    public static final int MAX_PASSWORD_LENGTH = 64;

    private static final Pattern USERNAME_PATTERN = Pattern.compile("[\\p{L}\\p{N}_]+");

    private AuthValidator() {
    }

    public static boolean isBlank(String raw) {
        if (raw == null) {
            return true;
        }
        for (int i = 0; i < raw.length(); i++) {
            if (!Character.isWhitespace(raw.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    /**
     * 去除首尾空白、校验格式并转小写；不合法返回 null。
     * 允许 Unicode 字母、数字（含汉字）与下划线。
     */
    public static String normalizeUsername(String raw) {
        if (raw == null) {
            return null;
        }
        int start = 0;
        int end = raw.length();
        while (start < end && Character.isWhitespace(raw.charAt(start))) {
            start++;
        }
        while (end > start && Character.isWhitespace(raw.charAt(end - 1))) {
            end--;
        }
        String trimmed = raw.substring(start, end);
        if (trimmed.length() < MIN_USERNAME_LENGTH || trimmed.length() > MAX_USERNAME_LENGTH) {
            return null;
        }
        if (!USERNAME_PATTERN.matcher(trimmed).matches()) {
            return null;
        }
        return trimmed.toLowerCase(Locale.ROOT);
    }

    public static boolean isValidPassword(String raw) {
        return raw != null
                && raw.length() >= MIN_PASSWORD_LENGTH
                && raw.length() <= MAX_PASSWORD_LENGTH;
    }

    public static boolean passwordsMatch(String password, String confirmPassword) {
        return password != null && password.equals(confirmPassword);
    }
}
