package com.makemytrip.makemytrip;

import com.makemytrip.makemytrip.models.*;
import com.makemytrip.makemytrip.models.Users.Booking;
import com.makemytrip.makemytrip.repositories.*;
import com.makemytrip.makemytrip.services.FileStorageService;
import com.makemytrip.makemytrip.services.ReviewService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ReviewServiceTest {

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private ReviewReplyRepository replyRepository;

    @Mock
    private ReviewReportRepository reportRepository;

    @Mock
    private ReviewVoteRepository voteRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private FlightRepository flightRepository;

    @Mock
    private HotelRepository hotelRepository;

    @Mock
    private FileStorageService fileStorageService;

    @Mock
    private MongoTemplate mongoTemplate;

    @InjectMocks
    private ReviewService reviewService;

    private Users testUser;
    private Users otherUser;
    private Users adminUser;
    private Hotel testHotel;
    private Flight testFlight;

    @BeforeEach
    void setup() {
        testUser = new Users();
        testUser.setId("user_123");
        testUser.setFirstName("Alice");
        testUser.setLastName("Wonderland");
        testUser.setEmail("alice@test.com");
        testUser.setRole("USER");

        otherUser = new Users();
        otherUser.setId("user_456");
        otherUser.setFirstName("Bob");
        otherUser.setLastName("Builder");
        otherUser.setEmail("bob@test.com");
        otherUser.setRole("USER");

        adminUser = new Users();
        adminUser.setId("admin_999");
        adminUser.setFirstName("Admin");
        adminUser.setLastName("User");
        adminUser.setEmail("admin@test.com");
        adminUser.setRole("ADMIN");

        testHotel = new Hotel();
        testHotel.setId("hotel_1");
        testHotel.sethotelName("Grand Palace");

        testFlight = new Flight();
        testFlight.setId("flight_1");
        testFlight.setFlightName("Indigo 6E-101");
        testFlight.setFrom("DEL");
        testFlight.setTo("BOM");
    }

    @Test
    @DisplayName("Reject review when rating is below 1 or above 5")
    void testRatingBoundaryValidation() {
        CreateReviewRequest reqLow = new CreateReviewRequest();
        reqLow.setRating(0);
        reqLow.setComment("Invalid rating zero");
        reqLow.setTargetType("HOTEL");
        reqLow.setTargetId("hotel_1");

        assertThrows(IllegalArgumentException.class, () -> reviewService.createReview(testUser, reqLow));

        CreateReviewRequest reqHigh = new CreateReviewRequest();
        reqHigh.setRating(6);
        reqHigh.setComment("Invalid rating six");
        reqHigh.setTargetType("HOTEL");
        reqHigh.setTargetId("hotel_1");

        assertThrows(IllegalArgumentException.class, () -> reviewService.createReview(testUser, reqHigh));
    }

    @Test
    @DisplayName("Reject review when user has no confirmed booking for target")
    void testBookingEligibilityEnforcement() {
        when(hotelRepository.findById("hotel_1")).thenReturn(Optional.of(testHotel));

        CreateReviewRequest req = new CreateReviewRequest();
        req.setRating(5);
        req.setTitle("Great Hotel");
        req.setComment("Loved the stay here, very clean!");
        req.setTargetType("HOTEL");
        req.setTargetId("hotel_1");

        // testUser has no bookings
        assertThrows(IllegalStateException.class, () -> reviewService.createReview(testUser, req));
    }

    @Test
    @DisplayName("Accept review when user has a confirmed booking for target")
    void testSuccessfulReviewCreationWithBooking() {
        when(hotelRepository.findById("hotel_1")).thenReturn(Optional.of(testHotel));

        Booking booking = new Booking();
        booking.setId("booking_res_1");
        booking.setType("Hotel");
        booking.setBookingId("hotel_1");
        booking.setBookingStatus("CONFIRMED");
        testUser.getBookings().add(booking);

        when(reviewRepository.findByBookingId("booking_res_1")).thenReturn(Optional.empty());
        when(reviewRepository.save(any(Review.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CreateReviewRequest req = new CreateReviewRequest();
        req.setRating(5);
        req.setTitle("Excellent stay");
        req.setComment("Everything was immaculate and service was prompt.");
        req.setTargetType("HOTEL");
        req.setTargetId("hotel_1");
        req.setBookingId("booking_res_1");

        Review created = reviewService.createReview(testUser, req);
        assertNotNull(created);
        assertEquals(5, created.getRating());
        assertEquals("Grand Palace", created.getTargetName());
        assertEquals("user_123", created.getUserId());
        assertEquals("APPROVED", created.getStatus());
    }

    @Test
    @DisplayName("Prevent duplicate review for the same booking reservation")
    void testDuplicateReviewPrevention() {
        when(hotelRepository.findById("hotel_1")).thenReturn(Optional.of(testHotel));

        Booking booking = new Booking();
        booking.setId("booking_res_1");
        booking.setType("Hotel");
        booking.setBookingId("hotel_1");
        booking.setBookingStatus("CONFIRMED");
        testUser.getBookings().add(booking);

        Review existing = new Review();
        existing.setId("rev_existing");
        existing.setBookingId("booking_res_1");
        when(reviewRepository.findByBookingId("booking_res_1")).thenReturn(Optional.of(existing));

        CreateReviewRequest req = new CreateReviewRequest();
        req.setRating(4);
        req.setComment("Trying to submit a second review");
        req.setTargetType("HOTEL");
        req.setTargetId("hotel_1");
        req.setBookingId("booking_res_1");

        assertThrows(IllegalStateException.class, () -> reviewService.createReview(testUser, req));
    }

    @Test
    @DisplayName("Author can edit review, other user is forbidden")
    void testAuthorOnlyEditing() {
        Review review = new Review();
        review.setId("rev_1");
        review.setUserId("user_123");
        review.setRating(4);
        review.setComment("Original comment");
        when(reviewRepository.findById("rev_1")).thenReturn(Optional.of(review));

        EditReviewRequest editReq = new EditReviewRequest();
        editReq.setRating(5);
        editReq.setComment("Updated comment with more praise");

        // Other user attempts to edit
        assertThrows(SecurityException.class, () -> reviewService.editReview(otherUser, "rev_1", editReq));

        // Author edits
        when(reviewRepository.save(any(Review.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Review edited = reviewService.editReview(testUser, "rev_1", editReq);
        assertEquals(5, edited.getRating());
        assertEquals("Updated comment with more praise", edited.getComment());
    }

    @Test
    @DisplayName("Author or ADMIN can delete review, others cannot")
    void testReviewDeletionPermissions() {
        Review review = new Review();
        review.setId("rev_1");
        review.setUserId("user_123");
        when(reviewRepository.findById("rev_1")).thenReturn(Optional.of(review));

        // Other user cannot delete
        assertThrows(SecurityException.class, () -> reviewService.deleteReview(otherUser, "rev_1"));

        // Author can delete
        reviewService.deleteReview(testUser, "rev_1");
        verify(reviewRepository, times(1)).deleteById("rev_1");

        // Admin can delete
        reset(reviewRepository);
        when(reviewRepository.findById("rev_1")).thenReturn(Optional.of(review));
        reviewService.deleteReview(adminUser, "rev_1");
        verify(reviewRepository, times(1)).deleteById("rev_1");
    }

    @Test
    @DisplayName("Prevent self helpful voting and toggle vote properly")
    void testHelpfulVoting() {
        Review review = new Review();
        review.setId("rev_1");
        review.setUserId("user_123");
        review.setHelpfulCount(0);
        when(reviewRepository.findById("rev_1")).thenReturn(Optional.of(review));

        // Author cannot vote on their own review
        assertThrows(IllegalArgumentException.class, () -> reviewService.toggleHelpfulVote(testUser, "rev_1"));

        // Other user votes helpful (toggle on)
        when(voteRepository.findByReviewIdAndUserId("rev_1", "user_456")).thenReturn(Optional.empty());
        Map<String, Object> voteOn = reviewService.toggleHelpfulVote(otherUser, "rev_1");
        assertTrue((Boolean) voteOn.get("votedHelpful"));
        verify(voteRepository, times(1)).save(any(ReviewVote.class));
        verify(mongoTemplate, times(1)).updateFirst(any(Query.class), any(Update.class), eq(Review.class));

        // Other user votes again (toggle off)
        when(voteRepository.findByReviewIdAndUserId("rev_1", "user_456"))
                .thenReturn(Optional.of(new ReviewVote("rev_1", "user_456")));
        Map<String, Object> voteOff = reviewService.toggleHelpfulVote(otherUser, "rev_1");
        assertFalse((Boolean) voteOff.get("votedHelpful"));
        verify(voteRepository, times(1)).deleteByReviewIdAndUserId("rev_1", "user_456");
    }

    @Test
    @DisplayName("Predefined reason validation and duplicate report prevention")
    void testContentReporting() {
        Review review = new Review();
        review.setId("rev_1");
        when(reviewRepository.findById("rev_1")).thenReturn(Optional.of(review));

        ReviewReportRequest badReason = new ReviewReportRequest();
        badReason.setReason("Arbitrary Reason");
        assertThrows(IllegalArgumentException.class, () -> reviewService.reportContent(testUser, "rev_1", "REVIEW", badReason));

        ReviewReportRequest validReport = new ReviewReportRequest();
        validReport.setReason("Spam");
        validReport.setDetails("Repeated advertising messages");

        when(reportRepository.findByContentIdAndReporterUserId("rev_1", "user_123")).thenReturn(Optional.empty());
        when(reportRepository.save(any(ReviewReport.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ReviewReport saved = reviewService.reportContent(testUser, "rev_1", "REVIEW", validReport);
        assertNotNull(saved);
        assertEquals("Spam", saved.getReason());
        assertEquals("PENDING", saved.getStatus());

        // Second report attempt from same user
        when(reportRepository.findByContentIdAndReporterUserId("rev_1", "user_123")).thenReturn(Optional.of(saved));
        assertThrows(IllegalStateException.class, () -> reviewService.reportContent(testUser, "rev_1", "REVIEW", validReport));
    }

    @Test
    @DisplayName("Admin moderation actions (APPROVE, HIDE, DISMISS)")
    void testAdminModerationActions() {
        Review review = new Review();
        review.setId("rev_1");
        review.setStatus("REPORTED");
        review.setReportCount(3);
        when(reviewRepository.findById("rev_1")).thenReturn(Optional.of(review));

        // Test HIDE
        reviewService.moderateReview("rev_1", "HIDE", "Hidden for review", adminUser);
        assertEquals("HIDDEN", review.getStatus());

        // Test APPROVE
        reviewService.moderateReview("rev_1", "APPROVE", "Approved by admin", adminUser);
        assertEquals("APPROVED", review.getStatus());
        assertEquals(0, review.getReportCount());

        // Test DISMISS
        reviewService.moderateReview("rev_1", "DISMISS", "Reports dismissed", adminUser);
        verify(reportRepository, atLeastOnce()).findByContentId("rev_1");
    }

    @Test
    @DisplayName("Star rating distribution and percentage calculation")
    void testReviewStatsCalculation() {
        List<Review> reviews = new ArrayList<>();
        Review r1 = new Review(); r1.setRating(5); r1.setStatus("APPROVED"); reviews.add(r1);
        Review r2 = new Review(); r2.setRating(5); r2.setStatus("APPROVED"); reviews.add(r2);
        Review r3 = new Review(); r3.setRating(4); r3.setStatus("APPROVED"); reviews.add(r3);
        Review r4 = new Review(); r4.setRating(3); r4.setStatus("APPROVED"); reviews.add(r4);

        when(reviewRepository.findByTargetTypeAndTargetIdAndStatus("HOTEL", "hotel_1", "APPROVED"))
                .thenReturn(reviews);

        ReviewStatsDTO stats = reviewService.getReviewStats("HOTEL", "hotel_1");
        assertEquals(4, stats.getTotalReviews());
        // (5 + 5 + 4 + 3) / 4 = 17 / 4 = 4.25 -> rounded to 4.3
        assertEquals(4.3, stats.getAverageRating());
        assertEquals(2, stats.getRatingDistribution().get(5));
        assertEquals(50.0, stats.getRatingPercentages().get(5));
        assertEquals(25.0, stats.getRatingPercentages().get(4));
        assertEquals(25.0, stats.getRatingPercentages().get(3));
        assertEquals(0.0, stats.getRatingPercentages().get(2));
        assertEquals(0.0, stats.getRatingPercentages().get(1));
    }

    @Test
    @DisplayName("Concurrent duplicate review save throws IllegalStateException")
    void testConcurrentDuplicateReviewProtection() {
        when(hotelRepository.findById("hotel_1")).thenReturn(Optional.of(testHotel));

        Booking booking = new Booking();
        booking.setId("booking_res_1");
        booking.setType("Hotel");
        booking.setBookingId("hotel_1");
        booking.setBookingStatus("CONFIRMED");
        testUser.getBookings().add(booking);

        when(reviewRepository.findByBookingId("booking_res_1")).thenReturn(Optional.empty());
        when(reviewRepository.save(any(Review.class)))
                .thenThrow(new org.springframework.dao.DuplicateKeyException("E11000 duplicate key error"));

        CreateReviewRequest req = new CreateReviewRequest();
        req.setRating(5);
        req.setComment("Concurrent attempt review");
        req.setTargetType("HOTEL");
        req.setTargetId("hotel_1");
        req.setBookingId("booking_res_1");

        assertThrows(IllegalStateException.class, () -> reviewService.createReview(testUser, req));
    }

    @Test
    @DisplayName("Concurrent duplicate report save throws IllegalStateException")
    void testConcurrentDuplicateReportProtection() {
        Review review = new Review();
        review.setId("rev_1");
        when(reviewRepository.findById("rev_1")).thenReturn(Optional.of(review));

        ReviewReportRequest validReport = new ReviewReportRequest();
        validReport.setReason("Spam");

        when(reportRepository.findByContentIdAndReporterUserId("rev_1", "user_123")).thenReturn(Optional.empty());
        when(reportRepository.save(any(ReviewReport.class)))
                .thenThrow(new org.springframework.dao.DuplicateKeyException("E11000 duplicate key error"));

        assertThrows(IllegalStateException.class, () -> reviewService.reportContent(testUser, "rev_1", "REVIEW", validReport));
    }

    @Test
    @DisplayName("Concurrent duplicate helpful vote handles DuplicateKeyException gracefully")
    void testConcurrentDuplicateVoteProtection() {
        Review review = new Review();
        review.setId("rev_1");
        review.setUserId("user_123");
        review.setHelpfulCount(1);
        when(reviewRepository.findById("rev_1")).thenReturn(Optional.of(review));

        when(voteRepository.findByReviewIdAndUserId("rev_1", "user_456")).thenReturn(Optional.empty());
        when(voteRepository.save(any(ReviewVote.class)))
                .thenThrow(new org.springframework.dao.DuplicateKeyException("E11000 duplicate key error"));

        Map<String, Object> result = reviewService.toggleHelpfulVote(otherUser, "rev_1");
        assertNotNull(result);
        assertTrue((Boolean) result.get("votedHelpful"));
    }
}

