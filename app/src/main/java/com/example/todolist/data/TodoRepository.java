package com.example.todolist.data;

import android.content.Context;
import android.util.Log;

import androidx.lifecycle.LiveData;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 界面访问待办数据的唯一入口，负责把写操作切到后台线程串行执行。
 * 所有查询与写入都以 userId 作为范围。
 */
public class TodoRepository {

    private static final String TAG = "TodoRepository";

    private static volatile TodoRepository instance;

    private final TodoDao todoDao;
    private final ExecutorService databaseExecutor = Executors.newSingleThreadExecutor();

    private TodoRepository(TodoDao todoDao) {
        this.todoDao = todoDao;
    }

    public static TodoRepository getInstance(Context context) {
        if (instance == null) {
            synchronized (TodoRepository.class) {
                if (instance == null) {
                    instance = new TodoRepository(
                            AppDatabase.getInstance(context).todoDao());
                }
            }
        }
        return instance;
    }

    public LiveData<List<Todo>> observeAll(long userId) {
        return todoDao.observeAllForUser(userId);
    }

    public LiveData<Todo> observeById(long todoId, long userId) {
        return todoDao.observeByIdForUser(todoId, userId);
    }

    public void insert(Todo todo) {
        execute(() -> todoDao.insert(todo));
    }

    public void update(Todo todo) {
        execute(() -> todoDao.updateForUser(
                todo.getId(), todo.getUserId(), todo.getTitle(), todo.isCompleted(),
                todo.getCompletedAt(), todo.getCategoryId(), todo.getDueDate()));
    }

    public void delete(Todo todo) {
        execute(() -> todoDao.deleteForUser(todo.getId(), todo.getUserId()));
    }

    /**
     * 所有写操作进入同一个线程，按提交顺序执行。
     */
    private void execute(Runnable task) {
        databaseExecutor.execute(() -> {
            try {
                task.run();
            } catch (RuntimeException e) {
                Log.e(TAG, "数据库写操作失败", e);
            }
        });
    }
}
