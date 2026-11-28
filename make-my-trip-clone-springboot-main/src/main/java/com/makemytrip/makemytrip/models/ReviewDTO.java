package com.makemytrip.makemytrip.models;

import java.util.ArrayList;
import java.util.List;

public class ReviewDTO {
    private String id;
    private String userId;
    private String userFullName;
    private String userEmail;
    private String targetType;
    private String targetId;
    private String targetName;
    private String bookingId;
    private int rating;
    private String title;
    private String comment;
    private List<String> photos = new ArrayList<>();
    private int helpfulCount;
    private boolean votedHelpfulByCurrentUser;
    private int reportCount;
    private String status;
    private String createdAt;
    private String updatedAt;
    private List<ReviewReply> replies = new ArrayList<>();

    public ReviewDTO() {}

    public static ReviewDTO fromReview(Review r, boolean votedHelpful, List<ReviewReply> replies) {
        ReviewDTO dto = new ReviewDTO();
        dto.setId(r.getId());
        dto.setUserId(r.getUserId());
        dto.setUserFullName(r.getUserFullName());
        dto.setUserEmail(r.getUserEmail());
        dto.setTargetType(r.getTargetType());
        dto.setTargetId(r.getTargetId());
        dto.setTargetName(r.getTargetName());
        dto.setBookingId(r.getBookingId());
        dto.setRating(r.getRating());
        dto.setTitle(r.getTitle());
        dto.setComment(r.getComment());
        dto.setPhotos(r.getPhotos());
        dto.setHelpfulCount(r.getHelpfulCount());
        dto.setVotedHelpfulByCurrentUser(votedHelpful);
        dto.setReportCount(r.getReportCount());
        dto.setStatus(r.getStatus());
        dto.setCreatedAt(r.getCreatedAt());
        dto.setUpdatedAt(r.getUpdatedAt());
        dto.setReplies(replies != null ? replies : new ArrayList<>());
        return dto;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserFullName() {
        return userFullName;
    }

    public void setUserFullName(String userFullName) {
        this.userFullName = userFullName;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public String getTargetType() {
        return targetType;
    }

    public void setTargetType(String targetType) {
        this.targetType = targetType;
    }

    public String getTargetId() {
        return targetId;
    }

    public void setTargetId(String targetId) {
        this.targetId = targetId;
    }

    public String getTargetName() {
        return targetName;
    }

    public void setTargetName(String targetName) {
        this.targetName = targetName;
    }

    public String getBookingId() {
        return bookingId;
    }

    public void setBookingId(String bookingId) {
        this.bookingId = bookingId;
    }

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
        this.photos = photos;
    }

    public int getHelpfulCount() {
        return helpfulCount;
    }

    public void setHelpfulCount(int helpfulCount) {
        this.helpfulCount = helpfulCount;
    }

    public boolean isVotedHelpfulByCurrentUser() {
        return votedHelpfulByCurrentUser;
    }

    public void setVotedHelpfulByCurrentUser(boolean votedHelpfulByCurrentUser) {
        this.votedHelpfulByCurrentUser = votedHelpfulByCurrentUser;
    }

    public int getReportCount() {
        return reportCount;
    }

    public void setReportCount(int reportCount) {
        this.reportCount = reportCount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<ReviewReply> getReplies() {
        return replies;
    }

    public void setReplies(List<ReviewReply> replies) {
        this.replies = replies;
    }
}

