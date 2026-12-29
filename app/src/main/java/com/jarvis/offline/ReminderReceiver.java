package com.jarvis.offline;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

/** Displays a reminder when its scheduled time arrives. */
public class ReminderReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        String text = intent == null ? "Rappel JARVIS" : intent.getStringExtra("text");
        if (text == null || text.trim().isEmpty()) text = "Rappel JARVIS";
        NotificationManager nm = (NotificationManager)context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        if (Build.VERSION.SDK_INT >= 26) nm.createNotificationChannel(new NotificationChannel("jarvis_reminders", "Rappels JARVIS", NotificationManager.IMPORTANCE_HIGH));
        Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(context, "jarvis_reminders") : new Notification.Builder(context);
        Notification n = b.setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("JARVIS — Rappel").setContentText(text).setStyle(new Notification.BigTextStyle().bigText(text)).setAutoCancel(true).build();
        nm.notify(intent == null ? (int)System.currentTimeMillis() : intent.getIntExtra("id", (int)System.currentTimeMillis()), n);
    }
}
