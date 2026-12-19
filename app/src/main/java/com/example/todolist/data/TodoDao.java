package com.example.todolist.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

/**
 * 待办表的查询与增删改操作。
 * 所有方法都带 user_id 范围，避免账号之间越权访问。
 */
@Dao
public interface TodoDao {

    /**
     * 未完成在前；同一状态下新创建的在前，id 作为同一毫秒内的稳定次序。
     */
    @Query("SELECT * FROM todos WHERE user_id = :userId "
            + "ORDER BY completed ASC, created_at DESC, id DESC")
    LiveData<List<Todo>> observeAllForUser(long userId);

    @Query("SELECT * FROM todos WHERE id = :id AND user_id = :userId")
    LiveData<Todo> observeByIdForUser(long id, long userId);

    @Insert
    void insert(Todo todo);

    @Query("UPDATE todos SET title = :title, completed = :completed "
            + "WHERE id = :id AND user_id = :userId")
    void updateForUser(long id, long userId, String title, boolean completed);

    @Query("DELETE FROM todos WHERE id = :id AND user_id = :userId")
    void deleteForUser(long id, long userId);

    /**
     * 把 v1 迁移后遗留的无主待办（user_id = 0）归属给首个注册账号。
     * 只在注册事务内调用。
     */
    @Query("UPDATE todos SET user_id = :userId WHERE user_id = 0")
    void claimOrphanTodosForUser(long userId);
}
