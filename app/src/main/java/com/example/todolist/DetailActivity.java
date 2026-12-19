package com.example.todolist;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.inputmethod.EditorInfo;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.todolist.data.Todo;
import com.example.todolist.databinding.ActivityDetailBinding;
import com.example.todolist.ui.TodoViewModel;
import com.example.todolist.util.TodoValidator;
import com.example.todolist.util.WindowInsetsHelper;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * 详情页：按 id 展示待办，支持修改标题/完成状态与删除。
 */
public class DetailActivity extends AppCompatActivity {

    public static final String EXTRA_TODO_ID = "extra_todo_id";

    private static final String KEY_BOUND = "key_bound";

    private ActivityDetailBinding binding;
    private TodoViewModel viewModel;
    private Todo current;

    /**
     * 输入框是否已经用数据库数据填充过；用于避免旋转后覆盖用户未保存的编辑。
     */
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

        viewModel = new ViewModelProvider(this).get(TodoViewModel.class);

        binding.btnSave.setEnabled(false);
        binding.btnDelete.setEnabled(false);
        binding.toolbar.setNavigationOnClickListener(
                v -> getOnBackPressedDispatcher().onBackPressed());
        binding.btnSave.setOnClickListener(v -> save());
        binding.btnDelete.setOnClickListener(v -> confirmDelete());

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

            if (!bound) {
                bound = true;
                binding.editTitle.setText(todo.getTitle());
                binding.switchCompleted.setChecked(todo.isCompleted());
            }
        });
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

        Todo updated = new Todo(current.getId(), current.getUserId(), title,
                binding.switchCompleted.isChecked(), current.getCreatedAt());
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
    }
}
