package com.example.todolist.util;

import android.view.View;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * 在 edge-to-edge 模式下为根布局留出系统栏与输入法区域。
 * 根布局本身不应再设置 padding，否则会被覆盖。
 */
public final class WindowInsetsHelper {

    private WindowInsetsHelper() {
    }

    public static void applySystemBarsAndImePadding(View root) {
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, windowInsets) -> {
            Insets insets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
                            | WindowInsetsCompat.Type.ime());
            view.setPadding(insets.left, insets.top, insets.right, insets.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
        ViewCompat.requestApplyInsets(root);
    }
}
