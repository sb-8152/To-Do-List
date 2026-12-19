package com.example.todolist.data;

import java.util.ArrayList;
import java.util.List;

/**
 * 默认分类模板。注册事务与 v2→v3 迁移共用。
 */
public final class CategoryDefaults {

    public static final class Template {
        public final String name;
        public final String icon;
        public final String color;
        public final int sortOrder;
        public final boolean fallback;

        Template(String name, String icon, String color, int sortOrder, boolean fallback) {
            this.name = name;
            this.icon = icon;
            this.color = color;
            this.sortOrder = sortOrder;
            this.fallback = fallback;
        }
    }

    private CategoryDefaults() {
    }

    public static List<Template> all() {
        List<Template> list = new ArrayList<>();
        list.add(new Template("工作", "💼", "#6C5CE7", 0, false));
        list.add(new Template("生活", "🏠", "#2FAF8F", 1, false));
        list.add(new Template("学习", "📚", "#F2B705", 2, false));
        list.add(new Template("健康", "💪", "#F25C54", 3, false));
        list.add(new Template("其他", "📌", "#8E8E93", 4, true));
        return list;
    }
}
