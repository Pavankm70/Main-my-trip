package com.makemytrip.makemytrip.models;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Document(collection = "review_reports")
@CompoundIndexes({
        @CompoundIndex(name = "user_content_unique_report_idx", def = "{'contentId': 1, 'reporterUserId': 1}", unique = true),
        @CompoundIndex(name = "status_created_idx", def = "{'status': 1, 'createdAt': -1}")
})
public class ReviewReport {

    public static final List<String> PREDEFINED_REASONS = Collections.unmodifiableList(Arrays.asList(
            "Spam",
            "Offensive language",
            "Fake or misleading review",
            "Irrelevant content",
            "Harassment",
            "Inappropriate photographs",
            "Other"
    ));

    @Id
    private String id;

    @Indexed
    private String contentId;

    private String contentType; // "REVIEW" or "REPLY"

    @Indexed
    private String reporterUserId;
    private String reporterEmail;

    private String reason;
    private String details;

    @Indexed
    private String status = "PENDING"; // "PENDING", "DISMISSED", "RESOLVED"

    private String createdAt;

    public ReviewReport() {
        this.createdAt = Instant.now().toString();
    }

    public static boolean isValidReason(String reason) {
        if (reason == null || reason.trim().isEmpty()) {
            return false;
        }
        for (String r : PREDEFINED_REASONS) {
            if (r.equalsIgnoreCase(reason.trim())) {
                return true;
            }
        }
        return false;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getContentId() {
        return contentId;
    }

    public void setContentId(String contentId) {
        this.contentId = contentId;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public String getReporterUserId() {
        return reporterUserId;
    }

    public void setReporterUserId(String reporterUserId) {
        this.reporterUserId = reporterUserId;
    }

    public String getReporterEmail() {
        return reporterEmail;
    }

    public void setReporterEmail(String reporterEmail) {
        this.reporterEmail = reporterEmail;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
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
}

