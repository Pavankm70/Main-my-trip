package com.makemytrip.makemytrip.models;

import java.util.ArrayList;
import java.util.List;

public class EditReviewRequest {
    private int rating;
    private String title;
    private String comment;
    private List<String> photos = new ArrayList<>();

    public EditReviewRequest() {}

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public List<String> getPhotos() {
        return photos;
    }

    public void setPhotos(List<String> photos) {
        this.photos = photos != null ? photos : new ArrayList<>();
    }
}

