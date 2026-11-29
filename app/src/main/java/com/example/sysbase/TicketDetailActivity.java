package com.example.sysbase;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TicketDetailActivity extends AppCompatActivity {

    private TicketItem ticket;
    private TextView tvTitle, tvStatus, tvDescription, tvEmptyComments;
    private RecyclerView rvComments;
    private EditText etCommentMessage;
    private Button btnSendComment;
    private CommentAdapter commentAdapter;
    private final List<CommentItem> commentList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ticket_detail);

        tvTitle = findViewById(R.id.tvDetailTitle);
        tvStatus = findViewById(R.id.tvDetailStatus);
        tvDescription = findViewById(R.id.tvDetailDescription);
        tvEmptyComments = findViewById(R.id.tvEmptyComments);
        rvComments = findViewById(R.id.rvComments);
        etCommentMessage = findViewById(R.id.etCommentMessage);
        btnSendComment = findViewById(R.id.btnSendComment);

        rvComments.setLayoutManager(new LinearLayoutManager(this));
        commentAdapter = new CommentAdapter(commentList);
        rvComments.setAdapter(commentAdapter);

        ticket = (TicketItem) getIntent().getSerializableExtra("TICKET_DATA");
        if (ticket == null) {
            Toast.makeText(this, "No se encontró la información del ticket.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        renderTicketData(ticket);
        btnSendComment.setOnClickListener(v -> enviarComentario());
    }

    private void renderTicketData(TicketItem currentTicket) {
        tvTitle.setText(currentTicket.getTitle());
        tvStatus.setText("Estado: " + currentTicket.getStatusLabel());
        tvDescription.setText(currentTicket.getDescription());

        commentList.clear();
        commentList.addAll(currentTicket.getComments());
        commentAdapter.notifyDataSetChanged();

        tvEmptyComments.setVisibility(commentList.isEmpty() ? android.view.View.VISIBLE : android.view.View.GONE);
        if (!commentList.isEmpty()) {
            rvComments.scrollToPosition(commentList.size() - 1);
        }
    }

    private void enviarComentario() {
        String mensaje = etCommentMessage.getText().toString().trim();
        if (mensaje.isEmpty()) {
            etCommentMessage.setError("Escribe una respuesta antes de enviar.");
            etCommentMessage.requestFocus();
            return;
        }
        if (mensaje.length() > 1000) {
            etCommentMessage.setError("Máximo 1000 caracteres.");
            etCommentMessage.requestFocus();
            return;
        }

        String token = getSharedPreferences("UserSession", MODE_PRIVATE)
                .getString("TOKEN", "");
        if (token.isEmpty()) {
            Toast.makeText(this, "Inicia sesión para responder.", Toast.LENGTH_SHORT).show();
            return;
        }

        btnSendComment.setEnabled(false);
        CommentRequest requestBody = new CommentRequest(mensaje);

        RetrofitClient.getApiService()
                .addTicketComment("Bearer " + token, ticket.getId(), requestBody)
                .enqueue(new Callback<CommentResponse>() {
                    @Override
                    public void onResponse(Call<CommentResponse> call, Response<CommentResponse> response) {
                        if (isFinishing() || isDestroyed()) return;
                        btnSendComment.setEnabled(true);

                        if (!response.isSuccessful() || response.body() == null) {
                            String errorMsg = "No se pudo enviar el comentario (" + response.code() + ").";
                            if (response.code() == 401) {
                                errorMsg = "Tu sesión expiró. Inicia sesión nuevamente.";
                            } else if (response.code() == 422) {
                                errorMsg = "Revisa el texto de tu respuesta.";
                            }
                            Toast.makeText(TicketDetailActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                            return;
                        }

                        etCommentMessage.setText("");
                        TicketItem updatedTicket = response.body().getTicket();
                        if (updatedTicket != null) {
                            ticket = updatedTicket;
                            renderTicketData(ticket);
                        } else {
                            CommentItem nuevo = new CommentItem();
                            commentList.add(nuevo);
                            commentAdapter.notifyItemInserted(commentList.size() - 1);
                        }

                        Toast.makeText(TicketDetailActivity.this,
                                "Respuesta enviada.", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onFailure(Call<CommentResponse> call, Throwable t) {
                        if (isFinishing() || isDestroyed()) return;
                        btnSendComment.setEnabled(true);
                        Toast.makeText(TicketDetailActivity.this,
                                "Error de red al enviar la respuesta. Intenta de nuevo.",
                                Toast.LENGTH_LONG).show();
                    }
                });
    }
}