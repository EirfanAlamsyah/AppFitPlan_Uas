package id.ac.umko.jadwalolahraga;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Pelacakan lari/jalan/sepeda: jarak, kecepatan/pace, rute, elevasi, langkah, kalori.
 * Pelacakan berjalan selama layar ini terbuka (layar dijaga tetap menyala).
 */
public class TrackerActivity extends BaseActivity implements SensorEventListener {

    private static final int REQ = 21;
    private static final String[] JENIS = {"Lari", "Jalan", "Sepeda"};
    private static final double[] MET = {9.8, 3.5, 7.5};

    private Spinner spJenis;
    private TextView tvJarak, tvDurasi, tvKecepatan, tvNaik, tvLangkah;
    private Button btnStart;
    private MapRouteView route;
    private LinearLayout riwayat;

    private LocationManager lm;
    private SensorManager sm;
    private Sensor stepSensor;

    private boolean tracking = false;
    private long startMs;
    private double distance, gain, lastAlt;
    private float curSpeedKmh;
    private Location lastLoc;
    private float stepBase = -1;
    private int steps;
    private final ArrayList<double[]> pts = new ArrayList<>();

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable tick = new Runnable() {
        @Override public void run() {
            if (!tracking) return;
            updateUi();
            handler.postDelayed(this, 1000);
        }
    };

