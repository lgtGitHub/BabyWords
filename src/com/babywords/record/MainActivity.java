package com.babywords.record;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends Activity implements View.OnClickListener {

    private Db db;
    private String currentDate;
    private int lang = Db.LANG_EN;

    private TextView tvMonth;
    private TextView tvDate;
    private TextView tvDayCount;
    private Button btnLangEn;
    private Button btnLangZh;
    private CalendarView calendar;
    private LinearLayout llDayRecords;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        db = Db.get(this);

        SharedPreferences prefs = getSharedPreferences("settings", MODE_PRIVATE);
        lang = prefs.getInt("lang", Db.LANG_EN);
        String extra = getIntent().getStringExtra("date");
        currentDate = extra != null ? extra : Dates.today();

        tvMonth = (TextView) findViewById(R.id.tvMonth);
        tvDate = (TextView) findViewById(R.id.tvDate);
        tvDayCount = (TextView) findViewById(R.id.tvDayCount);
        btnLangEn = (Button) findViewById(R.id.btnLangEn);
        btnLangZh = (Button) findViewById(R.id.btnLangZh);
        calendar = (CalendarView) findViewById(R.id.calendar);
        llDayRecords = (LinearLayout) findViewById(R.id.llDayRecords);
        tvEmpty = (TextView) findViewById(R.id.tvEmpty);

        calendar.setListener(new CalendarView.Listener() {
            @Override
            public void onDateSelected(String date) {
                currentDate = date;
                refresh();
            }
        });

        int[] ids = {R.id.btnLangEn, R.id.btnLangZh, R.id.btnCalPrev, R.id.btnCalNext,
                R.id.btnToday, R.id.btnAdd, R.id.btnNavStats};
        for (int id : ids) {
            findViewById(id).setOnClickListener(this);
        }

        refresh();
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btnLangEn) {
            lang = Db.LANG_EN;
            saveLang();
            refresh();
        } else if (id == R.id.btnLangZh) {
            lang = Db.LANG_ZH;
            saveLang();
            refresh();
        } else if (id == R.id.btnCalPrev) {
            currentDate = Dates.shiftMonth(currentDate, -1);
            refresh();
        } else if (id == R.id.btnCalNext) {
            currentDate = Dates.shiftMonth(currentDate, 1);
            refresh();
        } else if (id == R.id.btnToday) {
            currentDate = Dates.today();
            refresh();
        } else if (id == R.id.btnAdd) {
            showEditDialog(null);
        } else if (id == R.id.btnNavStats) {
            startActivity(new Intent(this, StatsActivity.class));
        }
    }

    private void saveLang() {
        getSharedPreferences("settings", MODE_PRIVATE).edit().putInt("lang", lang).apply();
    }

    private void refresh() {
        boolean en = lang == Db.LANG_EN;
        btnLangEn.setBackgroundResource(en ? R.drawable.seg_active_primary : R.drawable.seg_transparent);
        btnLangEn.setTextColor(en ? 0xFFFFFFFF : 0xFF6B7A90);
        btnLangZh.setBackgroundResource(en ? R.drawable.seg_transparent : R.drawable.seg_active_zh);
        btnLangZh.setTextColor(en ? 0xFF6B7A90 : 0xFFFFFFFF);

        int[] ymd = Dates.ymd(currentDate);
        tvMonth.setText(Dates.monthTitle(ymd[0], ymd[1]));

        Map<String, Integer> counts = new HashMap<String, Integer>();
        String prefix = String.format(java.util.Locale.US, "%04d-%02d", ymd[0], ymd[1] + 1);
        for (String[] row : db.dateCounts(lang)) {
            if (row[0].startsWith(prefix)) {
                counts.put(row[0], Integer.parseInt(row[1]));
            }
        }
        calendar.setMonth(ymd[0], ymd[1], counts);
        calendar.setSelected(currentDate);

        tvDate.setText(Dates.formatCn(currentDate));
        List<Record> list = db.byDate(currentDate, lang);
        llDayRecords.removeAllViews();
        LayoutInflater inflater = getLayoutInflater();
        for (final Record r : list) {
            View row = RecordRow.create(this, inflater, r,
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            showEditDialog(r);
                        }
                    },
                    new View.OnLongClickListener() {
                        @Override
                        public boolean onLongClick(View v) {
                            confirmDelete(r);
                            return true;
                        }
                    });
            llDayRecords.addView(row);
        }
        tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
        tvDayCount.setText(getString(R.string.day_count, list.size()));
    }

    private void showEditDialog(final Record rec) {
        View view = getLayoutInflater().inflate(R.layout.dialog_edit, null);
        final TextView tvLangLabel = (TextView) view.findViewById(R.id.tvLangLabel);
        final EditText etWord = (EditText) view.findViewById(R.id.etWord);
        final Button rbListen = (Button) view.findViewById(R.id.rbListen);
        final Button rbSay = (Button) view.findViewById(R.id.rbSay);
        final Button rbRead = (Button) view.findViewById(R.id.rbRead);
        final TextView tvPickDate = (TextView) view.findViewById(R.id.tvPickDate);
        final String[] picked = {rec == null ? currentDate : rec.date};
        final int recLang = rec == null ? lang : rec.lang;

        final boolean[] mastery = rec == null
                ? new boolean[]{true, true, false}
                : new boolean[]{rec.has(Record.BIT_LISTEN), rec.has(Record.BIT_SAY), rec.has(Record.BIT_READ)};
        final Button[] masteryBtns = {rbListen, rbSay, rbRead};

        tvLangLabel.setText(recLang == Db.LANG_EN ? R.string.lang_en : R.string.lang_zh);
        etWord.setText(rec == null ? "" : rec.content);
        tvPickDate.setText(Dates.formatCn(picked[0]));

        View.OnClickListener toggle = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                for (int i = 0; i < 3; i++) {
                    if (masteryBtns[i] == v) {
                        mastery[i] = !mastery[i];
                    }
                }
                restyleMastery(masteryBtns, mastery);
            }
        };
        rbListen.setOnClickListener(toggle);
        rbSay.setOnClickListener(toggle);
        rbRead.setOnClickListener(toggle);
        restyleMastery(masteryBtns, mastery);

        tvPickDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int[] ymd = Dates.ymd(picked[0]);
                new DatePickerDialog(MainActivity.this, new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker dp, int year, int month, int day) {
                        picked[0] = Dates.fromYmd(year, month, day);
                        tvPickDate.setText(Dates.formatCn(picked[0]));
                    }
                }, ymd[0], ymd[1], ymd[2]).show();
            }
        });

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(rec == null ? R.string.add_word : R.string.edit_word);
        builder.setView(view);
        builder.setPositiveButton(R.string.save, null);
        builder.setNegativeButton(R.string.cancel, null);
        if (rec != null) {
            builder.setNeutralButton(R.string.delete, null);
        }
        final AlertDialog dialog = builder.create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String word = etWord.getText().toString().trim();
                if (word.length() == 0) {
                    Toast.makeText(MainActivity.this, R.string.toast_empty_word, Toast.LENGTH_SHORT).show();
                    return;
                }
                int mask = (mastery[0] ? Record.BIT_LISTEN : 0)
                        | (mastery[1] ? Record.BIT_SAY : 0)
                        | (mastery[2] ? Record.BIT_READ : 0);
                if (mask == 0) {
                    Toast.makeText(MainActivity.this, R.string.toast_mastery_required, Toast.LENGTH_SHORT).show();
                    return;
                }
                if (rec == null) {
                    boolean isNew = db.add(recLang, word, picked[0], mask);
                    Toast.makeText(MainActivity.this,
                            isNew ? R.string.toast_saved : R.string.toast_updated,
                            Toast.LENGTH_SHORT).show();
                } else {
                    boolean ok = db.update(rec.id, word, picked[0], mask);
                    if (!ok) {
                        Toast.makeText(MainActivity.this, R.string.toast_duplicate, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Toast.makeText(MainActivity.this, R.string.toast_saved, Toast.LENGTH_SHORT).show();
                }
                dialog.dismiss();
                refresh();
            }
        });

        if (rec != null) {
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    new AlertDialog.Builder(MainActivity.this)
                            .setTitle(R.string.delete_confirm_title)
                            .setMessage(rec.content)
                            .setPositiveButton(R.string.delete, new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface di, int which) {
                                    db.delete(rec.id);
                                    dialog.dismiss();
                                    refresh();
                                    Toast.makeText(MainActivity.this, R.string.toast_deleted, Toast.LENGTH_SHORT).show();
                                }
                            })
                            .setNegativeButton(R.string.cancel, null)
                            .show();
                }
            });
        }
    }

    private void restyleMastery(Button[] btns, boolean[] on) {
        int[] bgOn = {R.drawable.badge_listen, R.drawable.badge_say, R.drawable.badge_read};
        int[] fgOn = {R.color.m_listen, R.color.m_say, R.color.m_read};
        for (int i = 0; i < 3; i++) {
            btns[i].setBackgroundResource(on[i] ? bgOn[i] : R.drawable.seg_transparent);
            btns[i].setTextColor(on[i] ? getResources().getColor(fgOn[i]) : 0xFF6B7A90);
        }
    }

    private void confirmDelete(final Record rec) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_confirm_title)
                .setMessage(rec.content)
                .setPositiveButton(R.string.delete, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface di, int which) {
                        db.delete(rec.id);
                        refresh();
                        Toast.makeText(MainActivity.this, R.string.toast_deleted, Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
