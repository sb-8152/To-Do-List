package com.example.todolist;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.todolist.data.Todo;
import com.example.todolist.databinding.ActivityMainBinding;
import com.example.todolist.ui.TodoAdapter;
import com.example.todolist.ui.TodoViewModel;
import com.example.todolist.util.TodoValidator;
import com.example.todolist.util.WindowInsetsHelper;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * 主界面：展示待办列表，并调度新增页与详情页。
 */
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private TodoViewModel viewModel;
    private TodoAdapter adapter;

    /**
     * 防止连续点击“添加”打开两个新增页。
     */
    private boolean awaitingAddResult;

    private final ActivityResultLauncher<Intent> addTodoLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        awaitingAddResult = false;
                        if (result.getResultCode() != RESULT_OK
                                || result.getData() == null) {
                            return;
                        }
                        String title = TodoValidator.normalizeTitle(
                                result.getData().getStringExtra(
                                        AddTodoActivity.EXTRA_TITLE));
                        if (title != null) {
                            viewModel.insert(title);
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        WindowInsetsHelper.applySystemBarsAndImePadding(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(TodoViewModel.class);

        adapter = new TodoAdapter(new TodoAdapter.Listener() {
            @Override
            public void onItemClick(Todo todo) {
                Intent intent = new Intent(MainActivity.this, DetailActivity.class);
                intent.putExtra(DetailActivity.EXTRA_TODO_ID, todo.getId());
                startActivity(intent);
            }

            @Override
            public void onCompletedChanged(Todo todo, boolean completed) {
                viewModel.updateCompleted(todo, completed);
            }

            @Override
            public void onDeleteClick(Todo todo) {
                new MaterialAlertDialogBuilder(MainActivity.this)
                        .setTitle(R.string.delete_confirm_title)
                        .setMessage(getString(R.string.delete_confirm_message,
                                todo.getTitle()))
                        .setPositiveButton(R.string.delete,
                                (dialog, which) -> viewModel.deleteTodo(todo))
                        .setNegativeButton(R.string.cancel, null)
                        .show();
            }
        });

        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerView.setHasFixedSize(true);
        binding.recyclerView.setAdapter(adapter);

        viewModel.getAllTodos().observe(this, todos -> {
            if (todos == null) {
                return;
            }
            adapter.submitList(todos);
            boolean isEmpty = todos.isEmpty();
            binding.emptyView.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            binding.recyclerView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        });

        binding.fabAdd.setOnClickListener(v -> {
            if (awaitingAddResult) {
                return;
            }
            awaitingAddResult = true;
            addTodoLauncher.launch(new Intent(this, AddTodoActivity.class));
        });
    }
}
