package com.babywords.record;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

/**
 * 词汇量增长图：按真实日期跨度绘制累计折线，叠加每日新增细柱。
 * App 统计页与 PDF 成长报告共用 drawSeries(),保证两者口径与视觉一致。
 */
public class LineChartView extends View {

    private static final int C_PRIMARY = 0xFF4C7DF0;
    private static final int C_TRACK = 0xFFE8ECF4;
    private static final int C_SEC = 0xFF6B7A90;

    private static final Paint DOT_CORE = new Paint(Paint.ANTI_ALIAS_FLAG);
    static {
        DOT_CORE.setColor(0xFFFFFFFF);
        DOT_CORE.setStyle(Paint.Style.FILL);
    }

    private List<String> dates = new ArrayList<String>();
    private List<Integer> daily = new ArrayList<Integer>();
    private List<Integer> cumulative = new ArrayList<Integer>();

    private float[] ptsX = new float[0];
    private float[] ptsY = new float[0];
    /** {chartL, chartT, chartR, chartB, dotR} */
    private float[] bounds;
    private int touchIndex = -1;

    private final Paint pLine = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pFill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pGrid = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pText = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pLabel = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pDot = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pBar = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pEmpty = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pCursor = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pTipBg = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pTipMain = new Paint(Paint.ANTI_ALIAS_FLAG);

    public LineChartView(Context ctx, AttributeSet attrs) {
        super(ctx, attrs);
        float d = getResources().getDisplayMetrics().density;
        pLine.setStyle(Paint.Style.STROKE);
        pLine.setStrokeWidth(2.5f * d);
        pLine.setColor(C_PRIMARY);
        pLine.setStrokeCap(Paint.Cap.ROUND);
        pLine.setStrokeJoin(Paint.Join.ROUND);
        pFill.setStyle(Paint.Style.FILL);
        pGrid.setStyle(Paint.Style.STROKE);
        pGrid.setStrokeWidth(Math.max(1f, 0.8f * d));
        pGrid.setColor(C_TRACK);
        pText.setTextSize(10 * d);
        pText.setColor(C_SEC);
        pLabel.setTextSize(11 * d);
        pLabel.setColor(C_PRIMARY);
        pLabel.setFakeBoldText(true);
        pDot.setColor(C_PRIMARY);
        pDot.setStyle(Paint.Style.FILL);
        pBar.setColor(0x33324FC7);
        pBar.setStyle(Paint.Style.FILL);
        pEmpty.setTextSize(14 * d);
        pEmpty.setColor(C_SEC);
        pEmpty.setTextAlign(Paint.Align.CENTER);
        pCursor.setStyle(Paint.Style.STROKE);
        pCursor.setStrokeWidth(1.2f * d);
        pCursor.setColor(0x668DA6D8);
        pTipBg.setColor(0xFF263246);
        pTipBg.setStyle(Paint.Style.FILL);
        pTipMain.setTextSize(11.5f * d);
        pTipMain.setColor(0xFFFFFFFF);
        pTipMain.setFakeBoldText(true);
    }

    /** dateCountDesc 为 Db.dateCounts() 的结果：按日期降序,每行为 {yyyy-MM-dd, 当日词数} */
    public void setData(List<String[]> dateCountDesc) {
        int n = dateCountDesc.size();
        dates = new ArrayList<String>(n);
        daily = new ArrayList<Integer>(n);
        cumulative = new ArrayList<Integer>(n);
        int run = 0;
        for (int i = n - 1; i >= 0; i--) {
            String[] row = dateCountDesc.get(i);
            int c = Integer.parseInt(row[1]);
            run += c;
            dates.add(row[0]);
            daily.add(c);
            cumulative.add(run);
        }
        ptsX = new float[n];
        ptsY = new float[n];
        bounds = null;
        touchIndex = -1;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (dates.isEmpty()) {
            canvas.drawText(getResources().getString(R.string.chart_empty),
                    getWidth() / 2f, getHeight() / 2f, pEmpty);
            return;
        }
        bounds = drawSeries(canvas, dates, daily, cumulative,
                0, 0, getWidth(), getHeight(),
                pLine, pGrid, pText, pLabel, pDot, pFill, true, pBar,
                ptsX, ptsY);
        if (bounds != null && touchIndex >= 0 && touchIndex < dates.size()) {
            drawTooltip(canvas, touchIndex);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (dates.isEmpty() || bounds == null) {
            return super.onTouchEvent(event);
        }
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_MOVE) {
            int idx = nearestIndex(event.getX());
            if (idx != touchIndex) {
                touchIndex = idx;
                invalidate();
            }
            // 不调用 requestDisallowInterceptTouchEvent,保证父级 ScrollView 纵向滚动仍可接管
            return true;
        }
        if (action == MotionEvent.ACTION_CANCEL) {
            if (touchIndex >= 0) {
                touchIndex = -1;
                invalidate();
            }
            return true;
        }
        return true;
    }

