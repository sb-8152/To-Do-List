package com.example.todolist;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.todolist.data.Category;
import com.example.todolist.databinding.ActivityAddTodoBinding;
import com.example.todolist.ui.TodoViewModel;
import com.example.todolist.util.DateUtils;
import com.example.todolist.util.TodoValidator;
import com.example.todolist.util.WindowInsetsHelper;
import com.google.android.material.datepicker.MaterialDatePicker;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 新增页：收集标题、分类和截止日期，通过 Intent 把结果返回给待办页。
 */
public class AddTodoActivity extends AppCompatActivity {

    public static final String EXTRA_TITLE = "extra_title";
    public static final String EXTRA_CATEGORY_ID = "extra_category_id";
    public static final String EXTRA_DUE_DATE = "extra_due_date";
    public static final String EXTRA_PRESELECTED_CATEGORY_ID = "extra_preselected_category_id";

    private ActivityAddTodoBinding binding;
    private TodoViewModel viewModel;
    private final List<Category> categories = new ArrayList<>();
    private String dueDate;
    private long desiredCategoryId = -1L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityAddTodoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        WindowInsetsHelper.applySystemBarsAndImePadding(binding.getRoot());

        dueDate = savedInstanceState == null ? null : savedInstanceState.getString("due_date");
        desiredCategoryId = getIntent().getLongExtra(EXTRA_PRESELECTED_CATEGORY_ID, -1L);
        if (savedInstanceState != null) {
            desiredCategoryId = savedInstanceState.getLong("category_id", desiredCategoryId);
        }
        if (dueDate != null) {
            binding.editDueDate.setText(dueDate);
        }

        viewModel = new ViewModelProvider(this).get(TodoViewModel.class);

        binding.toolbar.setNavigationOnClickListener(
                v -> getOnBackPressedDispatcher().onBackPressed());
        binding.btnCancel.setOnClickListener(v -> finish());
        binding.btnSave.setOnClickListener(v -> save());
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
            long preserveId = selectedCategoryId();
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
            long target = preserveId > 0 ? preserveId : desiredCategoryId;
            if (target <= 0) {
                target = fallbackId();
            }
            selectCategory(target);
        });

        binding.editTitle.requestFocus();
    }

    private long selectedCategoryId() {
        int position = binding.spinnerCategory.getSelectedItemPosition();
        if (position >= 0 && position < categories.size()) {
            return categories.get(position).getId();
        }
        return -1L;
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
        desiredCategoryId = categories.get(position).getId();
    }

    private void openDatePicker() {
        MaterialDatePicker.Builder<Long> builder = MaterialDatePicker.Builder.datePicker()
                .setTitleText(getString(R.string.select_due_date));
        if (dueDate != null && !dueDate.isEmpty()) {
            try {
                builder.setSelection(DateUtils.toUtcMillis(LocalDate.parse(dueDate)));
            } catch (RuntimeException ignored) {
                // 无效的旧数据按未选择处理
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
        if (isFinishing()) {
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
                binding.editDueDate.setError(getString(R.string.error_due_date_invalid));
                return;
            }
        }

        Intent data = new Intent();
        data.putExtra(EXTRA_TITLE, title);
        data.putExtra(EXTRA_CATEGORY_ID, categoryId);
        if (finalDueDate != null) {
            data.putExtra(EXTRA_DUE_DATE, finalDueDate);
        }
        setResult(RESULT_OK, data);
        finish();
    }

    @Override
    protected void onSaveInstanceState(@androidx.annotation.NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("due_date", dueDate);
        long selected = selectedCategoryId();
        outState.putLong("category_id", selected > 0 ? selected : desiredCategoryId);
    }
}
