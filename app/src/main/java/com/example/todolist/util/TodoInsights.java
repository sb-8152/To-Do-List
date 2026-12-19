package com.example.todolist.util;

import com.example.todolist.data.Category;
import com.example.todolist.data.Todo;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * 待办筛选、概览、统计和时间轴的纯计算。不访问数据库，便于单元测试。
 */
public final class TodoInsights {

    public enum ListFilter { ALL, INCOMPLETE, COMPLETED, TODAY }

    public enum TimelineRange { LAST_7_DAYS, LAST_30_DAYS, ALL }

    public static final class Summary {
        public final int total;
        public final int inProgress;
        public final int completed;
        public final int completionRate;

        Summary(int total, int inProgress, int completed, int completionRate) {
            this.total = total;
            this.inProgress = inProgress;
            this.completed = completed;
            this.completionRate = completionRate;
        }
    }

    public static final class CategoryStat {
        public final Category category;
        public final int total;
        public final int completed;
        public final int inProgress;

        CategoryStat(Category category, int total, int completed, int inProgress) {
            this.category = category;
            this.total = total;
            this.completed = completed;
            this.inProgress = inProgress;
        }
    }

    public static final class Stats {
        public final int total;
        public final int completed;
        public final int inProgress;
        public final int completionRate;
        public final int weekCompleted;
        public final int monthCompleted;
        public final List<CategoryStat> categoryStats;

        Stats(int total, int completed, int inProgress, int completionRate,
              int weekCompleted, int monthCompleted, List<CategoryStat> categoryStats) {
            this.total = total;
            this.completed = completed;
            this.inProgress = inProgress;
            this.completionRate = completionRate;
            this.weekCompleted = weekCompleted;
            this.monthCompleted = monthCompleted;
            this.categoryStats = categoryStats;
        }
    }

    public static final class TimelineSection {
        public final LocalDate date;
        public final List<Todo> todos;

        TimelineSection(LocalDate date, List<Todo> todos) {
            this.date = date;
            this.todos = todos;
        }
    }

    public static final class TimelineData {
        public final int cumulativeCompleted;
        public final int streakDays;
        public final int last7Completed;
        public final int[] last7Counts;
        public final List<TimelineSection> sections;

        TimelineData(int cumulativeCompleted, int streakDays, int last7Completed,
                     int[] last7Counts, List<TimelineSection> sections) {
            this.cumulativeCompleted = cumulativeCompleted;
            this.streakDays = streakDays;
            this.last7Completed = last7Completed;
            this.last7Counts = last7Counts;
            this.sections = sections;
        }
    }

    private TodoInsights() {
    }

    public static Summary summarize(List<Todo> todos) {
        int total = todos == null ? 0 : todos.size();
        int completed = 0;
        if (todos != null) {
            for (Todo todo : todos) {
                if (todo.isCompleted()) {
                    completed++;
                }
            }
        }
        int rate = total == 0 ? 0 : (int) Math.round(completed * 100.0 / total);
        return new Summary(total, total - completed, completed, rate);
    }

    public static List<Todo> filter(List<Todo> todos, ListFilter filter, Long categoryId,
                                    String query, LocalDate today) {
        List<Todo> result = new ArrayList<>();
        if (todos == null) {
            return result;
        }
        String needle = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        String todayText = today.toString();
        for (Todo todo : todos) {
            if (filter == ListFilter.INCOMPLETE && todo.isCompleted()) {
                continue;
            }
            if (filter == ListFilter.COMPLETED && !todo.isCompleted()) {
                continue;
            }
            if (filter == ListFilter.TODAY && !todayText.equals(todo.getDueDate())) {
                continue;
            }
            if (categoryId != null && todo.getCategoryId() != categoryId) {
                continue;
            }
            if (!needle.isEmpty()
                    && !todo.getTitle().toLowerCase(Locale.ROOT).contains(needle)) {
                continue;
            }
            result.add(todo);
        }
        return result;
    }

