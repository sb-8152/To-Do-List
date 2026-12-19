package com.example.todolist.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.todolist.R;

/**
 * 近 7 天完成数量的轻量柱状图，不依赖第三方图表库。
 */
public class BarChartView extends View {

    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float density;
    private int[] counts = new int[7];
    private String[] labels = new String[]{"", "", "", "", "", "", ""};

    public BarChartView(Context context) {
        this(context, null);
    }

    public BarChartView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public BarChartView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        density = getResources().getDisplayMetrics().density;
        barPaint.setColor(context.getColor(R.color.header_start));
        labelPaint.setColor(Color.parseColor("#8E8E93"));
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setTextSize(12f * density);
        dotPaint.setColor(Color.parseColor("#B7B7C9"));
    }

    public void setData(@NonNull int[] counts, @NonNull String[] labels) {
        this.counts = counts;
        this.labels = labels;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int n = counts.length;
        if (n == 0) {
            return;
        }
        float width = getWidth();
        float height = getHeight();
        float labelArea = 22f * density;
        float bottom = height - labelArea;
        float top = 10f * density;
        int max = 1;
        for (int count : counts) {
            if (count > max) {
                max = count;
            }
        }
        float slot = width / n;
        float barWidth = Math.min(slot * 0.42f, 26f * density);
        float radius = barWidth / 2f;
        for (int i = 0; i < n; i++) {
            float centerX = slot * i + slot / 2f;
            if (counts[i] <= 0) {
                canvas.drawCircle(centerX, bottom - 3f * density, 2.2f * density, dotPaint);
            } else {
                float barHeight = (bottom - top) * counts[i] / max;
                float barTop = bottom - barHeight;
                canvas.drawRoundRect(centerX - barWidth / 2f, barTop,
                        centerX + barWidth / 2f, bottom, radius, radius, barPaint);
            }
            String label = i < labels.length && labels[i] != null ? labels[i] : "";
            canvas.drawText(label, centerX, height - 5f * density, labelPaint);
        }
    }
}
