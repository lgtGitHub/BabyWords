package com.babywords.record;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class Db extends SQLiteOpenHelper {

    public static final int LANG_EN = 0;
    public static final int LANG_ZH = 1;

    private static Db instance;

    public static synchronized Db get(Context ctx) {
        if (instance == null) {
            instance = new Db(ctx.getApplicationContext());
        }
        return instance;
    }

    private Db(Context ctx) {
        super(ctx, "babywords.db", null, 2);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE records(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "lang INTEGER NOT NULL," +
                "content TEXT NOT NULL," +
                "date TEXT NOT NULL," +
                "mastery INTEGER NOT NULL," +
                "created_at INTEGER NOT NULL," +
                "updated_at INTEGER NOT NULL)");
        db.execSQL("CREATE UNIQUE INDEX idx_word ON records(lang, content)");
        db.execSQL("CREATE INDEX idx_date ON records(date)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // v2: mastery 由单选值 0/1/2 改为位掩码 会听=1 会说=2 会认=4
        if (oldVersion < 2) {
            db.execSQL("UPDATE records SET mastery = CASE mastery" +
                    " WHEN 0 THEN 1 WHEN 1 THEN 2 WHEN 2 THEN 4 ELSE 3 END");
        }
    }

    public List<Record> byDate(String date, int lang) {
        List<Record> out = new ArrayList<Record>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id,lang,content,date,mastery FROM records WHERE date=? AND lang=? ORDER BY updated_at DESC",
                new String[]{date, String.valueOf(lang)});
        while (c.moveToNext()) {
            out.add(new Record(c.getLong(0), c.getInt(1), c.getString(2), c.getString(3), c.getInt(4)));
        }
        c.close();
        return out;
    }

    public List<Record> allRecords() {
        List<Record> out = new ArrayList<Record>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id,lang,content,date,mastery FROM records ORDER BY date ASC, updated_at ASC", null);
        while (c.moveToNext()) {
            out.add(new Record(c.getLong(0), c.getInt(1), c.getString(2), c.getString(3), c.getInt(4)));
        }
        c.close();
        return out;
    }

    public boolean add(int lang, String content, String date, int mastery) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        boolean isNew = false;
        try {
            Cursor c = db.rawQuery("SELECT id FROM records WHERE lang=? AND content=?",
                    new String[]{String.valueOf(lang), content});
            long now = System.currentTimeMillis();
            if (c.moveToFirst()) {
                long id = c.getLong(0);
                c.close();
                ContentValues v = new ContentValues();
                v.put("mastery", mastery);
                v.put("updated_at", now);
                db.update("records", v, "id=?", new String[]{String.valueOf(id)});
            } else {
                c.close();
                ContentValues v = new ContentValues();
                v.put("lang", lang);
                v.put("content", content);
                v.put("date", date);
                v.put("mastery", mastery);
                v.put("created_at", now);
                v.put("updated_at", now);
                db.insert("records", null, v);
                isNew = true;
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        return isNew;
    }

    public boolean update(long id, String content, String date, int mastery) {
        ContentValues v = new ContentValues();
        v.put("content", content);
        v.put("date", date);
        v.put("mastery", mastery);
        v.put("updated_at", System.currentTimeMillis());
        try {
            return getWritableDatabase().update("records", v, "id=?",
                    new String[]{String.valueOf(id)}) > 0;
        } catch (SQLiteConstraintException e) {
            return false;
        }
    }

    public void delete(long id) {
        getWritableDatabase().delete("records", "id=?", new String[]{String.valueOf(id)});
    }

    public int countAll(int lang) {
        return scalar("SELECT COUNT(*) FROM records WHERE lang=" + lang);
    }

    public int countAll() {
        return scalar("SELECT COUNT(*) FROM records");
    }

    /** 统计近 N 天(含 fromDate 当天)新增的词数,日期格式 yyyy-MM-dd */
    public int countSince(String fromDate) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM records WHERE date >= ?", new String[]{fromDate});
        int n = c.moveToFirst() ? c.getInt(0) : 0;
        c.close();
        return n;
    }

    public int countByLang(int lang) {
        return scalar("SELECT COUNT(*) FROM records WHERE lang=" + lang);
    }

    public int countMonth(String monthPrefix, int lang) {
        return scalar("SELECT COUNT(*) FROM records WHERE date LIKE '" + monthPrefix + "%' AND lang=" + lang);
    }

    public int countMastery(int bit, int lang) {
        return scalar("SELECT COUNT(*) FROM records WHERE (mastery & " + bit + ") != 0 AND lang=" + lang);
    }

    public int countMastery(int bit) {
        return scalar("SELECT COUNT(*) FROM records WHERE (mastery & " + bit + ") != 0");
    }

    public List<String[]> dateCounts(int lang) {
        List<String[]> out = new ArrayList<String[]>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT date, COUNT(*) FROM records WHERE lang=" + lang + " GROUP BY date ORDER BY date DESC", null);
        while (c.moveToNext()) {
            out.add(new String[]{c.getString(0), String.valueOf(c.getInt(1))});
        }
        c.close();
        return out;
    }

    /** 不区分语言的按日新增统计,按日期降序 */
    public List<String[]> dateCounts() {
        List<String[]> out = new ArrayList<String[]>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT date, COUNT(*) FROM records GROUP BY date ORDER BY date DESC", null);
        while (c.moveToNext()) {
            out.add(new String[]{c.getString(0), String.valueOf(c.getInt(1))});
        }
        c.close();
        return out;
    }

    private int scalar(String sql) {
        Cursor c = getReadableDatabase().rawQuery(sql, null);
        int n = c.moveToFirst() ? c.getInt(0) : 0;
        c.close();
        return n;
    }
}
