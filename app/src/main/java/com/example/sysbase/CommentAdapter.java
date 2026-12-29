package com.example.sysbase;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class CommentAdapter extends RecyclerView.Adapter<CommentAdapter.CommentViewHolder> {

    private final List<CommentItem> comments;

    public CommentAdapter(List<CommentItem> comments) {
        this.comments = comments;
    }

    @NonNull
    @Override
    public CommentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_comment, parent, false);
        return new CommentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CommentViewHolder holder, int position) {
        CommentItem comment = comments.get(position);
        String authorText = comment.getUserName();
        if (!comment.getRole().isEmpty()) {
            authorText += " (" + comment.getRole() + ")";
        }
        if (comment.isResolution()) {
            authorText += " · Resolución";
        }
        holder.tvAuthor.setText(authorText);
        holder.tvMessage.setText(comment.getMessage());
        holder.tvDate.setText(comment.getCreatedAt());
    }

    @Override
    public int getItemCount() {
        return comments.size();
    }

    static class CommentViewHolder extends RecyclerView.ViewHolder {
        TextView tvAuthor, tvMessage, tvDate;

        CommentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAuthor = itemView.findViewById(R.id.tvCommentAuthor);
            tvMessage = itemView.findViewById(R.id.tvCommentMessage);
            tvDate = itemView.findViewById(R.id.tvCommentDate);
        }
    }
}