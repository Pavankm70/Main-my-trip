package com.makemytrip.makemytrip.models;

import java.util.HashMap;
import java.util.Map;

public class ReviewStatsDTO {
    private String targetType;
    private String targetId;
    private double averageRating = 0.0;
    private int totalReviews = 0;
    private Map<Integer, Integer> ratingDistribution = new HashMap<>(); // star -> count
    private Map<Integer, Double> ratingPercentages = new HashMap<>();   // star -> %

    public ReviewStatsDTO() {
        for (int i = 1; i <= 5; i++) {
            ratingDistribution.put(i, 0);
            ratingPercentages.put(i, 0.0);
        }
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

    public double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(double averageRating) {
        this.averageRating = averageRating;
    }

    public int getTotalReviews() {
        return totalReviews;
    }

    public void setTotalReviews(int totalReviews) {
        this.totalReviews = totalReviews;
    }

    public Map<Integer, Integer> getRatingDistribution() {
        return ratingDistribution;
    }

    public void setRatingDistribution(Map<Integer, Integer> ratingDistribution) {
        this.ratingDistribution = ratingDistribution;
    }

    public Map<Integer, Double> getRatingPercentages() {
        return ratingPercentages;
    }

    public void setRatingPercentages(Map<Integer, Double> ratingPercentages) {
        this.ratingPercentages = ratingPercentages;
    }
}

