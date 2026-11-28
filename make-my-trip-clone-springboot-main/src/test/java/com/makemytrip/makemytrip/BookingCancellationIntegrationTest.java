package com.makemytrip.makemytrip;

import com.makemytrip.makemytrip.controllers.AdminController;
import com.makemytrip.makemytrip.controllers.BookingController;
import com.makemytrip.makemytrip.exceptions.UnauthorizedException;
import com.makemytrip.makemytrip.models.*;
import com.makemytrip.makemytrip.models.Users.Booking;
import com.makemytrip.makemytrip.repositories.FlightRepository;
import com.makemytrip.makemytrip.repositories.HotelRepository;
import com.makemytrip.makemytrip.repositories.UserRepository;
import com.makemytrip.makemytrip.services.AuthSessionService;
import com.makemytrip.makemytrip.services.BookingService;
import com.makemytrip.makemytrip.services.RefundCalculationService;
import com.makemytrip.makemytrip.services.UserServices;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = MakemytripApplication.class)
public class BookingCancellationIntegrationTest {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private RefundCalculationService refundCalculationService;

    @Autowired
    private UserServices userServices;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FlightRepository flightRepository;

    @Autowired
    private HotelRepository hotelRepository;

    @Autowired
    private BookingController bookingController;

    @Autowired
    private AdminController adminController;

    @Autowired
    private AuthSessionService authSessionService;

    private Users testUser;
    private Users otherUser;
    private Users adminUser;
    private String userToken;
    private String otherToken;
    private String adminToken;
    private Flight testFlight;
    private Hotel testHotel;

    @BeforeEach
    void setupIsolatedTestData() {
        String testSuffix = UUID.randomUUID().toString().substring(0, 8);

        // 1. Create primary test user
        testUser = new Users();
        testUser.setFirstName("Alice");
        testUser.setLastName("Tester");
        testUser.setEmail("alice_" + testSuffix + "@test.local");
        testUser.setPassword("Password123!");
        testUser.setRole("USER");
        testUser.setPhoneNumber("1234567890");
        testUser = userServices.signup(testUser);

        // 2. Create second user (for unauthorized ownership checks)
        otherUser = new Users();
        otherUser.setFirstName("Bob");
        otherUser.setLastName("Tester");
        otherUser.setEmail("bob_" + testSuffix + "@test.local");
        otherUser.setPassword("Password123!");
        otherUser.setRole("USER");
        otherUser.setPhoneNumber("0987654321");
        otherUser = userServices.signup(otherUser);

        // 3. Create admin user
        adminUser = new Users();
        adminUser.setFirstName("Admin");
        adminUser.setLastName("Supervisor");
        adminUser.setEmail("admin_" + testSuffix + "@test.local");
        adminUser.setPassword("AdminPass123!");
        adminUser.setRole("ADMIN");
        adminUser.setPhoneNumber("5555555555");
        adminUser = userServices.signup(adminUser);

        // Generate verified server-side session tokens
        userToken = authSessionService.createSession(testUser);
        otherToken = authSessionService.createSession(otherUser);
        adminToken = authSessionService.createSession(adminUser);

        // 4. Create test flight inventory
        testFlight = new Flight();
        testFlight.setFlightName("AirTest " + testSuffix);
        testFlight.setFrom("DEL");
        testFlight.setTo("BOM");
        testFlight.setDepartureTime("10:00 AM");
        testFlight.setArrivalTime("12:00 PM");
        testFlight.setPrice(5000.0);
        testFlight.setAvailableSeats(50);
        testFlight = flightRepository.save(testFlight);

        // 5. Create test hotel inventory
        testHotel = new Hotel();
        testHotel.sethotelName("Grand Test Hotel " + testSuffix);
        testHotel.setLocation("Goa");
        testHotel.setPricePerNight(6000.0);
        testHotel.setAvailableRooms(20);
        testHotel.setamenities("WiFi, Pool");
        testHotel = hotelRepository.save(testHotel);
    }

    @Test
    @DisplayName("Test 1: User can view their bookings")
    void test1_userCanViewBookings() {
        bookingService.bookFlight(testUser.getId(), testFlight.getId(), 2, 10000.0);
        Users fresh = userRepository.findById(testUser.getId()).orElseThrow();
        assertNotNull(fresh.getBookings());
        assertEquals(1, fresh.getBookings().size());
        assertEquals("Flight", fresh.getBookings().get(0).getType());
    }

