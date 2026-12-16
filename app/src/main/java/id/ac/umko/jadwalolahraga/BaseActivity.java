package id.ac.umko.jadwalolahraga;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

/** Activity dasar agar seluruh halaman memakai perilaku dan navigasi yang konsisten. */
public abstract class BaseActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Muat warna sesuai mode terang/gelap yang aktif sebelum UI dibangun.
        Ui.init(this);
    }
}
