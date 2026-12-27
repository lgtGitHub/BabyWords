package com.babywords.record;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.pdf.PdfRenderer;
import android.os.Handler;
import android.os.Looper;
import android.os.ParcelFileDescriptor;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.IOException;
import java.util.List;

/** 先在应用内预览 PDF 各页,确认后再分享或换样式。 */
final class ExportPreview {

    interface OnReselect {
        void onReselect();
    }

    private ExportPreview() {
    }

    static void generateAndShow(final Activity act, final int style, final File out,
                                final List<Record> records, final OnReselect onReselect) {
        final ProgressDialog loading = new ProgressDialog(act);
        loading.setMessage(act.getString(R.string.preview_loading));
        loading.setCancelable(false);
        loading.show();
        final Handler ui = new Handler(Looper.getMainLooper());
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    PdfExporter.export(out, style, records);
                    ui.post(new Runnable() {
                        @Override
                        public void run() {
                            safeDismiss(loading);
                            show(act, style, out, onReselect);
                        }
                    });
                } catch (final Exception e) {
                    Log.e("BabyWords", "PDF preview generation failed", e);
                    ui.post(new Runnable() {
                        @Override
                        public void run() {
                            safeDismiss(loading);
                            showError(act, e);
                        }
                    });
                }
            }
        }).start();
    }

    static void showError(Activity act, Exception e) {
        String msg = e.getClass().getSimpleName();
        if (e.getMessage() != null) {
            msg += "\n" + e.getMessage();
        }
        new AlertDialog.Builder(act)
                .setTitle(R.string.toast_pdf_failed)
                .setMessage(msg)
                .setPositiveButton(R.string.cancel, null)
                .show();
    }

    private static void safeDismiss(Dialog dialog) {
        try {
            if (dialog.isShowing()) {
                dialog.dismiss();
            }
        } catch (Exception ignored) {
        }
    }

    private static void show(final Activity act, final int style, final File out,
                             final OnReselect onReselect) {
        if (act.isFinishing()) {
            return;
        }
        final ParcelFileDescriptor[] pfd = new ParcelFileDescriptor[1];
        final PdfRenderer[] renderer = new PdfRenderer[1];
        try {
            pfd[0] = ParcelFileDescriptor.open(out, ParcelFileDescriptor.MODE_READ_ONLY);
            renderer[0] = new PdfRenderer(pfd[0]);
        } catch (IOException e) {
            Log.e("BabyWords", "PDF preview open failed", e);
            showError(act, e);
            return;
        }
        final int pageCount = renderer[0].getPageCount();
        if (pageCount <= 0) {
            renderer[0].close();
            safeClose(pfd);
            showError(act, new IllegalStateException(act.getString(R.string.preview_empty)));
            return;
        }

        final View view = act.getLayoutInflater().inflate(R.layout.dialog_export_preview, null);
        final Dialog dialog = new Dialog(act);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(view);
        dialog.setCanceledOnTouchOutside(true);
        Window win = dialog.getWindow();
        if (win != null) {
            win.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            win.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            win.setDimAmount(0.5f);
            WindowManager.LayoutParams lp = win.getAttributes();
            lp.width = Math.min((int) (act.getResources().getDisplayMetrics().widthPixels * 0.92f), dp(act, 400));
            lp.height = Math.min((int) (act.getResources().getDisplayMetrics().heightPixels * 0.86f), dp(act, 700));
            win.setAttributes(lp);
        }

        final TextView tvStyle = (TextView) view.findViewById(R.id.tvPreviewStyle);
        final TextView tvPage = (TextView) view.findViewById(R.id.tvPreviewPage);
        final ImageView iv = (ImageView) view.findViewById(R.id.ivPreview);
        final Button btnPrev = (Button) view.findViewById(R.id.btnPrevPage);
        final Button btnNext = (Button) view.findViewById(R.id.btnNextPage);
        final Button btnShare = (Button) view.findViewById(R.id.btnSharePdf);
        final Button btnReselect = (Button) view.findViewById(R.id.btnReselectStyle);
        tvStyle.setText(act.getString(R.string.preview_style_label, PdfExporter.styleName(style), pageCount));

        final int[] pageIndex = {0};
        final boolean[] closed = {false};

        Runnable release = new Runnable() {
            @Override
            public void run() {
                if (!closed[0]) {
                    closed[0] = true;
                    try {
                        renderer[0].close();
                    } catch (Exception ignored) {
                    }
                    safeClose(pfd);
                }
            }
        };

        final Runnable render = new Runnable() {
            @Override
            public void run() {
                if (closed[0]) {
                    return;
                }
                PdfRenderer.Page page = null;
                try {
                    page = renderer[0].openPage(pageIndex[0]);
                    float scale = Math.min(1.4f,
                            (act.getResources().getDisplayMetrics().widthPixels * 0.78f) / page.getWidth());
                    int w = Math.max(1, (int) (page.getWidth() * scale));
                    int h = Math.max(1, (int) (page.getHeight() * scale));
                    Bitmap bm = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
                    page.render(bm, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
                    android.graphics.drawable.Drawable old = iv.getDrawable();
                    iv.setImageBitmap(bm);
                    if (old instanceof BitmapDrawable) {
                        Bitmap ob = ((BitmapDrawable) old).getBitmap();
                        if (ob != null && ob != bm) {
                            ob.recycle();
                        }
                    }
                    tvPage.setText(act.getString(R.string.preview_page, pageIndex[0] + 1, pageCount));
                    btnPrev.setEnabled(pageIndex[0] > 0);
                    btnNext.setEnabled(pageIndex[0] < pageCount - 1);
                } catch (Exception e) {
                    Log.e("BabyWords", "PDF page render failed", e);
                    showError(act, e);
                } finally {
                    if (page != null) {
                        page.close();
                    }
                }
            }
        };

        btnPrev.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (pageIndex[0] > 0) {
                    pageIndex[0]--;
                    render.run();
                }
            }
        });
        btnNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (pageIndex[0] < pageCount - 1) {
                    pageIndex[0]++;
                    render.run();
                }
            }
        });
        btnShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                PdfShare.sharePdf(act, out);
                Toast.makeText(act, R.string.toast_pdf_saved, Toast.LENGTH_SHORT).show();
            }
        });
        btnReselect.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                if (onReselect != null) {
                    onReselect.onReselect();
                }
            }
        });
        dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface di) {
                release.run();
            }
        });

        dialog.show();
        render.run();
    }

    private static void safeClose(ParcelFileDescriptor[] pfd) {
        if (pfd[0] != null) {
            try {
                pfd[0].close();
            } catch (IOException ignored) {
            }
            pfd[0] = null;
        }
    }

    private static int dp(Activity act, int v) {
        return (int) (v * act.getResources().getDisplayMetrics().density + 0.5f);
    }
}