    private int nearestIndex(float x) {
        int best = 0;
        float dist = Math.abs(ptsX[0] - x);
        for (int i = 1; i < ptsX.length; i++) {
            float d = Math.abs(ptsX[i] - x);
            if (d < dist) {
                dist = d;
                best = i;
            }
        }
        return best;
    }

    private void drawTooltip(Canvas canvas, int i) {
        float hx = ptsX[i];
        float hy = ptsY[i];
        float dotR = bounds[4];
        float chartL = bounds[0], chartT = bounds[1], chartR = bounds[2], chartB = bounds[3];

        canvas.drawLine(hx, chartT, hx, chartB, pCursor);
        canvas.drawCircle(hx, hy, dotR * 1.75f, pDot);
        canvas.drawCircle(hx, hy, dotR * 0.7f, DOT_CORE);

        String text = Dates.shortMd(dates.get(i)) + "  +" + daily.get(i)
                + " 词 · 累计 " + cumulative.get(i) + " 词";
        float bw = pTipMain.measureText(text) + 22;
        float bh = pTipMain.getTextSize() + 16;
        float bx = hx - bw / 2f;
        if (bx < chartL) {
            bx = chartL;
        }
        if (bx + bw > chartR) {
            bx = chartR - bw;
        }
        float by = hy - bh - 14;
        if (by < 0) {
            by = Math.min(hy + 14, chartB - bh);
        }
        canvas.drawRoundRect(new RectF(bx, by, bx + bw, by + bh), 8, 8, pTipBg);
        canvas.drawText(text, bx + 11, by + pTipMain.getTextSize() + 2, pTipMain);
    }