    @Test
    @DisplayName("Test 2 & 12: User can cancel flight booking and flight seats are restored exactly once")
    void test2_and_12_cancelFlightBookingAndRestoreInventory() {
        Booking booked = bookingService.bookFlight(testUser.getId(), testFlight.getId(), 3, 15000.0);
        Flight afterBooking = flightRepository.findById(testFlight.getId()).orElseThrow();
        assertEquals(47, afterBooking.getAvailableSeats(), "Seats must decrement from 50 to 47");

        CancellationRequest req = new CancellationRequest(
                testUser.getId(),
                booked.getId(),
                CancellationReason.CHANGE_IN_TRAVEL_PLANS,
                "Need to reschedule"
        );
        Booking cancelled = bookingService.cancelBooking(req);

        assertEquals("CANCELLED", cancelled.getBookingStatus());
        assertEquals(CancellationReason.CHANGE_IN_TRAVEL_PLANS, cancelled.getCancellationReason());
        assertNotNull(cancelled.getRefundId());

        Flight afterCancel = flightRepository.findById(testFlight.getId()).orElseThrow();
        assertEquals(50, afterCancel.getAvailableSeats(), "Seats must be restored exactly once from 47 back to 50");
    }

    @Test
    @DisplayName("Test 3 & 13: User can cancel hotel booking and hotel rooms are restored exactly once")
    void test3_and_13_cancelHotelBookingAndRestoreInventory() {
        Booking booked = bookingService.bookhotel(testUser.getId(), testHotel.getId(), 2, 12000.0);
        Hotel afterBooking = hotelRepository.findById(testHotel.getId()).orElseThrow();
        assertEquals(18, afterBooking.getAvailableRooms(), "Rooms must decrement from 20 to 18");

        CancellationRequest req = new CancellationRequest(
                testUser.getId(),
                booked.getId(),
                CancellationReason.FOUND_A_BETTER_ALTERNATIVE,
                "Found closer hotel"
        );
        Booking cancelled = bookingService.cancelBooking(req);

        assertEquals("CANCELLED", cancelled.getBookingStatus());
        Hotel afterCancel = hotelRepository.findById(testHotel.getId()).orElseThrow();
        assertEquals(20, afterCancel.getAvailableRooms(), "Rooms must be restored exactly once from 18 back to 20");
    }

    @Test
    @DisplayName("Test 4 & 5: Predefined cancellation reason required; missing or invalid reason rejected")
    void test4_and_5_cancellationReasonValidation() {
        Booking booked = bookingService.bookFlight(testUser.getId(), testFlight.getId(), 1, 5000.0);

        // Missing reason
        CancellationRequest emptyReasonReq = new CancellationRequest(testUser.getId(), booked.getId(), "", "");
        assertThrows(IllegalArgumentException.class, () -> bookingService.cancelBooking(emptyReasonReq));

        // Invalid arbitrary reason
        CancellationRequest invalidReasonReq = new CancellationRequest(testUser.getId(), booked.getId(), "Arbitrary Unrecognized Reason", "");
        assertThrows(IllegalArgumentException.class, () -> bookingService.cancelBooking(invalidReasonReq));
    }

    @Test
    @DisplayName("Test 6: A booking belonging to another user cannot be cancelled by a different user")
    void test6_unauthorizedUserCannotCancelBooking() {
        Booking booked = bookingService.bookFlight(testUser.getId(), testFlight.getId(), 1, 5000.0);

        // otherUser attempts to cancel testUser's booking
        CancellationRequest maliciousReq = new CancellationRequest(
                otherUser.getId(),
                booked.getId(),
                CancellationReason.PERSONAL_REASONS,
                "Unauthorized attempt"
        );

        assertThrows(RuntimeException.class, () -> bookingService.cancelBooking(maliciousReq));

        // Verify booking remains confirmed
        Users freshUser = userRepository.findById(testUser.getId()).orElseThrow();
        assertEquals("CONFIRMED", freshUser.getBookings().get(0).getBookingStatus());
    }

