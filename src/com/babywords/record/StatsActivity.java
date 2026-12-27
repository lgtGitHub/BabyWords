package com.babywords.record;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.util.List;

public class StatsActivity extends Activity implements View.OnClickListener {

    private Db db;
    private int filter = Db.LANG_EN;

    private Button btnEn;
    private Button btnZh;
    private TextView tvTotal;
    private TextView tvMonth;
    private TextView tvEnCount;
    private TextView tvZhCount;
    private TextView tvListenCount;
    private TextView tvSayCount;
    private TextView tvReadCount;
    private View vListenFill, vListenSpace;
    private View vSayFill, vSaySpace;
    private View vReadFill, vReadSpace;
    private LinearLayout llDates;
    private TextView tvDaysSummary;
    private TextView tvChartHint;
    private LineChartView chartGrowth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);
        db = Db.get(this);

        btnEn = (Button) findViewById(R.id.btnFilterEn);
        btnZh = (Button) findViewById(R.id.btnFilterZh);
        tvTotal = (TextView) findViewById(R.id.tvTotal);
        tvMonth = (TextView) findViewById(R.id.tvMonth);
        tvEnCount = (TextView) findViewById(R.id.tvEn);
        tvZhCount = (TextView) findViewById(R.id.tvZh);
        tvListenCount = (TextView) findViewById(R.id.tvListenCount);
        tvSayCount = (TextView) findViewById(R.id.tvSayCount);
        tvReadCount = (TextView) findViewById(R.id.tvReadCount);
        vListenFill = findViewById(R.id.vListenFill);
        vListenSpace = findViewById(R.id.vListenSpace);
        vSayFill = findViewById(R.id.vSayFill);
        vSaySpace = findViewById(R.id.vSaySpace);
        vReadFill = findViewById(R.id.vReadFill);
        vReadSpace = findViewById(R.id.vReadSpace);
        llDates = (LinearLayout) findViewById(R.id.llDates);
        tvDaysSummary = (TextView) findViewById(R.id.tvDaysSummary);
        tvChartHint = (TextView) findViewById(R.id.tvChartHint);
        chartGrowth = (LineChartView) findViewById(R.id.chartGrowth);

        int[] ids = {R.id.btnFilterEn, R.id.btnFilterZh, R.id.btnNavRecords, R.id.btnExport};
        for (int id : ids) {
            findViewById(id).setOnClickListener(this);
        }

        populate();
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btnFilterEn) {
            filter = Db.LANG_EN;
        } else if (id == R.id.btnFilterZh) {
            filter = Db.LANG_ZH;
        } else if (id == R.id.btnNavRecords) {
            finish();
            return;
        } else if (id == R.id.btnExport) {
            pickPdfStyle();
            return;
        }
        populate();
    }

    private void populate() {
        btnEn.setBackgroundResource(filter == Db.LANG_EN ? R.drawable.seg_active_primary : R.drawable.seg_transparent);
        btnEn.setTextColor(filter == Db.LANG_EN ? 0xFFFFFFFF : 0xFF6B7A90);
        btnZh.setBackgroundResource(filter == Db.LANG_ZH ? R.drawable.seg_active_zh : R.drawable.seg_transparent);
        btnZh.setTextColor(filter == Db.LANG_ZH ? 0xFFFFFFFF : 0xFF6B7A90);

        tvTotal.setText(String.valueOf(db.countAll(filter)));
        tvMonth.setText(String.valueOf(db.countMonth(Dates.monthPrefix(), filter)));
        tvEnCount.setText(String.valueOf(db.countByLang(Db.LANG_EN)));
        tvZhCount.setText(String.valueOf(db.countByLang(Db.LANG_ZH)));

        int listen = db.countMastery(Record.BIT_LISTEN, filter);
        int say = db.countMastery(Record.BIT_SAY, filter);
        int read = db.countMastery(Record.BIT_READ, filter);
        int total = db.countAll(filter);
        tvListenCount.setText(String.valueOf(listen));
        tvSayCount.setText(String.valueOf(say));
        tvReadCount.setText(String.valueOf(read));
        setBar(vListenFill, vListenSpace, listen, total);
        setBar(vSayFill, vSaySpace, say, total);
        setBar(vReadFill, vReadSpace, read, total);

        List<String[]> rows = db.dateCounts(filter);
        chartGrowth.setData(rows);
        tvChartHint.setText(getString(R.string.chart_hint, total, rows.size()));
        tvDaysSummary.setText(getString(R.string.days_summary, rows.size()));

        llDates.removeAllViews();
        if (rows.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText(R.string.empty_stats);
            empty.setTextColor(0xFF6B7A90);
            empty.setTextSize(14);
            empty.setPadding(0, dp(8), 0, dp(8));
            llDates.addView(empty);
            return;
        }

        int max = 1;
        for (String[] row : rows) {
            int n = Integer.parseInt(row[1]);
            if (n > max) {
                max = n;
            }
        }
        LayoutInflater inflater = getLayoutInflater();
        for (final String[] row : rows) {
            View item = inflater.inflate(R.layout.item_date_stat, llDates, false);
            TextView tvDate = (TextView) item.findViewById(R.id.tvDate);
            TextView tvCount = (TextView) item.findViewById(R.id.tvCount);
            View fill = item.findViewById(R.id.vFill);
            View space = item.findViewById(R.id.vSpace);
            final int count = Integer.parseInt(row[1]);
            tvDate.setText(Dates.shortDate(row[0]));
            tvCount.setText(String.valueOf(count));
            setBar(fill, space, count, max);
            item.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent it = new Intent(StatsActivity.this, MainActivity.class);
                    it.putExtra("date", row[0]);
                    it.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(it);
                    finish();
                }
            });
            llDates.addView(item);
        }
    }

    private void pickPdfStyle() {
        if (db.countAll(Db.LANG_EN) + db.countAll(Db.LANG_ZH) == 0) {
            Toast.makeText(this, R.string.toast_no_records, Toast.LENGTH_SHORT).show();
            return;
        }
        View view = getLayoutInflater().inflate(R.layout.dialog_export_style, null);
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(view);
        dialog.setCanceledOnTouchOutside(true);
        Window win = dialog.getWindow();
        if (win != null) {
            win.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            win.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            win.setDimAmount(0.45f);
            WindowManager.LayoutParams lp = win.getAttributes();
            lp.width = Math.min((int) (getResources().getDisplayMetrics().widthPixels * 0.92f), dp(380));
            lp.height = Math.min((int) (getResources().getDisplayMetrics().heightPixels * 0.82f), dp(560));
            win.setAttributes(lp);
        }

        View.OnClickListener pick = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int style = -1;
                int id = v.getId();
                if (id == R.id.llStyleReport) {
                    style = PdfExporter.STYLE_REPORT;
                } else if (id == R.id.llStyleCards) {
                    style = PdfExporter.STYLE_CARDS;
                } else if (id == R.id.llStyleTable) {
                    style = PdfExporter.STYLE_TABLE;
                } else if (id == R.id.llStyleCalendar) {
                    style = PdfExporter.STYLE_CALENDAR;
                } else if (id == R.id.llStyleFlashcard) {
                    style = PdfExporter.STYLE_FLASHCARD;
                } else if (id == R.id.llStyleTimeline) {
                    style = PdfExporter.STYLE_TIMELINE;
                }
                dialog.dismiss();
                if (style >= 0) {
                    previewExport(style);
                }
            }
        };
        int[] ids = {R.id.llStyleReport, R.id.llStyleCards, R.id.llStyleTable,
                R.id.llStyleCalendar, R.id.llStyleFlashcard, R.id.llStyleTimeline};
        for (int id : ids) {
            view.findViewById(id).setOnClickListener(pick);
        }
        view.findViewById(R.id.btnCancelExportStyle).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    private void previewExport(int style) {
        try {
            File base = getExternalFilesDir(android.os.Environment.DIRECTORY_DOCUMENTS);
            if (base == null) {
                base = getFilesDir();
            }
            File dir = new File(base, "pdf");
            if (!dir.exists()) {
                dir.mkdirs();
            }
            final File out = new File(dir,
                    "启蒙记录-" + PdfExporter.styleFile(style) + "-" + Dates.today() + ".pdf");
            ExportPreview.generateAndShow(this, style, out, db.allRecords(),
                    new ExportPreview.OnReselect() {
                        @Override
                        public void onReselect() {
                            pickPdfStyle();
                        }
                    });
        } catch (Exception e) {
            android.util.Log.e("BabyWords", "PDF export failed", e);
            ExportPreview.showError(this, e);
        }
    }

    private void setBar(View fill, View space, int count, int total) {
        LinearLayout.LayoutParams lpFill = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.MATCH_PARENT, count);
        fill.setLayoutParams(lpFill);
        LinearLayout.LayoutParams lpSpace = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.MATCH_PARENT, Math.max(total - count, 0));
        space.setLayoutParams(lpSpace);
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
    }
}
