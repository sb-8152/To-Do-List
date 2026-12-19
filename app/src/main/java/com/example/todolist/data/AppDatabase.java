package com.example.todolist.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

/**
 * 应用唯一的 Room 数据库实例。
 * version 2 增加账号；version 3 增加分类、截止日期和完成时间。
 */
@Database(entities = {Todo.class, User.class, Category.class}, version = 3, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static final String DATABASE_NAME = "todo.db";

    private static volatile AppDatabase instance;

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

    /**
     * v1.1 -> v1.2：新增 categories 表、待办分类/截止日期/完成时间；
     * 为已有用户创建默认分类并把旧待办归入兜底分类；已完成待办回填完成时间。
     */
    public static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("CREATE TABLE IF NOT EXISTS `categories` ("
                    + "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, "
                    + "`user_id` INTEGER NOT NULL, "
                    + "`name` TEXT NOT NULL, "
                    + "`icon` TEXT NOT NULL, "
                    + "`color` TEXT NOT NULL, "
                    + "`sort_order` INTEGER NOT NULL, "
                    + "`is_fallback` INTEGER NOT NULL, "
                    + "`created_at` INTEGER NOT NULL)");
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_categories_user_id_name` "
                    + "ON `categories` (`user_id`, `name`)");
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_categories_user_id` "
                    + "ON `categories` (`user_id`)");
            db.execSQL("ALTER TABLE `todos` ADD COLUMN `category_id` INTEGER NOT NULL DEFAULT 0");
            db.execSQL("ALTER TABLE `todos` ADD COLUMN `due_date` TEXT");
            db.execSQL("ALTER TABLE `todos` ADD COLUMN `completed_at` INTEGER");
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_todos_category_id` "
                    + "ON `todos` (`category_id`)");
            db.execSQL("UPDATE `todos` SET `completed_at` = `created_at` WHERE `completed` = 1");

            // 为已有账号创建默认分类，并把其旧待办归入兜底分类。
            Cursor users = db.query("SELECT id FROM users");
            try {
                while (users.moveToNext()) {
                    long userId = users.getLong(0);
                    long now = System.currentTimeMillis();
                    for (CategoryDefaults.Template template : CategoryDefaults.all()) {
                        ContentValues values = new ContentValues();
                        values.put("user_id", userId);
                        values.put("name", template.name);
                        values.put("icon", template.icon);
                        values.put("color", template.color);
                        values.put("sort_order", template.sortOrder);
                        values.put("is_fallback", template.fallback ? 1 : 0);
                        values.put("created_at", now);
                        db.insert("categories", SQLiteDatabase.CONFLICT_ABORT, values);
                    }
                    long fallbackId = -1;
                    Cursor fallback = db.query(
                            "SELECT id FROM categories WHERE user_id = ? AND is_fallback = 1 LIMIT 1",
                            new Object[]{userId});
                    try {
                        if (fallback.moveToFirst()) {
                            fallbackId = fallback.getLong(0);
                        }
                    } finally {
                        fallback.close();
                    }
                    if (fallbackId > 0) {
                        db.execSQL("UPDATE `todos` SET `category_id` = ? WHERE `user_id` = ?",
                                new Object[]{fallbackId, userId});
                    }
                }
            } finally {
                users.close();
            }
        }
    };

    public abstract TodoDao todoDao();

    public abstract UserDao userDao();

    public abstract CategoryDao categoryDao();

    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    DATABASE_NAME)
                            .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                            .build();
                }
            }
        }
        return instance;
    }
}
