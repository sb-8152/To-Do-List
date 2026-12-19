package com.example.todolist;

import android.content.Intent;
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
import com.example.todolist.databinding.FragmentTimelineBinding;
import com.example.todolist.databinding.ItemTimelineDayHeaderBinding;
import com.example.todolist.databinding.ItemTimelineRecordBinding;
import com.example.todolist.ui.TodoViewModel;
import com.example.todolist.util.DateUtils;
import com.example.todolist.util.TodoInsights;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 时间轴 Tab：完成足迹汇总、近7天图表、范围/分类筛选和按日期分组的完成记录。
 */
public class TimelineFragment extends Fragment {

    private FragmentTimelineBinding binding;
    private TodoViewModel viewModel;
    private List<Todo> todos = new ArrayList<>();
    private List<Category> categories = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentTimelineBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(TodoViewModel.class);

        buildRangeChips();
        buildCategoryChips();
        viewModel.getAllTodos().observe(getViewLifecycleOwner(), list -> {
            todos = list == null ? new ArrayList<>() : list;
            renderAll();
        });
        viewModel.getCategories().observe(getViewLifecycleOwner(), list -> {
            categories = list == null ? new ArrayList<>() : list;
            buildCategoryChips();
            renderAll();
        });
    }

    private void buildRangeChips() {
        ChipGroup group = binding.chipGroupTimelineRange;
        group.removeAllViews();
        TodoInsights.TimelineRange[] ranges = {
                TodoInsights.TimelineRange.LAST_7_DAYS,
                TodoInsights.TimelineRange.LAST_30_DAYS,
                TodoInsights.TimelineRange.ALL
        };
        int[] labels = {
                R.string.timeline_range_7,
                R.string.timeline_range_30,
                R.string.timeline_range_all
        };
        List<Chip> chips = new ArrayList<>();
        for (int i = 0; i < ranges.length; i++) {
            Chip chip = createChip(group, getString(labels[i]), ranges[i]);
            group.addView(chip);
            chips.add(chip);
            if (ranges[i] == viewModel.getTimelineRange()) {
                chip.setChecked(true);
            }
        }
        for (Chip chip : chips) {
            chip.setOnCheckedChangeListener((button, checked) -> {
                if (checked) {
                    viewModel.setTimelineRange((TodoInsights.TimelineRange) chip.getTag());
                    renderAll();
                }
            });
        }
    }

    private void buildCategoryChips() {
        ChipGroup group = binding.chipGroupTimelineCategory;
        Long selected = viewModel.getTimelineCategoryId();
        if (selected != null && findCategory(selected) == null) {
            selected = null;
            viewModel.setTimelineCategoryId(null);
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
                    viewModel.setTimelineCategoryId(tag == null ? null : (Long) tag);
                    renderAll();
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

    private void renderAll() {
        if (binding == null) {
            return;
        }
        LocalDate today = DateUtils.today();
        TodoInsights.TimelineData data = TodoInsights.timeline(todos,
                viewModel.getTimelineRange(), viewModel.getTimelineCategoryId(), today);

        binding.tvCumulative.setText(String.valueOf(data.cumulativeCompleted));
        binding.tvStreak.setText(String.valueOf(data.streakDays));
        binding.tvLast7.setText(String.valueOf(data.last7Completed));

        String[] labels = new String[7];
        for (int i = 0; i < 7; i++) {
            labels[i] = DateUtils.weekdayLabel(today.minusDays(6 - i), today);
        }
        binding.barChart.setData(data.last7Counts, labels);

        Map<Long, Category> categoryMap = new HashMap<>();
        for (Category category : categories) {
            categoryMap.put(category.getId(), category);
        }
        binding.timelineContainer.removeAllViews();
        if (data.sections.isEmpty()) {
            boolean anyCompleted = false;
            for (Todo todo : todos) {
                if (todo.isCompleted()) {
                    anyCompleted = true;
                    break;
                }
            }
            binding.timelineContainer.setVisibility(View.GONE);
            binding.emptyTimeline.setVisibility(View.VISIBLE);
            if (anyCompleted) {
                binding.tvTimelineEmptyTitle.setText(R.string.timeline_empty_filtered_title);
                binding.tvTimelineEmptySubtitle.setText(
                        R.string.timeline_empty_filtered_subtitle);
            } else {
                binding.tvTimelineEmptyTitle.setText(R.string.timeline_empty_title);
                binding.tvTimelineEmptySubtitle.setText(R.string.timeline_empty_subtitle);
            }
            return;
        }

        binding.timelineContainer.setVisibility(View.VISIBLE);
        binding.emptyTimeline.setVisibility(View.GONE);
        LayoutInflater inflater = getLayoutInflater();
        for (TodoInsights.TimelineSection section : data.sections) {
            ItemTimelineDayHeaderBinding header = ItemTimelineDayHeaderBinding.inflate(
                    inflater, binding.timelineContainer, false);
            header.tvTimelineDate.setText(DateUtils.dateHeader(section.date, today));
            binding.timelineContainer.addView(header.getRoot());

            for (Todo todo : section.todos) {
                ItemTimelineRecordBinding record = ItemTimelineRecordBinding.inflate(
                        inflater, binding.timelineContainer, false);
                record.tvRecordTitle.setText(todo.getTitle());
                Category category = categoryMap.get(todo.getCategoryId());
                String categoryLabel = category == null
                        ? "未分类" : category.getIcon() + " " + category.getName();
                String time = todo.getCompletedAt() == null
                        ? "" : DateUtils.formatTime(todo.getCompletedAt());
                record.tvRecordMeta.setText(categoryLabel + " · " + time);
                record.getRoot().setOnClickListener(v -> openDetail(todo));
                binding.timelineContainer.addView(record.getRoot());
            }
        }
    }

    private void openDetail(Todo todo) {
        Intent intent = new Intent(requireContext(), DetailActivity.class);
        intent.putExtra(DetailActivity.EXTRA_TODO_ID, todo.getId());
        startActivity(intent);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
