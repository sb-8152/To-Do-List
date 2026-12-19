package com.example.todolist;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.todolist.data.Category;
import com.example.todolist.data.Todo;
import com.example.todolist.databinding.FragmentTodoBinding;
import com.example.todolist.ui.TodoAdapter;
import com.example.todolist.ui.TodoItemUi;
import com.example.todolist.ui.TodoViewModel;
import com.example.todolist.util.DateUtils;
import com.example.todolist.util.TodoInsights;
import com.example.todolist.util.TodoValidator;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 待办 Tab：概览卡片、状态/分类筛选、搜索、待办列表与新增入口。
 */
public class TodoFragment extends Fragment {

    private FragmentTodoBinding binding;
    private TodoViewModel viewModel;
    private TodoAdapter adapter;
    private List<Todo> todos = new ArrayList<>();
    private List<Category> categories = new ArrayList<>();
    private boolean awaitingAddResult;

    private final ActivityResultLauncher<Intent> addLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        awaitingAddResult = false;
                        if (result.getResultCode() != Activity.RESULT_OK
                                || result.getData() == null) {
                            return;
                        }
                        handleAddResult(result.getData());
                    });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentTodoBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(TodoViewModel.class);

        adapter = new TodoAdapter(new TodoAdapter.Listener() {
            @Override
            public void onItemClick(Todo todo) {
                openDetail(todo);
            }

            @Override
            public void onCompletedChanged(Todo todo, boolean completed) {
                viewModel.updateCompleted(todo, completed);
            }

            @Override
            public void onDeleteClick(Todo todo) {
                confirmDelete(todo);
            }
        });
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerView.setHasFixedSize(true);
        binding.recyclerView.setAdapter(adapter);

        binding.fabAdd.setOnClickListener(v -> openAdd());

        binding.editSearch.setText(viewModel.getSearchQuery());
        binding.editSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                viewModel.setSearchQuery(s == null ? "" : s.toString());
                renderList();
            }
        });

        buildStatusChips();
        buildCategoryChips();

        viewModel.getAllTodos().observe(getViewLifecycleOwner(), list -> {
            todos = list == null ? new ArrayList<>() : list;
            renderSummary();
            renderList();
        });
        viewModel.getCategories().observe(getViewLifecycleOwner(), list -> {
            categories = list == null ? new ArrayList<>() : list;
            buildCategoryChips();
            renderList();
        });
    }

    private void buildStatusChips() {
        ChipGroup group = binding.chipGroupStatus;
        group.removeAllViews();
        TodoInsights.ListFilter[] filters = {
                TodoInsights.ListFilter.ALL, TodoInsights.ListFilter.INCOMPLETE,
                TodoInsights.ListFilter.COMPLETED, TodoInsights.ListFilter.TODAY
        };
        int[] labels = {
                R.string.filter_all, R.string.filter_incomplete,
                R.string.filter_completed, R.string.filter_today
        };
        List<Chip> chips = new ArrayList<>();
        for (int i = 0; i < filters.length; i++) {
            Chip chip = createChip(group, getString(labels[i]), filters[i]);
            group.addView(chip);
            chips.add(chip);
            if (filters[i] == viewModel.getListFilter()) {
                chip.setChecked(true);
            }
        }
        for (Chip chip : chips) {
            chip.setOnCheckedChangeListener((button, checked) -> {
                if (checked) {
                    viewModel.setListFilter((TodoInsights.ListFilter) chip.getTag());
                    renderList();
                }
            });
        }
    }

    private void buildCategoryChips() {
        ChipGroup group = binding.chipGroupCategory;
        Long selected = viewModel.getFilterCategoryId();
        if (selected != null && findCategory(selected) == null) {
            selected = null;
            viewModel.setFilterCategoryId(null);
        }
        group.removeAllViews();
        List<Chip> chips = new ArrayList<>();
        Chip all = createChip(group, getString(R.string.filter_all), null);
        group.addView(all);
        chips.add(all);
        if (selected == null) {
            all.setChecked(true);
        }
        for (Category category : categories) {
            Chip chip = createChip(group, category.getIcon() + " " + category.getName(),
                    category.getId());
            group.addView(chip);
            chips.add(chip);
            if (selected != null && selected == category.getId()) {
                chip.setChecked(true);
            }
        }
        for (Chip chip : chips) {
            chip.setOnCheckedChangeListener((button, checked) -> {
                if (checked) {
                    Object tag = chip.getTag();
                    viewModel.setFilterCategoryId(tag == null ? null : (Long) tag);
                    renderList();
                }
            });
        }
    }

    private Chip createChip(ChipGroup parent, String label, Object tag) {
        Chip chip = (Chip) getLayoutInflater().inflate(R.layout.chip_filter, parent, false);
        chip.setText(label);
        chip.setId(View.generateViewId());
        chip.setTag(tag);
        return chip;
    }

    private Category findCategory(long id) {
        for (Category category : categories) {
            if (category.getId() == id) {
                return category;
            }
        }
        return null;
    }

    private void renderSummary() {
        if (binding == null) {
            return;
        }
        TodoInsights.Summary summary = TodoInsights.summarize(todos);
        binding.tvTotal.setText(String.valueOf(summary.total));
        binding.tvInProgress.setText(String.valueOf(summary.inProgress));
        binding.tvCompleted.setText(String.valueOf(summary.completed));
        binding.tvCompletionRate.setText(
                getString(R.string.summary_completion_rate, summary.completionRate));
    }

    private void renderList() {
        if (binding == null) {
            return;
        }
        LocalDate today = DateUtils.today();
        List<Todo> filtered = TodoInsights.filter(todos, viewModel.getListFilter(),
                viewModel.getFilterCategoryId(), viewModel.getSearchQuery(), today);
        Map<Long, Category> categoryMap = new HashMap<>();
        for (Category category : categories) {
            categoryMap.put(category.getId(), category);
        }
        List<TodoItemUi> items = new ArrayList<>();
        for (Todo todo : filtered) {
            Category category = categoryMap.get(todo.getCategoryId());
            if (category != null) {
                items.add(TodoItemUi.from(todo,
                        category.getIcon() + " " + category.getName(),
                        category.getColor(), today));
            } else {
                items.add(TodoItemUi.from(todo, "未分类", "#8E8E93", today));
            }
        }
        adapter.submitList(items);

        boolean showEmpty;
        if (todos.isEmpty()) {
            binding.tvEmptyTitle.setText(R.string.empty_title);
            binding.tvEmptySubtitle.setText(R.string.empty_subtitle);
            showEmpty = true;
        } else if (items.isEmpty()) {
            binding.tvEmptyTitle.setText(R.string.empty_filter_title);
            binding.tvEmptySubtitle.setText(R.string.empty_filter_subtitle);
            showEmpty = true;
        } else {
            showEmpty = false;
        }
        binding.emptyView.setVisibility(showEmpty ? View.VISIBLE : View.GONE);
        binding.recyclerView.setVisibility(showEmpty ? View.GONE : View.VISIBLE);
    }

    private void openAdd() {
        if (awaitingAddResult) {
            return;
        }
        awaitingAddResult = true;
        Intent intent = new Intent(requireContext(), AddTodoActivity.class);
        Long categoryId = viewModel.getFilterCategoryId();
        if (categoryId != null) {
            intent.putExtra(AddTodoActivity.EXTRA_PRESELECTED_CATEGORY_ID, categoryId);
        }
        addLauncher.launch(intent);
    }

    private void handleAddResult(Intent data) {
        String title = TodoValidator.normalizeTitle(
                data.getStringExtra(AddTodoActivity.EXTRA_TITLE));
        if (title == null) {
            return;
        }
        long categoryId = data.getLongExtra(AddTodoActivity.EXTRA_CATEGORY_ID, -1L);
        boolean categoryExists = false;
        long fallbackId = -1L;
        for (Category category : categories) {
            if (category.getId() == categoryId) {
                categoryExists = true;
            }
            if (category.isFallback()) {
                fallbackId = category.getId();
            }
        }
        if (!categoryExists) {
            categoryId = fallbackId;
        }
        if (categoryId <= 0) {
            Toast.makeText(requireContext(), R.string.category_loading, Toast.LENGTH_SHORT).show();
            return;
        }
        String dueDate = data.getStringExtra(AddTodoActivity.EXTRA_DUE_DATE);
        if (dueDate != null && !dueDate.isEmpty()) {
            try {
                LocalDate.parse(dueDate);
            } catch (RuntimeException e) {
                dueDate = null;
            }
        } else {
            dueDate = null;
        }
        viewModel.insert(title, categoryId, dueDate);
    }

    private void openDetail(Todo todo) {
        Intent intent = new Intent(requireContext(), DetailActivity.class);
        intent.putExtra(DetailActivity.EXTRA_TODO_ID, todo.getId());
        startActivity(intent);
    }

    private void confirmDelete(Todo todo) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.delete_confirm_title)
                .setMessage(getString(R.string.delete_confirm_message, todo.getTitle()))
                .setPositiveButton(R.string.delete,
                        (dialog, which) -> viewModel.deleteTodo(todo))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
        adapter = null;
    }
}
