package id.ac.umko.jadwalolahraga;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;

import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/** Helper pembuat UI programatik agar kode layar tambahan tetap ringkas. */
public final class Ui {
    // Warna aksen: sama di mode terang & gelap.
    public static final int PRIMARY = Color.parseColor("#0B8F75");
    public static final int DANGER = Color.parseColor("#EF4444");
    public static final int SUCCESS = Color.parseColor("#15966B");
    /** Warna latar tombol netral (teks putih) — tetap gelap di kedua mode agar kontras. */
    public static final int MUTED_BUTTON = Color.parseColor("#64748B");

    // Warna yang mengikuti mode terang/gelap. Diisi ulang oleh init() setiap Activity dibuat.
    public static int TEXT = Color.parseColor("#0F172A");
    public static int MUTED = Color.parseColor("#64748B");
    public static int BG = Color.parseColor("#F3F7F6");
    public static int CARD = Color.WHITE;
    public static int CARD_STROKE = Color.parseColor("#E7EEEC");
    public static int NAV = Color.WHITE;
    public static int GRID = Color.parseColor("#E2E8F0");
    public static int RING_TRACK = Color.parseColor("#E2E8F0");
    public static int MAP_BTN_STROKE = Color.parseColor("#D5E3DF");
    public static int AVATAR_BG = Color.parseColor("#E7EEEC");

    private static final int MATCH = LinearLayout.LayoutParams.MATCH_PARENT;
    private static final int WRAP = LinearLayout.LayoutParams.WRAP_CONTENT;

    private Ui() {}

    /** Muat warna sesuai mode (terang/gelap) yang sedang aktif pada Context ini. */
    public static void init(Context c) {
        TEXT = ContextCompat.getColor(c, R.color.fp_text);
        MUTED = ContextCompat.getColor(c, R.color.fp_muted);
        BG = ContextCompat.getColor(c, R.color.fp_bg);
        CARD = ContextCompat.getColor(c, R.color.fp_card);
        CARD_STROKE = ContextCompat.getColor(c, R.color.fp_card_stroke);
        NAV = ContextCompat.getColor(c, R.color.fp_nav);
        GRID = ContextCompat.getColor(c, R.color.fp_grid);
        RING_TRACK = ContextCompat.getColor(c, R.color.fp_ring_track);
        MAP_BTN_STROKE = ContextCompat.getColor(c, R.color.fp_map_btn_stroke);
        AVATAR_BG = ContextCompat.getColor(c, R.color.fp_avatar_bg);
    }

    public static int dp(Context c, int v) {
        return (int) (v * c.getResources().getDisplayMetrics().density + 0.5f);
    }

    public static LinearLayout root(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(dp(c, 18), dp(c, 18), dp(c, 18), dp(c, 24));
        l.setBackgroundColor(BG);
        return l;
    }

    public static ScrollView scroll(Context c, View child) {
        ScrollView s = new ScrollView(c);
        s.setBackgroundColor(BG);
        s.setFillViewport(true);
        s.setClipToPadding(false);
        s.addView(child);
        applyInsets(s);
        return s;
    }

    public static TextView heading(Context c, String t) {
        TextView v = text(c, t, 18, TEXT);
        v.setTypeface(null, Typeface.BOLD);
        v.setPadding(0, dp(c, 16), 0, dp(c, 6));
        return v;
    }

    public static TextView text(Context c, String t, float sp, int color) {
        TextView v = new TextView(c);
        v.setText(t);
        v.setTextSize(sp);
        v.setTextColor(color);
        return v;
    }

