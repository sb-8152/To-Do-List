package com.example.todolist;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.inputmethod.EditorInfo;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.todolist.data.Category;
import com.example.todolist.data.Todo;
import com.example.todolist.databinding.ActivityDetailBinding;
import com.example.todolist.ui.TodoViewModel;
import com.example.todolist.util.DateUtils;
import com.example.todolist.util.TodoValidator;
import com.example.todolist.util.WindowInsetsHelper;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 详情页：按 id 展示待办，支持修改标题、分类、截止日期、完成状态与删除。
 */
public class DetailActivity extends AppCompatActivity {

    public static final String EXTRA_TODO_ID = "extra_todo_id";

    private static final String KEY_BOUND = "key_bound";
    private static final String KEY_CATEGORY_ID = "key_category_id";
    private static final String KEY_DUE_DATE = "key_due_date";

    private ActivityDetailBinding binding;
    private TodoViewModel viewModel;
    private Todo current;
    private final List<Category> categories = new ArrayList<>();
    private String dueDate;
    private long selectedCategoryId = -1L;
    private boolean bound;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        WindowInsetsHelper.applySystemBarsAndImePadding(binding.getRoot());

        long todoId = getIntent().getLongExtra(EXTRA_TODO_ID, -1L);
        if (todoId <= 0) {
            Toast.makeText(this, R.string.error_todo_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        bound = savedInstanceState != null
                && savedInstanceState.getBoolean(KEY_BOUND, false);
        if (savedInstanceState != null) {
            selectedCategoryId = savedInstanceState.getLong(KEY_CATEGORY_ID, -1L);
            dueDate = savedInstanceState.getString(KEY_DUE_DATE);
            if (dueDate != null) {
                binding.editDueDate.setText(dueDate);
            }
        }

        viewModel = new ViewModelProvider(this).get(TodoViewModel.class);

        binding.btnSave.setEnabled(false);
        binding.btnDelete.setEnabled(false);
        binding.spinnerCategory.setEnabled(false);
        binding.toolbar.setNavigationOnClickListener(
                v -> getOnBackPressedDispatcher().onBackPressed());
        binding.btnSave.setOnClickListener(v -> save());
        binding.btnDelete.setOnClickListener(v -> confirmDelete());
        binding.editDueDate.setOnClickListener(v -> openDatePicker());
        binding.inputDueDate.setOnClickListener(v -> openDatePicker());
        binding.btnClearDueDate.setOnClickListener(v -> {
            dueDate = null;
            binding.editDueDate.setText("");
        });

        binding.editTitle.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                save();
                return true;
            }
            return false;
        });
        binding.editTitle.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (binding.inputTitle.getError() != null) {
                    binding.inputTitle.setError(null);
                }
            }
        });

        viewModel.getCategories().observe(this, list -> {
            long preserveId = getSelectedCategoryId();
            categories.clear();
            if (list != null) {
                categories.addAll(list);
            }
            List<String> labels = new ArrayList<>();
            for (Category category : categories) {
                labels.add(category.getIcon() + " " + category.getName());
            }
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                    android.R.layout.simple_spinner_item, labels);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            binding.spinnerCategory.setAdapter(adapter);
            long target = preserveId > 0 ? preserveId : selectedCategoryId;
            if (target <= 0) {
                target = fallbackId();
            }
            selectCategory(target);
        });

        viewModel.getTodoById(todoId).observe(this, todo -> {
            if (todo == null) {
                if (!isFinishing()) {
                    Toast.makeText(this, R.string.error_todo_not_found,
                            Toast.LENGTH_SHORT).show();
                    finish();
                }
                return;
            }
            current = todo;
            binding.btnSave.setEnabled(true);
            binding.btnDelete.setEnabled(true);
            binding.spinnerCategory.setEnabled(true);

            if (!bound) {
                bound = true;
                binding.editTitle.setText(todo.getTitle());
                binding.switchCompleted.setChecked(todo.isCompleted());
                dueDate = todo.getDueDate();
                binding.editDueDate.setText(dueDate == null ? "" : dueDate);
                selectedCategoryId = todo.getCategoryId();
                selectCategory(selectedCategoryId);
            }
        });
    }

    private long getSelectedCategoryId() {
        int position = binding.spinnerCategory.getSelectedItemPosition();
        if (position >= 0 && position < categories.size()) {
            return categories.get(position).getId();
        }
        return selectedCategoryId;
    }

    private long fallbackId() {
        for (Category category : categories) {
            if (category.isFallback()) {
                return category.getId();
            }
        }
        return categories.isEmpty() ? -1L : categories.get(0).getId();
    }

    private void selectCategory(long categoryId) {
        if (categories.isEmpty()) {
            return;
        }
        int position = -1;
        for (int i = 0; i < categories.size(); i++) {
            if (categories.get(i).getId() == categoryId) {
                position = i;
                break;
            }
        }
        if (position < 0) {
            for (int i = 0; i < categories.size(); i++) {
                if (categories.get(i).isFallback()) {
                    position = i;
                    break;
                }
            }
        }
        if (position < 0) {
            position = 0;
        }
        binding.spinnerCategory.setSelection(position);
        selectedCategoryId = categories.get(position).getId();
    }

    private void openDatePicker() {
        MaterialDatePicker.Builder<Long> builder = MaterialDatePicker.Builder.datePicker()
                .setTitleText(getString(R.string.select_due_date));
        if (dueDate != null && !dueDate.isEmpty()) {
            try {
                builder.setSelection(DateUtils.toUtcMillis(LocalDate.parse(dueDate)));
            } catch (RuntimeException ignored) {
            }
        }
        MaterialDatePicker<Long> picker = builder.build();
        picker.addOnPositiveButtonClickListener(selection -> {
            LocalDate date = DateUtils.fromUtcMillis(selection);
            dueDate = date.toString();
            binding.editDueDate.setText(dueDate);
        });
        picker.show(getSupportFragmentManager(), "due_date_picker");
    }

    private void save() {
        if (current == null || isFinishing()) {
            return;
        }
        CharSequence raw = binding.editTitle.getText();
        String rawText = raw == null ? null : raw.toString();
        String title = TodoValidator.normalizeTitle(rawText);
        if (title == null) {
            binding.inputTitle.setError(
                    TodoValidator.isBlank(rawText)
                            ? getString(R.string.error_empty_title)
                            : getString(R.string.error_title_too_long,
                                    TodoValidator.MAX_TITLE_LENGTH));
            binding.editTitle.requestFocus();
            return;
        }
        binding.inputTitle.setError(null);

        if (categories.isEmpty()) {
            Toast.makeText(this, R.string.category_loading, Toast.LENGTH_SHORT).show();
            return;
        }
        int position = binding.spinnerCategory.getSelectedItemPosition();
        if (position < 0 || position >= categories.size()) {
            Toast.makeText(this, R.string.category_loading, Toast.LENGTH_SHORT).show();
            return;
        }
        long categoryId = categories.get(position).getId();
        String finalDueDate = null;
        if (dueDate != null && !dueDate.isEmpty()) {
            try {
                finalDueDate = LocalDate.parse(dueDate).toString();
            } catch (RuntimeException e) {
                Toast.makeText(this, R.string.error_due_date_invalid, Toast.LENGTH_SHORT).show();
                return;
            }
        }

        boolean completed = binding.switchCompleted.isChecked();
        Long completedAt;
        if (completed == current.isCompleted()) {
            completedAt = current.getCompletedAt();
        } else {
            completedAt = completed ? System.currentTimeMillis() : null;
        }
        Todo updated = new Todo(current.getId(), current.getUserId(), categoryId,
                finalDueDate, completedAt, title, completed, current.getCreatedAt());
        viewModel.updateTodo(updated);
        finish();
    }

    private void confirmDelete() {
        if (current == null) {
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_confirm_title)
                .setMessage(getString(R.string.delete_confirm_message,
                        current.getTitle()))
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    viewModel.deleteTodo(current);
                    finish();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(KEY_BOUND, bound);
        outState.putLong(KEY_CATEGORY_ID, getSelectedCategoryId());
        outState.putString(KEY_DUE_DATE, dueDate);
    }
}
