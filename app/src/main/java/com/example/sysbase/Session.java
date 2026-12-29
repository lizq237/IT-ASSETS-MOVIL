package com.example.sysbase;

import android.app.Activity;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;

final class Session {
    private Session() {}

    static String token(Context context) {
        return context.getSharedPreferences("UserSession", Context.MODE_PRIVATE).getString("TOKEN", "");
    }

    static void end(Activity activity, String pendingTicket) {
        activity.getSharedPreferences("UserSession", Context.MODE_PRIVATE).edit().clear().apply();
        activity.getSystemService(NotificationManager.class).cancelAll();
        Intent login = new Intent(activity, LoginActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        if (pendingTicket != null) login.putExtra(SysBaseMessagingService.TICKET_ID, pendingTicket);
        activity.startActivity(login);
        activity.finish();
    }
}
