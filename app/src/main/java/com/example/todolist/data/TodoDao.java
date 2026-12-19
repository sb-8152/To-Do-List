package com.example.todolist.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

/**
 * 待办表的查询与增删改操作。所有方法都带 user_id 范围。
 */
@Dao
public interface TodoDao {

    @Query("SELECT * FROM todos WHERE user_id = :userId "
            + "ORDER BY completed ASC, created_at DESC, id DESC")
    LiveData<List<Todo>> observeAllForUser(long userId);

    @Query("SELECT * FROM todos WHERE id = :id AND user_id = :userId")
    LiveData<Todo> observeByIdForUser(long id, long userId);

    @Insert
    void insert(Todo todo);

    @Query("UPDATE todos SET title = :title, completed = :completed, "
            + "completed_at = :completedAt, category_id = :categoryId, due_date = :dueDate "
            + "WHERE id = :id AND user_id = :userId")
    void updateForUser(long id, long userId, String title, boolean completed,
                       Long completedAt, long categoryId, String dueDate);

    @Query("DELETE FROM todos WHERE id = :id AND user_id = :userId")
    void deleteForUser(long id, long userId);

    @Query("UPDATE todos SET user_id = :userId, category_id = :fallbackCategoryId "
            + "WHERE user_id = 0")
    void claimOrphanTodosForUser(long userId, long fallbackCategoryId);

    @Query("UPDATE todos SET category_id = :fallbackCategoryId "
            + "WHERE user_id = :userId AND category_id = :categoryId")
    void moveTodosToFallback(long userId, long categoryId, long fallbackCategoryId);
}
