package com.babywords.record;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import java.util.HashMap;
import java.util.Map;

public class CalendarView extends View {

    public interface Listener {
        void onDateSelected(String date);
    }

    private static final String[] WEEK = {"日", "一", "二", "三", "四", "五", "六"};

    private final float density;
    private final Paint pWeek = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pDay = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pCircle = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pRing = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pDot = new Paint(Paint.ANTI_ALIAS_FLAG);

    private int year;
    private int month;
    private String selected = "";
    private String today = Dates.today();
    private Map<String, Integer> counts = new HashMap<String, Integer>();
    private Listener listener;

    private float cellW;
    private float cellH;
    private float weekH;

    public CalendarView(Context ctx, AttributeSet attrs) {
        super(ctx, attrs);
        density = getResources().getDisplayMetrics().density;
        pWeek.setTextSize(dp(11));
        pWeek.setColor(0xFF6B7A90);
        pDay.setTextSize(dp(14));
        pDay.setTypeface(Typeface.DEFAULT_BOLD);
        pCircle.setStyle(Paint.Style.FILL);
        pRing.setStyle(Paint.Style.STROKE);
        pRing.setStrokeWidth(dp(1.5f));
    }

    public void setListener(Listener l) {
        listener = l;
    }

    public void setMonth(int y, int m, Map<String, Integer> dayCounts) {
        year = y;
        month = m;
        counts = dayCounts != null ? dayCounts : new HashMap<String, Integer>();
        invalidate();
    }

    public void setSelected(String date) {
        selected = date != null ? date : "";
        today = Dates.today();
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int w = MeasureSpec.getSize(widthMeasureSpec);
        cellW = w / 7f;
        cellH = cellW * 0.92f;
        weekH = dp(26);
        int h = (int) (weekH + 6 * cellH + dp(4));
        setMeasuredDimension(w, h);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        for (int col = 0; col < 7; col++) {
            float cx = col * cellW + cellW / 2f;
            float base = weekH / 2f - (pWeek.ascent() + pWeek.descent()) / 2f;
            canvas.drawText(WEEK[col], cx - pWeek.measureText(WEEK[col]) / 2f, base, pWeek);
        }

        int offset = Dates.firstWeekday(year, month);
        int days = Dates.daysInMonth(year, month);
        for (int day = 1; day <= days; day++) {
            int idx = offset + day - 1;
            int col = idx % 7;
            int row = idx / 7;
            float cx = col * cellW + cellW / 2f;
            float cy = weekH + row * cellH + cellH / 2f;
            String date = Dates.fromYmd(year, month, day);
            boolean isSel = date.equals(selected);
            boolean isToday = date.equals(today);
            Integer n = counts.get(date);
            boolean hasRecords = n != null;

            float r = Math.min(cellW, cellH) * 0.36f;
            if (isSel) {
                pCircle.setColor(0xFF4C7DF0);
                canvas.drawCircle(cx, cy, r, pCircle);
            } else if (isToday) {
                pRing.setColor(0xFF4C7DF0);
                canvas.drawCircle(cx, cy, r, pRing);
            }

            pDay.setColor(isSel ? 0xFFFFFFFF : isToday ? 0xFF4C7DF0 : 0xFF212B36);
            String s = String.valueOf(day);
            canvas.drawText(s, cx - pDay.measureText(s) / 2f,
                    cy - (pDay.ascent() + pDay.descent()) / 2f, pDay);

            if (hasRecords) {
                pDot.setColor(isSel ? 0xFFFFFFFF : 0xFFE8556D);
                canvas.drawCircle(cx, cy + r * 0.78f, dp(2.2f), pDot);
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_UP) {
            int col = (int) (event.getX() / cellW);
            int row = (int) ((event.getY() - weekH) / cellH);
            if (col >= 0 && col < 7 && row >= 0 && row < 6) {
                int idx = row * 7 + col;
                int offset = Dates.firstWeekday(year, month);
                int day = idx - offset + 1;
                int days = Dates.daysInMonth(year, month);
                if (day >= 1 && day <= days) {
                    String date = Dates.fromYmd(year, month, day);
                    if (!date.equals(selected)) {
                        selected = date;
                        invalidate();
                    }
                    performClick();
                    if (listener != null) {
                        listener.onDateSelected(date);
                    }
                    return true;
                }
            }
        }
        return true;
    }

    @Override
    public boolean performClick() {
        super.performClick();
        return true;
    }

    private float dp(float v) {
        return v * density + 0.5f;
    }
}