    /**
     * App 内视图与 PDF 导出共用的累计折线绘制。坐标/字号单位由调用方决定(px 或 pt)。
     * X 轴按真实日期天数定位,纵轴自动取整刻度,底部细柱表示每日新增。
     * outX/outY 可传 null;当传入长度不小于 n 时回填各点坐标。
     * 返回 {chartL, chartT, chartR, chartB, dotR},空间不足返回 null。
     */
    public static float[] drawSeries(Canvas canvas, List<String> dates, List<Integer> daily, List<Integer> cum,
                                     float left, float top, float right, float bottom,
                                     Paint lineP, Paint gridP, Paint textP, Paint labelP,
                                     Paint dotP, Paint fillP, boolean gradient, Paint barP,
                                     float[] outX, float[] outY) {
        int n = dates.size();
        if (n == 0) {
            return null;
        }

        int maxCum = 1;
        int maxDaily = 1;
        for (int i = 0; i < n; i++) {
            if (cum.get(i) > maxCum) {
                maxCum = cum.get(i);
            }
            if (daily != null && daily.get(i) > maxDaily) {
                maxDaily = daily.get(i);
            }
        }
        int step = niceStep(maxCum / 3.0);
        int topV = step * (int) Math.ceil(maxCum / (double) step);
        int ticks = topV / step;
        if (ticks < 2) {
            step = Math.max(1, step / 2);
            topV = step * (int) Math.ceil(maxCum / (double) step);
            ticks = topV / step;
        }
        String topLabel = String.valueOf(topV);
        float yAxisW = Math.max(textP.getTextSize() * 2.0f,
                labelP.measureText(topLabel) + textP.getTextSize() * 0.5f);
        float chartL = left + yAxisW + 6;
        float chartR = right - 4;
        float chartT = top + labelP.getTextSize() * 1.5f;
        float chartB = bottom - textP.getTextSize() * 1.8f;
        if (chartR - chartL < 16 || chartB - chartT < 16) {
            return null;
        }
        float h = chartB - chartT;
        float w = chartR - chartL;

        // 纵向网格与 Y 轴刻度
        textP.setTextAlign(Paint.Align.RIGHT);
        for (int i = 0; i <= ticks; i++) {
            float gy = chartB - h * i / ticks;
            canvas.drawLine(chartL, gy, chartR, gy, gridP);
            String v = String.valueOf(step * i);
            canvas.drawText(v, chartL - 6, gy + textP.getTextSize() * 0.35f, textP);
        }
        textP.setTextAlign(Paint.Align.LEFT);

        long d0 = Dates.dayNumber(dates.get(0));
        long d1 = Dates.dayNumber(dates.get(n - 1));
        long span = d1 - d0;

        float[] xs = (outX != null && outX.length >= n) ? outX : new float[n];
        float[] ys = (outY != null && outY.length >= n) ? outY : new float[n];
        for (int i = 0; i < n; i++) {
            xs[i] = (n == 1 || span <= 0)
                    ? (chartL + chartR) / 2f
                    : chartL + w * (Dates.dayNumber(dates.get(i)) - d0) / (float) span;
            ys[i] = chartB - h * cum.get(i) / topV;
        }

        // 每日新增细柱(次要信息,不超过图高 24%)
        if (barP != null && daily != null) {
            float barMaxH = h * 0.24f;
            float slot = Math.min(n, Math.max(span + 1, 1));
            float barW = Math.max(1.5f, Math.min(7f, (w / slot) * 0.55f));
            for (int i = 0; i < n; i++) {
                float bh = barMaxH * daily.get(i) / maxDaily;
                if (bh >= 0.8f) {
                    canvas.drawRect(xs[i] - barW / 2f, chartB - bh, xs[i] + barW / 2f, chartB, barP);
                }
            }
        }

        // 累计面积与折线
        Path fill = new Path();
        Path path = new Path();
        for (int i = 0; i < n; i++) {
            if (i == 0) {
                path.moveTo(xs[i], ys[i]);
                fill.moveTo(xs[i], chartB);
                fill.lineTo(xs[i], ys[i]);
            } else {
                path.lineTo(xs[i], ys[i]);
                fill.lineTo(xs[i], ys[i]);
            }
        }
        fill.lineTo(xs[n - 1], chartB);
        fill.close();

        int lineColor = lineP.getColor();
        if (gradient) {
            fillP.setShader(new LinearGradient(0, chartT, 0, chartB,
                    (lineColor & 0x00FFFFFF) | 0x30000000, lineColor & 0x00FFFFFF,
                    Shader.TileMode.CLAMP));
        } else {
            fillP.setShader(null);
            fillP.setColor((lineColor & 0x00FFFFFF) | 0x22000000);
        }
        canvas.drawPath(fill, fillP);
        fillP.setShader(null);
        canvas.drawPath(path, lineP);

        float dotR = Math.max(lineP.getStrokeWidth() * 0.9f, 2f);
        if (n <= 60 && daily != null) {
            for (int i = 0; i < n - 1; i++) {
                if (daily.get(i) > 0) {
                    canvas.drawCircle(xs[i], ys[i], dotR, dotP);
                }
            }
        }
        // 终点高亮
        canvas.drawCircle(xs[n - 1], ys[n - 1], dotR * 1.55f, dotP);
        canvas.drawCircle(xs[n - 1], ys[n - 1], dotR * 0.62f, DOT_CORE);

        String lastLabel = String.valueOf(cum.get(n - 1));
        float lw = labelP.measureText(lastLabel);
        float lx = Math.min(Math.max(xs[n - 1] - lw / 2f, chartL), chartR - lw);
        canvas.drawText(lastLabel, lx, chartT - labelP.getTextSize() * 0.3f, labelP);

        // X 轴日期标签:智能抽样,避免重叠与出界
        int tickCount = w > textP.getTextSize() * 8 ? 4 : 3;
        if (n == 1) {
            tickCount = 1;
        }
        float lastEnd = -1;
        int start = 0;
        for (int k = 0; k < tickCount; k++) {
            float target = tickCount == 1 ? (chartL + chartR) / 2f
                    : chartL + w * k / (float) (tickCount - 1);
            int idx = start;
            float best = Math.abs(xs[start] - target);
            for (int j = start + 1; j < n; j++) {
                float dd = Math.abs(xs[j] - target);
                if (dd < best) {
                    best = dd;
                    idx = j;
                }
            }
            start = idx;
            String lbl = Dates.shortMd(dates.get(idx));
            float tw = textP.measureText(lbl);
            float tx = Math.max(chartL, Math.min(chartR - tw, xs[idx] - tw / 2f));
            if (tx < lastEnd + 6) {
                continue;
            }
            canvas.drawText(lbl, tx, bottom - textP.getTextSize() * 0.25f, textP);
            lastEnd = tx + tw;
        }
        return new float[]{chartL, chartT, chartR, chartB, dotR};
    }

    private static int niceStep(double raw) {
        if (raw <= 1) {
            return 1;
        }
        double exp = Math.pow(10, Math.floor(Math.log10(raw)));
        double f = raw / exp;
        int m = f <= 1 ? 1 : (f <= 2 ? 2 : (f <= 5 ? 5 : 10));
        return (int) (m * exp);
    }
}
