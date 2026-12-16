package id.ac.umko.jadwalolahraga;

import android.app.Application;

import androidx.appcompat.app.AppCompatDelegate;

/** Menerapkan pilihan tampilan (Terang / Gelap) yang tersimpan saat aplikasi dibuka. */
public class App extends Application {
    public static final String KEY_TEMA = "tema"; // 1 = terang (bawaan), 2 = gelap

    @Override
    public void onCreate() {
        super.onCreate();
        AppCompatDelegate.setDefaultNightMode(modeUntuk(Store.sp(this).getInt(KEY_TEMA, 1)));
    }

    public static int modeUntuk(int tema) {
        return tema == 2 ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO;
    }
}
