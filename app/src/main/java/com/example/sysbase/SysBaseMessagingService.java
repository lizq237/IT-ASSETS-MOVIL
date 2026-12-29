package com.example.sysbase;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

public class SysBaseMessagingService extends FirebaseMessagingService {
    static final String CHANNEL = "tickets_status_channel";
    static final String TICKET_ID = "ticket_id";
    static final String CHANGED = "com.example.sysbase.TICKET_STATUS_UPDATED";

    static void createChannel(Context context) {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(CHANNEL,
                    "Estado de mis reportes", NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Avances y soluciones de los reportes de soporte");
            context.getSystemService(NotificationManager.class).createNotificationChannel(channel);
        }
    }

    static String ticketId(Intent intent) {
        String id = intent == null ? null : intent.getStringExtra(TICKET_ID);
        return id != null && id.matches("[a-fA-F0-9]{24}") ? id : null;
    }

    @Override public void onNewToken(@NonNull String token) {
        PushRegistration.register(this, token);
    }

    @Override public void onMessageReceived(@NonNull RemoteMessage message) {
        String id = message.getData().get(TICKET_ID);
        if (id == null || !id.matches("[a-fA-F0-9]{24}")
                || !"ticket_status_updated".equals(message.getData().get("event_type"))
                || getSharedPreferences("UserSession", MODE_PRIVATE).getString("TOKEN", "").isEmpty()) return;

        // El detalle puede actualizarse aunque el usuario no acepte avisos.
        sendBroadcast(new Intent(CHANGED).setPackage(getPackageName()).putExtra(TICKET_ID, id));
        createChannel(this);
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(this,
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return;
        NotificationManagerCompat manager = NotificationManagerCompat.from(this);
        if (!manager.areNotificationsEnabled()) return;

        Intent open = new Intent(this, LoginActivity.class)
                .setData(Uri.parse("sysbase://ticket/" + id))
                .putExtra(TICKET_ID, id)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent tap = PendingIntent.getActivity(this, 0, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        RemoteMessage.Notification alert = message.getNotification();
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL)
                .setSmallIcon(R.drawable.ic_ticket_status)
                .setColor(ContextCompat.getColor(this, R.color.naranjaSysbase))
                .setContentTitle(alert == null ? "SysBase" : alert.getTitle())
                .setContentText(alert == null ? "Hay novedades en tu reporte." : alert.getBody())
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(tap).setAutoCancel(true);
        manager.notify("ticket-" + id, 0, builder.build());
    }
}
