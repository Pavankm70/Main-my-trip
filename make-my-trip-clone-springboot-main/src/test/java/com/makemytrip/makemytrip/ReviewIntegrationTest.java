package com.makemytrip.makemytrip;

import com.makemytrip.makemytrip.controllers.AdminReviewController;
import com.makemytrip.makemytrip.controllers.ReviewController;
import com.makemytrip.makemytrip.controllers.UserController;
import com.makemytrip.makemytrip.models.*;
import com.makemytrip.makemytrip.models.Users.Booking;
import com.makemytrip.makemytrip.repositories.*;
import com.makemytrip.makemytrip.services.AuthSessionService;
import com.makemytrip.makemytrip.services.FileStorageService;
import com.makemytrip.makemytrip.services.ReviewService;
import com.makemytrip.makemytrip.services.UserServices;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockMultipartFile;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = MakemytripApplication.class)
public class ReviewIntegrationTest {

    @Autowired
    private ReviewController reviewController;

    @Autowired
    private AdminReviewController adminReviewController;

    @Autowired
    private UserController userController;

    @Autowired
    private ReviewService reviewService;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private AuthSessionService authSessionService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FlightRepository flightRepository;

    @Autowired
    private HotelRepository hotelRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private ReviewReplyRepository replyRepository;

    @Autowired
    private ReviewReportRepository reportRepository;

    @Autowired
    private ReviewVoteRepository voteRepository;

    @Autowired
    private UserServices userServices;

    private Users testUser;
    private Users otherUser;
    private Users adminUser;
    private String userSessionToken;
    private String adminSessionToken;
    private Hotel testHotel;
    private Flight testFlight;
    private String bookingResId;
    private String testSuffix;

    @BeforeEach
    void setupIsolatedData() {
        testSuffix = UUID.randomUUID().toString().substring(0, 8);

        // 1. Create primary test user
        testUser = new Users();
        testUser.setFirstName("Reviewer");
        testUser.setLastName("User");
        testUser.setEmail("reviewer_" + testSuffix + "@test.local");
        testUser.setPassword("Password123!");
        testUser.setRole("USER");
        testUser.setPhoneNumber("1122334455");
        testUser = userServices.signup(testUser);
        userSessionToken = authSessionService.createSession(testUser);

        // 2. Create second user
        otherUser = new Users();
        otherUser.setFirstName("Second");
        otherUser.setLastName("User");
        otherUser.setEmail("second_" + testSuffix + "@test.local");
        otherUser.setPassword("Password123!");
        otherUser.setRole("USER");
        otherUser.setPhoneNumber("5544332211");
        otherUser = userServices.signup(otherUser);

        // 3. Create admin user
        adminUser = new Users();
        adminUser.setFirstName("Admin");
        adminUser.setLastName("Moderator");
        adminUser.setEmail("admin_" + testSuffix + "@test.local");
        adminUser.setPassword("AdminPass123!");
        adminUser.setRole("ADMIN");
        adminUser.setPhoneNumber("9998887776");
        adminUser = userServices.signup(adminUser);
        adminSessionToken = authSessionService.createSession(adminUser);

        // 4. Create test hotel
        testHotel = new Hotel();
        testHotel.sethotelName("Test Azure Resort " + testSuffix);
        testHotel.setLocation("Goa");
        testHotel.setPricePerNight(4500.0);
        testHotel.setAvailableRooms(20);
        testHotel = hotelRepository.save(testHotel);

        // 5. Create test flight
        testFlight = new Flight();
        testFlight.setFlightName("AirTest " + testSuffix);
        testFlight.setFrom("DEL");
        testFlight.setTo("GOI");
        testFlight.setPrice(3500.0);
        testFlight.setAvailableSeats(30);
        testFlight = flightRepository.save(testFlight);

        // 6. Give testUser a confirmed hotel booking
        bookingResId = UUID.randomUUID().toString();
        Booking hotelBooking = new Booking();
        hotelBooking.setId(bookingResId);
        hotelBooking.setType("Hotel");
        hotelBooking.setBookingId(testHotel.getId());
        hotelBooking.setBookingStatus("CONFIRMED");
        hotelBooking.setTotalPrice(4500.0);
        hotelBooking.setOriginalAmount(4500.0);
        testUser.getBookings().add(hotelBooking);
        userRepository.save(testUser);
    }