    private final LocationListener listener = new LocationListener() {
        @Override public void onLocationChanged(@NonNull Location l) { handleLocation(l); }
        @Override public void onProviderEnabled(@NonNull String p) {}
        @Override public void onProviderDisabled(@NonNull String p) {}
        @Override @SuppressWarnings("deprecation")
        public void onStatusChanged(String p, int s, android.os.Bundle e) {}
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("Pelacak Aktivitas");
        lm = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        sm = (SensorManager) getSystemService(Context.SENSOR_SERVICE);

        LinearLayout root = Ui.root(this);
        spJenis = new Spinner(this);
        spJenis.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, JENIS));
        root.addView(spJenis);

        LinearLayout card = Ui.card(this);
        tvJarak = Ui.text(this, "0.00 km", 40, Ui.TEXT);
        tvDurasi = Ui.text(this, "Waktu 00:00:00", 16, Ui.MUTED);
        tvKecepatan = Ui.text(this, "Kecepatan -", 15, Ui.TEXT);
        tvNaik = Ui.text(this, "Elevasi naik 0 m", 15, Ui.TEXT);
        tvLangkah = Ui.text(this, "Langkah 0", 15, Ui.TEXT);
        card.addView(tvJarak); card.addView(tvDurasi);
        card.addView(tvKecepatan); card.addView(tvNaik); card.addView(tvLangkah);
        root.addView(card);

        route = new MapRouteView(this);
        LinearLayout.LayoutParams mapLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 320));
        mapLp.setMargins(0, 0, 0, Ui.dp(this, 12));
        route.setLayoutParams(mapLp);
        root.addView(route);

        btnStart = Ui.button(this, "Mulai", Ui.SUCCESS);
        btnStart.setOnClickListener(v -> onStartClicked());
        root.addView(btnStart);

        root.addView(Ui.heading(this, "Riwayat (ketuk untuk lihat rute)"));
        riwayat = new LinearLayout(this);
        riwayat.setOrientation(LinearLayout.VERTICAL);
        root.addView(riwayat);

        setContentView(Ui.screen(this, "Pelacak GPS", root, -1));
        tampilkanRiwayat();
    }

    private boolean hasLoc() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    private boolean hasStepPerm() {
        return Build.VERSION.SDK_INT < 29 || ContextCompat.checkSelfPermission(this,
                Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED;
    }

    private void onStartClicked() {
        if (tracking) { selesai(); return; }
        if (!hasLoc()) {
            List<String> p = new ArrayList<>();
            p.add(Manifest.permission.ACCESS_FINE_LOCATION);
            p.add(Manifest.permission.ACCESS_COARSE_LOCATION);
            if (Build.VERSION.SDK_INT >= 29) p.add(Manifest.permission.ACTIVITY_RECOGNITION);
            ActivityCompat.requestPermissions(this, p.toArray(new String[0]), REQ);
        } else {
            mulai();
        }
    }

    @Override
    public void onRequestPermissionsResult(int code, @NonNull String[] perms, @NonNull int[] res) {
        super.onRequestPermissionsResult(code, perms, res);
        if (code == REQ) {
            if (hasLoc()) { route.enableMyLocation(); mulai(); }
            else Ui.toast(this, "Izin lokasi diperlukan untuk GPS");
        }
    }

    @SuppressLint("MissingPermission")
    private void mulai() {
        if (lm == null || !lm.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            Ui.toast(this, "Aktifkan GPS terlebih dahulu");
            startActivity(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS));
            return;
        }
        distance = 0; gain = 0; steps = 0; stepBase = -1; curSpeedKmh = 0;
        lastLoc = null; pts.clear(); route.setPoints(pts);
        startMs = System.currentTimeMillis();
        tracking = true;
        try {
            lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000, 3, listener);
        } catch (SecurityException e) {
            tracking = false;
            return;
        }
        stepSensor = hasStepPerm() && sm != null ? sm.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) : null;
        if (stepSensor != null) sm.registerListener(this, stepSensor, SensorManager.SENSOR_DELAY_UI);

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        btnStart.setText("Selesai & Simpan");
        spJenis.setEnabled(false);
        handler.post(tick);
    }

    private void handleLocation(Location l) {
        if (!tracking || l.getAccuracy() > 35) return; // abaikan sinyal buruk
        if (lastLoc == null) {
            lastLoc = l;
            if (l.hasAltitude()) lastAlt = l.getAltitude();
            pts.add(new double[]{l.getLatitude(), l.getLongitude()});
            route.setPoints(pts, true);
            return;
        }
        float d = lastLoc.distanceTo(l);
        if (d < 3f) return; // filter jitter saat diam
        distance += d;
        if (l.hasAltitude()) {
            double dAlt = l.getAltitude() - lastAlt;
            if (dAlt >= 2) { gain += dAlt; lastAlt = l.getAltitude(); }
            else if (dAlt <= -2) lastAlt = l.getAltitude();
        }
        double dt = Math.max(1, (l.getTime() - lastLoc.getTime()) / 1000.0);
        curSpeedKmh = l.hasSpeed() ? l.getSpeed() * 3.6f : (float) (d / dt * 3.6);
        lastLoc = l;
        pts.add(new double[]{l.getLatitude(), l.getLongitude()});
        route.setPoints(pts, true);
        updateUi();
    }

    @Override
    public void onSensorChanged(SensorEvent e) {
        float v = e.values[0];
        if (stepBase < 0) stepBase = v;
        steps = (int) (v - stepBase);
    }

    @Override public void onAccuracyChanged(Sensor s, int a) {}

    private String hms(long s) {
        return String.format(Locale.US, "%02d:%02d:%02d", s / 3600, (s % 3600) / 60, s % 60);
    }

    private void updateUi() {
        long sec = (System.currentTimeMillis() - startMs) / 1000;
        tvJarak.setText(String.format(Locale.US, "%.2f km", distance / 1000));
        tvDurasi.setText("Waktu " + hms(sec));
        String pace = "-";
        double avgKmh = 0;
        if (distance > 20 && sec > 0) {
            avgKmh = distance / sec * 3.6;
            long ps = (long) (sec / (distance / 1000));
            pace = String.format(Locale.US, "%d:%02d /km", ps / 60, ps % 60);
        }
        tvKecepatan.setText(String.format(Locale.US, "Kecepatan %.1f km/jam • rata-rata %.1f • pace %s",
                curSpeedKmh, avgKmh, pace));
        tvNaik.setText(String.format(Locale.US, "Elevasi naik %.0f m", gain));
        tvLangkah.setText(stepSensor != null ? "Langkah " + steps
                : "Langkah " + (int) (distance / 0.75) + " (estimasi)");
    }

    private void selesai() {
        tracking = false;
        handler.removeCallbacks(tick);
        if (lm != null) lm.removeUpdates(listener);
        if (sm != null) sm.unregisterListener(this);
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        btnStart.setText("Mulai");
        spJenis.setEnabled(true);

        long sec = (System.currentTimeMillis() - startMs) / 1000;
        if (sec < 5) { Ui.toast(this, "Sesi terlalu singkat, tidak disimpan"); return; }

        int jenis = spJenis.getSelectedItemPosition();
        double kal = MET[jenis] * Store.beratTerakhir(this) * (sec / 3600.0);
        int langkah = stepSensor != null ? steps : (int) (distance / 0.75);
        try {
            JSONObject o = new JSONObject();
            o.put("tanggal", Store.today());
            o.put("ts", System.currentTimeMillis());
            o.put("jenis", JENIS[jenis]);
            o.put("jarak", distance);
            o.put("durasi", sec);
            o.put("naik", gain);
            o.put("langkah", langkah);
            o.put("kal", kal);
            JSONArray rute = new JSONArray();
            int step = Math.max(1, pts.size() / 500); // batasi ukuran data
            for (int i = 0; i < pts.size(); i += step) {
                rute.put(new JSONArray().put(pts.get(i)[0]).put(pts.get(i)[1]));
            }
            o.put("rute", rute);
            JSONArray a = Store.getArray(this, Store.KEY_LOG_AKTIVITAS);
            a.put(o);
            Store.putArray(this, Store.KEY_LOG_AKTIVITAS, a);
            Ui.toast(this, String.format(Locale.US, "Tersimpan: %.2f km • %.0f kkal", distance / 1000, kal));
        } catch (JSONException e) {
            e.printStackTrace();
        }
        tampilkanRiwayat();
    }

    private void tampilkanRiwayat() {
        riwayat.removeAllViews();
        JSONArray a = Store.getArray(this, Store.KEY_LOG_AKTIVITAS);
        if (a.length() == 0) {
            riwayat.addView(Ui.text(this, "Belum ada aktivitas tersimpan.", 14, Ui.MUTED));
            return;
        }
        for (int i = a.length() - 1; i >= Math.max(0, a.length() - 8); i--) {
            JSONObject o = a.optJSONObject(i);
            long s = o.optLong("durasi");
            double km = o.optDouble("jarak") / 1000;
            String pace = km > 0.02 ? String.format(Locale.US, "%d:%02d/km", (long) (s / km) / 60, (long) (s / km) % 60) : "-";
            LinearLayout c = Ui.card(this);
            c.addView(Ui.text(this, o.optString("jenis") + " • " + o.optString("tanggal"), 15, Ui.TEXT));
            c.addView(Ui.text(this, String.format(Locale.US, "%.2f km • %s • pace %s • naik %.0f m • %d langkah • %.0f kkal",
                    km, hms(s), pace, o.optDouble("naik"), o.optInt("langkah"), o.optDouble("kal")), 13, Ui.MUTED));
            final JSONArray rute = o.optJSONArray("rute");
            c.setOnClickListener(v -> {
                List<double[]> p = new ArrayList<>();
                if (rute != null) for (int k = 0; k < rute.length(); k++) {
                    JSONArray pt = rute.optJSONArray(k);
                    if (pt != null) p.add(new double[]{pt.optDouble(0), pt.optDouble(1)});
                }
                route.setPoints(p, false);
            });
            riwayat.addView(c);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        route.onResume();
        if (hasLoc()) route.enableMyLocation();
    }

    @Override
    protected void onPause() {
        super.onPause();
        route.onPause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        route.onDetach();
        handler.removeCallbacks(tick);
        if (lm != null) lm.removeUpdates(listener);
        if (sm != null) sm.unregisterListener(this);
    }
}