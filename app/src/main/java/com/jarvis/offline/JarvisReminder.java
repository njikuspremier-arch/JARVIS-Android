package com.jarvis.offline;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Local one-shot reminders; no cloud or account needed. */
public final class JarvisReminder {
    private JarvisReminder() {}

    public static boolean scheduleFromFrench(Context context, String sentence) {
        if (sentence == null) return false;
        String s = sentence.toLowerCase(Locale.FRENCH).replace("rappelle-moi", "rappelle moi");
        Matcher m = Pattern.compile("rappelle\\s+moi\\s+(.+?)\\s+dans\\s+(\\d+)\\s*(secondes?|secs?|minutes?|mins?|heures?|h)", Pattern.CASE_INSENSITIVE).matcher(s);
        if (!m.find()) return false;
        String task = m.group(1).trim();
        long amount;
        try { amount = Long.parseLong(m.group(2)); } catch (Exception e) { return false; }
        String unit = m.group(3).toLowerCase(Locale.ROOT);
        long millis = amount * (unit.startsWith("h") ? 3600000L : unit.startsWith("min") ? 60000L : 1000L);
        if (task.isEmpty() || amount < 1 || millis > 30L * 24 * 3600000) return false;
        long at = System.currentTimeMillis() + millis;
        int id = (int)(at & 0x7fffffff);
        Intent intent = new Intent(context, ReminderReceiver.class).putExtra("text", task).putExtra("id", id);
        PendingIntent pi = PendingIntent.getBroadcast(context, id, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        AlarmManager alarm = (AlarmManager)context.getSystemService(Context.ALARM_SERVICE);
        if (alarm == null) return false;
        if (Build.VERSION.SDK_INT >= 23) alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
        else alarm.set(AlarmManager.RTC_WAKEUP, at, pi);
        return true;
    }
}
