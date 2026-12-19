package com.example.todolist.util;

/**
 * 待办标题的统一校验规则，供新增页、详情页与单元测试共用。
 */
public final class TodoValidator {

    public static final int MAX_TITLE_LENGTH = 100;

    private TodoValidator() {
    }

    /**
     * 判断输入是否为空或只包含空白字符（含全角空格）。
     */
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
     * 规整标题：去掉首尾空白并校验长度。
     *
     * @return 校验通过时返回规整后的标题；为空或超长时返回 null。
     */
    public static String normalizeTitle(String raw) {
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
        String title = raw.substring(start, end);
        if (title.isEmpty() || title.length() > MAX_TITLE_LENGTH) {
            return null;
        }
        return title;
    }
}
