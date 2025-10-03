package com.alica.medicationreminderapp;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import java.util.Calendar;

public class AlarmReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {

        // 1️⃣ Bildirime tıklanınca MainActivity aç
        Intent activityIntent = new Intent(context, MainActivity.class);
        PendingIntent contentIntent = PendingIntent.getActivity(
                context, 0, activityIntent, PendingIntent.FLAG_IMMUTABLE
        );

        // 2️⃣ Bildirim kanalını oluştur (benzersiz ID kullan)
        NotificationManager notificationManager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        String channelId = "medicine_channel_v8_" + System.currentTimeMillis();
        String channelName = "İlaç Hatırlatıcı";

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    channelId,
                    channelName,
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.enableVibration(true);
            notificationManager.createNotificationChannel(channel);
        }

        // 3️⃣ Bildirimi oluştur, fullscreen intent ile tam ekran aç
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, channelId)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("İlaç Zamanı")
                .setContentText("Şimdi ilacını almayı unutma!")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(contentIntent)
                .setFullScreenIntent(contentIntent, true)
                .setAutoCancel(true);

        notificationManager.notify(1, builder.build());

        // 4️⃣ Telefon sessizde değilse alarm sesi çal
        try {
            Uri alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
            if (alarmUri == null) {
                alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
            }
            Ringtone ringtone = RingtoneManager.getRingtone(context, alarmUri);
            ringtone.play();
        } catch (Exception e) {
            e.printStackTrace();
        }

        // 5️⃣ Sonraki alarmı 3 gün sonrası için tekrar kur
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent nextIntent = new Intent(context, AlarmReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context, 0, nextIntent, PendingIntent.FLAG_IMMUTABLE
        );

        Calendar nextAlarm = Calendar.getInstance();
        nextAlarm.add(Calendar.DAY_OF_YEAR, 3); // 3 gün sonrası

        try {
            if (alarmManager != null) {
                alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        nextAlarm.getTimeInMillis(),
                        pendingIntent
                );
            }
        } catch (SecurityException e) {
            e.printStackTrace();
            // Android 12+ cihazlarda kullanıcıyı izin ekranına yönlendirebilirsin
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Intent settingsIntent = new Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                settingsIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(settingsIntent);
            }
        }
    }
}
