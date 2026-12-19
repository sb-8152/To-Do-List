package com.example.todolist.data;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * 用户自定义分类。每个账号有独立的分类集合。
 */
@Entity(tableName = "categories",
        indices = {@Index(value = {"user_id", "name"}, unique = true),
                @Index(value = "user_id")})
public class Category {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "user_id")
    private long userId;

    @NonNull
    @ColumnInfo(name = "name")
    private String name;

    @NonNull
    @ColumnInfo(name = "icon")
    private String icon;

    @NonNull
    @ColumnInfo(name = "color")
    private String color;

    @ColumnInfo(name = "sort_order")
    private int sortOrder;

    @ColumnInfo(name = "is_fallback")
    private boolean fallback;

    @ColumnInfo(name = "created_at")
    private long createdAt;

    @Ignore
    public Category(long userId, @NonNull String name, @NonNull String icon,
                    @NonNull String color, int sortOrder, boolean fallback) {
        this(0L, userId, name, icon, color, sortOrder, fallback, System.currentTimeMillis());
    }

    public Category(long id, long userId, @NonNull String name, @NonNull String icon,
                    @NonNull String color, int sortOrder, boolean fallback, long createdAt) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.icon = icon;
        this.color = color;
        this.sortOrder = sortOrder;
        this.fallback = fallback;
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
    public String getName() {
        return name;
    }

    public void setName(@NonNull String name) {
        this.name = name;
    }

    @NonNull
    public String getIcon() {
        return icon;
    }

    public void setIcon(@NonNull String icon) {
        this.icon = icon;
    }

    @NonNull
    public String getColor() {
        return color;
    }

    public void setColor(@NonNull String color) {
        this.color = color;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(int sortOrder) {
        this.sortOrder = sortOrder;
    }

    public boolean isFallback() {
        return fallback;
    }

    public void setFallback(boolean fallback) {
        this.fallback = fallback;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}
