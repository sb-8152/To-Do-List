package com.example.todolist.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

/**
 * 待办表的查询与增删改操作。
 * 查询返回 LiveData，写操作是同步方法，必须由 Repository 放到后台线程执行。
 */
@Dao
public interface TodoDao {

    /**
     * 未完成在前；同一状态下新创建的在前，id 作为同一毫秒内的稳定次序。
     */
    @Query("SELECT * FROM todos ORDER BY completed ASC, created_at DESC, id DESC")
    LiveData<List<Todo>> observeAll();

    @Query("SELECT * FROM todos WHERE id = :id")
    LiveData<Todo> observeById(long id);

    @Insert
    void insert(Todo todo);

    @Update
    void update(Todo todo);

    @Delete
    void delete(Todo todo);
}