    @Test
    @DisplayName("Test 7: A cancelled booking cannot be cancelled twice")
    void test7_cancelledBookingCannotBeCancelledTwice() {
        Booking booked = bookingService.bookFlight(testUser.getId(), testFlight.getId(), 2, 10000.0);
        CancellationRequest req = new CancellationRequest(testUser.getId(), booked.getId(), CancellationReason.MEDICAL_EMERGENCY, "");

        // First cancellation succeeds
        bookingService.cancelBooking(req);

        // Second cancellation attempt must throw IllegalStateException
        assertThrows(IllegalStateException.class, () -> bookingService.cancelBooking(req));
    }

    @Test
    @DisplayName("Test 8, 9, 11, 14: 50% refund calculated within 24h, uses original amount, status is PENDING")
    void test8_9_11_14_standard24HourRefundDetails() {
        Booking booked = bookingService.bookFlight(testUser.getId(), testFlight.getId(), 2, 10000.0);
        CancellationRequest req = new CancellationRequest(testUser.getId(), booked.getId(), CancellationReason.CHANGE_IN_TRAVEL_PLANS, "");
        Booking cancelled = bookingService.cancelBooking(req);

        assertEquals(10000.0, cancelled.getOriginalAmount());
        assertEquals(50.0, cancelled.getRefundPercentage());
        assertEquals(5000.0, cancelled.getRefundAmount());
        assertEquals(5000.0, cancelled.getNonRefundableAmount());
        assertEquals(RefundStatus.PENDING, cancelled.getRefundStatus());
        assertEquals(RefundCalculationService.POLICY_STANDARD_24H, cancelled.getRefundPolicyId());
    }

    @Test
    @DisplayName("Test 10: Unmatched policy period (>24h) is marked for manual policy review")
    void test10_unmatchedPeriodMarkedForReview() {
        Booking booked = bookingService.bookFlight(testUser.getId(), testFlight.getId(), 2, 10000.0);
        
        // Artificially simulate booking created 30 hours ago
        Users user = userRepository.findById(testUser.getId()).orElseThrow();
        for (Booking b : user.getBookings()) {
            if (booked.getId().equals(b.getId())) {
                b.setCreatedAt(Instant.now().minus(30, ChronoUnit.HOURS).toString());
            }
        }
        userRepository.save(user);

        CancellationRequest req = new CancellationRequest(testUser.getId(), booked.getId(), CancellationReason.CHANGE_IN_TRAVEL_PLANS, "");
        Booking cancelled = bookingService.cancelBooking(req);

        assertEquals(RefundStatus.REQUIRES_REVIEW, cancelled.getRefundStatus());
        assertEquals(RefundCalculationService.POLICY_MANUAL_REVIEW, cancelled.getRefundPolicyId());
        assertEquals(0.0, cancelled.getRefundAmount());
        assertEquals(10000.0, cancelled.getNonRefundableAmount());
    }

    @Test
    @DisplayName("Test 15 & 16: Admin can update refund status, unauthorized non-admin rejected")
    void test15_and_16_adminRefundStatusUpdates() {
        Booking booked = bookingService.bookFlight(testUser.getId(), testFlight.getId(), 1, 5000.0);
        CancellationRequest req = new CancellationRequest(testUser.getId(), booked.getId(), CancellationReason.CHANGE_IN_TRAVEL_PLANS, "");
        Booking cancelled = bookingService.cancelBooking(req);
        String refundId = cancelled.getRefundId();

        // Unauthorized regular user attempts to update refund status
        assertThrows(SecurityException.class, () -> {
            bookingService.updateRefundStatus(testUser.getId(), refundId, RefundStatus.PROCESSED, "Unauthorized note");
        });

        // Authorized admin user updates to PROCESSED
        Booking processed = bookingService.updateRefundStatus(adminUser.getId(), refundId, RefundStatus.PROCESSED, "Approved for bank payout");
        assertEquals(RefundStatus.PROCESSED, processed.getRefundStatus());

        // Authorized admin completes refund
        Booking completed = bookingService.updateRefundStatus(adminUser.getId(), refundId, RefundStatus.COMPLETED, "Bank transaction completed");
        assertEquals(RefundStatus.COMPLETED, completed.getRefundStatus());
    }

