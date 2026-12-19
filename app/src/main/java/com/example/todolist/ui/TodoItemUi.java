package com.example.todolist.ui;

import androidx.annotation.NonNull;

import com.example.todolist.data.Todo;
import com.example.todolist.util.DateUtils;

import java.time.LocalDate;

/**
 * 待办列表项的组合显示模型：待办 + 分类标签 + 截止日期文案。
 */
public class TodoItemUi {

    public final Todo todo;
    public final String categoryLabel;
    public final String categoryColor;
    public final String dueLabel;

    public TodoItemUi(Todo todo, String categoryLabel, String categoryColor, String dueLabel) {
        this.todo = todo;
        this.categoryLabel = categoryLabel;
        this.categoryColor = categoryColor;
        this.dueLabel = dueLabel;
    }

    public static TodoItemUi from(Todo todo, @NonNull String categoryLabel,
                                  @NonNull String categoryColor, LocalDate today) {
        return new TodoItemUi(todo, categoryLabel, categoryColor,
                DateUtils.dueDateLabel(todo.getDueDate(), today));
    }
}