    @AfterEach
    void cleanupTestData() {
        if (testHotel != null && testHotel.getId() != null) {
            hotelRepository.deleteById(testHotel.getId());
        }
        if (testFlight != null && testFlight.getId() != null) {
            flightRepository.deleteById(testFlight.getId());
        }
        if (testUser != null && testUser.getId() != null) {
            userRepository.deleteById(testUser.getId());
        }
        if (otherUser != null && otherUser.getId() != null) {
            userRepository.deleteById(otherUser.getId());
        }
        if (adminUser != null && adminUser.getId() != null) {
            userRepository.deleteById(adminUser.getId());
        }
    }

    private MockHttpServletRequest buildRequest(String sessionToken) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        if (sessionToken != null) {
            request.setCookies(new jakarta.servlet.http.Cookie(AuthSessionService.SESSION_COOKIE_NAME, sessionToken));
            String csrf = authSessionService.getOrCreateCsrfToken(sessionToken);
            request.addHeader(AuthSessionService.CSRF_HEADER_NAME, csrf);
        }
        return request;
    }

    @Test
    @DisplayName("HttpOnly Cookie Authentication and Token Removal from JSON Body")
    void testHttpOnlyCookieAuthentication() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        UserController.LoginRequest loginReq = new UserController.LoginRequest();
        loginReq.setEmail(testUser.getEmail());
        loginReq.setPassword("Password123!");

        ResponseEntity<Users> response = userController.login(request, loginReq, null, null);
        assertEquals(200, response.getStatusCode().value());

        // Verify Set-Cookie header contains MK_SESSION and HttpOnly
        List<String> cookies = response.getHeaders().get("Set-Cookie");
        assertNotNull(cookies);
        boolean foundSessionCookie = false;
        boolean foundCsrfCookie = false;
        for (String c : cookies) {
            if (c.contains("MK_SESSION")) {
                foundSessionCookie = true;
                assertTrue(c.contains("HttpOnly"));
                assertTrue(c.contains("SameSite=Lax"));
            }
            if (c.contains("XSRF-TOKEN")) {
                foundCsrfCookie = true;
                assertFalse(c.contains("HttpOnly")); // Must be readable by frontend JavaScript
            }
        }
        assertTrue(foundSessionCookie, "MK_SESSION cookie must be set");
        assertTrue(foundCsrfCookie, "XSRF-TOKEN cookie must be set");

        // Verify user object in JSON response body has token cleared (null)
        assertNotNull(response.getBody());
        assertNull(response.getBody().getToken(), "Raw session token must not be exposed in JSON response");
    }

    @Test
    @DisplayName("Secure flag enabled on MK_SESSION in HTTPS and reverse-proxy production")
    void testSecureFlagOnHttpsProduction() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setSecure(true);
        request.addHeader("X-Forwarded-Proto", "https");

        UserController.LoginRequest loginReq = new UserController.LoginRequest();
        loginReq.setEmail(testUser.getEmail());
        loginReq.setPassword("Password123!");

        ResponseEntity<Users> response = userController.login(request, loginReq, null, null);
        assertEquals(200, response.getStatusCode().value());

        List<String> cookies = response.getHeaders().get("Set-Cookie");
        assertNotNull(cookies);
        boolean sessionSecure = false;
        boolean csrfSecure = false;
        for (String c : cookies) {
            if (c.contains("MK_SESSION")) {
                sessionSecure = c.contains("Secure");
            }
            if (c.contains("XSRF-TOKEN")) {
                csrfSecure = c.contains("Secure");
            }
        }
        assertTrue(sessionSecure, "MK_SESSION must have Secure flag in HTTPS");
        assertTrue(csrfSecure, "XSRF-TOKEN must have Secure flag in HTTPS");
    }

    @Test
    @DisplayName("Photo Upload Magic Bytes Security Validation")
    void testPhotoUploadMagicBytesValidation() {
        MockHttpServletRequest request = buildRequest(userSessionToken);

        // Valid JPEG bytes: FF D8 FF E0
        byte[] validJpeg = new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0x00, 0x10, 0x4A, 0x46};
        MockMultipartFile jpegFile = new MockMultipartFile("file", "vacation.jpg", "image/jpeg", validJpeg);
        ResponseEntity<Map<String, String>> jpegRes = reviewController.uploadPhoto(request, jpegFile);
        assertEquals(200, jpegRes.getStatusCode().value());
        assertTrue(jpegRes.getBody().get("photoUrl").startsWith("/uploads/reviews/"));

        // Invalid fake image with .jpg extension containing executable/script payload
        byte[] fakeExe = "MZThisIsNotAnImageExecutablePayload".getBytes();
        MockMultipartFile fakeFile = new MockMultipartFile("file", "malicious.jpg", "image/jpeg", fakeExe);
        assertThrows(IllegalArgumentException.class, () -> reviewController.uploadPhoto(request, fakeFile));
    }

    @Test
    @DisplayName("Complete Review Lifecycle: Create, List, Filter, Vote, Reply, Report, Moderate")
    void testFullReviewLifecycle() {
        MockHttpServletRequest userReq = buildRequest(userSessionToken);
        MockHttpServletRequest adminReq = buildRequest(adminSessionToken);

        // 1. Create a review with booking validation
        CreateReviewRequest createReq = new CreateReviewRequest();
        createReq.setTargetType("HOTEL");
        createReq.setTargetId(testHotel.getId());
        createReq.setBookingId(bookingResId);
        createReq.setRating(5);
        createReq.setTitle("Stunning Experience");
        createReq.setComment("The beach view was breathtaking and staff was polite.");
        createReq.setPhotos(List.of("/uploads/reviews/sample1.jpg"));

        ResponseEntity<ReviewDTO> createRes = reviewController.createReview(userReq, createReq);
        assertEquals(201, createRes.getStatusCode().value());
        ReviewDTO createdDto = createRes.getBody();
        assertNotNull(createdDto);
        assertNotNull(createdDto.getId());
        assertEquals(5, createdDto.getRating());
        String reviewId = createdDto.getId();

        // 2. Query reviews with sorting and rating filter
        ResponseEntity<Page<ReviewDTO>> listRes = reviewController.getReviews(
                userReq, "HOTEL", testHotel.getId(), 5, false, "NEWEST", 0, 10);
        assertEquals(200, listRes.getStatusCode().value());
        assertEquals(1, listRes.getBody().getTotalElements());

        // 3. Query stats
        ResponseEntity<ReviewStatsDTO> statsRes = reviewController.getReviewStats("HOTEL", testHotel.getId());
        assertEquals(200, statsRes.getStatusCode().value());
        assertEquals(1, statsRes.getBody().getTotalReviews());
        assertEquals(5.0, statsRes.getBody().getAverageRating());

        // 4. Other user votes helpful
        String otherToken = authSessionService.createSession(otherUser);
        MockHttpServletRequest otherReq = buildRequest(otherToken);
        ResponseEntity<Map<String, Object>> voteRes = reviewController.toggleHelpfulVote(otherReq, reviewId);
        assertEquals(200, voteRes.getStatusCode().value());
        assertTrue((Boolean) voteRes.getBody().get("votedHelpful"));
        assertEquals(1, voteRes.getBody().get("helpfulCount"));

        // 5. Add a reply to the review
        ResponseEntity<ReviewReply> replyRes = reviewController.addReply(
                otherReq, reviewId, Map.of("comment", "Glad to hear that, thinking of going next month!"));
        assertEquals(201, replyRes.getStatusCode().value());
        ReviewReply reply = replyRes.getBody();
        assertNotNull(reply);
        String replyId = reply.getId();

        // 6. Report the review
        ReviewReportRequest reportReq = new ReviewReportRequest();
        reportReq.setReason("Spam");
        reportReq.setDetails("Suspicious marketing patterns");
        ResponseEntity<Map<String, Object>> repRes = reviewController.reportReview(otherReq, reviewId, reportReq);
        assertEquals(200, repRes.getStatusCode().value());

        // 7. Admin views reports
        ResponseEntity<List<Map<String, Object>>> reportsRes = adminReviewController.getReportedContent(adminReq, "PENDING");
        assertEquals(200, reportsRes.getStatusCode().value());
        assertFalse(reportsRes.getBody().isEmpty());

        // 8. Admin moderates review: HIDE then APPROVE
        ModerationActionRequest hideReq = new ModerationActionRequest("HIDE", "Temporarily hidden for review");
        ResponseEntity<Map<String, String>> hideRes = adminReviewController.moderateReview(adminReq, reviewId, hideReq);
        assertEquals(200, hideRes.getStatusCode().value());

        ModerationActionRequest approveReq = new ModerationActionRequest("APPROVE", "Verified authentic review");
        ResponseEntity<Map<String, String>> approveRes = adminReviewController.moderateReview(adminReq, reviewId, approveReq);
        assertEquals(200, approveRes.getStatusCode().value());

        // 9. Clean up review
        reviewController.deleteReply(otherReq, replyId);
        reviewController.deleteReview(userReq, reviewId);
    }
}
