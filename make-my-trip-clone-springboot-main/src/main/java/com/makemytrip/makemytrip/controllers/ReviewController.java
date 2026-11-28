package com.makemytrip.makemytrip.controllers;

import com.makemytrip.makemytrip.models.*;
import com.makemytrip.makemytrip.services.AuthSessionService;
import com.makemytrip.makemytrip.services.FileStorageService;
import com.makemytrip.makemytrip.services.ReviewService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collections;
import java.util.Map;

@RestController
@RequestMapping("/reviews")
@CrossOrigin(origins = {"http://localhost:3000", "http://127.0.0.1:3000"}, allowCredentials = "true")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private AuthSessionService authSessionService;

    @PostMapping("/upload-photo")
    public ResponseEntity<Map<String, String>> uploadPhoto(
            HttpServletRequest request,
            @RequestParam("file") MultipartFile file) {
        // Enforce user authentication
        authSessionService.authenticate(request);
        String photoUrl = fileStorageService.storeFile(file);
        return ResponseEntity.ok(Map.of("photoUrl", photoUrl));
    }

    @PostMapping
    public ResponseEntity<ReviewDTO> createReview(
            HttpServletRequest request,
            @RequestBody CreateReviewRequest createRequest) {
        Users currentUser = authSessionService.authenticate(request);
        Review created = reviewService.createReview(currentUser, createRequest);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ReviewDTO.fromReview(created, false, Collections.emptyList()));
    }

    @GetMapping
    public ResponseEntity<Page<ReviewDTO>> getReviews(
            HttpServletRequest request,
            @RequestParam String targetType,
            @RequestParam String targetId,
            @RequestParam(required = false) Integer rating,
            @RequestParam(required = false) Boolean hasPhotos,
            @RequestParam(required = false, defaultValue = "NEWEST") String sort,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size) {

        String currentUserId = null;
        try {
            Users currentUser = authSessionService.authenticate(request);
            if (currentUser != null) {
                currentUserId = currentUser.getId();
            }
        } catch (Exception ignored) {
            // Unauthenticated public visitors can still view approved reviews
        }

        Page<ReviewDTO> results = reviewService.getReviews(
                targetType, targetId, rating, hasPhotos, sort, page, size, currentUserId);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/stats")
    public ResponseEntity<ReviewStatsDTO> getReviewStats(
            @RequestParam String targetType,
            @RequestParam String targetId) {
        ReviewStatsDTO stats = reviewService.getReviewStats(targetType, targetId);
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/eligibility")
    public ResponseEntity<Map<String, Object>> checkEligibility(
            HttpServletRequest request,
            @RequestParam String targetType,
            @RequestParam String targetId) {
        Users currentUser = authSessionService.authenticate(request);
        Map<String, Object> eligibility = reviewService.checkEligibility(currentUser, targetType, targetId);
        return ResponseEntity.ok(eligibility);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReviewDTO> editReview(
            HttpServletRequest request,
            @PathVariable String id,
            @RequestBody EditReviewRequest editRequest) {
        Users currentUser = authSessionService.authenticate(request);
        Review updated = reviewService.editReview(currentUser, id, editRequest);
        return ResponseEntity.ok(ReviewDTO.fromReview(updated, false, Collections.emptyList()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteReview(
            HttpServletRequest request,
            @PathVariable String id) {
        Users currentUser = authSessionService.authenticate(request);
        reviewService.deleteReview(currentUser, id);
        return ResponseEntity.ok(Map.of("message", "Review deleted successfully"));
    }

    @PostMapping("/{id}/vote")
    public ResponseEntity<Map<String, Object>> toggleHelpfulVote(
            HttpServletRequest request,
            @PathVariable String id) {
        Users currentUser = authSessionService.authenticate(request);
        Map<String, Object> voteResult = reviewService.toggleHelpfulVote(currentUser, id);
        return ResponseEntity.ok(voteResult);
    }

    @PostMapping("/{id}/report")
    public ResponseEntity<Map<String, Object>> reportReview(
            HttpServletRequest request,
            @PathVariable String id,
            @RequestBody ReviewReportRequest reportRequest) {
        Users currentUser = authSessionService.authenticate(request);
        ReviewReport report = reviewService.reportContent(currentUser, id, "REVIEW", reportRequest);
        return ResponseEntity.ok(Map.of(
                "message", "Report submitted successfully",
                "reportId", report.getId()
        ));
    }

    @PostMapping("/{id}/replies")
    public ResponseEntity<ReviewReply> addReply(
            HttpServletRequest request,
            @PathVariable String id,
            @RequestBody Map<String, String> body) {
        Users currentUser = authSessionService.authenticate(request);
        String replyText = body.get("comment");
        if (replyText == null || replyText.trim().isEmpty()) {
            replyText = body.get("replyText");
        }
        ReviewReply reply = reviewService.addReply(currentUser, id, replyText);
        return ResponseEntity.status(HttpStatus.CREATED).body(reply);
    }

    @DeleteMapping("/replies/{replyId}")
    public ResponseEntity<Map<String, String>> deleteReply(
            HttpServletRequest request,
            @PathVariable String replyId) {
        Users currentUser = authSessionService.authenticate(request);
        reviewService.deleteReply(currentUser, replyId);
        return ResponseEntity.ok(Map.of("message", "Reply deleted successfully"));
    }

    @PostMapping("/replies/{replyId}/report")
    public ResponseEntity<Map<String, Object>> reportReply(
            HttpServletRequest request,
            @PathVariable String replyId,
            @RequestBody ReviewReportRequest reportRequest) {
        Users currentUser = authSessionService.authenticate(request);
        ReviewReport report = reviewService.reportContent(currentUser, replyId, "REPLY", reportRequest);
        return ResponseEntity.ok(Map.of(
                "message", "Report submitted successfully",
                "reportId", report.getId()
        ));
    }
}