    @Test
    @DisplayName("Test 17: Refund timeline preview")
    void test17_refundTimelinePreview() {
        Booking booked = bookingService.bookFlight(testUser.getId(), testFlight.getId(), 1, 5000.0);
        RefundCalculationResult preview = bookingService.previewCancellation(testUser.getId(), booked.getId());
        assertNotNull(preview.getExpectedTimeline());
        assertTrue(preview.getExpectedTimeline().contains("business days"));
    }

    @Test
    @DisplayName("Test 18, 19, 20: Existing auth, search, and booking workflows still function seamlessly")
    void test18_19_20_existingFunctionalityPreserved() {
        // Registration already verified in @BeforeEach setup
        // Verify login
        Users loginSuccess = userServices.login(testUser.getEmail(), "Password123!");
        assertNotNull(loginSuccess);
        assertNull(userServices.login(testUser.getEmail(), "WrongPassword"));

        // Verify searches
        List<Flight> flights = flightRepository.findAll();
        assertFalse(flights.isEmpty());
        List<Hotel> hotels = hotelRepository.findAll();
        assertFalse(hotels.isEmpty());

        // Verify normal booking flow
        Booking normalBooking = bookingService.bookFlight(testUser.getId(), testFlight.getId(), 1, 5000.0);
        assertNotNull(normalBooking);
        assertEquals("CONFIRMED", normalBooking.getBookingStatus());
    }

    @Test
    @DisplayName("Test 21: Missing and invalid authentication tokens rejected with Unauthorized (401)")
    void test21_missingAndInvalidAuthenticationRejected() {
        Booking booked = bookingService.bookFlight(testUser.getId(), testFlight.getId(), 1, 5000.0);

        // Missing Authorization header on customer endpoints
        assertThrows(UnauthorizedException.class, () -> {
            bookingController.previewCancellation(null, testUser.getId(), booked.getId());
        });
        assertThrows(UnauthorizedException.class, () -> {
            bookingController.cancelBooking(null, new CancellationRequest(testUser.getId(), booked.getId(), CancellationReason.CHANGE_IN_TRAVEL_PLANS, ""));
        });
        assertThrows(UnauthorizedException.class, () -> {
            bookingController.getUserRefunds(null, testUser.getId());
        });

        // Invalid Authorization token on customer endpoints
        assertThrows(UnauthorizedException.class, () -> {
            bookingController.previewCancellation("Bearer invalid_token_xyz", testUser.getId(), booked.getId());
        });

        // Missing and invalid on admin endpoints
        assertThrows(UnauthorizedException.class, () -> {
            adminController.getallrefunds(null, null);
        });
        assertThrows(UnauthorizedException.class, () -> {
            adminController.getallrefunds("Bearer fake_admin_token", null);
        });
    }

    @Test
    @DisplayName("Test 22: Non-admin users rejected from admin endpoints with Forbidden (403)")
    void test22_nonAdminAccessToAdminEndpointsRejected() {
        // Authenticated non-admin user attempts to access admin refunds
        assertThrows(SecurityException.class, () -> {
            adminController.getallrefunds("Bearer " + userToken, null);
        });

        // Authenticated non-admin user attempts to update refund status
        RefundStatusUpdateRequest updateReq = new RefundStatusUpdateRequest(testUser.getId(), RefundStatus.PROCESSED, "Unauthorized");
        assertThrows(SecurityException.class, () -> {
            adminController.updaterefundstatus("REF-NONEXISTENT", "Bearer " + userToken, updateReq);
        });
    }

    @Test
    @DisplayName("Test 23: Cross-user cancellation and preview blocked with Forbidden (403)")
    void test23_crossUserCancellationAndPreviewBlocked() {
        Booking testUserBooking = bookingService.bookFlight(testUser.getId(), testFlight.getId(), 1, 5000.0);

        // otherUser attempts to preview testUser's booking
        assertThrows(SecurityException.class, () -> {
            bookingController.previewCancellation("Bearer " + otherToken, testUser.getId(), testUserBooking.getId());
        });

        // otherUser attempts to cancel testUser's booking
        CancellationRequest crossUserReq = new CancellationRequest(
                testUser.getId(),
                testUserBooking.getId(),
                CancellationReason.CHANGE_IN_TRAVEL_PLANS,
                "Malicious cancel"
        );
        assertThrows(SecurityException.class, () -> {
            bookingController.cancelBooking("Bearer " + otherToken, crossUserReq);
        });

        // otherUser attempts to list testUser's refunds
        assertThrows(SecurityException.class, () -> {
            bookingController.getUserRefunds("Bearer " + otherToken, testUser.getId());
        });
    }

