package com.example.petpalsapp;

public class CommentModel {

    int id;
    String username;
    String commentText;

    public CommentModel(int id, String username, String commentText) {
        this.id = id;
        this.username = username != null ? username : "Guest";
        this.commentText = commentText != null ? commentText : "";
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getCommentText() {
        return commentText;
    }
}
