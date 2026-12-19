package io.github.mirkopp40.poddeckel;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

// Läuft, sobald Android die neue Version über die alte installiert hat.
public class ReplacedReceiver extends BroadcastReceiver {

    static final int NOTE_ID = 42;

    @Override
    public void onReceive(Context context, Intent intent) {
        Intent open = new Intent(context, MainActivity.class);
        open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

        // Hinweis zum Antippen, falls das Handy den automatischen Start blockiert.
        // Die App schließt ihn selbst, sobald sie wieder offen ist.
        try {
            NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            nm.createNotificationChannel(new NotificationChannel("upd", context.getString(R.string.channel_updates), NotificationManager.IMPORTANCE_HIGH));
            PendingIntent pi = PendingIntent.getActivity(context, 0, open,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            Notification n = new Notification.Builder(context, "upd")
                    .setSmallIcon(android.R.drawable.stat_sys_download_done)
                    .setContentTitle(context.getString(R.string.updated_title))
                    .setContentText(context.getString(R.string.updated_text))
                    .setContentIntent(pi)
                    .setAutoCancel(true)
                    .build();
            nm.notify(NOTE_ID, n);
        } catch (Exception e) {
            // ohne Erlaubnis für Mitteilungen einfach weiter
        }

        try {
            context.startActivity(open);
        } catch (Exception e) {
            // Android erlaubt den Start aus dem Hintergrund nicht überall
        }
    }
}
