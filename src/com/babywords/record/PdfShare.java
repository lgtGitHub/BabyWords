package com.babywords.record;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;

import java.io.File;

final class PdfShare {

    private PdfShare() {
    }

    static void sharePdf(Activity act, File file) {
        Uri uri = Uri.parse("content://com.babywords.record.pdf/" + Uri.encode(file.getName()));
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("application/pdf");
        send.putExtra(Intent.EXTRA_STREAM, uri);
        send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        act.startActivity(Intent.createChooser(send, "分享 PDF"));
    }
}
