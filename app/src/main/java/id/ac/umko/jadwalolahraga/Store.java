package id.ac.umko.jadwalolahraga;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Penyimpanan sederhana berbasis SharedPreferences (JSON). */
public final class Store {
    public static final String PREF_NAME = "jadwal_olahraga_pref";
    public static final String KEY_JADWAL = "list_jadwal";
    public static final String KEY_LOG_SESI = "log_sesi";          // sesi jadwal yang diselesaikan
    public static final String KEY_LOG_LATIHAN = "log_latihan";    // beban, reps, set, kalori
    public static final String KEY_LOG_BERAT = "log_berat";        // berat badan
    public static final String KEY_LOG_AKTIVITAS = "log_aktivitas";// hasil GPS tracker

    private Store() {}

    public static SharedPreferences sp(Context c) {
        return c.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static JSONArray getArray(Context c, String key) {
        try {
            return new JSONArray(sp(c).getString(key, "[]"));
        } catch (JSONException e) {
            return new JSONArray();
        }
    }

    public static void putArray(Context c, String key, JSONArray a) {
        sp(c).edit().putString(key, a.toString()).apply();
    }

    public static String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    public static String dateOf(long ts) {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date(ts));
    }

    /** Berat badan terakhir (kg), default 60 bila belum ada. */
    public static double beratTerakhir(Context c) {
        JSONArray a = getArray(c, KEY_LOG_BERAT);
        if (a.length() == 0) return 60;
        return a.optJSONObject(a.length() - 1).optDouble("kg", 60);
    }
}
