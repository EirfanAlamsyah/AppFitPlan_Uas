package id.ac.umko.jadwalolahraga;

import android.os.Bundle;
import android.text.InputType;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

/** Pencatatan beban/reps/set/berat/kalori, grafik, rekor pribadi, dan saran progressive overload. */
public class ProgressActivity extends BaseActivity {

    private AutoCompleteTextView acNama;
    private EditText etBeban, etReps, etSet, etKal, etBerat;
    private Spinner spMetrik, spLatihan;
    private TextView tvSaran, tvRekor, tvRingkas;
    private LineChartView chart;
    private final List<String> namaLatihan = new ArrayList<>();
    private ArrayAdapter<String> latihanAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("Progres & Rekor");
        LinearLayout root = Ui.root(this);

        // ----- Form latihan -----
        root.addView(Ui.heading(this, "Catat Latihan"));
        LinearLayout form = Ui.card(this);
        acNama = new AutoCompleteTextView(this);
        acNama.setHint("Nama gerakan (contoh: Bench Press)");
        acNama.setSingleLine(true);
        acNama.setBackgroundResource(R.drawable.bg_input);
        acNama.setTextColor(Ui.TEXT);
        acNama.setHintTextColor(Ui.MUTED);
        acNama.setPadding(Ui.dp(this, 12), Ui.dp(this, 12), Ui.dp(this, 12), Ui.dp(this, 12));
        List<String> saran = new ArrayList<>();
        for (String[] g : ProgramData.LATIHAN) saran.add(g[0]);
        acNama.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, saran));
        form.addView(acNama);

        LinearLayout r1 = Ui.row(this);
        etBeban = Ui.edit(this, "Beban (kg)", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        etReps = Ui.edit(this, "Repetisi", InputType.TYPE_CLASS_NUMBER);
        etSet = Ui.edit(this, "Set", InputType.TYPE_CLASS_NUMBER);
        Ui.addW(this, r1, etBeban);
        Ui.addW(this, r1, etReps);
        Ui.addW(this, r1, etSet);
        form.addView(r1);
        etKal = Ui.edit(this, "Kalori terbakar (opsional)", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        form.addView(etKal);
        android.widget.Button btnSimpan = Ui.button(this, "Simpan Latihan", Ui.PRIMARY);
        btnSimpan.setOnClickListener(v -> simpanLatihan());
        form.addView(btnSimpan);
        root.addView(form);

        // ----- Berat badan -----
        root.addView(Ui.heading(this, "Berat Badan"));
        LinearLayout fb = Ui.card(this);
        LinearLayout rb = Ui.row(this);
        etBerat = Ui.edit(this, "Berat (kg)", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        android.widget.Button btnBerat = Ui.button(this, "Simpan", Ui.SUCCESS);
        btnBerat.setOnClickListener(v -> simpanBerat());
        Ui.addW(this, rb, etBerat);
        Ui.addW(this, rb, btnBerat);
        fb.addView(rb);
        root.addView(fb);

        // ----- Grafik -----
        root.addView(Ui.heading(this, "Grafik Perkembangan"));
        LinearLayout cg = Ui.card(this);
        spMetrik = new Spinner(this);
        spMetrik.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Berat badan (kg)", "Estimasi 1RM (kg)", "Volume latihan (kg)", "Kalori harian (kkal)"}));
        spLatihan = new Spinner(this);
        latihanAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, namaLatihan);
        spLatihan.setAdapter(latihanAdapter);
        chart = new LineChartView(this);
        cg.addView(spMetrik);
        cg.addView(spLatihan);
        cg.addView(chart);
        root.addView(cg);

        tvSaran = Ui.text(this, "", 14, Ui.TEXT);
        LinearLayout cs = Ui.card(this);
        cs.addView(Ui.text(this, "Saran Progressive Overload", 15, Ui.PRIMARY));
        cs.addView(tvSaran);
        root.addView(cs);

        // ----- Rekor -----
        root.addView(Ui.heading(this, "Rekor Pribadi (PR)"));
        LinearLayout cr = Ui.card(this);
        tvRekor = Ui.text(this, "", 14, Ui.TEXT);
        tvRingkas = Ui.text(this, "", 13, Ui.MUTED);
        cr.addView(tvRekor);
        cr.addView(tvRingkas);
        root.addView(cr);

        setContentView(Ui.screen(this, "Progres", root, 3));

        Ui.onSelect(spMetrik, this::render);
        Ui.onSelect(spLatihan, this::render);
        refresh();
    }

    // ---------- Rumus ----------
    private static double e1rm(double beban, int reps) {
        return reps <= 1 ? beban : beban * (1 + reps / 30.0); // rumus Epley
    }

    private double best1RM(JSONArray logs, String nama) {
        double best = 0;
        for (int i = 0; i < logs.length(); i++) {
            JSONObject o = logs.optJSONObject(i);
            if (o != null && nama.equalsIgnoreCase(o.optString("nama")) && o.optDouble("beban") > 0) {
                best = Math.max(best, e1rm(o.optDouble("beban"), o.optInt("reps")));
            }
        }
        return best;
    }

    // ---------- Simpan ----------
    private void simpanLatihan() {
        String nama = acNama.getText().toString().trim();
        double beban = Ui.num(etBeban);
        int reps = (int) Ui.num(etReps);
        int set = (int) Ui.num(etSet);
        double kal = Ui.num(etKal);
        if (nama.isEmpty() || reps <= 0 || set <= 0 || beban < 0) {
            Ui.toast(this, "Isi nama, repetisi, dan set (beban boleh 0 untuk bodyweight)");
            return;
        }
        JSONArray logs = Store.getArray(this, Store.KEY_LOG_LATIHAN);
        double prLama = best1RM(logs, nama);
        double baru = e1rm(beban, reps);
        try {
            JSONObject o = new JSONObject();
            o.put("tanggal", Store.today());
            o.put("ts", System.currentTimeMillis());
            o.put("nama", nama);
            o.put("beban", beban);
            o.put("reps", reps);
            o.put("set", set);
            o.put("kal", kal);
            logs.put(o);
        } catch (JSONException e) {
            return;
        }
        Store.putArray(this, Store.KEY_LOG_LATIHAN, logs);

        if (beban > 0 && baru > prLama + 0.001) {
            Ui.toast(this, prLama <= 0 ? "Rekor pertama untuk " + nama + " tercatat!"
                    : String.format(Locale.US, "Rekor pribadi baru! Estimasi 1RM %.1f kg", baru));
        } else {
            Ui.toast(this, "Latihan tersimpan");
        }
        etBeban.setText(""); etReps.setText(""); etSet.setText(""); etKal.setText("");
        refresh();
    }

    private void simpanBerat() {
        double kg = Ui.num(etBerat);
        if (kg < 20 || kg > 300) { Ui.toast(this, "Masukkan berat 20–300 kg"); return; }
        JSONArray a = Store.getArray(this, Store.KEY_LOG_BERAT);
        try {
            JSONObject o = new JSONObject();
            o.put("tanggal", Store.today());
            o.put("kg", kg);
            a.put(o);
        } catch (JSONException e) {
            return;
        }
        Store.putArray(this, Store.KEY_LOG_BERAT, a);
        etBerat.setText("");
        Ui.toast(this, "Berat badan tersimpan");
        refresh();
    }

    // ---------- Tampilan ----------
    private void refresh() {
        JSONArray logs = Store.getArray(this, Store.KEY_LOG_LATIHAN);
        String sel = (String) spLatihan.getSelectedItem();
        TreeSet<String> names = new TreeSet<>();
        for (int i = 0; i < logs.length(); i++) names.add(logs.optJSONObject(i).optString("nama"));
        namaLatihan.clear();
        namaLatihan.addAll(names);
        latihanAdapter.notifyDataSetChanged();
        if (sel != null && namaLatihan.contains(sel)) spLatihan.setSelection(namaLatihan.indexOf(sel));
        render();
    }

    private void add(Map<String, Float> m, String k, float v, boolean max) {
        Float cur = m.get(k);
        if (cur == null) m.put(k, v);
        else m.put(k, max ? Math.max(cur, v) : cur + v);
    }

    private void render() {
        int metrik = spMetrik.getSelectedItemPosition();
        String latihan = (String) spLatihan.getSelectedItem();
        spLatihan.setEnabled(metrik == 1 || metrik == 2);

        JSONArray logs = Store.getArray(this, Store.KEY_LOG_LATIHAN);
        TreeMap<String, Float> data = new TreeMap<>();

        if (metrik == 0) {
            JSONArray b = Store.getArray(this, Store.KEY_LOG_BERAT);
            for (int i = 0; i < b.length(); i++) {
                JSONObject o = b.optJSONObject(i);
                data.put(o.optString("tanggal"), (float) o.optDouble("kg"));
            }
        } else if (metrik == 1 || metrik == 2) {
            for (int i = 0; i < logs.length(); i++) {
                JSONObject o = logs.optJSONObject(i);
                if (latihan == null || !latihan.equals(o.optString("nama"))) continue;
                if (metrik == 1) {
                    if (o.optDouble("beban") > 0)
                        add(data, o.optString("tanggal"), (float) e1rm(o.optDouble("beban"), o.optInt("reps")), true);
                } else {
                    add(data, o.optString("tanggal"),
                            (float) (o.optDouble("beban") * o.optInt("reps") * o.optInt("set")), false);
                }
            }
        } else {
            for (int i = 0; i < logs.length(); i++) {
                JSONObject o = logs.optJSONObject(i);
                if (o.optDouble("kal") > 0) add(data, o.optString("tanggal"), (float) o.optDouble("kal"), false);
            }
            JSONArray akt = Store.getArray(this, Store.KEY_LOG_AKTIVITAS);
            for (int i = 0; i < akt.length(); i++) {
                JSONObject o = akt.optJSONObject(i);
                if (o.optDouble("kal") > 0) add(data, o.optString("tanggal"), (float) o.optDouble("kal"), false);
            }
        }

        List<String> labels = new ArrayList<>();
        List<Float> values = new ArrayList<>();
        for (Map.Entry<String, Float> e : data.entrySet()) {
            labels.add(e.getKey().length() >= 10 ? e.getKey().substring(5) : e.getKey());
            values.add(e.getValue());
        }
        chart.setData(labels, values);

        updateSaran(logs, latihan);
        updateRekor(logs);
    }

    private void updateSaran(JSONArray logs, String sel) {
        if (sel == null) {
            tvSaran.setText("Catat latihan beban untuk mendapat saran peningkatan beban.");
            return;
        }
        JSONObject last = null;
        for (int i = 0; i < logs.length(); i++) {
            JSONObject o = logs.optJSONObject(i);
            if (sel.equals(o.optString("nama"))) last = o;
        }
        if (last == null) return;
        double beban = last.optDouble("beban");
        int reps = last.optInt("reps");
        String s;
        if (beban > 0 && reps >= 10) {
            s = String.format(Locale.US, "%s: sesi terakhir %.1f kg × %d. Anda sudah mencapai 10+ repetisi, "
                    + "coba naikkan beban ke %.1f kg dan kembali ke 6–8 repetisi.", sel, beban, reps, beban + 2.5);
        } else if (beban > 0) {
            s = String.format(Locale.US, "%s: pertahankan %.1f kg dan targetkan %d repetisi per set. "
                    + "Setelah 10 repetisi di semua set, naikkan beban 2,5 kg.", sel, beban, reps + 1);
        } else {
            s = sel + ": tambah 1–2 repetisi atau 1 set dibanding sesi terakhir (" + reps + " reps).";
        }
        tvSaran.setText(s);
    }

    private void updateRekor(JSONArray logs) {
        TreeMap<String, double[]> best = new TreeMap<>(); // {beban, reps, e1rm}
        double volume7 = 0, kal7 = 0;
        long batas = System.currentTimeMillis() - 7L * 24 * 3600 * 1000;
        for (int i = 0; i < logs.length(); i++) {
            JSONObject o = logs.optJSONObject(i);
            double b = o.optDouble("beban");
            int r = o.optInt("reps");
            if (o.optLong("ts") >= batas) {
                volume7 += b * r * o.optInt("set");
                kal7 += o.optDouble("kal");
            }
            if (b <= 0) continue;
            double e = e1rm(b, r);
            double[] cur = best.get(o.optString("nama"));
            if (cur == null || e > cur[2]) best.put(o.optString("nama"), new double[]{b, r, e});
        }
        JSONArray akt = Store.getArray(this, Store.KEY_LOG_AKTIVITAS);
        for (int i = 0; i < akt.length(); i++) {
            JSONObject o = akt.optJSONObject(i);
            if (o.optLong("ts") >= batas) kal7 += o.optDouble("kal");
        }
        if (best.isEmpty()) {
            tvRekor.setText("Belum ada rekor. Catat latihan beban untuk mulai.");
        } else {
            StringBuilder sb = new StringBuilder();
            for (Map.Entry<String, double[]> e : best.entrySet()) {
                double[] v = e.getValue();
                sb.append(String.format(Locale.US, "🏆 %s: %.1f kg × %d (est. 1RM %.1f kg)\n",
                        e.getKey(), v[0], (int) v[1], v[2]));
            }
            tvRekor.setText(sb.toString().trim());
        }
        tvRingkas.setText(String.format(Locale.US, "\n7 hari terakhir: volume %.0f kg • kalori %.0f kkal",
                volume7, kal7));
    }
}