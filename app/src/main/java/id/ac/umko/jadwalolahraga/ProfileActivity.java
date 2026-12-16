package id.ac.umko.jadwalolahraga;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.graphics.Outline;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.Locale;

/** Profil: foto, nama, statistik total, pilihan tampilan, pintasan, dan hapus data. */
public class ProfileActivity extends BaseActivity {

    private static final String FILE_FOTO = "foto_profil.jpg";
    private static final int UKURAN_FOTO = 512; // sisi foto tersimpan (px)

    private EditText etNama;
    private TextView tvNama;
    private Button btnNama;
    private boolean modeEditNama;
    private boolean punyaFoto;
    private ImageView ivFoto;
    private TextView tvAvatar;
    private Button btnFoto;
    private Button[] tombolTema;
    private ActivityResultLauncher<PickVisualMediaRequest> pilihFoto;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Pemilih foto bawaan sistem (tanpa izin tambahan).
        pilihFoto = registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
            if (uri == null) return;
            if (simpanFoto(uri)) {
                tampilkanFoto();
                Ui.toast(this, "Foto profil diperbarui");
            } else {
                Ui.toast(this, "Foto tidak dapat dimuat");
            }
        });

        LinearLayout root = Ui.root(this);

        // ---- profil ----
        LinearLayout cp = Ui.card(this);

        int d = Ui.dp(this, 112);
        FrameLayout frame = new FrameLayout(this);
        GradientDrawable lingkaran = new GradientDrawable();
        lingkaran.setShape(GradientDrawable.OVAL);
        lingkaran.setColor(Ui.AVATAR_BG);
        frame.setBackground(lingkaran);
        frame.setOutlineProvider(new ViewOutlineProvider() {
            @Override public void getOutline(View view, Outline outline) {
                outline.setOval(0, 0, view.getWidth(), view.getHeight());
            }
        });
        frame.setClipToOutline(true);
        tvAvatar = Ui.text(this, "👤", 48, Ui.TEXT);
        tvAvatar.setGravity(Gravity.CENTER);
        frame.addView(tvAvatar, new FrameLayout.LayoutParams(d, d));
        ivFoto = new ImageView(this);
        ivFoto.setScaleType(ImageView.ScaleType.CENTER_CROP);
        frame.addView(ivFoto, new FrameLayout.LayoutParams(d, d));
        LinearLayout.LayoutParams lpFrame = new LinearLayout.LayoutParams(d, d);
        lpFrame.gravity = Gravity.CENTER_HORIZONTAL;
        lpFrame.bottomMargin = Ui.dp(this, 12);
        cp.addView(frame, lpFrame);

        btnFoto = Ui.button(this, "Tambah Foto", Ui.PRIMARY);
        btnFoto.setOnClickListener(v -> {
            if (punyaFoto) menuEditFoto(); else bukaPemilihFoto();
        });
        cp.addView(btnFoto);
        tampilkanFoto();

        tvNama = Ui.text(this, "", 18, Ui.TEXT);
        tvNama.setTypeface(null, Typeface.BOLD);
        tvNama.setGravity(Gravity.CENTER);
        tvNama.setPadding(0, Ui.dp(this, 6), 0, Ui.dp(this, 14));
        cp.addView(tvNama);
        etNama = Ui.edit(this, "Nama Anda", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        cp.addView(etNama);
        btnNama = Ui.button(this, "Simpan Nama", Ui.PRIMARY);
        btnNama.setOnClickListener(v -> {
            if (modeEditNama) {
                simpanNama();
            } else {
                aturModeNama(true);
                etNama.requestFocus();
                etNama.setSelection(etNama.getText().length());
                InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) imm.showSoftInput(etNama, InputMethodManager.SHOW_IMPLICIT);
            }
        });
        cp.addView(btnNama);
        // Belum ada nama -> langsung mode isi; sudah ada nama -> tampil teks + tombol Edit Nama.
        aturModeNama(namaTersimpan().isEmpty());
        root.addView(cp);

        // ---- statistik ----
        root.addView(Ui.heading(this, "Statistik Total"));
        LinearLayout cs = Ui.card(this);
        int sesi = Store.getArray(this, Store.KEY_LOG_SESI).length() + Store.getArray(this, Store.KEY_LOG_AKTIVITAS).length();
        double menit = 0, km = 0;
        JSONArray ls = Store.getArray(this, Store.KEY_LOG_SESI);
        for (int i = 0; i < ls.length(); i++) menit += ls.optJSONObject(i).optDouble("durasi");
        JSONArray la = Store.getArray(this, Store.KEY_LOG_AKTIVITAS);
        for (int i = 0; i < la.length(); i++) {
            JSONObject o = la.optJSONObject(i);
            menit += o.optDouble("durasi") / 60;
            km += o.optDouble("jarak") / 1000;
        }
        int catatan = Store.getArray(this, Store.KEY_LOG_LATIHAN).length();
        cs.addView(Ui.text(this, String.format(Locale.US,
                "Sesi selesai: %d\nTotal waktu latihan: %.0f menit\nJarak GPS: %.1f km\nCatatan latihan beban: %d",
                sesi, menit, km, catatan), 15, Ui.TEXT));
        root.addView(cs);

        // ---- tampilan ----
        root.addView(Ui.heading(this, "Tampilan"));
        LinearLayout ct = Ui.card(this);
        int tema = Store.sp(this).getInt(App.KEY_TEMA, 1) == 2 ? 2 : 1; // 1 = terang, 2 = gelap
        LinearLayout rt = Ui.row(this);
        String[] namaTema = {"Terang", "Gelap"};
        tombolTema = new Button[2];
        for (int i = 0; i < 2; i++) {
            final int t = i + 1;
            Button b = Ui.button(this, namaTema[i], t == tema ? Ui.PRIMARY : Ui.MUTED);
            b.setOnClickListener(v -> setTema(t));
            tombolTema[i] = b;
            Ui.addW(this, rt, b);
        }
        ct.addView(rt);
        root.addView(ct);

        // ---- pintasan ----
        root.addView(Ui.heading(this, "Lainnya"));
        Button bt = Ui.button(this, "Timer Latihan", Ui.PRIMARY);
        bt.setOnClickListener(v -> startActivity(new Intent(this, TimerActivity.class)));
        Button bg = Ui.button(this, "Pelacak GPS & Langkah", Ui.PRIMARY);
        bg.setOnClickListener(v -> startActivity(new Intent(this, TrackerActivity.class)));
        root.addView(bt);
        root.addView(bg);

        // ---- data ----
        root.addView(Ui.heading(this, "Data"));
        Button bh = Ui.button(this, "Hapus Semua Data", Ui.DANGER);
        bh.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Hapus semua data?")
                .setMessage("Jadwal, catatan latihan, berat badan, aktivitas GPS, dan foto profil akan dihapus permanen.")
                .setPositiveButton("Hapus", (dlg, w) -> hapusSemua())
                .setNegativeButton("Batal", null)
                .show());
        root.addView(bh);
        root.addView(Ui.text(this, "FitPlan v1.1", 12, Ui.MUTED));

        setContentView(Ui.screen(this, "Profil", root, 4));
    }

    // ---------- Tampilan (Terang / Gelap) ----------
    private void setTema(int t) {
        Store.sp(this).edit().putInt(App.KEY_TEMA, t).apply();
        for (int i = 0; i < tombolTema.length; i++) {
            tombolTema[i].setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                    (i + 1) == t ? Ui.PRIMARY : Ui.MUTED_BUTTON));
        }
        // Bila mode efektif berubah, Activity dibuat ulang otomatis dengan warna baru.
        AppCompatDelegate.setDefaultNightMode(App.modeUntuk(t));
    }

    // ---------- Foto profil ----------
    private File fileFoto() {
        return new File(getFilesDir(), FILE_FOTO);
    }

    /** Tampilkan foto bila ada; jika tidak, tampilkan ikon bawaan. */
    private void tampilkanFoto() {
        File f = fileFoto();
        Bitmap bmp = f.exists() ? BitmapFactory.decodeFile(f.getAbsolutePath()) : null;
        if (bmp != null) {
            ivFoto.setImageBitmap(bmp);
            ivFoto.setVisibility(View.VISIBLE);
            tvAvatar.setVisibility(View.GONE);
            punyaFoto = true;
            btnFoto.setText("Edit Foto");
        } else {
            ivFoto.setImageDrawable(null);
            ivFoto.setVisibility(View.GONE);
            tvAvatar.setVisibility(View.VISIBLE);
            punyaFoto = false;
            btnFoto.setText("Tambah Foto");
        }
    }

    private void bukaPemilihFoto() {
        pilihFoto.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                .build());
    }

    /** Tombol Edit Foto: pilih Ganti atau Hapus. */
    private void menuEditFoto() {
        new AlertDialog.Builder(this)
                .setTitle("Edit foto profil")
                .setItems(new String[]{"Ganti Foto", "Hapus Foto"}, (dlg, which) -> {
                    if (which == 0) bukaPemilihFoto(); else konfirmasiHapusFoto();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void konfirmasiHapusFoto() {
        new AlertDialog.Builder(this)
                .setTitle("Hapus foto profil?")
                .setMessage("Foto profil akan dihapus dan diganti ikon bawaan.")
                .setPositiveButton("Hapus", (dlg, w) -> {
                    hapusFoto();
                    tampilkanFoto();
                    Ui.toast(this, "Foto profil dihapus");
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    // ---------- Nama ----------
    private String namaTersimpan() {
        return Store.sp(this).getString("nama_pengguna", "").trim();
    }

    /** edit = true: tampilkan kolom isian + Simpan Nama; false: tampilkan nama + Edit Nama. */
    private void aturModeNama(boolean edit) {
        modeEditNama = edit;
        String nama = namaTersimpan();
        etNama.setText(nama);
        etNama.setVisibility(edit ? View.VISIBLE : View.GONE);
        tvNama.setVisibility(edit ? View.GONE : View.VISIBLE);
        tvNama.setText(nama.isEmpty() ? "Nama belum diisi" : nama);
        tvNama.setTextColor(nama.isEmpty() ? Ui.MUTED : Ui.TEXT);
        btnNama.setText(edit ? "Simpan Nama" : "Edit Nama");
    }

    private void simpanNama() {
        Store.sp(this).edit().putString("nama_pengguna", etNama.getText().toString().trim()).apply();
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(etNama.getWindowToken(), 0);
        aturModeNama(false);
        Ui.toast(this, "Nama tersimpan");
    }

    private void hapusFoto() {
        File f = fileFoto();
        if (f.exists()) f.delete();
    }

    /** Ambil foto dari galeri, perbaiki rotasi, potong persegi, perkecil, lalu simpan di penyimpanan aplikasi. */
    private boolean simpanFoto(Uri uri) {
        try {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            try (InputStream in = getContentResolver().openInputStream(uri)) {
                if (in == null) return false;
                BitmapFactory.decodeStream(in, null, o);
            }
            if (o.outWidth <= 0 || o.outHeight <= 0) return false;
            int sample = 1;
            while (o.outWidth / (sample * 2) >= UKURAN_FOTO && o.outHeight / (sample * 2) >= UKURAN_FOTO) sample *= 2;
            o.inJustDecodeBounds = false;
            o.inSampleSize = sample;
            Bitmap src;
            try (InputStream in = getContentResolver().openInputStream(uri)) {
                if (in == null) return false;
                src = BitmapFactory.decodeStream(in, null, o);
            }
            if (src == null) return false;

            // Orientasi EXIF (foto kamera sering tersimpan miring).
            int orientasi = ExifInterface.ORIENTATION_NORMAL;
            try (InputStream in = getContentResolver().openInputStream(uri)) {
                if (in != null) orientasi = new ExifInterface(in)
                        .getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            } catch (Exception ignored) {}
            Matrix m = new Matrix();
            switch (orientasi) {
                case ExifInterface.ORIENTATION_ROTATE_90: m.postRotate(90); break;
                case ExifInterface.ORIENTATION_ROTATE_180: m.postRotate(180); break;
                case ExifInterface.ORIENTATION_ROTATE_270: m.postRotate(270); break;
                case ExifInterface.ORIENTATION_FLIP_HORIZONTAL: m.postScale(-1, 1); break;
                case ExifInterface.ORIENTATION_FLIP_VERTICAL: m.postScale(1, -1); break;
                case ExifInterface.ORIENTATION_TRANSPOSE: m.postRotate(90); m.postScale(-1, 1); break;
                case ExifInterface.ORIENTATION_TRANSVERSE: m.postRotate(270); m.postScale(-1, 1); break;
                default: break;
            }

            // Potong persegi di tengah.
            int sisi = Math.min(src.getWidth(), src.getHeight());
            int x = (src.getWidth() - sisi) / 2, y = (src.getHeight() - sisi) / 2;
            Bitmap hasil = Bitmap.createBitmap(src, x, y, sisi, sisi, m, true);
            if (hasil.getWidth() > UKURAN_FOTO) {
                hasil = Bitmap.createScaledBitmap(hasil, UKURAN_FOTO, UKURAN_FOTO, true);
            }

            // Tulis ke berkas sementara dulu agar foto lama aman bila gagal.
            File tmp = new File(getFilesDir(), FILE_FOTO + ".tmp");
            try (FileOutputStream out = new FileOutputStream(tmp)) {
                if (!hasil.compress(Bitmap.CompressFormat.JPEG, 90, out)) return false;
            }
            File tujuan = fileFoto();
            if (tujuan.exists()) tujuan.delete();
            return tmp.renameTo(tujuan);
        } catch (Exception | OutOfMemoryError e) {
            return false;
        }
    }

    private void hapusSemua() {
        JSONArray j = Store.getArray(this, Store.KEY_JADWAL);
        for (int i = 0; i < j.length(); i++) ReminderHelper.cancel(this, j.optJSONObject(i).optInt("id"));
        int tema = Store.sp(this).getInt(App.KEY_TEMA, 1);
        Store.sp(this).edit().clear().putInt(App.KEY_TEMA, tema).apply();
        hapusFoto();
        Ui.toast(this, "Data dihapus");
        recreate();
    }
}
