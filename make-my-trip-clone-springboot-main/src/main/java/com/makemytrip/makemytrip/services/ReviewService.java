package com.makemytrip.makemytrip.services;

import com.makemytrip.makemytrip.models.*;
import com.makemytrip.makemytrip.models.Users.Booking;
import com.makemytrip.makemytrip.repositories.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.*;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.*;

@Service
public class ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private ReviewReplyRepository replyRepository;

    @Autowired
    private ReviewReportRepository reportRepository;

    @Autowired
    private ReviewVoteRepository voteRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FlightRepository flightRepository;

    @Autowired
    private HotelRepository hotelRepository;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private MongoTemplate mongoTemplate;

    /**
     * Submits a verified review for a hotel or flight.
     * Enforces booking eligibility, star ratings (1-5), and prevents duplicate reviews for the same booking.
     */
    public Review createReview(Users currentUser, CreateReviewRequest request) {
        if (currentUser == null || currentUser.getId() == null) {
            throw new SecurityException("Authentication required to submit reviews");
        }
        if (request == null) {
            throw new IllegalArgumentException("Review request body cannot be null");
        }

        // 1. Validate rating between 1 and 5
        if (request.getRating() < 1 || request.getRating() > 5) {
            throw new IllegalArgumentException("Rating must be an integer between 1 and 5 stars");
        }

        // 2. Validate comment content
        if (request.getComment() == null || request.getComment().trim().length() < 5) {
            throw new IllegalArgumentException("Review comment must contain at least 5 characters");
        }

        // 3. Validate target type and existence
        String targetType = request.getTargetType() != null ? request.getTargetType().trim().toUpperCase() : "";
        if (!"HOTEL".equals(targetType) && !"FLIGHT".equals(targetType)) {
            throw new IllegalArgumentException("Invalid target type. Must be HOTEL or FLIGHT");
        }

        String targetId = request.getTargetId() != null ? request.getTargetId().trim() : "";
        if (targetId.isEmpty()) {
            throw new IllegalArgumentException("Target entity ID is required");
        }

        String targetName = "";
        if ("HOTEL".equals(targetType)) {
            Hotel hotel = hotelRepository.findById(targetId)
                    .orElseThrow(() -> new IllegalArgumentException("Hotel not found with ID: " + targetId));
            targetName = hotel.gethotelName();
        } else {
            Flight flight = flightRepository.findById(targetId)
                    .orElseThrow(() -> new IllegalArgumentException("Flight not found with ID: " + targetId));
            targetName = flight.getFlightName() + " (" + flight.getFrom() + " -> " + flight.getTo() + ")";
        }

        // 4. Validate photographs limit
        if (request.getPhotos() != null && request.getPhotos().size() > FileStorageService.MAX_PHOTOS_PER_REVIEW) {
            throw new IllegalArgumentException("Cannot attach more than " + FileStorageService.MAX_PHOTOS_PER_REVIEW + " photographs per review");
        }

        // 5. Booking Eligibility & Ownership Verification:
        // Locate confirmed booking matching target inside currentUser.getBookings()
        Booking matchingBooking = findEligibleBooking(currentUser, targetType, targetId, request.getBookingId());
        String eligibleBookingId = matchingBooking != null ? matchingBooking.getId() : null;

        if (eligibleBookingId != null) {
            // Check for duplicate reviews for this specific booking
            Optional<Review> existingReview = reviewRepository.findByBookingId(eligibleBookingId);
            if (existingReview.isPresent()) {
                throw new IllegalStateException("You have already submitted a review for this booking reservation");
            }
        } else {
            // Require a confirmed booking to post reviews
            throw new IllegalStateException("Review eligibility requires a confirmed booking with this " + targetType.toLowerCase());
        }

        Review review = new Review();
        review.setUserId(currentUser.getId());
        review.setUserFullName(currentUser.getFirstName() + " " + currentUser.getLastName());
        review.setUserEmail(currentUser.getEmail());
        review.setTargetType(targetType);
        review.setTargetId(targetId);
        review.setTargetName(targetName);
        review.setBookingId(eligibleBookingId);
        review.setRating(request.getRating());
        review.setTitle(request.getTitle() != null ? request.getTitle().trim() : "");
        review.setComment(request.getComment().trim());
        review.setPhotos(request.getPhotos() != null ? request.getPhotos() : new ArrayList<>());
        review.setStatus("APPROVED");

        try {
            return reviewRepository.save(review);
        } catch (DuplicateKeyException e) {
            throw new IllegalStateException("You have already submitted a review for this booking reservation", e);
        }
    }

    /**
     * Edits an existing review. Author-only operation.
     */
    public Review editReview(Users currentUser, String reviewId, EditReviewRequest request) {
        if (currentUser == null) {
            throw new SecurityException("Authentication required");
        }
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new IllegalArgumentException("Review not found with ID: " + reviewId));

        if (!review.getUserId().equals(currentUser.getId())) {
            throw new SecurityException("Forbidden: You do not have permission to edit this review");
        }

        if (request.getRating() < 1 || request.getRating() > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5 stars");
        }
        if (request.getComment() == null || request.getComment().trim().length() < 5) {
            throw new IllegalArgumentException("Review comment must contain at least 5 characters");
        }
        if (request.getPhotos() != null && request.getPhotos().size() > FileStorageService.MAX_PHOTOS_PER_REVIEW) {
            throw new IllegalArgumentException("Cannot attach more than " + FileStorageService.MAX_PHOTOS_PER_REVIEW + " photographs");
        }

        review.setRating(request.getRating());
        review.setTitle(request.getTitle() != null ? request.getTitle().trim() : "");
        review.setComment(request.getComment().trim());
        if (request.getPhotos() != null) {
            review.setPhotos(request.getPhotos());
        }
        review.setUpdatedAt(Instant.now().toString());

        return reviewRepository.save(review);
    }

    /**
     * Deletes an existing review. Can be performed by the author or an ADMIN.
     */
    public void deleteReview(Users currentUser, String reviewId) {
        if (currentUser == null) {
            throw new SecurityException("Authentication required");
        }
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new IllegalArgumentException("Review not found with ID: " + reviewId));

        boolean isAuthor = review.getUserId().equals(currentUser.getId());
        boolean isAdmin = "ADMIN".equalsIgnoreCase(currentUser.getRole());

        if (!isAuthor && !isAdmin) {
            throw new SecurityException("Forbidden: You do not have permission to delete this review");
        }

        // Clean up associated review photos from disk
        if (review.getPhotos() != null) {
            for (String photoUrl : review.getPhotos()) {
                fileStorageService.deleteFile(photoUrl);
            }
        }

        // Delete associated replies, votes, and reports
        replyRepository.deleteByReviewId(reviewId);
        voteRepository.deleteByReviewId(reviewId);
        reportRepository.deleteByContentId(reviewId);

        reviewRepository.deleteById(reviewId);
    }

    /**
     * Queries reviews with database-backed sorting, filtering by star rating & photographs, and pagination.
     */
    public Page<ReviewDTO> getReviews(String targetType, String targetId, Integer ratingFilter, Boolean hasPhotosFilter,
                                     String sortBy, int page, int size, String currentUserId) {
        String type = targetType != null ? targetType.trim().toUpperCase() : "";

        // Build sort definition
        Sort sort;
        String s = sortBy != null ? sortBy.trim().toUpperCase() : "NEWEST";
        switch (s) {
            case "MOST_HELPFUL":
                sort = Sort.by(Sort.Direction.DESC, "helpfulCount").and(Sort.by(Sort.Direction.DESC, "createdAt"));
                break;
            case "HIGHEST_RATED":
                sort = Sort.by(Sort.Direction.DESC, "rating").and(Sort.by(Sort.Direction.DESC, "createdAt"));
                break;
            case "LOWEST_RATED":
                sort = Sort.by(Sort.Direction.ASC, "rating").and(Sort.by(Sort.Direction.DESC, "createdAt"));
                break;
            case "NEWEST":
            default:
                sort = Sort.by(Sort.Direction.DESC, "createdAt");
                break;
        }

        Pageable pageable = PageRequest.of(Math.max(0, page), Math.max(1, size), sort);

        Criteria criteria = Criteria.where("targetType").is(type)
                .and("targetId").is(targetId)
                .and("status").is("APPROVED");

        if (ratingFilter != null && ratingFilter >= 1 && ratingFilter <= 5) {
            criteria = criteria.and("rating").is(ratingFilter);
        }

        if (Boolean.TRUE.equals(hasPhotosFilter)) {
            criteria = criteria.and("photos.0").exists(true);
        }

        Query query = new Query(criteria).with(pageable);
        long total = mongoTemplate.count(new Query(criteria), Review.class);
        List<Review> reviews = mongoTemplate.find(query, Review.class);

        List<ReviewDTO> dtos = new ArrayList<>();
        for (Review r : reviews) {
            boolean votedHelpful = false;
            if (currentUserId != null && !currentUserId.isEmpty()) {
                votedHelpful = voteRepository.findByReviewIdAndUserId(r.getId(), currentUserId).isPresent();
            }

            List<ReviewReply> replies = replyRepository.findByReviewIdAndStatusOrderByCreatedAtAsc(r.getId(), "APPROVED");
            dtos.add(ReviewDTO.fromReview(r, votedHelpful, replies));
        }

        return new PageImpl<>(dtos, pageable, total);
    }

    /**
     * Calculates star rating distribution, average rating, and counts for a hotel or flight.
     */
    public ReviewStatsDTO getReviewStats(String targetType, String targetId) {
        String type = targetType != null ? targetType.trim().toUpperCase() : "";
        List<Review> approvedReviews = reviewRepository.findByTargetTypeAndTargetIdAndStatus(type, targetId, "APPROVED");

        ReviewStatsDTO stats = new ReviewStatsDTO();
        stats.setTargetType(type);
        stats.setTargetId(targetId);
        stats.setTotalReviews(approvedReviews.size());

        if (approvedReviews.isEmpty()) {
            return stats;
        }

        int sum = 0;
        Map<Integer, Integer> dist = stats.getRatingDistribution();

        for (Review r : approvedReviews) {
            int rating = r.getRating();
            sum += rating;
            dist.put(rating, dist.getOrDefault(rating, 0) + 1);
        }

        double avg = (double) sum / approvedReviews.size();
        BigDecimal roundedAvg = BigDecimal.valueOf(avg).setScale(1, RoundingMode.HALF_UP);
        stats.setAverageRating(roundedAvg.doubleValue());

        Map<Integer, Double> percentages = stats.getRatingPercentages();
        for (int i = 1; i <= 5; i++) {
            int count = dist.getOrDefault(i, 0);
            double pct = ((double) count / approvedReviews.size()) * 100.0;
            percentages.put(i, BigDecimal.valueOf(pct).setScale(1, RoundingMode.HALF_UP).doubleValue());
        }

        return stats;
    }

    /**
     * Adds a reply to a review.
     */
    public ReviewReply addReply(Users currentUser, String reviewId, String replyText) {
        if (currentUser == null) {
            throw new SecurityException("Authentication required to post replies");
        }
        if (replyText == null || replyText.trim().length() < 2) {
            throw new IllegalArgumentException("Reply text must contain at least 2 characters");
        }

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new IllegalArgumentException("Review not found with ID: " + reviewId));

        if (!"APPROVED".equals(review.getStatus())) {
            throw new IllegalStateException("Cannot reply to unapproved or hidden reviews");
        }

        ReviewReply reply = new ReviewReply();
        reply.setReviewId(reviewId);
        reply.setUserId(currentUser.getId());
        reply.setUserFullName(currentUser.getFirstName() + " " + currentUser.getLastName());
        reply.setUserEmail(currentUser.getEmail());
        reply.setReplyText(replyText.trim());
        reply.setStatus("APPROVED");

        return replyRepository.save(reply);
    }

    /**
     * Deletes a reply. Can be performed by author or ADMIN.
     */
    public void deleteReply(Users currentUser, String replyId) {
        if (currentUser == null) {
            throw new SecurityException("Authentication required");
        }
        ReviewReply reply = replyRepository.findById(replyId)
                .orElseThrow(() -> new IllegalArgumentException("Reply not found with ID: " + replyId));

        boolean isAuthor = reply.getUserId().equals(currentUser.getId());
        boolean isAdmin = "ADMIN".equalsIgnoreCase(currentUser.getRole());

        if (!isAuthor && !isAdmin) {
            throw new SecurityException("Forbidden: You do not have permission to delete this reply");
        }

        reportRepository.deleteByContentId(replyId);
        replyRepository.deleteById(replyId);
    }

    /**
     * Toggles helpful vote on a review atomically.
     * Prevents self-voting and duplicate voting.
     */
    public Map<String, Object> toggleHelpfulVote(Users currentUser, String reviewId) {
        if (currentUser == null) {
            throw new SecurityException("Authentication required to vote");
        }

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new IllegalArgumentException("Review not found with ID: " + reviewId));

        if (review.getUserId().equals(currentUser.getId())) {
            throw new IllegalArgumentException("You cannot mark your own review as helpful");
        }

        Optional<ReviewVote> existingVote = voteRepository.findByReviewIdAndUserId(reviewId, currentUser.getId());
        boolean isVotedNow;

        if (existingVote.isPresent()) {
            // Unvote / toggle off
            voteRepository.deleteByReviewIdAndUserId(reviewId, currentUser.getId());
            mongoTemplate.updateFirst(
                    Query.query(Criteria.where("_id").is(reviewId)),
                    new Update().inc("helpfulCount", -1),
                    Review.class
            );
            isVotedNow = false;
        } else {
            // Vote helpful (guarded against concurrent duplicate votes)
            try {
                voteRepository.save(new ReviewVote(reviewId, currentUser.getId()));
                mongoTemplate.updateFirst(
                        Query.query(Criteria.where("_id").is(reviewId)),
                        new Update().inc("helpfulCount", 1),
                        Review.class
                );
                isVotedNow = true;
            } catch (DuplicateKeyException e) {
                isVotedNow = true;
            }
        }

        Review updated = reviewRepository.findById(reviewId).orElse(review);
        Map<String, Object> response = new HashMap<>();
        response.put("reviewId", reviewId);
        response.put("helpfulCount", updated.getHelpfulCount());
        response.put("votedHelpful", isVotedNow);
        return response;
    }

    /**
     * Reports a review or reply for inappropriate content.
     * Enforces predefined reason whitelist and duplicate report prevention.
     */
    public ReviewReport reportContent(Users currentUser, String contentId, String contentType, ReviewReportRequest request) {
        if (currentUser == null) {
            throw new SecurityException("Authentication required to file reports");
        }
        if (request == null || !ReviewReport.isValidReason(request.getReason())) {
            throw new IllegalArgumentException("Invalid report reason. Allowed options: " + ReviewReport.PREDEFINED_REASONS);
        }

        String type = contentType != null ? contentType.trim().toUpperCase() : "REVIEW";
        if (!"REVIEW".equals(type) && !"REPLY".equals(type)) {
            throw new IllegalArgumentException("Content type must be REVIEW or REPLY");
        }

        // Prevent duplicate reports from same user on same content
        Optional<ReviewReport> existingReport = reportRepository.findByContentIdAndReporterUserId(contentId, currentUser.getId());
        if (existingReport.isPresent()) {
            throw new IllegalStateException("You have already reported this content");
        }

        // Verify target content existence
        if ("REVIEW".equals(type)) {
            Review r = reviewRepository.findById(contentId)
                    .orElseThrow(() -> new IllegalArgumentException("Review not found with ID: " + contentId));
            mongoTemplate.updateFirst(
                    Query.query(Criteria.where("_id").is(contentId)),
                    new Update().inc("reportCount", 1),
                    Review.class
            );
        } else {
            ReviewReply reply = replyRepository.findById(contentId)
                    .orElseThrow(() -> new IllegalArgumentException("Reply not found with ID: " + contentId));
            mongoTemplate.updateFirst(
                    Query.query(Criteria.where("_id").is(contentId)),
                    new Update().inc("reportCount", 1),
                    ReviewReply.class
            );
        }

        ReviewReport report = new ReviewReport();
        report.setContentId(contentId);
        report.setContentType(type);
        report.setReporterUserId(currentUser.getId());
        report.setReporterEmail(currentUser.getEmail());
        report.setReason(request.getReason().trim());
        report.setDetails(request.getDetails() != null ? request.getDetails().trim() : "");
        report.setStatus("PENDING");

        try {
            return reportRepository.save(report);
        } catch (DuplicateKeyException e) {
            throw new IllegalStateException("You have already reported this content", e);
        }
    }

    /**
     * Administrative Moderation: Lists reported reviews and replies.
     */
    public List<Map<String, Object>> getReportedContentForAdmin(String status) {
        String filterStatus = (status != null && !status.trim().isEmpty()) ? status.trim().toUpperCase() : "PENDING";
        List<ReviewReport> reports = reportRepository.findByStatusOrderByCreatedAtDesc(filterStatus);

        List<Map<String, Object>> results = new ArrayList<>();
        for (ReviewReport rep : reports) {
            Map<String, Object> item = new HashMap<>();
            item.put("report", rep);

            if ("REVIEW".equalsIgnoreCase(rep.getContentType())) {
                reviewRepository.findById(rep.getContentId()).ifPresent(r -> item.put("content", r));
            } else {
                replyRepository.findById(rep.getContentId()).ifPresent(reply -> item.put("content", reply));
            }
            results.add(item);
        }
        return results;
    }

    /**
     * Administrative Moderation: Executes action on a reported review.
     * Actions: APPROVE (unhide/clear), HIDE (hide from public), DELETE (remove), DISMISS (clear reports)
     */
    public void moderateReview(String reviewId, String action, String notes, Users adminUser) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new IllegalArgumentException("Review not found with ID: " + reviewId));

        String act = action != null ? action.trim().toUpperCase() : "";
        switch (act) {
            case "APPROVE":
                review.setStatus("APPROVED");
                review.setReportCount(0);
                reviewRepository.save(review);
                resolveReports(reviewId, "RESOLVED");
                break;
            case "HIDE":
                review.setStatus("HIDDEN");
                reviewRepository.save(review);
                resolveReports(reviewId, "RESOLVED");
                break;
            case "DELETE":
                deleteReview(adminUser, reviewId);
                resolveReports(reviewId, "RESOLVED");
                break;
            case "DISMISS":
                resolveReports(reviewId, "DISMISSED");
                break;
            default:
                throw new IllegalArgumentException("Invalid moderation action: " + action + ". Allowed: APPROVE, HIDE, DELETE, DISMISS");
        }
    }

    /**
     * Administrative Moderation: Executes action on a reported reply.
     */
    public void moderateReply(String replyId, String action, String notes, Users adminUser) {
        ReviewReply reply = replyRepository.findById(replyId)
                .orElseThrow(() -> new IllegalArgumentException("Reply not found with ID: " + replyId));

        String act = action != null ? action.trim().toUpperCase() : "";
        switch (act) {
            case "APPROVE":
                reply.setStatus("APPROVED");
                reply.setReportCount(0);
                replyRepository.save(reply);
                resolveReports(replyId, "RESOLVED");
                break;
            case "HIDE":
                reply.setStatus("HIDDEN");
                replyRepository.save(reply);
                resolveReports(replyId, "RESOLVED");
                break;
            case "DELETE":
                deleteReply(adminUser, replyId);
                resolveReports(replyId, "RESOLVED");
                break;
            case "DISMISS":
                resolveReports(replyId, "DISMISSED");
                break;
            default:
                throw new IllegalArgumentException("Invalid moderation action: " + action);
        }
    }

    private void resolveReports(String contentId, String resolutionStatus) {
        List<ReviewReport> reports = reportRepository.findByContentId(contentId);
        for (ReviewReport r : reports) {
            r.setStatus(resolutionStatus);
            reportRepository.save(r);
        }
    }

    public Map<String, Object> checkEligibility(Users currentUser, String targetType, String targetId) {
        Map<String, Object> result = new HashMap<>();
        if (currentUser == null) {
            result.put("eligible", false);
            result.put("reason", "Authentication required");
            result.put("eligibleBookings", Collections.emptyList());
            return result;
        }

        String type = targetType != null ? targetType.trim().toUpperCase() : "";
        List<Booking> eligibleBookings = new ArrayList<>();
        if (currentUser.getBookings() != null) {
            for (Booking b : currentUser.getBookings()) {
                if ("CONFIRMED".equalsIgnoreCase(b.getBookingStatus())
                        && type.equalsIgnoreCase(b.getType())
                        && targetId.equals(b.getBookingId())) {
                    Optional<Review> existing = reviewRepository.findByBookingId(b.getId());
                    if (existing.isEmpty()) {
                        eligibleBookings.add(b);
                    }
                }
            }
        }

        result.put("eligible", !eligibleBookings.isEmpty());
        result.put("eligibleBookings", eligibleBookings);
        return result;
    }

    private Booking findEligibleBooking(Users user, String targetType, String targetId, String requestedBookingId) {
        if (user.getBookings() == null || user.getBookings().isEmpty()) {
            return null;
        }

        for (Booking b : user.getBookings()) {
            if ("CONFIRMED".equalsIgnoreCase(b.getBookingStatus())) {
                boolean typeMatch = targetType.equalsIgnoreCase(b.getType());
                boolean targetMatch = targetId.equals(b.getBookingId());

                if (typeMatch && targetMatch) {
                    if (requestedBookingId == null || requestedBookingId.trim().isEmpty()
                            || requestedBookingId.equals(b.getId()) || requestedBookingId.equals(b.getBookingId())) {
                        return b;
                    }
                }
            }
        }
        return null;
    }
}
