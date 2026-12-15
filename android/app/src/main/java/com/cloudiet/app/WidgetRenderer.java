package com.cloudiet.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.text.Layout;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.style.AbsoluteSizeSpan;
import android.text.style.BackgroundColorSpan;
import org.json.JSONObject;

/**
 * Menggambar widget bergaya majalah: kartu putih, huruf serif, stabilo pink, cincin dusty rose.
 * Semua ukuran desain mengikuti contoh (C = 478x212, A = 212x212) lalu diskalakan.
 */
public class WidgetRenderer {
    static final int CARD = Color.parseColor("#FFFDFC");
    static final int INK = Color.parseColor("#2B2224");
    static final int MUTED = Color.parseColor("#8C7378");
    static final int ROSE = Color.parseColor("#D68A9C");
    static final int ROSE_LABEL = Color.parseColor("#B76E80");
    static final int TRACK = Color.parseColor("#F5E6EA");
    static final int HILITE = Color.parseColor("#F8DBE2");

    private static Typeface playfair, caslon, caslonI, caslonB;

    private static void fonts(Context c) {
        if (playfair != null) return;
        try {
            playfair = Typeface.createFromAsset(c.getAssets(), "widget/playfair_800.ttf");
            caslon = Typeface.createFromAsset(c.getAssets(), "widget/caslon_400.ttf");
            caslonI = Typeface.createFromAsset(c.getAssets(), "widget/caslon_400i.ttf");
            caslonB = Typeface.createFromAsset(c.getAssets(), "widget/caslon_700.ttf");
        } catch (Exception e) {
            playfair = Typeface.create(Typeface.SERIF, Typeface.BOLD);
            caslon = Typeface.SERIF;
            caslonI = Typeface.create(Typeface.SERIF, Typeface.ITALIC);
            caslonB = Typeface.create(Typeface.SERIF, Typeface.BOLD);
        }
    }

    /** Nilai yang ditampilkan. Kalau hari sudah berganti tapi aplikasi belum dibuka, mulai dari nol. */
    static class V {
        boolean has;
        int tgt, eat, pr, prT, water;
        String hl, tx, name;
    }

    static V values(Context c) {
        JSONObject d = WidgetStore.data(c);
        V v = new V();
        v.has = d.optBoolean("has", false);
        v.tgt = Math.max(1, d.optInt("tgt", 1));
        v.prT = Math.max(1, d.optInt("prT", 1));
        v.name = d.optString("name", "Kumo");
        boolean today = WidgetStore.today().equals(d.optString("d"));
        v.eat = today ? d.optInt("eat", 0) : 0;
        v.pr = today ? d.optInt("pr", 0) : 0;
        v.water = WidgetStore.waterToday(c);
        v.hl = today ? d.optString("hl", "") : "Hari baru,";
        v.tx = today ? d.optString("tx", "") : "awal baru. Yuk catat sarapanmu.";
        if (!v.has) {
            v.hl = "Halo!";
            v.tx = "Buka Cloudiet dan isi profil dulu, ya.";
        }
        return v;
    }

