package com.makemytrip.makemytrip.models;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "review_votes")
@CompoundIndexes({
        @CompoundIndex(name = "user_review_unique_vote_idx", def = "{'reviewId': 1, 'userId': 1}", unique = true)
})
public class ReviewVote {

    @Id
    private String id;

    @Indexed
    private String reviewId;

    @Indexed
    private String userId;

    private String createdAt;

    public ReviewVote() {
        this.createdAt = Instant.now().toString();
    }

    public ReviewVote(String reviewId, String userId) {
        this.reviewId = reviewId;
        this.userId = userId;
        this.createdAt = Instant.now().toString();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getReviewId() {
        return reviewId;
    }

    public void setReviewId(String reviewId) {
        this.reviewId = reviewId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}