    public static EditText edit(Context c, String hint, int inputType) {
        EditText e = new EditText(c);
        e.setSingleLine(true);
        e.setInputType(inputType);
        e.setHint(hint);
        e.setBackgroundResource(R.drawable.bg_input);
        e.setTextColor(TEXT);
        e.setHintTextColor(MUTED);
        e.setPadding(dp(c, 12), dp(c, 12), dp(c, 12), dp(c, 12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(MATCH, WRAP);
        lp.setMargins(0, 0, 0, dp(c, 8));
        e.setLayoutParams(lp);
        return e;
    }

    public static Button button(Context c, String label, int color) {
        Button b = new Button(c);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(ColorStateList.valueOf(color == MUTED ? MUTED_BUTTON : color));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(MATCH, WRAP);
        lp.setMargins(0, 0, 0, dp(c, 8));
        b.setLayoutParams(lp);
        return b;
    }

    public static LinearLayout card(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable g = new GradientDrawable();
        g.setColor(CARD);
        g.setCornerRadius(dp(c, 18));
        g.setStroke(dp(c, 1), CARD_STROKE);
        l.setBackground(g);
        l.setPadding(dp(c, 16), dp(c, 15), dp(c, 16), dp(c, 15));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(MATCH, WRAP);
        lp.setMargins(0, 0, 0, dp(c, 10));
        l.setLayoutParams(lp);
        return l;
    }

    public static LinearLayout row(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setLayoutParams(new LinearLayout.LayoutParams(MATCH, WRAP));
        return l;
    }

    /** Tambahkan view ke baris horizontal dengan bobot sama. */
    public static void addW(Context c, LinearLayout row, View v) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, WRAP, 1f);
        lp.setMargins(dp(c, 3), 0, dp(c, 3), 0);
        v.setLayoutParams(lp);
        row.addView(v);
    }

    /** Beri ruang untuk status bar / navigation bar (edge-to-edge Android 15+). */
    public static void applyInsets(View v) {
        final int l = v.getPaddingLeft(), t = v.getPaddingTop(), r = v.getPaddingRight(), b = v.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(v, (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            view.setPadding(l + bars.left, t + bars.top, r + bars.right, b + bars.bottom);
            return insets;
        });
    }

    /** Kerangka halaman: header sederhana, konten yang dapat digulir, dan navigasi bawah. */
    public static View screen(AppCompatActivity activity, String title, View content, int selected) {
        LinearLayout shell = new LinearLayout(activity);
        shell.setOrientation(LinearLayout.VERTICAL);
        shell.setBackgroundColor(BG);
        if (title != null && !title.trim().isEmpty()) {
            TextView header = text(activity, title, 21, TEXT);
            header.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
            header.setPadding(dp(activity, 20), dp(activity, 17), dp(activity, 20), dp(activity, 12));
            shell.addView(header);
        }
        ScrollView scroll = new ScrollView(activity);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        scroll.addView(content);
        shell.addView(scroll, new LinearLayout.LayoutParams(MATCH, 0, 1f));
        if (selected >= 0) {
            LinearLayout nav = new LinearLayout(activity);
            nav.setOrientation(LinearLayout.HORIZONTAL);
            nav.setBackgroundColor(NAV);
            nav.setElevation(dp(activity, 8));
            String[] labels = {"Beranda", "Jadwal", "Gerakan", "Progres", "Profil"};
            String[] icons = {"⌂", "▦", "✦", "◔", "●"};
            Class<?>[] pages = {MainActivity.class, JadwalActivity.class, LibraryActivity.class, ProgressActivity.class, ProfileActivity.class};
            for (int i = 0; i < labels.length; i++) {
                final int index = i;
                LinearLayout item = new LinearLayout(activity);
                item.setGravity(android.view.Gravity.CENTER);
                item.setOrientation(LinearLayout.VERTICAL);
                item.setPadding(0, dp(activity, 8), 0, dp(activity, 7));
                TextView icon = text(activity, icons[i], 19, i == selected ? PRIMARY : MUTED);
                icon.setGravity(android.view.Gravity.CENTER);
                TextView label = text(activity, labels[i], 10, i == selected ? PRIMARY : MUTED);
                label.setTypeface(null, i == selected ? Typeface.BOLD : Typeface.NORMAL);
                label.setGravity(android.view.Gravity.CENTER);
                item.addView(icon);
                item.addView(label);
                item.setClickable(true);
                item.setFocusable(true);
                item.setOnClickListener(v -> {
                    if (index != selected) {
                        Intent intent = new Intent(activity, pages[index]);
                        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                        activity.startActivity(intent);
                    }
                });
                nav.addView(item, new LinearLayout.LayoutParams(0, WRAP, 1f));
            }
            shell.addView(nav);
        }
        applyInsets(shell);
        return shell;
    }

    public static void toast(Context c, String m) {
        Toast.makeText(c, m, Toast.LENGTH_SHORT).show();
    }

    public static double num(EditText e) {
        try {
            return Double.parseDouble(e.getText().toString().trim().replace(',', '.'));
        } catch (Exception ex) {
            return 0;
        }
    }

    public static void onSelect(Spinner s, Runnable r) {
        s.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> p, View v, int pos, long id) { r.run(); }
            @Override public void onNothingSelected(AdapterView<?> p) {}
        });
    }
}
