package id.ac.umko.jadwalolahraga;

import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.text.InputType;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

/** Rest timer (jeda antarset) dan interval timer (kerja/istirahat x ronde). */
public class TimerActivity extends BaseActivity {

    private TextView tvRest, tvPhase, tvInterval;
    private EditText etRestCustom, etWork, etRest, etRounds;
    private Button btnRestToggle, btnIntervalToggle;

    private CountDownTimer restTimer, intervalTimer;
    private long restLeft = 60000, restTotal = 60000;
    private boolean restRunning = false;

    private boolean intervalRunning = false, working = true;
    private int round = 1, rounds = 8, workSec = 40, restSec = 20;

    private ToneGenerator tone;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("Timer Latihan");
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        try { tone = new ToneGenerator(AudioManager.STREAM_ALARM, 100); } catch (Exception ignored) {}

        LinearLayout root = Ui.root(this);

        // ===== Rest timer =====
        root.addView(Ui.heading(this, "Rest Timer (jeda antarset)"));
        LinearLayout cardRest = Ui.card(this);
        tvRest = Ui.text(this, fmt(restLeft), 48, Ui.TEXT);
        tvRest.setGravity(android.view.Gravity.CENTER);
        cardRest.addView(tvRest);

        LinearLayout presets = Ui.row(this);
        for (int s : new int[]{30, 60, 90, 120}) {
            Button b = Ui.button(this, s + " dtk", Ui.MUTED);
            b.setOnClickListener(v -> setRest(s * 1000L));
            Ui.addW(this, presets, b);
        }
        cardRest.addView(presets);

        LinearLayout custom = Ui.row(this);
        etRestCustom = Ui.edit(this, "Detik (custom)", InputType.TYPE_CLASS_NUMBER);
        Button btnSet = Ui.button(this, "Atur", Ui.MUTED);
        btnSet.setOnClickListener(v -> {
            int s = (int) Ui.num(etRestCustom);
            if (s > 0) setRest(s * 1000L); else Ui.toast(this, "Isi detik > 0");
        });
        Ui.addW(this, custom, etRestCustom);
        Ui.addW(this, custom, btnSet);
        cardRest.addView(custom);

        btnRestToggle = Ui.button(this, "Mulai", Ui.PRIMARY);
        btnRestToggle.setOnClickListener(v -> toggleRest());
        cardRest.addView(btnRestToggle);
        root.addView(cardRest);

        // ===== Interval timer =====
        root.addView(Ui.heading(this, "Interval Timer (HIIT/Tabata)"));
        LinearLayout cardInt = Ui.card(this);
        tvPhase = Ui.text(this, "Siap", 20, Ui.PRIMARY);
        tvPhase.setGravity(android.view.Gravity.CENTER);
        tvInterval = Ui.text(this, "00:00", 48, Ui.TEXT);
        tvInterval.setGravity(android.view.Gravity.CENTER);
        cardInt.addView(tvPhase);
        cardInt.addView(tvInterval);

        LinearLayout fields = Ui.row(this);
        etWork = Ui.edit(this, "Kerja (dtk)", InputType.TYPE_CLASS_NUMBER);
        etRest = Ui.edit(this, "Istirahat (dtk)", InputType.TYPE_CLASS_NUMBER);
        etRounds = Ui.edit(this, "Ronde", InputType.TYPE_CLASS_NUMBER);
        etWork.setText("40"); etRest.setText("20"); etRounds.setText("8");
        Ui.addW(this, fields, etWork);
        Ui.addW(this, fields, etRest);
        Ui.addW(this, fields, etRounds);
        cardInt.addView(fields);

        btnIntervalToggle = Ui.button(this, "Mulai Interval", Ui.SUCCESS);
        btnIntervalToggle.setOnClickListener(v -> toggleInterval());
        cardInt.addView(btnIntervalToggle);
        root.addView(cardInt);

        setContentView(Ui.screen(this, "Timer Latihan", root, -1));
    }

    private String fmt(long ms) {
        long s = (ms + 999) / 1000;
        return String.format(Locale.US, "%02d:%02d", s / 60, s % 60);
    }

    // ---------- Rest ----------
    private void setRest(long ms) {
        cancelRest();
        restTotal = restLeft = ms;
        tvRest.setText(fmt(ms));
        btnRestToggle.setText("Mulai");
    }

    private void cancelRest() {
        if (restTimer != null) restTimer.cancel();
        restRunning = false;
    }

    private void toggleRest() {
        if (restRunning) {
            cancelRest();
            btnRestToggle.setText("Lanjut");
            return;
        }
        if (restLeft <= 0) restLeft = restTotal;
        restRunning = true;
        btnRestToggle.setText("Jeda");
        restTimer = new CountDownTimer(restLeft, 200) {
            @Override public void onTick(long l) { restLeft = l; tvRest.setText(fmt(l)); }
            @Override public void onFinish() {
                restLeft = 0; restRunning = false;
                tvRest.setText("00:00");
                btnRestToggle.setText("Ulangi");
                alert();
            }
        }.start();
    }

    // ---------- Interval ----------
    private void toggleInterval() {
        if (intervalRunning) { stopInterval(); return; }
        workSec = (int) Ui.num(etWork);
        restSec = (int) Ui.num(etRest);
        rounds = (int) Ui.num(etRounds);
        if (workSec <= 0 || rounds <= 0 || restSec < 0) {
            Ui.toast(this, "Isi kerja > 0, istirahat ≥ 0, ronde > 0");
            return;
        }
        round = 1; working = true; intervalRunning = true;
        btnIntervalToggle.setText("Berhenti");
        runPhase();
    }

    private void stopInterval() {
        if (intervalTimer != null) intervalTimer.cancel();
        intervalRunning = false;
        tvPhase.setText("Siap");
        tvInterval.setText("00:00");
        btnIntervalToggle.setText("Mulai Interval");
    }

    private void runPhase() {
        if (round > rounds) {
            tvPhase.setText("SELESAI! Kerja bagus");
            tvInterval.setText("00:00");
            intervalRunning = false;
            btnIntervalToggle.setText("Mulai Interval");
            alert();
            return;
        }
        long dur = (working ? workSec : restSec) * 1000L;
        if (dur == 0) { advance(); return; }
        tvPhase.setText((working ? "KERJA" : "ISTIRAHAT") + " • Ronde " + round + "/" + rounds);
        tvPhase.setTextColor(working ? Ui.SUCCESS : Ui.PRIMARY);
        alert();
        intervalTimer = new CountDownTimer(dur, 200) {
            @Override public void onTick(long l) { tvInterval.setText(fmt(l)); }
            @Override public void onFinish() { advance(); }
        }.start();
    }

    private void advance() {
        if (working) {
            if (round >= rounds || restSec == 0) round++;   // selesai, atau lewati istirahat
            else working = false;
        } else {
            working = true;
            round++;
        }
        runPhase();
    }

    @SuppressWarnings("deprecation")
    private void alert() {
        if (tone != null) tone.startTone(ToneGenerator.TONE_PROP_BEEP, 300);
        Vibrator v = (Vibrator) getSystemService(VIBRATOR_SERVICE);
        if (v != null && v.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= 26) v.vibrate(VibrationEffect.createOneShot(300, VibrationEffect.DEFAULT_AMPLITUDE));
            else v.vibrate(300);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (restTimer != null) restTimer.cancel();
        if (intervalTimer != null) intervalTimer.cancel();
        if (tone != null) tone.release();
    }
}