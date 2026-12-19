package com.example.todolist.data;

import android.content.Context;
import android.util.Log;

import androidx.lifecycle.LiveData;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 分类读写。删除分类时在事务中把待办迁移到兜底分类。
 */
public class CategoryRepository {

    private static final String TAG = "CategoryRepository";

    private static volatile CategoryRepository instance;

    private final AppDatabase database;
    private final CategoryDao categoryDao;
    private final TodoDao todoDao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private CategoryRepository(AppDatabase database) {
        this.database = database;
        this.categoryDao = database.categoryDao();
        this.todoDao = database.todoDao();
    }

    public static CategoryRepository getInstance(Context context) {
        if (instance == null) {
            synchronized (CategoryRepository.class) {
                if (instance == null) {
                    instance = new CategoryRepository(AppDatabase.getInstance(context));
                }
            }
        }
        return instance;
    }

    public LiveData<List<Category>> observeAll(long userId) {
        return categoryDao.observeAllForUser(userId);
    }

    public void add(long userId, String name, String icon, String color) {
        executor.execute(() -> {
            try {
                int nextSortOrder = categoryDao.maxSortOrderForUser(userId) + 1;
                categoryDao.insert(new Category(userId, name, icon, color, nextSortOrder, false));
            } catch (RuntimeException e) {
                Log.e(TAG, "添加分类失败", e);
            }
        });
    }

    public void update(long userId, long categoryId, String name, String icon, String color) {
        executor.execute(() -> {
            try {
                categoryDao.updateForUser(categoryId, userId, name, icon, color);
            } catch (RuntimeException e) {
                Log.e(TAG, "更新分类失败", e);
            }
        });
    }

    public void delete(long userId, long categoryId) {
        executor.execute(() -> {
            try {
                database.runInTransaction(() -> {
                    Category category = categoryDao.findByIdForUser(categoryId, userId);
                    if (category == null || category.isFallback()) {
                        return;
                    }
                    Category fallback = categoryDao.findFallbackForUser(userId);
                    if (fallback == null) {
                        return;
                    }
                    todoDao.moveTodosToFallback(userId, categoryId, fallback.getId());
                    categoryDao.deleteForUser(categoryId, userId);
                });
            } catch (RuntimeException e) {
                Log.e(TAG, "删除分类失败", e);
            }
        });
    }
}
