package com.example.sysbase;

import com.google.gson.annotations.SerializedName;

public class CommentItem {
    @SerializedName("user_name")
    private String userName;
    private String role;
    private String message;
    @SerializedName("is_resolution")
    private boolean isResolution;
    @SerializedName("created_at")
    private String createdAt;

    public String getUserName() {
        return userName != null && !userName.isEmpty() ? userName : "Usuario";
    }

    public String getRole() {
        return role != null ? role : "";
    }

    public String getMessage() {
        return message != null ? message : "";
    }

    public boolean isResolution() {
        return isResolution;
    }

    public String getCreatedAt() {
        return createdAt != null ? createdAt : "";
    }
}