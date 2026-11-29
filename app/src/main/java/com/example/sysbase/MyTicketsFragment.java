package com.example.sysbase;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MyTicketsFragment extends Fragment {

    private RecyclerView rvMyTickets;
    private ProgressBar progressBar;
    private TextView tvEmptyState;
    private TicketAdapter adapter;
    private final List<TicketItem> ticketList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_my_tickets, container, false);

        rvMyTickets = view.findViewById(R.id.rvMyTickets);
        progressBar = view.findViewById(R.id.progressBarTickets);
        tvEmptyState = view.findViewById(R.id.tvEmptyTickets);

        rvMyTickets.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new TicketAdapter(ticketList, ticket -> {
            Intent intent = new Intent(requireContext(), TicketDetailActivity.class);
            intent.putExtra("TICKET_DATA", ticket);
            startActivity(intent);
        });
        rvMyTickets.setAdapter(adapter);

        cargarMisReportes();
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        cargarMisReportes();
    }

    private void cargarMisReportes() {
        if (!isAdded()) return;

        String token = requireContext()
                .getSharedPreferences("UserSession", Context.MODE_PRIVATE)
                .getString("TOKEN", "");

        if (token.isEmpty()) {
            tvEmptyState.setText("Inicia sesión para consultar tus reportes.");
            tvEmptyState.setVisibility(View.VISIBLE);
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        tvEmptyState.setVisibility(View.GONE);

        RetrofitClient.getApiService().getEmployeeTickets("Bearer " + token)
                .enqueue(new Callback<List<TicketItem>>() {
                    @Override
                    public void onResponse(Call<List<TicketItem>> call, Response<List<TicketItem>> response) {
                        if (!isAdded()) return;
                        progressBar.setVisibility(View.GONE);

                        if (!response.isSuccessful() || response.body() == null) {
                            String msg = response.code() == 401
                                    ? "Tu sesión expiró. Inicia sesión nuevamente."
                                    : "No se pudieron cargar tus reportes (" + response.code() + ").";
                            tvEmptyState.setText(msg);
                            tvEmptyState.setVisibility(View.VISIBLE);
                            return;
                        }

                        ticketList.clear();
                        ticketList.addAll(response.body());
                        adapter.notifyDataSetChanged();

                        if (ticketList.isEmpty()) {
                            tvEmptyState.setText("Aún no tienes reportes registrados.");
                            tvEmptyState.setVisibility(View.VISIBLE);
                        } else {
                            tvEmptyState.setVisibility(View.GONE);
                        }
                    }

                    @Override
                    public void onFailure(Call<List<TicketItem>> call, Throwable t) {
                        if (!isAdded()) return;
                        progressBar.setVisibility(View.GONE);
                        tvEmptyState.setText("Error de red al cargar tus reportes.");
                        tvEmptyState.setVisibility(View.VISIBLE);
                        Toast.makeText(requireContext(),
                                "No se pudo conectar con el servidor.", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}