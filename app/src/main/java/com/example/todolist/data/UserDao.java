package com.example.todolist.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

/**
 * users 表的查询与插入。同步方法必须由 AuthRepository 放到后台线程执行。
 */
@Dao
public interface UserDao {

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    User findByUsername(String username);

    @Insert(onConflict = OnConflictStrategy.ABORT)
    long insert(User user);
}
