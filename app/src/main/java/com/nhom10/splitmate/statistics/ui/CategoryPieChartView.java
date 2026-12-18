package com.nhom10.splitmate.statistics.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

/** Biểu đồ tròn (dạng donut) thể hiện tỷ trọng chi tiêu theo danh mục, vẽ bằng Canvas. */
public class CategoryPieChartView extends View {

    public static class Slice {
        final long value;
        final int color;

        public Slice(long value, int color) {
            this.value = value;
            this.color = color;
        }
    }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF bounds = new RectF();
    private final List<Slice> slices = new ArrayList<>();

    public CategoryPieChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        paint.setStyle(Paint.Style.STROKE);
    }

    public void setSlices(List<Slice> data) {
        slices.clear();
        slices.addAll(data);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        long total = 0;
        for (Slice s : slices) total += s.value;
        if (total <= 0) return;
        float stroke = Math.min(getWidth(), getHeight()) * 0.2f;
        paint.setStrokeWidth(stroke);
        bounds.set(stroke / 2, stroke / 2, getWidth() - stroke / 2, getHeight() - stroke / 2);
        float start = -90f;
        for (Slice s : slices) {
            float sweep = s.value * 360f / total;
            paint.setColor(s.color);
            canvas.drawArc(bounds, start, sweep, false, paint);
            start += sweep;
        }
    }
}