    private static Paint p(int color) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        return p;
    }

    private static TextPaint tp(Typeface f, float size, int color) {
        TextPaint t = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        t.setTypeface(f);
        t.setTextSize(size);
        t.setColor(color);
        return t;
    }

    private static Canvas card(Bitmap b, float radius) {
        Canvas cv = new Canvas(b);
        cv.drawRoundRect(new RectF(0, 0, b.getWidth(), b.getHeight()), radius, radius, p(CARD));
        return cv;
    }

    /** Cincin dengan angka besar di tengah. d = diameter kotak SVG 140. */
    private static void ring(Canvas cv, float cx, float cy, float d, float frac, String big, String small, float bigSize, float s) {
        float r = d * 54f / 140f, sw = d * 7f / 140f;
        Paint tr = p(TRACK);
        tr.setStyle(Paint.Style.STROKE);
        tr.setStrokeWidth(sw);
        cv.drawCircle(cx, cy, r, tr);
        Paint pr = p(ROSE);
        pr.setStyle(Paint.Style.STROKE);
        pr.setStrokeWidth(sw);
        pr.setStrokeCap(Paint.Cap.ROUND);
        float f = Math.max(0f, Math.min(1f, frac));
        if (f > 0.005f) cv.drawArc(new RectF(cx - r, cy - r, cx + r, cy + r), -90f, 360f * f, false, pr);
        TextPaint tb = tp(playfair, bigSize, INK);
        tb.setTextAlign(Paint.Align.CENTER);
        TextPaint ts = tp(caslonI, 12f * s, MUTED);
        ts.setTextAlign(Paint.Align.CENTER);
        Paint.FontMetrics fb = tb.getFontMetrics();
        float capH = -fb.ascent * 0.72f;
        float total = capH + 4f * s + 12f * s;
        float top = cy - total / 2f;
        cv.drawText(big, cx, top + capH, tb);
        cv.drawText(small, cx, top + capH + 4f * s + 11f * s, ts);
    }

    private static String num(int n) {
        return String.format(java.util.Locale.forLanguageTag("id-ID"), "%,d", n);
    }

    // ===== A · Pilihan 1: cincin =====
    static Bitmap ring(Context c, int w, int h) {
        fonts(c);
        Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        float s = Math.min(w, h) / 212f;
        Canvas cv = card(b, 24f * s);
        V v = values(c);
        int left = v.tgt - v.eat;
        TextPaint lab = tp(caslonI, 11f * s, ROSE_LABEL);
        lab.setTextAlign(Paint.Align.CENTER);
        float cy = h / 2f + 8f * s;
        float d = Math.min(156f * s, h - 46f * s);
        cv.drawText("Hari ini", w / 2f, cy - d / 2f - 8f * s, lab);
        String big = v.has ? num(Math.abs(left)) : "–";
        ring(cv, w / 2f, cy, d, (float) v.eat / v.tgt, big, left >= 0 ? "kkal tersisa" : "kkal lewat", 40f * s * Math.min(1f, 4f / Math.max(4, big.length())), s);
        return b;
    }

    // ===== A · Pilihan 2: tipografi =====
    static Bitmap type(Context c, int w, int h) {
        fonts(c);
        Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        float s = Math.min(w, h) / 212f;
        Canvas cv = card(b, 24f * s);
        V v = values(c);
        int left = v.tgt - v.eat;
        float pad = 18f * s;
        cv.drawText("Gentle Reminder", pad, pad + 12f * s, tp(caslonI, 12f * s, ROSE_LABEL));

        // bar progres di bawah
        float barY = h - pad - 4f * s;
        cv.drawRoundRect(new RectF(pad, barY, w - pad, barY + 4f * s), 2f * s, 2f * s, p(TRACK));
        float f = Math.max(0f, Math.min(1f, (float) v.eat / v.tgt));
        if (f > 0) cv.drawRoundRect(new RectF(pad, barY, pad + (w - 2 * pad) * f, barY + 4f * s), 2f * s, 2f * s, p(ROSE));

        // kalimat di atas bar
        TextPaint body = tp(caslon, 17f * s, INK);
        String l1 = !v.has ? "buka aplikasi" : left >= 0 ? "kkal lagi untuk" : "kkal lewat dari";
        String l2 = !v.has ? "untuk mulai." : left >= 0 ? "hari ini." : "target. Santai saja.";
        float lh = 20f * s;
        float y2 = barY - 16f * s;
        cv.drawText(l2, pad, y2, body);
        cv.drawText(l1, pad, y2 - lh, body);

        // angka besar dengan stabilo
        String big = v.has ? num(Math.abs(left)) : "Hai";
        float size = 64f * s;
        TextPaint tb = tp(playfair, size, INK);
        float maxW = w - 2 * pad;
        if (tb.measureText(big) > maxW) {
            size = size * maxW / tb.measureText(big);
            tb.setTextSize(size);
        }
        Rect bounds = new Rect();
        tb.getTextBounds(big, 0, big.length(), bounds);
        float base = y2 - lh - 12f * s;
        float tw = tb.measureText(big);
        cv.drawRect(pad - 2f * s, base + bounds.top - 4f * s, pad + tw + 4f * s, base + 4f * s, p(HILITE));
        cv.drawText(big, pad, base, tb);
        return b;
    }

    // ===== C · Lengkap 4x2 =====
    // Posisi tombol mengikuti pecahan di res/layout/widget_full.xml (area ketuk), jangan diubah sendiri-sendiri.
    static final float BTN_TOP = 0.68f, BTN_H = 0.16f;
    static final float COL_X = 0.375f, BTN_W = 0.2735f, BTN_GAP = 0.017f;

    static Bitmap full(Context c, int w, int h) {
        fonts(c);
        Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        float s = Math.min(w / 478f, h / 212f);
        Canvas cv = card(b, 24f * s);
        V v = values(c);
        int left = v.tgt - v.eat;

        // cincin kiri
        float d = Math.min(h * 0.74f, w * 0.33f);
        float cx = w * 0.035f + Math.min(w * 0.31f, d) / 2f + (w * 0.31f - Math.min(w * 0.31f, d)) / 2f;
        String big = v.has ? num(Math.abs(left)) : "–";
        ring(cv, cx, h / 2f, d, (float) v.eat / v.tgt, big, left >= 0 ? "kkal tersisa" : "kkal lewat", 42f * s * Math.min(1f, 4f / Math.max(4, big.length())), s);

        float x0 = w * COL_X, x1 = w * (COL_X + 2 * BTN_W + BTN_GAP);
        float colW = x1 - x0;

        // label + Kumo
        float labY = h * 0.155f + 6f * s;
        cv.drawText("Gentle Reminder · " + v.name, x0, labY, tp(caslonI, 12f * s, ROSE_LABEL));
        try {
            Bitmap k = BitmapFactory.decodeResource(c.getResources(), R.drawable.widget_kumo);
            float ks = 36f * s;
            cv.drawBitmap(k, null, new RectF(x1 - ks, labY - ks * 0.75f, x1, labY + ks * 0.25f), p(Color.WHITE));
        } catch (Exception ignored) {}

        // pesan Kumo: kalimat pertama distabilo
        SpannableStringBuilder sb = new SpannableStringBuilder();
        String hl = v.hl == null ? "" : v.hl.trim();
        String tx = v.tx == null ? "" : v.tx.trim();
        if (!hl.isEmpty()) {
            sb.append(" ").append(hl).append(" ");
            sb.setSpan(new BackgroundColorSpan(HILITE), 0, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        if (!tx.isEmpty()) {
            int st = sb.length();
            sb.append(" ").append(tx);
            sb.setSpan(new AbsoluteSizeSpan(Math.round(15f * s)), st, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        TextPaint msg = tp(caslon, 20f * s, INK);
        float msgTop = labY + 8f * s;
        float protY = h * BTN_TOP - 14f * s;
        int maxLines = Math.max(1, (int) ((protY - 14f * s - msgTop) / (24f * s)));
        StaticLayout sl = StaticLayout.Builder.obtain(sb, 0, sb.length(), msg, Math.round(colW))
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(0f, 1.08f)
                .setMaxLines(Math.min(3, maxLines))
                .setEllipsize(TextUtils.TruncateAt.END)
                .setIncludePad(false)
                .build();
        cv.save();
        cv.translate(x0 - 3f * s, msgTop);
        sl.draw(cv);
        cv.restore();

        // baris protein
        TextPaint small = tp(caslon, 12f * s, MUTED);
        String pl = "Protein", pv = num(v.pr) + "/" + num(v.prT) + " g";
        cv.drawText(pl, x0, protY, small);
        float pvW = small.measureText(pv);
        cv.drawText(pv, x1 - pvW, protY, small);
        float bx0 = x0 + small.measureText(pl) + 8f * s, bx1 = x1 - pvW - 8f * s, by = protY - 6f * s;
        cv.drawRoundRect(new RectF(bx0, by, bx1, by + 4f * s), 2f * s, 2f * s, p(TRACK));
        float pf = Math.max(0f, Math.min(1f, (float) v.pr / v.prT));
        if (pf > 0) cv.drawRoundRect(new RectF(bx0, by, bx0 + (bx1 - bx0) * pf, by + 4f * s), 2f * s, 2f * s, p(ROSE));

        // tombol
        float t = h * BTN_TOP, bh = h * BTN_H, r = bh / 2f;
        float m1 = x0, m2 = x0 + w * BTN_W, a1 = m2 + w * BTN_GAP, a2 = a1 + w * BTN_W;
        cv.drawRoundRect(new RectF(m1, t, m2, t + bh), r, r, p(INK));
        cv.drawRoundRect(new RectF(a1, t, a2, t + bh), r, r, p(HILITE));
        TextPaint bt = tp(caslonB, 13f * s, Color.WHITE);
        bt.setTextAlign(Paint.Align.CENTER);
        float ty = t + bh / 2f - (bt.descent() + bt.ascent()) / 2f;
        cv.drawText("+ Makan", (m1 + m2) / 2f, ty, bt);
        bt.setColor(INK);
        cv.drawText("+ Air  " + v.water + "/8", (a1 + a2) / 2f, ty, bt);
        return b;
    }
}
