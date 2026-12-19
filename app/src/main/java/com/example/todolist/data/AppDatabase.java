package com.example.todolist.data;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

/**
 * 应用唯一的 Room 数据库实例。
 * version 2 增加 users 表，并为 todos 增加 user_id 字段。
 */
@Database(entities = {Todo.class, User.class}, version = 2, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static final String DATABASE_NAME = "todo.db";

    private static volatile AppDatabase instance;

    /**
     * v1.0 -> v1.1：新增用户表、待办归属字段与索引。
     * 旧待办暂时归属 user_id = 0，首个注册账号会在注册事务中认领。
     */
    public static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("CREATE TABLE IF NOT EXISTS `users` ("
                    + "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, "
                    + "`username` TEXT NOT NULL, "
                    + "`password_hash` TEXT NOT NULL, "
                    + "`salt` TEXT NOT NULL, "
                    + "`created_at` INTEGER NOT NULL)");
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_users_username` "
                    + "ON `users` (`username`)");
            db.execSQL("ALTER TABLE `todos` ADD COLUMN `user_id` INTEGER NOT NULL DEFAULT 0");
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_todos_user_id` "
                    + "ON `todos` (`user_id`)");
        }
    };

    public abstract TodoDao todoDao();

    public abstract UserDao userDao();

    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    DATABASE_NAME)
                            .addMigrations(MIGRATION_1_2)
                            .build();
                }
            }
        }
        return instance;
    }
}
