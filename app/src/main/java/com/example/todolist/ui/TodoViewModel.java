package com.example.todolist.ui;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.todolist.data.Category;
import com.example.todolist.data.CategoryRepository;
import com.example.todolist.data.SessionManager;
import com.example.todolist.data.Todo;
import com.example.todolist.data.TodoRepository;
import com.example.todolist.util.TodoInsights;

import java.util.List;

/**
 * 当前登录用户的共享状态：待办、分类、筛选条件。
 * 列表页五个 Fragment 通过 Activity 作用域共享同一个实例。
 */
public class TodoViewModel extends AndroidViewModel {

    private final TodoRepository repository;
    private final CategoryRepository categoryRepository;
    private final long userId;

    private TodoInsights.ListFilter listFilter = TodoInsights.ListFilter.ALL;
    private Long filterCategoryId;
    private String searchQuery = "";
    private TodoInsights.TimelineRange timelineRange = TodoInsights.TimelineRange.LAST_7_DAYS;
    private Long timelineCategoryId;

    public TodoViewModel(@NonNull Application application) {
        super(application);
        repository = TodoRepository.getInstance(application);
        categoryRepository = CategoryRepository.getInstance(application);
        userId = SessionManager.getInstance(application).getUserId();
    }

    public long getUserId() {
        return userId;
    }

    public LiveData<List<Todo>> getAllTodos() {
        return repository.observeAll(userId);
    }

    public LiveData<Todo> getTodoById(long id) {
        return repository.observeById(id, userId);
    }

    public LiveData<List<Category>> getCategories() {
        return categoryRepository.observeAll(userId);
    }

    public void insert(String title, long categoryId, String dueDate) {
        repository.insert(new Todo(userId, categoryId, title, dueDate));
    }

    /**
     * 勾选完成时写入当前时间；取消完成时清空完成时间。
     */
    public void updateCompleted(Todo source, boolean completed) {
        if (source.isCompleted() == completed) {
            return;
        }
        Long completedAt = completed ? System.currentTimeMillis() : null;
        Todo updated = new Todo(source.getId(), source.getUserId(), source.getCategoryId(),
                source.getDueDate(), completedAt, source.getTitle(), completed,
                source.getCreatedAt());
        repository.update(updated);
    }

    public void updateTodo(Todo updated) {
        repository.update(updated);
    }

    public void deleteTodo(Todo todo) {
        repository.delete(todo);
    }

    // ---------- 分类 ----------

    public void addCategory(String name, String icon, String color) {
        categoryRepository.add(userId, name, icon, color);
    }

    public void updateCategory(long categoryId, String name, String icon, String color) {
        categoryRepository.update(userId, categoryId, name, icon, color);
    }

    public void deleteCategory(long categoryId) {
        categoryRepository.delete(userId, categoryId);
    }

    // ---------- 筛选状态 ----------

    public TodoInsights.ListFilter getListFilter() {
        return listFilter;
    }

    public void setListFilter(TodoInsights.ListFilter listFilter) {
        this.listFilter = listFilter;
    }

    public Long getFilterCategoryId() {
        return filterCategoryId;
    }

    public void setFilterCategoryId(Long filterCategoryId) {
        this.filterCategoryId = filterCategoryId;
    }

    public String getSearchQuery() {
        return searchQuery;
    }

    public void setSearchQuery(String searchQuery) {
        this.searchQuery = searchQuery == null ? "" : searchQuery;
    }

    public TodoInsights.TimelineRange getTimelineRange() {
        return timelineRange;
    }

    public void setTimelineRange(TodoInsights.TimelineRange timelineRange) {
        this.timelineRange = timelineRange;
    }

    public Long getTimelineCategoryId() {
        return timelineCategoryId;
    }

    public void setTimelineCategoryId(Long timelineCategoryId) {
        this.timelineCategoryId = timelineCategoryId;
    }
}
