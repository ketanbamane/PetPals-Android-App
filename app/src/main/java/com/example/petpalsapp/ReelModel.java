package com.example.petpalsapp;

public class ReelModel {

    int id;
    String videoPath;
    String caption;
    String postedBy;


    int likeCount;
    boolean isLiked;

    public ReelModel(int id, String videoPath, String caption, String postedBy) {
        this.id = id;
        this.videoPath = videoPath;
        this.caption = caption;
        this.postedBy = postedBy;

        this.likeCount = 0;     // default
        this.isLiked = false;

    }

    public int getId() {
        return id;
    }

    public String getVideoPath() {
        return videoPath;
    }

    public String getCaption() {
        return caption;
    }

    public String getPostedBy() {
        return postedBy;
    }
    public int getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(int likeCount) {
        this.likeCount = likeCount;
    }

    public boolean isLiked() {
        return isLiked;
    }

    public void setLiked(boolean liked) {
        isLiked = liked;
    }
}
