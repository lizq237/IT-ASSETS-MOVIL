package com.example.sysbase;

public class CommentRequest {
    private String message;

    public CommentRequest(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}