package com.example.todolist.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

/**
 * 分类表的查询与增删改。所有查询都带 user_id 范围。
 */
@Dao
public interface CategoryDao {

    @Query("SELECT * FROM categories WHERE user_id = :userId "
            + "ORDER BY sort_order ASC, id ASC")
    LiveData<List<Category>> observeAllForUser(long userId);

    @Query("SELECT * FROM categories WHERE id = :id AND user_id = :userId LIMIT 1")
    Category findByIdForUser(long id, long userId);

    @Query("SELECT * FROM categories WHERE user_id = :userId AND is_fallback = 1 LIMIT 1")
    Category findFallbackForUser(long userId);

    @Query("SELECT * FROM categories WHERE user_id = :userId AND name = :name LIMIT 1")
    Category findByNameForUser(long userId, String name);

    @Query("SELECT COALESCE(MAX(sort_order), -1) FROM categories WHERE user_id = :userId")
    int maxSortOrderForUser(long userId);

    @Insert
    long insert(Category category);

    @Query("UPDATE categories SET name = :name, icon = :icon, color = :color "
            + "WHERE id = :id AND user_id = :userId")
    void updateForUser(long id, long userId, String name, String icon, String color);

    @Query("DELETE FROM categories WHERE id = :id AND user_id = :userId")
    void deleteForUser(long id, long userId);
}
