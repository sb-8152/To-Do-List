package com.example.todolist.ui;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.todolist.data.SessionManager;
import com.example.todolist.data.Todo;
import com.example.todolist.data.TodoRepository;

import java.util.List;

/**
 * 向界面提供当前登录用户的待办数据与业务动作，配置变化时保留实例。
 */
public class TodoViewModel extends AndroidViewModel {

    private final TodoRepository repository;
    private final long userId;

    public TodoViewModel(@NonNull Application application) {
        super(application);
        repository = TodoRepository.getInstance(application);
        userId = SessionManager.getInstance(application).getUserId();
    }

    public LiveData<List<Todo>> getAllTodos() {
        return repository.observeAll(userId);
    }

    public LiveData<Todo> getTodoById(long id) {
        return repository.observeById(id, userId);
    }

    public void insert(String title) {
        repository.insert(new Todo(userId, title));
    }

    /**
     * 切换完成状态时构造同 id 的新对象，保证 DiffUtil 能识别内容变化。
     */
    public void updateCompleted(Todo source, boolean completed) {
        Todo updated = new Todo(source.getId(), source.getUserId(), source.getTitle(),
                completed, source.getCreatedAt());
        repository.update(updated);
    }

    public void updateTodo(Todo updated) {
        repository.update(updated);
    }

    public void deleteTodo(Todo todo) {
        repository.delete(todo);
    }
}
