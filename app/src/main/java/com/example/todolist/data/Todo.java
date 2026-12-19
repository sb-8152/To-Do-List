package com.example.todolist.data;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * 一条待办事项，对应数据库中的 todos 表。
 * v1.1 起每条待办都属于一个账号。
 */
@Entity(tableName = "todos", indices = {@Index(value = "user_id")})
public class Todo {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "user_id", defaultValue = "0")
    private long userId;

    @NonNull
    @ColumnInfo(name = "title")
    private String title;

    @ColumnInfo(name = "completed")
    private boolean completed;

    @ColumnInfo(name = "created_at")
    private long createdAt;

    /**
     * 新建待办时使用：id 由 Room 生成，创建时间取当前时间。
     */
    @Ignore
    public Todo(long userId, @NonNull String title) {
        this(0L, userId, title, false, System.currentTimeMillis());
    }

    /**
     * 完整构造函数，供 Room 映射查询结果以及编辑场景使用。
     */
    public Todo(long id, long userId, @NonNull String title, boolean completed, long createdAt) {
        this.id = id;
        this.userId = userId;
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
