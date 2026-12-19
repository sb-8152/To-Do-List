package com.example.todolist;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.todolist.data.Category;
import com.example.todolist.data.Todo;
import com.example.todolist.databinding.DialogEditCategoryBinding;
import com.example.todolist.databinding.FragmentCategoriesBinding;
import com.example.todolist.databinding.ItemCategoryBinding;
import com.example.todolist.ui.TodoViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

/**
 * 分类管理 Tab：展示分类和待办数量，支持添加、编辑、删除与兜底分类保护。
 */
public class CategoriesFragment extends Fragment {

    private static final String[] ICON_SUGGESTIONS = {
            "💼", "🏠", "📚", "💪", "📌", "🎯", "✈️", "🛒",
            "💡", "❤️", "🎮", "📝", "🏃", "🍎", "💤", "🎁"
    };
    private static final String[] COLOR_SUGGESTIONS = {
            "#6C5CE7", "#2FAF8F", "#F2B705", "#F25C54", "#8E8E93",
            "#3A86FF", "#FF8C42", "#9B59B6", "#16A085", "#E84393"
    };

    private FragmentCategoriesBinding binding;
    private TodoViewModel viewModel;
    private List<Category> categories = new ArrayList<>();
    private List<Todo> todos = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentCategoriesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(TodoViewModel.class);
        binding.btnAddCategory.setOnClickListener(v -> showCategoryDialog(null));
        viewModel.getAllTodos().observe(getViewLifecycleOwner(), list -> {
            todos = list == null ? new ArrayList<>() : list;
            renderCategories();
        });
        viewModel.getCategories().observe(getViewLifecycleOwner(), list -> {
            categories = list == null ? new ArrayList<>() : list;
            renderCategories();
        });
    }

    private void renderCategories() {
        if (binding == null) {
            return;
        }
        binding.categoryContainer.removeAllViews();
        LayoutInflater inflater = getLayoutInflater();
        for (Category category : categories) {
            ItemCategoryBinding item = ItemCategoryBinding.inflate(
                    inflater, binding.categoryContainer, false);
            item.tvCategoryIcon.setText(category.getIcon());
            item.tvCategoryName.setText(category.getName());
            int count = 0;
            for (Todo todo : todos) {
                if (todo.getCategoryId() == category.getId()) {
                    count++;
                }
            }
            item.tvCategoryCount.setText(getString(R.string.category_count, count));
            item.categoryColorLine.setBackgroundColor(parseColor(category.getColor()));
            if (category.isFallback()) {
                item.btnDeleteCategory.setVisibility(View.GONE);
            } else {
                item.btnDeleteCategory.setVisibility(View.VISIBLE);
                item.btnDeleteCategory.setOnClickListener(v -> confirmDelete(category));
            }
            item.btnEditCategory.setOnClickListener(v -> showCategoryDialog(category));
            binding.categoryContainer.addView(item.getRoot());
        }
    }

    private int parseColor(String color) {
        try {
            return Color.parseColor(color);
        } catch (IllegalArgumentException e) {
            return Color.parseColor("#8E8E93");
        }
    }

    private void showCategoryDialog(@Nullable Category editing) {
        DialogEditCategoryBinding dialogBinding =
                DialogEditCategoryBinding.inflate(getLayoutInflater());
        ArrayAdapter<String> iconAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_dropdown_item_1line, ICON_SUGGESTIONS);
        ArrayAdapter<String> colorAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_dropdown_item_1line, COLOR_SUGGESTIONS);
        dialogBinding.editCategoryIcon.setAdapter(iconAdapter);
        dialogBinding.editCategoryColor.setAdapter(colorAdapter);

        if (editing != null) {
            dialogBinding.editCategoryName.setText(editing.getName());
            dialogBinding.editCategoryIcon.setText(editing.getIcon());
            dialogBinding.editCategoryColor.setText(editing.getColor());
        } else {
            dialogBinding.editCategoryIcon.setText("📌");
            dialogBinding.editCategoryColor.setText("#6C5CE7");
        }

        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(editing == null
                        ? R.string.category_add_title : R.string.category_edit_title)
                .setView(dialogBinding.getRoot())
                .setPositiveButton(R.string.save, null)
                .setNegativeButton(R.string.cancel, null);
        AlertDialog dialog = builder.create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    String name = dialogBinding.editCategoryName.getText().toString().trim();
                    String icon = dialogBinding.editCategoryIcon.getText().toString().trim();
                    String color = dialogBinding.editCategoryColor.getText().toString().trim();
                    dialogBinding.editCategoryName.setError(null);
                    dialogBinding.editCategoryIcon.setError(null);
                    dialogBinding.editCategoryColor.setError(null);

                    if (name.isEmpty()) {
                        dialogBinding.editCategoryName.setError(
                                getString(R.string.category_name_empty));
                        return;
                    }
                    if (name.length() > 12) {
                        dialogBinding.editCategoryName.setError(
                                getString(R.string.category_name_too_long));
                        return;
                    }
                    long editingId = editing == null ? -1L : editing.getId();
                    for (Category category : categories) {
                        if (category.getId() != editingId && category.getName().equals(name)) {
                            dialogBinding.editCategoryName.setError(
                                    getString(R.string.category_name_duplicate));
                            return;
                        }
                    }
                    if (icon.isEmpty()) {
                        dialogBinding.editCategoryIcon.setError(
                                getString(R.string.category_icon_empty));
                        return;
                    }
                    if (!color.matches("#[0-9A-Fa-f]{6}")) {
                        dialogBinding.editCategoryColor.setError(
                                getString(R.string.category_color_invalid));
                        return;
                    }
                    if (editing == null) {
                        viewModel.addCategory(name, icon, color);
                    } else {
                        viewModel.updateCategory(editing.getId(), name, icon, color);
                    }
                    dialog.dismiss();
                }));
        dialog.show();
    }

    private void confirmDelete(Category category) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.category_delete_title)
                .setMessage(getString(R.string.category_delete_message, category.getName()))
                .setPositiveButton(R.string.delete, (dialog, which) ->
                        viewModel.deleteCategory(category.getId()))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
