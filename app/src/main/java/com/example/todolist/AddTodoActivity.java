package com.example.todolist;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.inputmethod.EditorInfo;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.todolist.databinding.ActivityAddTodoBinding;
import com.example.todolist.util.TodoValidator;
import com.example.todolist.util.WindowInsetsHelper;

/**
 * 新增页：收集并校验标题，通过 Intent 把结果返回给 MainActivity。
 */
public class AddTodoActivity extends AppCompatActivity {

    public static final String EXTRA_TITLE = "extra_title";

    private ActivityAddTodoBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityAddTodoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        WindowInsetsHelper.applySystemBarsAndImePadding(binding.getRoot());

        binding.toolbar.setNavigationOnClickListener(
                v -> getOnBackPressedDispatcher().onBackPressed());
        binding.btnCancel.setOnClickListener(v -> finish());
        binding.btnSave.setOnClickListener(v -> save());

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

        binding.editTitle.requestFocus();
    }

    /**
     * 校验标题；通过后把标题写入结果 Intent 并结束页面。
     */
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

        Intent data = new Intent();
        data.putExtra(EXTRA_TITLE, title);
        setResult(RESULT_OK, data);
        finish();
    }
}
