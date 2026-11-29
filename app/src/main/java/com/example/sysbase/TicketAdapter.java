package com.example.sysbase;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TicketAdapter extends RecyclerView.Adapter<TicketAdapter.TicketViewHolder> {

    public interface OnTicketClickListener {
        void onTicketClick(TicketItem ticket);
    }

    private final List<TicketItem> tickets;
    private final OnTicketClickListener listener;

    public TicketAdapter(List<TicketItem> tickets, OnTicketClickListener listener) {
        this.tickets = tickets;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TicketViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_ticket, parent, false);
        return new TicketViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull TicketViewHolder holder, int position) {
        TicketItem ticket = tickets.get(position);
        holder.tvTitle.setText(ticket.getTitle());
        holder.tvStatus.setText(ticket.getStatusLabel());
        holder.tvPriority.setText("Prioridad: " + ticket.getPriority());
        holder.tvDate.setText(ticket.getCreatedAt());

        String status = ticket.getStatus().toLowerCase();
        if (status.equals("resuelto") || status.equals("cerrado")) {
            holder.tvStatus.setTextColor(Color.parseColor("#1B5E20"));
        } else if (status.equals("en_proceso") || status.equals("en proceso")) {
            holder.tvStatus.setTextColor(Color.parseColor("#E65100"));
        } else {
            holder.tvStatus.setTextColor(Color.parseColor("#0D47A1"));
        }

        holder.itemView.setOnClickListener(v -> listener.onTicketClick(ticket));
    }

    @Override
    public int getItemCount() {
        return tickets.size();
    }

    static class TicketViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvStatus, tvPriority, tvDate;

        TicketViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTicketTitle);
            tvStatus = itemView.findViewById(R.id.tvTicketStatus);
            tvPriority = itemView.findViewById(R.id.tvTicketPriority);
            tvDate = itemView.findViewById(R.id.tvTicketDate);
        }
    }
}