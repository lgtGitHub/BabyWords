package com.babywords.record;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

final class RecordRow {

    private static final int[] BADGE_BG = {R.drawable.badge_listen, R.drawable.badge_say, R.drawable.badge_read};
    private static final int[] BADGE_FG = {R.color.m_listen, R.color.m_say, R.color.m_read};
    private static final int[] BADGE_TEXT = {R.string.m_listen, R.string.m_say, R.string.m_read};
    private static final int[] BITS = {Record.BIT_LISTEN, Record.BIT_SAY, Record.BIT_READ};

    private RecordRow() {
    }

    static View create(Context ctx, LayoutInflater inflater, Record r,
                       View.OnClickListener click, View.OnLongClickListener longClick) {
        View row = inflater.inflate(R.layout.item_record, null, false);
        TextView tvWord = (TextView) row.findViewById(R.id.tvWord);
        LinearLayout llBadges = (LinearLayout) row.findViewById(R.id.llBadges);
        tvWord.setText(r.content);
        float d = ctx.getResources().getDisplayMetrics().density;
        for (int i = 0; i < 3; i++) {
            if (!r.has(BITS[i])) {
                continue;
            }
            TextView badge = new TextView(ctx);
            badge.setText(BADGE_TEXT[i]);
            badge.setBackgroundResource(BADGE_BG[i]);
            badge.setTextColor(ctx.getResources().getColor(BADGE_FG[i]));
            badge.setTextSize(11);
            badge.setPadding((int) (10 * d), (int) (3 * d), (int) (10 * d), (int) (3 * d));
            badge.setSingleLine(true);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.leftMargin = (int) (6 * d);
            llBadges.addView(badge, lp);
        }
        row.setOnClickListener(click);
        row.setOnLongClickListener(longClick);
        return row;
    }
}
