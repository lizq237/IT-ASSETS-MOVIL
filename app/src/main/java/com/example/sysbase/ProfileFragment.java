package com.example.sysbase;

import android.content.Context;
import android.widget.Toast;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class ProfileFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        TextView tvUserName = view.findViewById(R.id.tvUserName);
        Button btnLogout = view.findViewById(R.id.btnLogout);

        // Cargar nombre del usuario
        SharedPreferences prefs = requireActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        String userName = prefs.getString("USER_NAME", "Usuario");
        tvUserName.setText("¡Hola, " + userName + "!");

        btnLogout.setOnClickListener(v -> {
            String token = Session.token(requireContext());
            if (token.isEmpty()) {
                Session.end(requireActivity(), null);
                return;
            }
            androidx.fragment.app.FragmentActivity host = requireActivity();
            btnLogout.setEnabled(false);
            // Al revocar la sesión, PostgreSQL desvincula su registro FCM en cascada.
            RetrofitClient.getApiService().logout("Bearer " + token).enqueue(new Callback<Void>() {
                @Override public void onResponse(Call<Void> call, Response<Void> response) {
                    if (!token.equals(Session.token(host))) return;
                    if (response.isSuccessful() || response.code() == 401) {
                        Session.end(host, null);
                    } else {
                        retry();
                    }
                }

                @Override public void onFailure(Call<Void> call, Throwable t) { retry(); }

                private void retry() {
                    if (!isAdded()) return;
                    btnLogout.setEnabled(true);
                    Toast.makeText(host, "No se pudo cerrar la sesión. Revisa la red y reintenta.",
                            Toast.LENGTH_LONG).show();
                }
            });
        });
        return view;
    }
}
