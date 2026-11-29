package com.example.sysbase;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class TicketItem implements Serializable {
    @SerializedName(value = "id", alternate = {"_id"})
    private String id;
    private String title;
    private String description;
    private String priority;
    private String status;
    @SerializedName("created_at")
    private String createdAt;
    private List<CommentItem> comments;

    public String getId() {
        return id != null ? id : "";
    }

    public String getTitle() {
        return title != null && !title.isEmpty() ? title : "Sin título";
    }

    public String getDescription() {
        return description != null ? description : "";
    }

    public String getPriority() {
        return priority != null && !priority.isEmpty() ? priority : "media";
    }

    public String getStatus() {
        return status != null && !status.isEmpty() ? status : "abierto";
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCreatedAt() {
        return createdAt != null ? createdAt : "";
    }

    public List<CommentItem> getComments() {
        return comments != null ? comments : new ArrayList<>();
    }

    public void setComments(List<CommentItem> comments) {
        this.comments = comments;
    }

    public String getStatusLabel() {
        switch (getStatus().toLowerCase()) {
            case "en_proceso":
            case "en proceso":
                return "En Proceso";
            case "resuelto":
                return "Resuelto";
            case "cerrado":
                return "Cerrado";
            case "abierto":
            default:
                return "Abierto";
        }
    }
}