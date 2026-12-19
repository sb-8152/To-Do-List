package com.example.todolist.data;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * 一条待办事项。v1.2 起带有分类、截止日期和完成时间。
 */
@Entity(tableName = "todos", indices = {@Index(value = "user_id"), @Index(value = "category_id")})
public class Todo {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "user_id", defaultValue = "0")
    private long userId;

    @ColumnInfo(name = "category_id", defaultValue = "0")
    private long categoryId;

    @Nullable
    @ColumnInfo(name = "due_date")
    private String dueDate;

    @Nullable
    @ColumnInfo(name = "completed_at")
    private Long completedAt;

    @NonNull
    @ColumnInfo(name = "title")
    private String title;

    @ColumnInfo(name = "completed")
    private boolean completed;

    @ColumnInfo(name = "created_at")
    private long createdAt;

    /**
     * 新建待办：id 由 Room 生成，未完成，完成时间为空。
     */
    @Ignore
    public Todo(long userId, long categoryId, @NonNull String title, @Nullable String dueDate) {
        this(0L, userId, categoryId, dueDate, null, title, false,
                System.currentTimeMillis());
    }

    /**
     * 完整构造函数，供 Room 映射查询结果以及编辑场景使用。
     */
    public Todo(long id, long userId, long categoryId, @Nullable String dueDate,
                @Nullable Long completedAt, @NonNull String title, boolean completed,
                long createdAt) {
        this.id = id;
        this.userId = userId;
        this.categoryId = categoryId;
        this.dueDate = dueDate;
        this.completedAt = completedAt;
        this.title = title;
        this.completed = completed;
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(long categoryId) {
        this.categoryId = categoryId;
    }

    @Nullable
    public String getDueDate() {
        return dueDate;
    }

    public void setDueDate(@Nullable String dueDate) {
        this.dueDate = dueDate;
    }

    @Nullable
    public Long getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(@Nullable Long completedAt) {
        this.completedAt = completedAt;
    }

    @NonNull
    public String getTitle() {
        return title;
    }

    public void setTitle(@NonNull String title) {
        this.title = title;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}
