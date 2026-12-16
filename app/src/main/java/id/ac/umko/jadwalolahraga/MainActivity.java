package id.ac.umko.jadwalolahraga;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.Locale;

/** Beranda: ringkasan mingguan, latihan hari ini, akses cepat, dan tips. */
public class MainActivity extends BaseActivity {

    private static final String[] HARI_IDX = {"Minggu", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu"};
    private static final String[] TIPS = {
            "Pemanasan 5–10 menit mengurangi risiko cedera dan meningkatkan performa.",
            "Tidur 7–9 jam membantu otot pulih dan tumbuh.",
            "Minum air sebelum, selama, dan sesudah latihan agar tetap terhidrasi.",
            "Konsistensi mengalahkan intensitas: 3 sesi sedang lebih baik daripada 1 sesi ekstrem.",
            "Naikkan beban sedikit demi sedikit, sekitar 2,5 kg saat repetisi sudah terasa ringan.",
            "Jaga teknik dulu, baru tambah beban. Rekam video gerakan untuk mengecek form.",
            "Peregangan ringan setelah latihan membantu mengurangi pegal.",
            "Protein cukup setiap hari mendukung pemulihan otot."
    };

    private LinearLayout content;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ReminderHelper.ensureChannel(this);
        mintaIzinNotifikasi();
        content = Ui.root(this);
        setContentView(Ui.screen(this, "", content, 0));
    }

    @Override
    protected void onResume() {
        super.onResume();
        render();
    }

    private void mintaIzinNotifikasi() {
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(this,
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
    }

    private String ymd(long ts) {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date(ts));
    }

