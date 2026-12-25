package com.babywords.record;

public class Record {
    public static final int BIT_LISTEN = 1;
    public static final int BIT_SAY = 2;
    public static final int BIT_READ = 4;

    public final long id;
    public final int lang;
    public final String content;
    public final String date;
    public final int mastery;

    public Record(long id, int lang, String content, String date, int mastery) {
        this.id = id;
        this.lang = lang;
        this.content = content;
        this.date = date;
        this.mastery = mastery;
    }

    public boolean has(int bit) {
        return (mastery & bit) != 0;
    }
}
