package com.example.petpalsapp;

public class PostModel {

    int id;
    String postBy, content;
    byte[] postImage, vetImage;

    public PostModel(int id, String postBy, String content,
                     byte[] postImage, byte[] vetImage) {
        this.id = id;
        this.postBy = postBy;
        this.content = content;
        this.postImage = postImage;
        this.vetImage = vetImage;
    }
}
