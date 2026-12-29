package com.example.sysbase;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TicketDetailActivity extends AppCompatActivity {
    private String ticketId;
    private TextView title, status, description, empty, notice;
    private RecyclerView thread;
    private EditText draft;
    private Button send;
    private final List<CommentItem> comments = new ArrayList<>();
    private CommentAdapter adapter;
    private Call<TicketItem> loading;
    private Call<CommentResponse> sending;
    private boolean loaded;

    private final BroadcastReceiver updates = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            if (ticketId.equals(SysBaseMessagingService.ticketId(intent))) refresh();
        }
    };

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        ticketId = SysBaseMessagingService.ticketId(getIntent());
        if (ticketId == null) {
            finish();
            return;
        }
        setContentView(R.layout.activity_ticket_detail);
        View root = findViewById(R.id.ticketRoot);
        int padding = root.getPaddingLeft();
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets edges = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(padding + edges.left, padding + edges.top, padding + edges.right, padding + edges.bottom);
            return insets;
        });
        title = findViewById(R.id.tvDetailTitle);
        status = findViewById(R.id.tvDetailStatus);
        description = findViewById(R.id.tvDetailDescription);
        empty = findViewById(R.id.tvEmptyComments);
        thread = findViewById(R.id.rvComments);
        draft = findViewById(R.id.etCommentMessage);
        send = findViewById(R.id.btnSendComment);
        notice = findViewById(R.id.ticketNotice);
        adapter = new CommentAdapter(comments);
        thread.setLayoutManager(new LinearLayoutManager(this));
        thread.setAdapter(adapter);
        notice.setOnClickListener(v -> refresh());
        send.setOnClickListener(v -> submit());
        findViewById(R.id.backToTickets).setOnClickListener(v -> finish());
        send.setEnabled(false);
    }

    @Override protected void onStart() {
        super.onStart();
        if (ticketId == null) return;
        ContextCompat.registerReceiver(this, updates, new IntentFilter(SysBaseMessagingService.CHANGED),
                ContextCompat.RECEIVER_NOT_EXPORTED);
        refresh();
    }

    @Override protected void onStop() {
        if (ticketId != null) unregisterReceiver(updates);
        super.onStop();
    }

    private boolean denied(int code) {
        if (code == 401) {
            Session.end(this, ticketId);
            return true;
        }
        if (code == 403 || code == 404) {
            Toast.makeText(this, "Reporte no disponible para tu cuenta.", Toast.LENGTH_LONG).show();
            finish();
            return true;
        }
        return false;
    }

    private void refresh() {
        if (loading != null) loading.cancel();
        String token = Session.token(this);
        if (token.isEmpty()) {
            Session.end(this, ticketId);
            return;
        }
        if (!loaded) showNotice("Consultando reporte…");
        loading = RetrofitClient.getApiService().getTicket("Bearer " + token, ticketId);
        loading.enqueue(new Callback<TicketItem>() {
            @Override public void onResponse(Call<TicketItem> call, Response<TicketItem> res) {
                if (loading != call || isFinishing() || isDestroyed() || denied(res.code())) return;
                if (!res.isSuccessful() || res.body() == null || !ticketId.equals(res.body().getId())) {
                    showNotice("No se pudo actualizar. Toca para reintentar.");
                    return;
                }
                render(res.body());
            }

            @Override public void onFailure(Call<TicketItem> call, Throwable error) {
                if (loading == call && !isFinishing() && !isDestroyed()) {
                    showNotice("Sin conexión. Toca para volver a consultar.");
                }
            }
        });
    }

    private void showNotice(String text) {
        notice.setText(text);
        notice.setVisibility(View.VISIBLE);
    }

    private void render(TicketItem ticket) {
        loaded = true;
        notice.setVisibility(View.GONE);
        title.setText(ticket.getTitle());
        status.setText("Estado · " + ticket.getStatusLabel());
        description.setText(ticket.getDescription());
        comments.clear();
        comments.addAll(ticket.getComments());
        adapter.notifyDataSetChanged();
        empty.setVisibility(comments.isEmpty() ? View.VISIBLE : View.GONE);
        if (!comments.isEmpty()) thread.scrollToPosition(comments.size() - 1);
        send.setEnabled(sending == null);
    }

    private void submit() {
        String text = draft.getText().toString().trim();
        if (text.isEmpty() || text.length() > 1000) {
            draft.setError("Escribe entre 1 y 1000 caracteres.");
            return;
        }
        if (!loaded || sending != null) return;
        send.setEnabled(false);
        draft.setEnabled(false);
        sending = RetrofitClient.getApiService().addTicketComment(
                "Bearer " + Session.token(this), ticketId, new CommentRequest(text));
        sending.enqueue(new Callback<CommentResponse>() {
            @Override public void onResponse(Call<CommentResponse> call, Response<CommentResponse> res) {
                if (sending != call || isFinishing() || isDestroyed() || denied(res.code())) return;
                done();
                if (!res.isSuccessful()) {
                    showNotice("No se pudo enviar la respuesta. Revisa el texto e intenta de nuevo.");
                    return;
                }
                draft.setText("");
                refresh();
            }

            @Override public void onFailure(Call<CommentResponse> call, Throwable error) {
                if (sending == call && !isFinishing() && !isDestroyed()) {
                    done();
                    showNotice("Envío sin confirmar. Toca aquí para revisar el hilo.");
                }
            }

            private void done() {
                sending = null;
                draft.setEnabled(true);
                send.setEnabled(true);
            }
        });
    }

    @Override protected void onDestroy() {
        if (loading != null) loading.cancel();
        if (sending != null) sending.cancel();
        loading = null;
        sending = null;
        super.onDestroy();
    }
}
