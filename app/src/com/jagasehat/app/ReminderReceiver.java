package com.jagasehat.app;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public class ReminderReceiver extends BroadcastReceiver {
    public static final String CHANNEL_ID = "jaga_sehat_reminders";

    @Override
    public void onReceive(Context context, Intent intent) {
        String type = intent.getStringExtra("type");
        if (type == null) {
            type = "habit";
        }

        createChannel(context);

        Intent openIntent = new Intent(context, MainActivity.class);
        openIntent.putExtra("open_section", "dashboard");
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                type.hashCode(),
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        String title;
        String body;
        if ("water".equals(type)) {
            title = "Waktunya minum air putih";
            body = "Buka Jaga Sehat dan tandai hidrasi hari ini.";
        } else if ("exercise".equals(type)) {
            title = "Waktunya bergerak";
            body = "Catat olahraga singkatmu dan jaga momentum sehat.";
        } else if ("snack".equals(type)) {
            title = "Camilan sehat dulu";
            body = "Saatnya isi energi dengan camilan yang lebih baik.";
        } else {
            title = "Pengingat sehat";
            body = "Buka Jaga Sehat dan lanjutkan progress hari ini.";
        }

        android.app.Notification.Builder builder;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            builder = new android.app.Notification.Builder(context, CHANNEL_ID);
        } else {
            builder = new android.app.Notification.Builder(context);
        }

        android.app.Notification notification = builder
                .setContentTitle(title)
                .setContentText(body)
                .setSmallIcon(android.R.drawable.ic_popup_reminder)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .build();

        NotificationManager notificationManager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (notificationManager != null) {
            notificationManager.notify(type.hashCode(), notification);
        }
    }

    private void createChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.notification_channel_name),
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            channel.setDescription(context.getString(R.string.notification_channel_description));
            NotificationManager manager =
                    (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }
}
