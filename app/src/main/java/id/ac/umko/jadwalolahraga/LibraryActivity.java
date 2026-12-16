package id.ac.umko.jadwalolahraga;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.graphics.Typeface;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

/** Workout library: daftar gerakan, teknik, dan tautan video tutorial. */
public class LibraryActivity extends BaseActivity {
    private Spinner spKategori;
    private EditText etCari;
    private LinearLayout list;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("Panduan Gerakan");

        LinearLayout root = Ui.root(this);
        LinearLayout atas = Ui.row(this);
        atas.setPadding(0, 0, 0, Ui.dp(this, 8));
        Ui.addW(this, atas, atalan("⏱", "Timer", TimerActivity.class));
        Ui.addW(this, atas, atalan("📍", "Pelacak GPS", TrackerActivity.class));
        root.addView(atas);
        etCari = Ui.edit(this, "Cari gerakan...", InputType.TYPE_CLASS_TEXT);
        spKategori = new Spinner(this);
        spKategori.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, ProgramData.KATEGORI));
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);

        root.addView(etCari);
        root.addView(spKategori);
        root.addView(list);
        setContentView(Ui.screen(this, "Latihan", root, 2));

        Ui.onSelect(spKategori, this::render);
        etCari.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable e) { render(); }
        });
        render();
    }

    private LinearLayout atalan(String emoji, String label, Class<?> target) {
        LinearLayout t = Ui.card(this);
        t.setGravity(android.view.Gravity.CENTER);
        t.addView(Ui.text(this, emoji, 26, Ui.TEXT));
        t.addView(Ui.text(this, label, 14, Ui.TEXT));
        t.setOnClickListener(v -> startActivity(new Intent(this, target)));
        return t;
    }

    private void render() {
        list.removeAllViews();
        String kat = (String) spKategori.getSelectedItem();
        String q = etCari.getText().toString().trim().toLowerCase();
        int count = 0;
        for (String[] g : ProgramData.LATIHAN) {
            if (!"Semua".equals(kat) && !g[1].equals(kat)) continue;
            if (!q.isEmpty() && !g[0].toLowerCase().contains(q)) continue;
            count++;
            LinearLayout card = Ui.card(this);
            TextView nama = Ui.text(this, g[0], 16, Ui.TEXT);
            nama.setTypeface(null, Typeface.BOLD);
            card.addView(nama);
            card.addView(Ui.text(this, g[1] + " • " + g[2], 13, Ui.PRIMARY));
            card.addView(Ui.text(this, "Fokus: " + g[3], 13, Ui.MUTED));
            card.setOnClickListener((View v) -> detail(g));
            list.addView(card);
        }
        if (count == 0) list.addView(Ui.text(this, "Gerakan tidak ditemukan.", 14, Ui.MUTED));
    }

    private void detail(String[] g) {
        new AlertDialog.Builder(this)
                .setTitle(g[0])
                .setMessage(g[1] + " • " + g[2] + "\nFokus: " + g[3] + "\n\nTeknik:\n" + g[4])
                .setPositiveButton("Tonton Video", (d, w) -> {
                    Uri u = Uri.parse("https://www.youtube.com/results?search_query="
                            + Uri.encode(g[0] + " teknik tutorial"));
                    try { startActivity(new Intent(Intent.ACTION_VIEW, u)); }
                    catch (Exception e) { Ui.toast(this, "Tidak ada aplikasi untuk membuka tautan"); }
                })
                .setNegativeButton("Tutup", null)
                .show();
    }
}