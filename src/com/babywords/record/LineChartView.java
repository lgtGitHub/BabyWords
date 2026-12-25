package com.babywords.record;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LineChartView extends View {

    private List<String> dates = new ArrayList<String>();
    private List<Integer> cumulative = new ArrayList<Integer>();

    private final Paint pLine = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pFill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pGrid = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pText = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pLabel = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pDot = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pEmpty = new Paint(Paint.ANTI_ALIAS_FLAG);

    public LineChartView(Context ctx, AttributeSet attrs) {
        super(ctx, attrs);
        float d = getResources().getDisplayMetrics().density;
        pLine.setStyle(Paint.Style.STROKE);
        pLine.setStrokeWidth(2.5f * d);
        pLine.setColor(0xFF4C7DF0);
        pLine.setStrokeCap(Paint.Cap.ROUND);
        pLine.setStrokeJoin(Paint.Join.ROUND);
        pFill.setStyle(Paint.Style.FILL);
        pGrid.setStyle(Paint.Style.STROKE);
        pGrid.setStrokeWidth(Math.max(1f, d));
        pGrid.setColor(0xFFE8ECF4);
        pText.setTextSize(10 * d);
        pText.setColor(0xFF6B7A90);
        pLabel.setTextSize(11 * d);
        pLabel.setColor(0xFF4C7DF0);
        pLabel.setFakeBoldText(true);
        pDot.setColor(0xFF4C7DF0);
        pEmpty.setTextSize(14 * d);
        pEmpty.setColor(0xFF6B7A90);
        pEmpty.setTextAlign(Paint.Align.CENTER);
    }

    public void setData(List<String[]> dateCountDesc) {
        dates = new ArrayList<String>();
        cumulative = new ArrayList<Integer>();
        int run = 0;
        for (int i = dateCountDesc.size() - 1; i >= 0; i--) {
            String[] row = dateCountDesc.get(i);
            run += Integer.parseInt(row[1]);
            dates.add(row[0]);
            cumulative.add(run);
        }
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (dates.isEmpty()) {
            canvas.drawText("暂无数据", getWidth() / 2f, getHeight() / 2f, pEmpty);
            return;
        }
        drawSeries(canvas, dates, cumulative, 0, 0, getWidth(), getHeight(),
                pLine, pGrid, pText, pLabel, pDot, pFill, true);
    }

    /**
     * App 内视图与 PDF 导出共用的累计折线绘制。坐标/字号单位由调用方决定(px 或 pt)。
     */
    public static void drawSeries(Canvas canvas, List<String> dates, List<Integer> cum,
                                  float left, float top, float right, float bottom,
                                  Paint lineP, Paint gridP, Paint textP, Paint labelP,
                                  Paint dotP, Paint fillP, boolean gradient) {
        int n = dates.size();
        float labelH = textP.getTextSize() * 1.9f;
        float chartL = left + 6;
        float chartR = right - 6;
        float chartT = top + labelP.getTextSize() * 1.4f;
        float chartB = bottom - labelH;
        if (chartR - chartL < 16 || chartB - chartT < 16) {
            return;
        }

        float maxV = cum.get(n - 1);
        if (maxV <= 0) {
            maxV = 1;
        }

        for (int i = 0; i <= 2; i++) {
            float gy = chartB - (chartB - chartT) * i / 2f;
            canvas.drawLine(chartL, gy, chartR, gy, gridP);
        }

        Path fill = new Path();
        Path path = new Path();
        for (int i = 0; i < n; i++) {
            float x = n == 1 ? (chartL + chartR) / 2f
                    : chartL + (chartR - chartL) * i / (float) (n - 1);
            float y = chartB - (chartB - chartT) * cum.get(i) / maxV;
            if (i == 0) {
                path.moveTo(x, y);
                fill.moveTo(x, chartB);
                fill.lineTo(x, y);
            } else {
                path.lineTo(x, y);
                fill.lineTo(x, y);
            }
        }
        fill.lineTo(n == 1 ? chartL : chartR, chartB);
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

        float dotR = lineP.getStrokeWidth() * 1.2f;
        if (n <= 80) {
            for (int i = 0; i < n; i++) {
                float x = n == 1 ? (chartL + chartR) / 2f
                        : chartL + (chartR - chartL) * i / (float) (n - 1);
                float y = chartB - (chartB - chartT) * cum.get(i) / maxV;
                canvas.drawCircle(x, y, dotR, dotP);
            }
        }

        String lastLabel = String.valueOf(cum.get(n - 1));
        float lx = n == 1 ? (chartL + chartR) / 2f : chartR;
        canvas.drawText(lastLabel, lx - labelP.measureText(lastLabel) / 2f,
                chartT - labelP.getTextSize() * 0.35f, labelP);

        textP.setTextAlign(Paint.Align.LEFT);
        canvas.drawText(Dates.shortDate(dates.get(0)), chartL, bottom - textP.getTextSize() * 0.3f, textP);
        String end = Dates.shortDate(dates.get(n - 1));
        textP.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText(end, chartR, bottom - textP.getTextSize() * 0.3f, textP);
        textP.setTextAlign(Paint.Align.LEFT);
    }
}