    /** Hari berturut-turut dengan aktivitas (sesi, latihan beban, atau GPS). */
    private int streak() {
        HashSet<String> days = new HashSet<>();
        String[] keys = {Store.KEY_LOG_SESI, Store.KEY_LOG_AKTIVITAS, Store.KEY_LOG_LATIHAN};
        for (String k : keys) {
            JSONArray a = Store.getArray(this, k);
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.optJSONObject(i);
                if (o != null && o.optLong("ts") > 0) days.add(ymd(o.optLong("ts")));
            }
        }
        Calendar c = Calendar.getInstance();
        if (!days.contains(ymd(c.getTimeInMillis()))) c.add(Calendar.DAY_OF_YEAR, -1);
        int n = 0;
        while (days.contains(ymd(c.getTimeInMillis()))) {
            n++;
            c.add(Calendar.DAY_OF_YEAR, -1);
        }
        return n;
    }

    private void render() {
        content.removeAllViews();

        // ---- sapaan ----
        String nama = Store.sp(this).getString("nama_pengguna", "").trim();
        Calendar now = Calendar.getInstance();
        int jam = now.get(Calendar.HOUR_OF_DAY);
        String sapa = jam < 11 ? "Selamat pagi" : jam < 15 ? "Selamat siang" : jam < 18 ? "Selamat sore" : "Selamat malam";
        TextView tvSapa = Ui.text(this, sapa + (nama.isEmpty() ? "" : ", " + nama), 26, Ui.TEXT);
        tvSapa.setTypeface(null, Typeface.BOLD);
        tvSapa.setPadding(0, Ui.dp(this, 12), 0, 0);
        TextView tvTgl = Ui.text(this, new SimpleDateFormat("EEEE, d MMMM yyyy", new Locale("id", "ID"))
                .format(new Date()), 14, Ui.MUTED);
        tvTgl.setPadding(0, 0, 0, Ui.dp(this, 16));
        content.addView(tvSapa);
        content.addView(tvTgl);

        // ---- data jadwal ----
        JSONArray jadwal = Store.getArray(this, Store.KEY_JADWAL);
        int target = Math.max(1, Store.sp(this).getInt("target_mingguan", 3));
        int selesai = 0, menit = 0;
        String hariIni = HARI_IDX[now.get(Calendar.DAY_OF_WEEK) - 1];
        JSONArray hariIniList = new JSONArray();
        for (int i = 0; i < jadwal.length(); i++) {
            JSONObject o = jadwal.optJSONObject(i);
            if (o == null) continue;
            if (o.optBoolean("selesai", false)) {
                selesai++;
                menit += o.optInt("durasi");
            }
            if (hariIni.equals(o.optString("hari"))) hariIniList.put(o);
        }

        // ---- kartu mingguan ----
        LinearLayout hero = Ui.card(this);
        hero.setOrientation(LinearLayout.HORIZONTAL);
        hero.setGravity(Gravity.CENTER_VERTICAL);
        RingView ring = new RingView(this);
        ring.set((float) selesai / target, selesai + "/" + target, "sesi");
        hero.addView(ring, new LinearLayout.LayoutParams(Ui.dp(this, 120), Ui.dp(this, 120)));

        LinearLayout stats = new LinearLayout(this);
        stats.setOrientation(LinearLayout.VERTICAL);
        stats.setPadding(Ui.dp(this, 16), 0, 0, 0);
        stats.addView(Ui.text(this, "Target mingguan", 13, Ui.MUTED));
        TextView pesan = Ui.text(this, selesai >= target ? "Target tercapai! 🎉" : (target - selesai) + " sesi lagi", 18, Ui.TEXT);
        pesan.setTypeface(null, Typeface.BOLD);
        stats.addView(pesan);
        TextView st = Ui.text(this, "🔥 " + streak() + " hari berturut-turut", 14, Ui.TEXT);
        st.setPadding(0, Ui.dp(this, 10), 0, 0);
        stats.addView(st);
        stats.addView(Ui.text(this, "⏱ " + menit + " menit minggu ini", 14, Ui.TEXT));
        hero.addView(stats, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        content.addView(hero);

        // ---- latihan hari ini ----
        content.addView(Ui.heading(this, "Latihan Hari Ini"));
        LinearLayout cardToday = Ui.card(this);
        if (hariIniList.length() == 0) {
            cardToday.addView(Ui.text(this, "Tidak ada jadwal untuk hari " + hariIni
                    + ". Tambahkan sesi atau pilih program siap pakai.", 14, Ui.MUTED));
            Button b = Ui.button(this, "Buka Jadwal", Ui.PRIMARY);
            ((LinearLayout.LayoutParams) b.getLayoutParams()).topMargin = Ui.dp(this, 10);
            b.setOnClickListener(v -> startActivity(new Intent(this, JadwalActivity.class)));
            cardToday.addView(b);
        } else {
            for (int i = 0; i < hariIniList.length(); i++) {
                JSONObject o = hariIniList.optJSONObject(i);
                boolean done = o.optBoolean("selesai", false);
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(0, Ui.dp(this, 6), 0, Ui.dp(this, 6));
                TextView info = Ui.text(this, o.optString("nama") + "\n" + o.optString("jam") + " • "
                        + o.optInt("durasi") + " menit" + (done ? "  ✔ selesai" : ""), 15, done ? Ui.MUTED : Ui.TEXT);
                row.addView(info, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
                if (!done) {
                    Button b = Ui.button(this, "Mulai", Ui.SUCCESS);
                    b.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, Ui.dp(this, 40)));
                    b.setMinHeight(0);
                    b.setMinimumHeight(0);
                    b.setOnClickListener(v -> startActivity(new Intent(this, TimerActivity.class)));
                    row.addView(b);
                }
                cardToday.addView(row);
            }
        }
        content.addView(cardToday);

        // ---- akses cepat ----
        content.addView(Ui.heading(this, "Akses Cepat"));
        LinearLayout tiles = Ui.row(this);
        tile(tiles, "⏱", "Timer", TimerActivity.class);
        tile(tiles, "📍", "GPS", TrackerActivity.class);
        tile(tiles, "📖", "Gerakan", LibraryActivity.class);
        content.addView(tiles);

        // ---- aktivitas terakhir ----
        JSONArray akt = Store.getArray(this, Store.KEY_LOG_AKTIVITAS);
        if (akt.length() > 0) {
            JSONObject o = akt.optJSONObject(akt.length() - 1);
            content.addView(Ui.heading(this, "Aktivitas Terakhir"));
            LinearLayout c = Ui.card(this);
            c.addView(Ui.text(this, o.optString("jenis") + " • " + o.optString("tanggal"), 15, Ui.TEXT));
            c.addView(Ui.text(this, String.format(Locale.US, "%.2f km • %d menit • %.0f kkal",
                    o.optDouble("jarak") / 1000, o.optLong("durasi") / 60, o.optDouble("kal")), 13, Ui.MUTED));
            content.addView(c);
        }

        // ---- tips ----
        content.addView(Ui.heading(this, "Tips Hari Ini"));
        LinearLayout tip = Ui.card(this);
        tip.addView(Ui.text(this, "💡 " + TIPS[now.get(Calendar.DAY_OF_YEAR) % TIPS.length], 14, Ui.TEXT));
        content.addView(tip);
    }

    private void tile(LinearLayout row, String emoji, String label, Class<?> target) {
        LinearLayout t = Ui.card(this);
        t.setGravity(Gravity.CENTER);
        t.setPadding(Ui.dp(this, 4), Ui.dp(this, 14), Ui.dp(this, 4), Ui.dp(this, 14));
        TextView e = Ui.text(this, emoji, 24, Ui.TEXT);
        e.setGravity(Gravity.CENTER);
        TextView l = Ui.text(this, label, 12, Ui.TEXT);
        l.setGravity(Gravity.CENTER);
        t.addView(e);
        t.addView(l);
        t.setOnClickListener(v -> startActivity(new Intent(this, target)));
        Ui.addW(this, row, t);
    }
}