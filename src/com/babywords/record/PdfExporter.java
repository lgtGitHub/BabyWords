package com.babywords.record;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * 纯 android.graphics.pdf 实现,无第三方依赖。
 * 三种导出样式:0 成长报告 / 1 精美词卡 / 2 学习清单,均为 A4 自动分页。
 */
public final class PdfExporter {

    public static final int STYLE_REPORT = 0;
    public static final int STYLE_CARDS = 1;
    public static final int STYLE_TABLE = 2;

    static final float PW = 595, PH = 842;
    static final float M = 42;
    static final float CW = PW - 2 * M;
    static final float BOTTOM = PH - 40;

    static final int C_PRIMARY = 0xFF4C7DF0;
    static final int C_DARK = 0xFF212B36;
    static final int C_SEC = 0xFF6B7A90;
    static final int C_BG = 0xFFF6F8FC;
    static final int C_CARD = 0xFFFFFFFF;
    static final int C_DIV = 0xFFE3E8F2;
    static final int C_ZH = 0xFFE8556D;
    static final int C_TRACK = 0xFFE8ECF4;

    static final String[] M_TEXT = {"会听", "会说", "会认"};
    static final int[] M_FG = {0xFF4C7DF0, 0xFF2ECC71, 0xFFF5A623};
    static final int[] M_TINT = {0x1A4C7DF0, 0x1A2ECC71, 0x1AF5A623};
    static final int[] M_BIT = {Record.BIT_LISTEN, Record.BIT_SAY, Record.BIT_READ};

    private PdfExporter() {
    }

    public static void export(File out, int style, List<Record> records) throws IOException {
        PdfDocument doc = new PdfDocument();
        Typeface tf = font();
        try {
            if (style == STYLE_CARDS) {
                cards(doc, tf, records);
            } else if (style == STYLE_TABLE) {
                table(doc, tf, records);
            } else {
                report(doc, tf, records);
            }
            FileOutputStream fos = new FileOutputStream(out);
            try {
                doc.writeTo(fos);
            } finally {
                fos.close();
            }
        } finally {
            doc.close();
        }
    }

    private static Typeface font() {
        String[] candidates = {
                "/system/fonts/DroidSansFallback.ttf",
                "/system/fonts/NotoSansCJK-Regular.ttc",
                "/system/fonts/NotoSansCJK.ttc",
                "/system/fonts/NotoSansSC-Regular.otf",
                "/system/fonts/NotoSansSC-Regular.ttf",
                "/system/fonts/NotoSansSC.ttf",
        };
        for (String path : candidates) {
            File f = new File(path);
            if (f.exists()) {
                try {
                    Typeface t = Typeface.createFromFile(f);
                    if (t != null) {
                        return t;
                    }
                } catch (Exception ignored) {
                }
            }
        }
        // 兜底:扫描系统字体目录,找任何 CJK 字体(覆盖厂商 ROM)
        File[] files = new File("/system/fonts").listFiles();
        if (files != null) {
            for (File f : files) {
                String n = f.getName().toLowerCase(java.util.Locale.US);
                if ((n.endsWith(".ttc") || n.endsWith(".ttf") || n.endsWith(".otf"))
                        && (n.contains("cjk") || n.contains("hans") || n.contains("fallback")
                        || n.contains("opposans") || n.contains("misans") || n.contains("hmos"))) {
                    try {
                        Typeface t = Typeface.createFromFile(f);
                        if (t != null) {
                            return t;
                        }
                    } catch (Exception ignored) {
                    }
                }
            }
        }
        return Typeface.DEFAULT;
    }

    // ---------- 分页画册 ----------

    private static final class Book {
        final PdfDocument doc;
        final Typeface tf;
        final String title;
        PdfDocument.Page page;
        Canvas canvas;
        float y;
        int pageNo;

        Book(PdfDocument doc, Typeface tf, String title) {
            this.doc = doc;
            this.tf = tf;
            this.title = title;
        }

        void newPage() {
            if (page != null) {
                footer();
                doc.finishPage(page);
            }
            page = doc.startPage(new PdfDocument.PageInfo.Builder((int) PW, (int) PH, ++pageNo).create());
            canvas = page.getCanvas();
            canvas.drawColor(C_BG);
            y = M + 6;
            if (pageNo > 1) {
                Paint p = paint(tf, 7.5f, C_SEC, false);
                canvas.drawText(title, PW - M - tw(p, title), y + 4, p);
                y = M + 20;
            }
        }