    public static Stats stats(List<Todo> todos, List<Category> categories, LocalDate today) {
        List<Todo> safeTodos = todos == null ? Collections.emptyList() : todos;
        Summary summary = summarize(safeTodos);
        LocalDate weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate monthStart = today.withDayOfMonth(1);
        int weekCompleted = 0;
        int monthCompleted = 0;
        for (Todo todo : safeTodos) {
            if (!todo.isCompleted()) {
                continue;
            }
            LocalDate date = DateUtils.toLocalDate(todo.getCompletedAt());
            if (date == null) {
                continue;
            }
            if (!date.isBefore(weekStart) && !date.isAfter(today)) {
                weekCompleted++;
            }
            if (!date.isBefore(monthStart) && !date.isAfter(today)) {
                monthCompleted++;
            }
        }
        List<CategoryStat> categoryStats = new ArrayList<>();
        if (categories != null) {
            for (Category category : categories) {
                int total = 0;
                int completed = 0;
                for (Todo todo : safeTodos) {
                    if (todo.getCategoryId() == category.getId()) {
                        total++;
                        if (todo.isCompleted()) {
                            completed++;
                        }
                    }
                }
                categoryStats.add(new CategoryStat(category, total, completed, total - completed));
            }
        }
        return new Stats(summary.total, summary.completed, summary.inProgress,
                summary.completionRate, weekCompleted, monthCompleted, categoryStats);
    }

    public static TimelineData timeline(List<Todo> todos, TimelineRange range,
                                        Long categoryId, LocalDate today) {
        List<Todo> safeTodos = todos == null ? Collections.emptyList() : todos;
        Summary summary = summarize(safeTodos);

        Set<LocalDate> completionDates = new HashSet<>();
        for (Todo todo : safeTodos) {
            if (!todo.isCompleted()) {
                continue;
            }
            LocalDate date = DateUtils.toLocalDate(todo.getCompletedAt());
            if (date != null) {
                completionDates.add(date);
            }
        }
        LocalDate cursor = today;
        if (!completionDates.contains(cursor)) {
            cursor = cursor.minusDays(1);
        }
        int streak = 0;
        while (completionDates.contains(cursor)) {
            streak++;
            cursor = cursor.minusDays(1);
        }

        int[] counts = new int[7];
        int last7 = 0;
        for (int i = 0; i < 7; i++) {
            LocalDate date = today.minusDays(6 - i);
            int count = 0;
            for (Todo todo : safeTodos) {
                if (todo.isCompleted()
                        && date.equals(DateUtils.toLocalDate(todo.getCompletedAt()))) {
                    count++;
                }
            }
            counts[i] = count;
            last7 += count;
        }

        LocalDate lowerBound = null;
        if (range == TimelineRange.LAST_7_DAYS) {
            lowerBound = today.minusDays(6);
        } else if (range == TimelineRange.LAST_30_DAYS) {
            lowerBound = today.minusDays(29);
        }
        Map<LocalDate, List<Todo>> grouped = new TreeMap<>(Collections.reverseOrder());
        for (Todo todo : safeTodos) {
            if (!todo.isCompleted() || todo.getCompletedAt() == null) {
                continue;
            }
            if (categoryId != null && todo.getCategoryId() != categoryId) {
                continue;
            }
            LocalDate date = DateUtils.toLocalDate(todo.getCompletedAt());
            if (date == null || date.isAfter(today)) {
                continue;
            }
            if (lowerBound != null && date.isBefore(lowerBound)) {
                continue;
            }
            List<Todo> list = grouped.get(date);
            if (list == null) {
                list = new ArrayList<>();
                grouped.put(date, list);
            }
            list.add(todo);
        }
        List<TimelineSection> sections = new ArrayList<>();
        for (Map.Entry<LocalDate, List<Todo>> entry : grouped.entrySet()) {
            List<Todo> list = entry.getValue();
            list.sort((a, b) -> Long.compare(
                    b.getCompletedAt() == null ? 0 : b.getCompletedAt(),
                    a.getCompletedAt() == null ? 0 : a.getCompletedAt()));
            sections.add(new TimelineSection(entry.getKey(), list));
        }
        return new TimelineData(summary.completed, streak, last7, counts, sections);
    }
}
