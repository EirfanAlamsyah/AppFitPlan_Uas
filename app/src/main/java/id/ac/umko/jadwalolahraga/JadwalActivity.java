package id.ac.umko.jadwalolahraga;

import android.graphics.Paint;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

public class JadwalActivity extends BaseActivity {

    private static final String KEY_TARGET = "target_mingguan";
    private static final String[] HARI = {"Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu"};
    private static final Pattern POLA_JAM = Pattern.compile("^([01]?\\d|2[0-3]):[0-5]\\d$");

    private EditText etNamaLatihan, etJam, etDurasi, etTarget;
    private Spinner spinnerHari, spinnerProgram;
    private CheckBox cbIngatkan;
    private Button btnSimpan, btnHapusSemua, btnTerapkan, btnResetCentang;
    private TextView tvRingkasan, tvTarget;
    private ProgressBar pbMingguan;
    private LinearLayout containerJadwal;

    private JSONArray daftarJadwal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        View content = getLayoutInflater().inflate(R.layout.activity_jadwal, null);
        setContentView(Ui.screen(this, "Jadwal", content, 1));

        etNamaLatihan = findViewById(R.id.etNamaLatihan);
        spinnerHari = findViewById(R.id.spinnerHari);
        etJam = findViewById(R.id.etJam);
        etDurasi = findViewById(R.id.etDurasi);
        cbIngatkan = findViewById(R.id.cbIngatkan);
        btnSimpan = findViewById(R.id.btnSimpan);
        btnHapusSemua = findViewById(R.id.btnHapusSemua);
        btnTerapkan = findViewById(R.id.btnTerapkan);
        btnResetCentang = findViewById(R.id.btnResetCentang);
        spinnerProgram = findViewById(R.id.spinnerProgram);
        etTarget = findViewById(R.id.etTarget);
        tvTarget = findViewById(R.id.tvTarget);
        pbMingguan = findViewById(R.id.pbMingguan);
        tvRingkasan = findViewById(R.id.tvRingkasan);
        containerJadwal = findViewById(R.id.containerJadwal);