        void finish() {
            if (page != null) {
                footer();
                doc.finishPage(page);
                page = null;
                canvas = null;
            }
        }

        void ensure(float h) {
            if (page == null || y + h > BOTTOM) {
                newPage();
            }
        }

        void footer() {
            Paint p = paint(tf, 7.5f, C_SEC, false);
            canvas.drawText("启蒙记录", M, PH - 18, p);
            String n = "- " + pageNo + " -";
            canvas.drawText(n, (PW - tw(p, n)) / 2f, PH - 18, p);
        }

        Paint p(float size, int color, boolean bold) {
            return paint(tf, size, color, bold);
        }
    }

    private static Paint paint(Typeface tf, float size, int color, boolean bold) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setTypeface(bold ? Typeface.create(tf, Typeface.BOLD) : tf);
        p.setTextSize(size);
        p.setColor(color);
        return p;
    }

    private static float tw(Paint p, String s) {
        return p.measureText(s);
    }

    /** 按字体实际度量把文字垂直居中到 yCenter */
    private static float baselineForCenter(Paint p, float yCenter) {
        android.graphics.Paint.FontMetrics fm = p.getFontMetrics();
        return yCenter - (fm.ascent + fm.descent) / 2f;
    }

    private static void round(Canvas c, float l, float t, float r, float b, float radius, int color) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        c.drawRoundRect(new RectF(l, t, r, b), radius, radius, p);
    }

    private static void card(Canvas c, float l, float t, float r, float b, float radius) {
        round(c, l, t, r, b, radius, C_CARD);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(0.8f);
        p.setColor(C_DIV);
        c.drawRoundRect(new RectF(l, t, r, b), radius, radius, p);
    }

    private static List<Integer> parts(int mastery) {
        List<Integer> out = new ArrayList<Integer>();
        for (int i = 0; i < 3; i++) {
            if ((mastery & M_BIT[i]) != 0) {
                out.add(i);
            }
        }
        return out;
    }

    /** 徽章条:文本宽 + 左右留白 */
    private static float badgeWidth(Book b, float text, int i) {
        Paint m = b.p(text, M_FG[i], true);
        return tw(m, M_TEXT[i]) + 14;
    }

    private static float badgeHeight(float text) {
        return text + 8;
    }

    private static void drawBadge(Book b, float x, float yCenter, float text, int i, int pillColor) {
        float w = badgeWidth(b, text, i);
        float h = badgeHeight(text);
        round(b.canvas, x, yCenter - h / 2, x + w, yCenter + h / 2, h / 2, pillColor);
        Paint m = b.p(text, M_FG[i], true);
        b.canvas.drawText(M_TEXT[i], x + 7, baselineForCenter(m, yCenter), m);
    }

    private static void drawBadges(Book b, float x, float yCenter, float text, List<Integer> parts) {
        for (int i : parts) {
            drawBadge(b, x, yCenter, text, i, M_TINT[i]);
            x += badgeWidth(b, text, i) + 5;
        }
    }

    private static void drawBadgesOnTint(Book b, float x, float yCenter, float text, List<Integer> parts) {
        for (int i : parts) {
            drawBadge(b, x, yCenter, text, i, 0xFFFFFFFF);
            x += badgeWidth(b, text, i) + 5;
        }
    }

    private static float badgesWidth(Book b, float text, List<Integer> parts) {
        float w = 0;
        for (int i : parts) {
            w += badgeWidth(b, text, i) + 5;
        }
        return Math.max(0, w - 5);
    }

    private static String shrinkToWidth(String s, Paint p, float maxW, float minSize) {
        while (tw(p, s) > maxW && p.getTextSize() > minSize) {
            p.setTextSize(p.getTextSize() - 0.5f);
        }
        while (tw(p, s) > maxW && s.length() > 1) {
            s = s.substring(0, s.length() - 1);
        }
        return s;
    }

    // ---------- 样式 1:成长报告 ----------

    private static void report(PdfDocument doc, Typeface tf, List<Record> records) {
        Book b = new Book(doc, tf, "启蒙记录 · 成长报告");
        b.newPage();

        // 概览数据
        int total = records.size();
        int en = 0, zh = 0, monthNew = 0;
        TreeMap<String, Integer> byDate = new TreeMap<String, Integer>();
        for (Record r : records) {
            if (r.lang == Db.LANG_EN) {
                en++;
            } else {
                zh++;
            }
            if (r.date.startsWith(Dates.monthPrefix())) {
                monthNew++;
            }
            Integer old = byDate.get(r.date);
            byDate.put(r.date, old == null ? 1 : old + 1);
        }

        // 封面横幅
        round(b.canvas, M, b.y, PW - M, b.y + 86, 14, C_PRIMARY);
        Paint pt = b.p(20, 0xFFFFFFFF, true);
        b.canvas.drawText("启蒙记录 · 成长报告", M + 24, b.y + 38, pt);
        Paint ps = b.p(9.5f, 0xB8FFFFFF, false);
        String range = Dates.shortDate(records.get(0).date) + " — " + Dates.shortDate(records.get(total - 1).date);
        b.canvas.drawText("学习历程 " + range, M + 24, b.y + 62, ps);
        String gen = Dates.formatCn(Dates.today());
        b.canvas.drawText(gen, PW - M - 24 - tw(ps, gen), b.y + 62, ps);
        b.y += 86 + 16;

        // 统计卡 2x2
        float cw = (CW - 12) / 2, chh = 56;
        int[] nums = {total, monthNew, en, zh};
        int[] colors = {C_PRIMARY, 0xFFF5A623, C_PRIMARY, C_ZH};
        String[] labels = {"总词汇量", "本月新增", "英文单词", "中文词汇"};
        for (int i = 0; i < 4; i++) {
            float x = M + (i % 2) * (cw + 12);
            float yy = b.y + (i / 2) * (chh + 12);
            card(b.canvas, x, yy, x + cw, yy + chh, 10);
            Paint l = b.p(8.5f, C_SEC, false);
            b.canvas.drawText(labels[i], x + 16, yy + 19, l);
            Paint v = b.p(20, colors[i], true);
            b.canvas.drawText(String.valueOf(nums[i]), x + 16, yy + 44, v);
        }
        b.y += chh * 2 + 12 + 6;

        Paint note = b.p(8.5f, C_SEC, false);
        String daysNote = "累计学习 " + byDate.size() + " 天";
        b.canvas.drawText(daysNote, M + 2, b.y + 8, note);
        b.y += 18;

        // 词汇量增长折线图
        float gh = 148;
        b.ensure(gh + 12);
        card(b.canvas, M, b.y, PW - M, b.y + gh, 10);
        Paint gt = b.p(10.5f, C_DARK, true);
        b.canvas.drawText("词汇量增长", M + 16, b.y + 22, gt);
        List<String> dates = new ArrayList<String>(byDate.keySet());
        List<Integer> cum = new ArrayList<Integer>();
        int run = 0;
        for (String d : dates) {
            run += byDate.get(d);
            cum.add(run);
        }
        Paint lp = paint(tf, 8, C_PRIMARY, false);
        lp.setStyle(Paint.Style.STROKE);
        lp.setStrokeWidth(2);
        lp.setStrokeCap(Paint.Cap.ROUND);
        lp.setStrokeJoin(Paint.Join.ROUND);
        Paint gp = new Paint(Paint.ANTI_ALIAS_FLAG);
        gp.setStyle(Paint.Style.STROKE);
        gp.setStrokeWidth(0.7f);
        gp.setColor(C_TRACK);
        Paint tp = b.p(7, C_SEC, false);
        Paint lb = b.p(8, C_PRIMARY, true);
        Paint dp = new Paint(Paint.ANTI_ALIAS_FLAG);
        dp.setColor(C_PRIMARY);
        Paint fp = new Paint(Paint.ANTI_ALIAS_FLAG);
        LineChartView.drawSeries(b.canvas, dates, cum,
                M + 14, b.y + 30, PW - M - 14, b.y + gh - 12,
                lp, gp, tp, lb, dp, fp, false);
        b.y += gh + 14;

        // 掌握程度分布
        float mh = 96;
        b.ensure(mh + 12);
        card(b.canvas, M, b.y, PW - M, b.y + mh, 10);
        Paint mt = b.p(10.5f, C_DARK, true);
        b.canvas.drawText("掌握程度分布", M + 16, b.y + 22, mt);
        int listen = 0, say = 0, read = 0;
        for (Record r : records) {
            if (r.has(Record.BIT_LISTEN)) {
                listen++;
            }
            if (r.has(Record.BIT_SAY)) {
                say++;
            }
            if (r.has(Record.BIT_READ)) {
                read++;
            }
        }
        int[] mc = {listen, say, read};
        float barX = M + 64;
        float barW = PW - M - 16 - barX - 40;
        for (int i = 0; i < 3; i++) {
            float ry = b.y + 38 + i * 22;
            Paint ml = b.p(9, C_DARK, false);
            b.canvas.drawText(M_TEXT[i], M + 16, ry, ml);
            Paint mv = b.p(9, M_FG[i], true);
            String vs = String.valueOf(mc[i]);
            b.canvas.drawText(vs, M + 54, ry, mv);
            round(b.canvas, barX, ry - 4.5f, barX + barW, ry + 4.5f, 4.5f, C_TRACK);
            if (mc[i] > 0) {
                float fill = Math.max(barW * mc[i] / (float) Math.max(total, 1), 9);
                round(b.canvas, barX, ry - 4.5f, barX + fill, ry + 4.5f, 4.5f, M_FG[i]);
            }
        }
        b.y += mh + 18;

        // 学习明细
        Paint st = b.p(12, C_DARK, true);
        b.canvas.drawText("学习明细", M, b.y, st);
        Paint lg = b.p(7.5f, C_SEC, false);
        float lx = PW - M - tw(lg, "○ 英文   ● 中文");
        b.canvas.drawText("○ 英文   ● 中文", lx, b.y, lg);
        b.y += 12;

        LinkedHashMap<String, List<Record>> byDateDesc = new LinkedHashMap<String, List<Record>>();
        for (int i = records.size() - 1; i >= 0; i--) {
            Record r = records.get(i);
            List<Record> list = byDateDesc.get(r.date);
            if (list == null) {
                list = new ArrayList<Record>();
                byDateDesc.put(r.date, list);
            }
            list.add(r);
        }

        for (Map.Entry<String, List<Record>> e : byDateDesc.entrySet()) {
            b.ensure(52);
            String dateLabel = Dates.shortDate(e.getKey()) + " · " + e.getValue().size() + " 词";
            Paint dh = b.p(9, C_PRIMARY, true);
            float chipW = tw(dh, dateLabel) + 20;
            round(b.canvas, M, b.y, M + chipW, b.y + 17, 8.5f, 0xFFEAF0FE);
            b.canvas.drawText(dateLabel, M + 10, b.y + 12, dh);
            b.y += 26;

            // 词块流式排布
            List<Record> list = new ArrayList<Record>(e.getValue());
            sortLangFirst(list);
            float x = M, lineH = 0;
            for (Record r : list) {
                List<Integer> ps2 = parts(r.mastery);
                float bw = badgesWidth(b, 6.5f, ps2);
                Paint wp = new Paint(b.p(9.5f, C_DARK, true));
                String word = shrinkToWidth(r.content, wp, CW - 11 - 10 - bw - 10, 7.5f);
                float wordW = tw(wp, word);
                float chip = 11 + wordW + 10 + bw + 10;
                if (lineH == 0 || x + chip > PW - M) {
                    if (lineH > 0) {
                        b.y += lineH;
                    }
                    b.ensure(26);
                    x = M;
                    lineH = 26;
                }
                float chipH = 22;
                float centerY = b.y + chipH / 2f;
                round(b.canvas, x, b.y, x + chip, b.y + chipH, 11, C_CARD);
                Paint border = new Paint(Paint.ANTI_ALIAS_FLAG);
                border.setStyle(Paint.Style.STROKE);
                border.setStrokeWidth(0.8f);
                border.setColor(r.lang == Db.LANG_ZH ? 0x33E8556D : C_DIV);
                b.canvas.drawRoundRect(new RectF(x, b.y, x + chip, b.y + chipH), 11, 11, border);
                b.canvas.drawText(word, x + 11, baselineForCenter(wp, centerY), wp);
                drawBadges(b, x + 11 + wordW + 10, centerY, 6.5f, ps2);
                x += chip + 6;
            }
            b.y += lineH + 8;
        }
        b.finish();
    }

    // ---------- 样式 2:精美词卡 ----------

    private static void cards(PdfDocument doc, Typeface tf, List<Record> records) {
        Book b = new Book(doc, tf, "启蒙记录 · 精美词卡");
        b.newPage();

        round(b.canvas, M, b.y, PW - M, b.y + 70, 14, C_PRIMARY);
        Paint pt = b.p(19, 0xFFFFFFFF, true);
        b.canvas.drawText("启蒙记录 · 精美词卡", M + 24, b.y + 36, pt);
        Paint ps = b.p(9.5f, 0xB8FFFFFF, false);
        String sub = "共 " + records.size() + " 词 · " + Dates.formatCn(Dates.today());
        b.canvas.drawText(sub, M + 24, b.y + 56, ps);
        b.y += 70 + 14;

        int[] tints = {0xFFEAF1FE, 0xFFE6F8EE, 0xFFFEF3E2, 0xFFFDEEF1};
        float cw = (CW - 12) / 2, chh = 96;

        for (int langIdx = 0; langIdx < 2; langIdx++) {
            List<Record> list = new ArrayList<Record>();
            for (Record r : records) {
                if (r.lang == langIdx) {
                    list.add(r);
                }
            }
            if (list.isEmpty()) {
                continue;
            }
            b.ensure(40);
            Paint sh = b.p(12, C_DARK, true);
            String head = (langIdx == 0 ? "英文单词" : "中文词汇") + " · " + list.size() + " 个";
            round(b.canvas, M, b.y - 7, M + 4, b.y + 7, 2, langIdx == 0 ? C_PRIMARY : C_ZH);
            b.canvas.drawText(head, M + 12, b.y, sh);
            b.y += 14;

            int col = 0;
            int idx = 0;
            float rowTop = b.y;
            for (Record r : list) {
                if (col == 0) {
                    b.ensure(chh + 10);
                    rowTop = b.y;
                }
                float x = M + col * (cw + 12);
                round(b.canvas, x, rowTop, x + cw, rowTop + chh, 12, tints[idx % 4]);
                String num = String.format(java.util.Locale.US, "%02d", idx + 1);
                Paint np = b.p(8, 0x66212B36, true);
                b.canvas.drawText(num, x + 12, rowTop + 15, np);

                Paint wp = b.p(15, C_DARK, true);
                String word = shrinkToWidth(r.content, wp, cw - 28, 10);
                b.canvas.drawText(word, x + (cw - tw(wp, word)) / 2f,
                        baselineForCenter(wp, rowTop + 38), wp);

                List<Integer> ps2 = parts(r.mastery);
                float badgeText = 7;
                float bw = badgesWidth(b, badgeText, ps2);
                while (bw > cw - 20 && badgeText > 5) {
                    badgeText -= 0.5f;
                    bw = badgesWidth(b, badgeText, ps2);
                }
                drawBadgesOnTint(b, x + (cw - bw) / 2f, rowTop + 62, badgeText, ps2);

                Paint dp = b.p(7, C_SEC, false);
                String ds = Dates.shortDate(r.date);
                b.canvas.drawText(ds, x + (cw - tw(dp, ds)) / 2f, rowTop + chh - 10, dp);

                col++;
                if (col == 2) {
                    col = 0;
                    b.y = rowTop + chh + 10;
                }
                idx++;
            }
            if (col == 1) {
                b.y = rowTop + chh + 10;
            }
            b.y += 8;
        }
        b.finish();
    }

    // ---------- 样式 3:学习清单 ----------

    private static void table(PdfDocument doc, Typeface tf, List<Record> records) {
        Book b = new Book(doc, tf, "启蒙记录 · 学习清单");
        b.newPage();

        round(b.canvas, M, b.y, PW - M, b.y + 70, 14, C_PRIMARY);
        Paint pt = b.p(19, 0xFFFFFFFF, true);
        b.canvas.drawText("启蒙记录 · 学习清单", M + 24, b.y + 36, pt);
        Paint ps = b.p(9.5f, 0xB8FFFFFF, false);
        String sub = "共 " + records.size() + " 词";
        b.canvas.drawText(sub, M + 24, b.y + 56, ps);
        String gen = Dates.formatCn(Dates.today());
        b.canvas.drawText(gen, PW - M - 24 - tw(ps, gen), b.y + 56, ps);
        b.y += 70 + 16;

        LinkedHashMap<String, List<Record>> byMonth = new LinkedHashMap<String, List<Record>>();
        for (Record r : records) {
            String month = r.date.substring(0, 7);
            List<Record> list = byMonth.get(month);
            if (list == null) {
                list = new ArrayList<Record>();
                byMonth.put(month, list);
            }
            list.add(r);
        }

        for (Map.Entry<String, List<Record>> e : byMonth.entrySet()) {
            List<Record> list = e.getValue();
            b.ensure(64);
            String[] ym = e.getKey().split("-");
            String title = ym[0] + "年" + Integer.parseInt(ym[1]) + "月";
            Paint mh = b.p(10, C_PRIMARY, true);
            String label = title + "  ·  " + list.size() + " 词";
            round(b.canvas, M, b.y, M + tw(mh, label) + 24, b.y + 20, 10, 0xFFEAF0FE);
            b.canvas.drawText(label, M + 12, b.y + 14, mh);
            b.y += 30;

            // 表头
            round(b.canvas, M, b.y, PW - M, b.y + 20, 5, 0xFFEEF3FD);
            Paint hp = b.p(8, C_SEC, true);
            b.canvas.drawText("词汇", M + 14, b.y + 13, hp);
            b.canvas.drawText("掌握程度", M + 300, b.y + 13, hp);
            String dayHead = "日";
            b.canvas.drawText(dayHead, PW - M - 14 - tw(hp, dayHead), b.y + 13, hp);
            b.y += 20;

            // 数据行
            Paint rowP = b.p(9.5f, C_DARK, false);
            Paint dayP = b.p(8.5f, C_SEC, false);
            Paint dotP = b.p(7.5f, C_SEC, false);
            for (int i = 0; i < list.size(); i++) {
                Record r = list.get(i);
                float rh = 21;
                b.ensure(rh);
                if (i % 2 == 1) {
                    round(b.canvas, M + 2, b.y, PW - M - 2, b.y + rh, 4, 0xFFF7F9FD);
                }
                Paint wp = b.p(9.5f, C_DARK, false);
                String word = shrinkToWidth(r.content, wp, 270, 8);
                b.canvas.drawText(word, M + 14, b.y + 15, wp);
                if (r.lang == Db.LANG_ZH) {
                    round(b.canvas, M + 8, b.y + 8.5f, M + 12, b.y + 12.5f, 2, C_ZH);
                }
                float mx = M + 300;
                List<Integer> ps2 = parts(r.mastery);
                for (int j = 0; j < ps2.size(); j++) {
                    if (j > 0) {
                        b.canvas.drawText("·", mx, b.y + 15, dotP);
                        mx += tw(dotP, "·") + 3;
                    }
                    Paint m = b.p(7.5f, M_FG[ps2.get(j)], true);
                    b.canvas.drawText(M_TEXT[ps2.get(j)], mx, b.y + 15, m);
                    mx += tw(m, M_TEXT[ps2.get(j)]) + 3;
                }
                String day = Integer.parseInt(r.date.substring(8, 10)) + "日";
                b.canvas.drawText(day, PW - M - 14 - tw(dayP, day), b.y + 15, dayP);
                Paint ln = new Paint(Paint.ANTI_ALIAS_FLAG);
                ln.setStrokeWidth(0.5f);
                ln.setColor(C_DIV);
                b.canvas.drawLine(M + 6, b.y + rh, PW - M - 6, b.y + rh, ln);
                b.y += rh;
            }
            b.y += 12;
        }
        b.finish();
    }

    private static void sortLangFirst(List<Record> list) {
        for (int i = 0; i < list.size(); i++) {
            for (int j = i + 1; j < list.size(); j++) {
                if (list.get(j).lang < list.get(i).lang) {
                    Record tmp = list.get(i);
                    list.set(i, list.get(j));
                    list.set(j, tmp);
                }
            }
        }
    }
}
