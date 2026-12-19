package com.example.todolist.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.todolist.data.Category;
import com.example.todolist.data.Todo;

import org.junit.Test;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;

public class TodoInsightsTest {

    private final LocalDate today = LocalDate.of(2026, 12, 19);
    private final Category work = new Category(10L, 1L, "工作", "💼", "#6C5CE7", 0, false, 0L);
    private final Category life = new Category(11L, 1L, "生活", "🏠", "#2FAF8F", 1, false, 0L);

    private long millis(LocalDate date) {
        return date.atTime(10, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    private Todo todo(long id, long categoryId, String title, boolean completed,
                      LocalDate completedDate, String dueDate) {
        Long completedAt = completedDate == null ? null : millis(completedDate);
        return new Todo(id, 1L, categoryId, dueDate, completedAt, title, completed,
                millis(LocalDate.of(2026, 12, 1)));
    }

    @Test
    public void summarizesAndFiltersTodos() {
        List<Todo> todos = Arrays.asList(
                todo(1, 10, "写报告", false, null, today.toString()),
                todo(2, 11, "买牛奶", true, today, null),
                todo(3, 10, "跑步", true, today.minusDays(1), null)
        );
        TodoInsights.Summary summary = TodoInsights.summarize(todos);
        assertEquals(3, summary.total);
        assertEquals(1, summary.inProgress);
        assertEquals(2, summary.completed);
        assertEquals(67, summary.completionRate);

        List<Todo> todayFiltered = TodoInsights.filter(todos, TodoInsights.ListFilter.TODAY,
                null, "", today);
        assertEquals(1, todayFiltered.size());
        assertEquals("写报告", todayFiltered.get(0).getTitle());

        List<Todo> workCompleted = TodoInsights.filter(todos,
                TodoInsights.ListFilter.COMPLETED, 10L, "", today);
        assertEquals(1, workCompleted.size());
        assertEquals("跑步", workCompleted.get(0).getTitle());

        List<Todo> searched = TodoInsights.filter(todos, TodoInsights.ListFilter.ALL,
                null, "牛奶", today);
        assertEquals(1, searched.size());
        assertEquals(2, searched.get(0).getId());
        assertTrue(TodoInsights.filter(todos, TodoInsights.ListFilter.ALL,
                null, "不存在", today).isEmpty());
    }

    @Test
    public void calculatesWeekMonthAndCategoryStats() {
        List<Todo> todos = Arrays.asList(
                todo(1, 10, "本周完成", true, today, null),
                todo(2, 10, "本月完成", true, LocalDate.of(2026, 12, 2), null),
                todo(3, 11, "上月完成", true, LocalDate.of(2026, 11, 30), null),
                todo(4, 11, "未完成", false, null, null)
        );
        TodoInsights.Stats stats = TodoInsights.stats(todos, Arrays.asList(work, life), today);
        assertEquals(4, stats.total);
        assertEquals(3, stats.completed);
        assertEquals(1, stats.inProgress);
        assertEquals(75, stats.completionRate);
        assertEquals(1, stats.weekCompleted);
        assertEquals(2, stats.monthCompleted);
        assertEquals(2, stats.categoryStats.size());
        assertEquals(2, stats.categoryStats.get(0).total);
        assertEquals(2, stats.categoryStats.get(0).completed);
        assertEquals(1, stats.categoryStats.get(1).inProgress);
    }

    @Test
    public void buildsTimelineRangesAndStreak() {
        List<Todo> todos = Arrays.asList(
                todo(1, 10, "今天", true, today, null),
                todo(2, 10, "昨天", true, today.minusDays(1), null),
                todo(3, 11, "更早", true, today.minusDays(9), null),
                todo(4, 10, "未完成", false, null, null)
        );
        TodoInsights.TimelineData all = TodoInsights.timeline(todos,
                TodoInsights.TimelineRange.ALL, null, today);
        assertEquals(3, all.cumulativeCompleted);
        assertEquals(2, all.streakDays);
        assertEquals(2, all.last7Completed);
        assertEquals(3, all.sections.size());
        assertEquals(7, all.last7Counts.length);
        assertEquals(1, all.last7Counts[6]);

        TodoInsights.TimelineData last7 = TodoInsights.timeline(todos,
                TodoInsights.TimelineRange.LAST_7_DAYS, null, today);
        assertEquals(2, last7.sections.size());

        TodoInsights.TimelineData lifeOnly = TodoInsights.timeline(todos,
                TodoInsights.TimelineRange.ALL, 11L, today);
        assertEquals(1, lifeOnly.sections.size());
        assertEquals("更早", lifeOnly.sections.get(0).todos.get(0).getTitle());

        TodoInsights.TimelineData noCompletions = TodoInsights.timeline(
                Arrays.asList(todo(5, 10, "空", false, null, null)),
                TodoInsights.TimelineRange.ALL, null, today);
        assertEquals(0, noCompletions.streakDays);
        assertTrue(noCompletions.sections.isEmpty());
        assertFalse(noCompletions.last7Completed > 0);
    }

    @Test
    public void dateConversionsRoundTrip() {
        LocalDate date = LocalDate.of(2026, 12, 19);
        long utc = DateUtils.toUtcMillis(date);
        assertEquals(date, DateUtils.fromUtcMillis(utc));
        assertEquals("今天截止", DateUtils.dueDateLabel("2026-12-19", date));
        assertEquals("今", DateUtils.weekdayLabel(date, date));
    }
}
