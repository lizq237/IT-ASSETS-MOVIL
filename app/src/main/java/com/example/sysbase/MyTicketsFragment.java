package com.example.sysbase;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MyTicketsFragment extends Fragment {
    private final List<TicketItem> tickets = new ArrayList<>();
    private TicketAdapter adapter;
    private TextView hint;
    private ProgressBar progress;
    private Call<List<TicketItem>> loading;

    @Override public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup parent, Bundle state) {
        View view = inflater.inflate(R.layout.fragment_my_tickets, parent, false);
        RecyclerView list = view.findViewById(R.id.rvMyTickets);
        progress = view.findViewById(R.id.progressBarTickets);
        hint = view.findViewById(R.id.tvEmptyTickets);
        hint.setOnClickListener(v -> load());
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new TicketAdapter(tickets, ticket -> startActivity(
                new Intent(requireContext(), TicketDetailActivity.class)
                        .putExtra(SysBaseMessagingService.TICKET_ID, ticket.getId())));
        list.setAdapter(adapter);
        return view;
    }

    @Override public void onResume() {
        super.onResume();
        load();
    }

    private void load() {
        if (loading != null) loading.cancel();
        String token = Session.token(requireContext());
        if (token.isEmpty()) {
            Session.end(requireActivity(), null);
            return;
        }
        tickets.clear();
        adapter.notifyDataSetChanged();
        progress.setVisibility(View.VISIBLE);
        hint.setVisibility(View.GONE);
        loading = RetrofitClient.getApiService().getEmployeeTickets("Bearer " + token);
        loading.enqueue(new Callback<List<TicketItem>>() {
            @Override public void onResponse(Call<List<TicketItem>> call, Response<List<TicketItem>> res) {
                if (call != loading || !isAdded() || !isResumed()) return;
                progress.setVisibility(View.GONE);
                if (res.code() == 401) {
                    Session.end(requireActivity(), null);
                } else if (res.isSuccessful() && res.body() != null) {
                    tickets.addAll(res.body());
                    adapter.notifyDataSetChanged();
                    if (tickets.isEmpty()) showHint("Aún no tienes reportes registrados.");
                } else {
                    showHint("No se pudieron consultar los reportes. Toca para reintentar.");
                }
            }

            @Override public void onFailure(Call<List<TicketItem>> call, Throwable error) {
                if (call == loading && isAdded()) showHint("Sin conexión. Toca para reintentar.");
            }
        });
    }

    private void showHint(String text) {
        progress.setVisibility(View.GONE);
        hint.setText(text);
        hint.setVisibility(View.VISIBLE);
    }

    @Override public void onDestroyView() {
        if (loading != null) loading.cancel();
        loading = null;
        super.onDestroyView();
    }
}