        spinnerHari.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, HARI));
        spinnerProgram.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, ProgramData.NAMA_PROGRAM));

        ReminderHelper.ensureChannel(this);

        daftarJadwal = Store.getArray(this, Store.KEY_JADWAL);
        etTarget.setText(String.valueOf(Store.sp(this).getInt(KEY_TARGET, 3)));
        etTarget.setOnEditorActionListener((v, actionId, event) -> { simpanTarget(); return false; });
        tampilkanJadwal();

        btnSimpan.setOnClickListener(v -> tambahJadwal());
        btnTerapkan.setOnClickListener(v -> konfirmasiProgram());
        btnResetCentang.setOnClickListener(v -> resetCentang());
        btnHapusSemua.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Hapus semua jadwal?")
                .setMessage("Seluruh jadwal dan pengingatnya akan dihapus.")
                .setPositiveButton("Hapus", (d, w) -> {
                    for (int i = 0; i < daftarJadwal.length(); i++) {
                        ReminderHelper.cancel(this, daftarJadwal.optJSONObject(i).optInt("id"));
                    }
                    daftarJadwal = new JSONArray();
                    simpanData();
                    tampilkanJadwal();
                    Toast.makeText(this, "Semua jadwal dihapus", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Batal", null)
                .show());
    }

    private void simpanTarget() {
        int t = (int) Ui.num(etTarget);
        if (t < 1) t = 1;
        if (t > 14) t = 14;
        Store.sp(this).edit().putInt(KEY_TARGET, t).apply();
        etTarget.setText(String.valueOf(t));
        tampilkanJadwal();
    }

    private int idxHari(String h) {
        for (int i = 0; i < HARI.length; i++) if (HARI[i].equals(h)) return i;
        return 7;
    }

    private int idBaru(int offset) {
        return (int) (System.currentTimeMillis() & 0x3fffffff) + offset;
    }

    private boolean jamValid(String jam) {
        return POLA_JAM.matcher(jam).matches();
    }

    private String normalJam(String jam) {
        String[] p = jam.split(":");
        return String.format(java.util.Locale.US, "%02d:%s", Integer.parseInt(p[0]), p[1]);
    }

    private JSONObject buatItem(int id, String nama, String hari, String jam, int durasi, boolean remind)
            throws JSONException {
        JSONObject item = new JSONObject();
        item.put("id", id);
        item.put("nama", nama);
        item.put("hari", hari);
        item.put("jam", jam);
        item.put("durasi", durasi);
        item.put("selesai", false);
        item.put("remind", remind);
        return item;
    }

    private void tambahJadwal() {
        String nama = etNamaLatihan.getText().toString().trim();
        String hari = spinnerHari.getSelectedItem().toString();
        String jam = etJam.getText().toString().trim();
        String durasiStr = etDurasi.getText().toString().trim();

        if (nama.isEmpty() || jam.isEmpty() || durasiStr.isEmpty()) {
            Toast.makeText(this, "Lengkapi nama latihan, jam, dan durasi!", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!jamValid(jam)) {
            Toast.makeText(this, "Format jam harus HH:mm (contoh 06:30)", Toast.LENGTH_SHORT).show();
            return;
        }
        int durasi;
        try {
            durasi = Integer.parseInt(durasiStr);
        } catch (NumberFormatException e) {
            durasi = 0;
        }
        if (durasi <= 0 || durasi > 600) {
            Toast.makeText(this, "Durasi harus 1–600 menit", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            jam = normalJam(jam);
            int id = idBaru(0);
            boolean remind = cbIngatkan.isChecked();
            daftarJadwal.put(buatItem(id, nama, hari, jam, durasi, remind));
            if (remind) ReminderHelper.schedule(this, id, nama, hari, jam);
            urutkan();
            simpanData();
            tampilkanJadwal();

            etNamaLatihan.setText("");
            etJam.setText("");
            etDurasi.setText("");
            Toast.makeText(this, "Jadwal tersimpan!", Toast.LENGTH_SHORT).show();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void konfirmasiProgram() {
        int p = spinnerProgram.getSelectedItemPosition();
        new AlertDialog.Builder(this)
                .setTitle(ProgramData.NAMA_PROGRAM[p])
                .setMessage("Tambahkan " + ProgramData.SESI[p].length + " sesi program ini ke jadwal Anda? "
                        + "Anda bisa menghapus atau menyesuaikan sesi setelahnya.")
                .setPositiveButton("Terapkan", (d, w) -> terapkanProgram(p))
                .setNegativeButton("Batal", null)
                .show();
    }

    private void terapkanProgram(int p) {
        boolean remind = cbIngatkan.isChecked();
        String[][] sesi = ProgramData.SESI[p];
        try {
            for (int i = 0; i < sesi.length; i++) {
                int id = idBaru(i);
                daftarJadwal.put(buatItem(id, sesi[i][0], sesi[i][1], sesi[i][2],
                        Integer.parseInt(sesi[i][3]), remind));
                if (remind) ReminderHelper.schedule(this, id, sesi[i][0], sesi[i][1], sesi[i][2]);
            }
            Store.sp(this).edit().putInt(KEY_TARGET, sesi.length).apply();
            etTarget.setText(String.valueOf(sesi.length));
            urutkan();
            simpanData();
            tampilkanJadwal();
            Toast.makeText(this, "Program diterapkan", Toast.LENGTH_SHORT).show();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void resetCentang() {
        for (int i = 0; i < daftarJadwal.length(); i++) {
            try { daftarJadwal.getJSONObject(i).put("selesai", false); } catch (JSONException ignored) {}
        }
        simpanData();
        tampilkanJadwal();
        Toast.makeText(this, "Minggu baru dimulai", Toast.LENGTH_SHORT).show();
    }

    private void urutkan() {
        List<JSONObject> l = new ArrayList<>();
        for (int i = 0; i < daftarJadwal.length(); i++) {
            JSONObject o = daftarJadwal.optJSONObject(i);
            if (o != null) l.add(o);
        }
        Collections.sort(l, (a, b) -> {
            int c = Integer.compare(idxHari(a.optString("hari")), idxHari(b.optString("hari")));
            return c != 0 ? c : a.optString("jam").compareTo(b.optString("jam"));
        });
        daftarJadwal = new JSONArray();
        for (JSONObject o : l) daftarJadwal.put(o);
    }

    private void catatSesi(JSONObject item, boolean selesai) {
        JSONArray log = Store.getArray(this, Store.KEY_LOG_SESI);
        String nama = item.optString("nama");
        try {
            if (selesai) {
                JSONObject o = new JSONObject();
                o.put("ts", System.currentTimeMillis());
                o.put("nama", nama);
                o.put("durasi", item.optInt("durasi"));
                log.put(o);
            } else {
                for (int i = log.length() - 1; i >= 0; i--) {
                    if (nama.equals(log.optJSONObject(i).optString("nama"))) { log.remove(i); break; }
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        Store.putArray(this, Store.KEY_LOG_SESI, log);
    }

    private void perbaruiTarget(int selesai) {
        int target = Store.sp(this).getInt(KEY_TARGET, 3);
        tvTarget.setText("Target mingguan: " + selesai + " / " + target + " sesi"
                + (selesai >= target ? "  ✔ tercapai" : ""));
        pbMingguan.setMax(target);
        pbMingguan.setProgress(Math.min(selesai, target));
    }

    private void tampilkanJadwal() {
        containerJadwal.removeAllViews();
        int totalMenit = 0, jumlahSelesai = 0;

        if (daftarJadwal.length() == 0) {
            tvRingkasan.setText("Daftar Jadwal (0 sesi)");
            perbaruiTarget(0);
            TextView kosong = Ui.text(this, "Belum ada jadwal olahraga. Tambahkan di atas atau pilih program siap pakai.", 14, Ui.MUTED);
            containerJadwal.addView(kosong);
            return;
        }

        for (int i = 0; i < daftarJadwal.length(); i++) {
            final int index = i;
            try {
                final JSONObject item = daftarJadwal.getJSONObject(i);
                String nama = item.getString("nama");
                String hari = item.getString("hari");
                String jam = item.getString("jam");
                int durasi = item.getInt("durasi");
                boolean selesai = item.optBoolean("selesai", false);
                boolean remind = item.optBoolean("remind", false);

                totalMenit += durasi;
                if (selesai) jumlahSelesai++;

                LinearLayout card = Ui.card(this);
                card.setOrientation(LinearLayout.HORIZONTAL);
                card.setGravity(Gravity.CENTER_VERTICAL);

                CheckBox checkBox = new CheckBox(this);
                checkBox.setChecked(selesai);

                TextView tvInfo = new TextView(this);
                tvInfo.setLayoutParams(new LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
                tvInfo.setText(nama + "\n" + hari + " • " + jam + " • " + durasi + " menit"
                        + (remind ? " • 🔔" : ""));
                tvInfo.setTextSize(15f);
                tvInfo.setTextColor(selesai ? Ui.MUTED : Ui.TEXT);
                if (selesai) {
                    tvInfo.setPaintFlags(tvInfo.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                }

                checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    try {
                        item.put("selesai", isChecked);
                        catatSesi(item, isChecked);
                        simpanData();
                        tampilkanJadwal();
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                });

                Button btnHapus = Ui.button(this, "Hapus", Ui.DANGER);
                btnHapus.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT, Ui.dp(this, 40)));
                btnHapus.setMinHeight(0);
                btnHapus.setMinimumHeight(0);
                btnHapus.setTextSize(12);
                btnHapus.setOnClickListener(v -> {
                    ReminderHelper.cancel(this, item.optInt("id"));
                    daftarJadwal.remove(index);
                    simpanData();
                    tampilkanJadwal();
                });

                card.addView(checkBox);
                card.addView(tvInfo);
                card.addView(btnHapus);
                containerJadwal.addView(card);

            } catch (JSONException e) {
                e.printStackTrace();
            }
        }

        tvRingkasan.setText("Daftar Jadwal (" + daftarJadwal.length() + " sesi • Total " + totalMenit + " menit)");
        perbaruiTarget(jumlahSelesai);
    }

    private void simpanData() {
        Store.putArray(this, Store.KEY_JADWAL, daftarJadwal);
    }
}