package com.example.todolist.ui;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.todolist.data.Todo;
import com.example.todolist.data.TodoRepository;

import java.util.List;

/**
 * 向界面提供待办数据与业务动作，配置变化时保留实例。
 */
public class TodoViewModel extends AndroidViewModel {

    private final TodoRepository repository;

    public TodoViewModel(@NonNull Application application) {
        super(application);
        repository = TodoRepository.getInstance(application);
    }

    public LiveData<List<Todo>> getAllTodos() {
        return repository.observeAll();
    }

    public LiveData<Todo> getTodoById(long id) {
        return repository.observeById(id);
    }

    public void insert(String title) {
        repository.insert(new Todo(title));
    }

    /**
     * 切换完成状态时构造同 id 的新对象，保证 DiffUtil 能识别内容变化。
     */
    public void updateCompleted(Todo source, boolean completed) {
        Todo updated = new Todo(source.getId(), source.getTitle(),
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