    @Test
    @DisplayName("Test 24: Concurrent cancellation safety - inventory restored exactly once across simultaneous threads")
    void test24_concurrentCancellationSafety_atomicRestoration() throws InterruptedException {
        // Book 3 seats, decreasing available seats from 50 to 47
        Booking concurrentBooking = bookingService.bookFlight(testUser.getId(), testFlight.getId(), 3, 15000.0);
        Flight afterBooking = flightRepository.findById(testFlight.getId()).orElseThrow();
        assertEquals(47, afterBooking.getAvailableSeats());

        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch endGate = new CountDownLatch(threadCount);

        AtomicInteger successCounter = new AtomicInteger(0);
        AtomicInteger conflictCounter = new AtomicInteger(0);

        CancellationRequest cancelReq = new CancellationRequest(
                testUser.getId(),
                concurrentBooking.getId(),
                CancellationReason.CHANGE_IN_TRAVEL_PLANS,
                "Concurrent cancellation test"
        );

        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    startGate.await();
                    bookingService.cancelBooking(cancelReq);
                    successCounter.incrementAndGet();
                } catch (IllegalStateException e) {
                    conflictCounter.incrementAndGet();
                } catch (Exception e) {
                    // unexpected other exception
                } finally {
                    endGate.countDown();
                }
            });
        }

        // Release all threads simultaneously
        startGate.countDown();
        endGate.await();
        executor.shutdown();

        // Exactly ONE request must succeed and transition the booking
        assertEquals(1, successCounter.get(), "Exactly one concurrent cancellation must succeed");
        assertEquals(threadCount - 1, conflictCounter.get(), "All other concurrent attempts must be rejected with IllegalStateException");

        // Verify inventory: seats restored exactly once from 47 back to 50 (NOT 47 + 3*10 = 77)
        Flight afterCancel = flightRepository.findById(testFlight.getId()).orElseThrow();
        assertEquals(50, afterCancel.getAvailableSeats(), "Inventory must be restored exactly once under high concurrency");
    }

    @Test
    @DisplayName("Test 25: Refund status transition enforcement and audit trail recording")
    void test25_refundStatusTransitionEnforcement() {
        Booking booked = bookingService.bookFlight(testUser.getId(), testFlight.getId(), 1, 5000.0);
        Booking cancelled = bookingService.cancelBooking(new CancellationRequest(testUser.getId(), booked.getId(), CancellationReason.CHANGE_IN_TRAVEL_PLANS, ""));
        String refundId = cancelled.getRefundId();
        assertEquals(RefundStatus.PENDING, cancelled.getRefundStatus());

        // Valid transition: PENDING -> PROCESSED
        RefundStatusUpdateRequest toProcessed = new RefundStatusUpdateRequest(adminUser.getId(), RefundStatus.PROCESSED, "Approved payout batch");
        Booking processed = adminController.updaterefundstatus(refundId, "Bearer " + adminToken, toProcessed).getBody();
        assertNotNull(processed);
        assertEquals(RefundStatus.PROCESSED, processed.getRefundStatus());
        assertEquals(adminUser.getId(), processed.getRefundUpdatedBy());

        // Valid transition: PROCESSED -> COMPLETED
        RefundStatusUpdateRequest toCompleted = new RefundStatusUpdateRequest(adminUser.getId(), RefundStatus.COMPLETED, "Bank settlement confirmed");
        Booking completed = adminController.updaterefundstatus(refundId, "Bearer " + adminToken, toCompleted).getBody();
        assertNotNull(completed);
        assertEquals(RefundStatus.COMPLETED, completed.getRefundStatus());
        assertEquals(adminUser.getId(), completed.getRefundUpdatedBy());

        // Invalid transition: Terminal COMPLETED state cannot transition back to PENDING or PROCESSED
        RefundStatusUpdateRequest invalidReopen = new RefundStatusUpdateRequest(adminUser.getId(), RefundStatus.PENDING, "Illegal reopen attempt");
        assertThrows(IllegalStateException.class, () -> {
            adminController.updaterefundstatus(refundId, "Bearer " + adminToken, invalidReopen);
        });
    }
}

