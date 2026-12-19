package com.example.todolist;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.todolist.data.Category;
import com.example.todolist.data.Todo;
import com.example.todolist.databinding.FragmentStatsBinding;
import com.example.todolist.databinding.ItemStatsCategoryBinding;
import com.example.todolist.ui.TodoViewModel;
import com.example.todolist.util.DateUtils;
import com.example.todolist.util.TodoInsights;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 统计分析 Tab：总览、本周/本月完成数、分类统计。
 */
public class StatsFragment extends Fragment {

    private FragmentStatsBinding binding;
    private TodoViewModel viewModel;
    private List<Todo> todos = new ArrayList<>();
    private List<Category> categories = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentStatsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(TodoViewModel.class);
        viewModel.getAllTodos().observe(getViewLifecycleOwner(), list -> {
            todos = list == null ? new ArrayList<>() : list;
            render();
        });
        viewModel.getCategories().observe(getViewLifecycleOwner(), list -> {
            categories = list == null ? new ArrayList<>() : list;
            render();
        });
    }

    private void render() {
        if (binding == null) {
            return;
        }
        LocalDate today = DateUtils.today();
        TodoInsights.Stats stats = TodoInsights.stats(todos, categories, today);
        binding.tvStatsTotal.setText(String.valueOf(stats.total));
        binding.tvStatsCompleted.setText(String.valueOf(stats.completed));
        binding.tvStatsInProgress.setText(String.valueOf(stats.inProgress));
        binding.tvStatsRate.setText(getString(R.string.percent_format, stats.completionRate));
        binding.tvWeekCompleted.setText(getString(R.string.stats_count, stats.weekCompleted));
        binding.tvMonthCompleted.setText(getString(R.string.stats_count, stats.monthCompleted));

        binding.categoryStatsContainer.removeAllViews();
        LayoutInflater inflater = getLayoutInflater();
        for (TodoInsights.CategoryStat stat : stats.categoryStats) {
            ItemStatsCategoryBinding item = ItemStatsCategoryBinding.inflate(
                    inflater, binding.categoryStatsContainer, false);
            item.tvStatIcon.setText(stat.category.getIcon());
            item.tvStatName.setText(stat.category.getName());
            item.tvStatCount.setText(getString(R.string.stats_count, stat.total));
            item.tvStatDetail.setText(getString(R.string.stats_category_detail,
                    stat.completed, stat.inProgress));
            int progress = stat.total == 0
                    ? 0 : (int) Math.round(stat.completed * 100.0 / stat.total);
            item.statProgress.setProgress(progress);
            binding.categoryStatsContainer.addView(item.getRoot());
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
