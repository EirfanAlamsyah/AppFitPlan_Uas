package id.ac.umko.jadwalolahraga;

import android.Manifest;
import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Calendar;

public final class ReminderHelper {
    public static final String CHANNEL_ID = "pengingat_latihan";

    private ReminderHelper() {}

    public static void ensureChannel(Context c) {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(
                    CHANNEL_ID, "Pengingat Latihan", NotificationManager.IMPORTANCE_HIGH);
            ch.setDescription("Notifikasi jadwal olahraga");
            NotificationManager nm = c.getSystemService(NotificationManager.class);
            if (nm != null) nm.createNotificationChannel(ch);
        }
    }

    private static int dayOfWeek(String hari) {
        switch (hari) {
            case "Senin": return Calendar.MONDAY;
            case "Selasa": return Calendar.TUESDAY;
            case "Rabu": return Calendar.WEDNESDAY;
            case "Kamis": return Calendar.THURSDAY;
            case "Jumat": return Calendar.FRIDAY;
            case "Sabtu": return Calendar.SATURDAY;
            default: return Calendar.SUNDAY;
        }
    }

    private static long nextTrigger(String hari, String jam) {
        int h = 6, m = 0;
        try {
            String[] p = jam.split(":");
            h = Integer.parseInt(p[0].trim());
            m = Integer.parseInt(p[1].trim());
        } catch (Exception ignored) {}
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_WEEK, dayOfWeek(hari));
        cal.set(Calendar.HOUR_OF_DAY, h);
        cal.set(Calendar.MINUTE, m);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        if (cal.getTimeInMillis() <= System.currentTimeMillis()) cal.add(Calendar.DAY_OF_YEAR, 7);
        return cal.getTimeInMillis();
    }

    private static PendingIntent alarmIntent(Context c, int id, String nama, String hari, String jam, int flags) {
        Intent i = new Intent(c, ReminderReceiver.class);
        i.setAction(ReminderReceiver.ACTION_REMIND);
        i.putExtra("id", id);
        i.putExtra("nama", nama);
        i.putExtra("hari", hari);
        i.putExtra("jam", jam);
        return PendingIntent.getBroadcast(c, id, i, flags | PendingIntent.FLAG_IMMUTABLE);
    }

    /** Jadwalkan pengingat mingguan (inexact, tidak butuh izin alarm eksak). */
    public static void schedule(Context c, int id, String nama, String hari, String jam) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        PendingIntent pi = alarmIntent(c, id, nama, hari, jam, PendingIntent.FLAG_UPDATE_CURRENT);
        am.setInexactRepeating(AlarmManager.RTC_WAKEUP, nextTrigger(hari, jam),
                AlarmManager.INTERVAL_DAY * 7, pi);
    }

    public static void cancel(Context c, int id) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        PendingIntent pi = alarmIntent(c, id, "", "", "", PendingIntent.FLAG_NO_CREATE);
        if (pi != null) { am.cancel(pi); pi.cancel(); }
    }

    public static void rescheduleAll(Context c) {
        JSONArray a = Store.getArray(c, Store.KEY_JADWAL);
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.optJSONObject(i);
            if (o != null && o.optBoolean("remind", false)) {
                schedule(c, o.optInt("id"), o.optString("nama"), o.optString("hari"), o.optString("jam"));
            }
        }
    }

    /** Menampilkan notifikasi pengingat latihan. */
    public static void showNotification(Context c, int id, String title, String text) {
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(c,
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return;
        ensureChannel(c);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
        PendingIntent open = PendingIntent.getActivity(c, id, new Intent(c, MainActivity.class), flags);
        PendingIntent timer = PendingIntent.getActivity(c, ("timer" + id).hashCode(),
                new Intent(c, TimerActivity.class), flags);

        NotificationCompat.Builder b = new NotificationCompat.Builder(c, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(text))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(open)
                .addAction(android.R.drawable.ic_media_play, "Mulai Timer", timer);
        NotificationManagerCompat.from(c).notify(id, b.build());
    }
}
