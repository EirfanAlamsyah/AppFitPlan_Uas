package id.ac.umko.jadwalolahraga;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class ReminderReceiver extends BroadcastReceiver {
    public static final String ACTION_REMIND = "id.ac.umko.jadwalolahraga.REMIND";

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if (Intent.ACTION_BOOT_COMPLETED.equals(action)) {
            ReminderHelper.rescheduleAll(context); // alarm hilang setelah reboot
            return;
        }
        String nama = intent.getStringExtra("nama");
        String hari = intent.getStringExtra("hari");
        String jam = intent.getStringExtra("jam");
        int id = intent.getIntExtra("id", 0);
        ReminderHelper.showNotification(context, id,
                "Waktunya olahraga: " + nama,
                hari + " • " + jam + " — ayo mulai, konsisten itu kunci!");
    }
}
