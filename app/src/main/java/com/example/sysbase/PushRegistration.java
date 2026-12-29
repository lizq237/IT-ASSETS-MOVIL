package com.example.sysbase;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.google.firebase.FirebaseApp;
import com.google.firebase.messaging.FirebaseMessaging;

import java.util.Map;
import java.util.HashMap;
import java.util.UUID;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

final class PushRegistration {

    private PushRegistration() {}

    static String installationId(Context context) {
        SharedPreferences local = context.getSharedPreferences(
                "Installation", Context.MODE_PRIVATE
        );

        String id = local.getString("id", null);

        if (id == null) {
            id = UUID.randomUUID().toString();
            local.edit().putString("id", id).apply();
        }

        return id;
    }

    static boolean configured(Context context) {
        return !FirebaseApp.getApps(context).isEmpty();
    }

    static void sync(Context context) {
        Context app = context.getApplicationContext();

        if (!configured(app)) return;

        String session = bearer(app);

        if (session.isEmpty()) return;

        FirebaseMessaging.getInstance().getToken()
                .addOnSuccessListener(token -> {
                    if (session.equals(bearer(app))) {
                        register(app, token);
                    }
                })
                .addOnFailureListener(e ->
                        Log.w("SysBase", "No se pudo obtener el destino FCM.")
                );
    }

    private static String bearer(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(
                "UserSession", Context.MODE_PRIVATE
        );

        if (!"responsable".equals(prefs.getString("USER_ROLE", ""))) {
            return "";
        }

        return prefs.getString("TOKEN", "");
    }

    static void register(Context context, String token) {
        String session = bearer(context);

        if (session.isEmpty() || token == null || token.isEmpty()) {
            return;
        }

        Map<String, String> data = new HashMap<>();
        data.put("token", token);
        data.put("platform", "android");

        RetrofitClient.getApiService()
                .registerDevice("Bearer " + session, data)
                .enqueue(new Callback<Void>() {

                    @Override
                    public void onResponse(
                            Call<Void> call,
                            Response<Void> response
                    ) {
                        if (!response.isSuccessful()) {
                            Log.w("SysBase",
                                    "No se registró el dispositivo. HTTP "
                                            + response.code());
                        }
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        Log.w("SysBase",
                                "Registro pendiente. Se reintentará al volver al inicio.");
                    }
                });
    }
}
