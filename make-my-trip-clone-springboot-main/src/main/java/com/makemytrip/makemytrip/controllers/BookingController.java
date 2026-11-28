package com.makemytrip.makemytrip.controllers;

import com.makemytrip.makemytrip.models.CancellationRequest;
import com.makemytrip.makemytrip.models.RefundCalculationResult;
import com.makemytrip.makemytrip.models.Users;
import com.makemytrip.makemytrip.services.AuthSessionService;
import com.makemytrip.makemytrip.services.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/booking")
@CrossOrigin(origins = {"http://localhost:3000", "http://127.0.0.1:3000"}, allowCredentials = "true")
public class BookingController {
    @Autowired
    private BookingService bookingService;

    @Autowired
    private AuthSessionService authSessionService;

    @PostMapping("/flight")
    public Users.Booking bookFlight(@RequestParam String userId,@RequestParam String flightId,@RequestParam int seats,@RequestParam double price){
        return bookingService.bookFlight(userId,flightId,seats,price);
    }

    @PostMapping("/hotel")
    public Users.Booking bookhotel (@RequestParam String userId,@RequestParam String hotelId,@RequestParam int rooms,@RequestParam double price){
        return bookingService.bookhotel(userId,hotelId,rooms,price);
    }

    @GetMapping("/cancel/preview")
    public ResponseEntity<RefundCalculationResult> previewCancellation(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestParam(required = false) String userId,
            @RequestParam String bookingId) {
        Users currentUser = authSessionService.authenticate(authHeader);

        // Enforce ownership: reject attempts to preview another user's booking
        if (userId != null && !userId.trim().isEmpty() && !userId.trim().equals(currentUser.getId())) {
            throw new SecurityException("Cross-user access denied: cannot preview another user's booking");
        }

        boolean bookingBelongsToUser = currentUser.getBookings() != null && currentUser.getBookings().stream()
                .anyMatch(b -> (b.getId() != null && b.getId().equals(bookingId)) || (b.getBookingId() != null && b.getBookingId().equals(bookingId)));
        if (!bookingBelongsToUser) {
            throw new SecurityException("Cross-user access denied: booking does not belong to the authenticated user");
        }

        RefundCalculationResult result = bookingService.previewCancellation(currentUser.getId(), bookingId);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/cancel")
    public ResponseEntity<Users.Booking> cancelBooking(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody CancellationRequest request) {
        Users currentUser = authSessionService.authenticate(authHeader);

        if (request == null) {
            throw new IllegalArgumentException("Cancellation request body is required");
        }

        // Prevent cross-user cancellation: do not trust client-supplied userId
        if (request.getUserId() != null && !request.getUserId().trim().isEmpty() && !request.getUserId().trim().equals(currentUser.getId())) {
            throw new SecurityException("Cross-user access denied: cannot cancel another user's booking");
        }

        boolean bookingBelongsToUser = currentUser.getBookings() != null && currentUser.getBookings().stream()
                .anyMatch(b -> (b.getId() != null && b.getId().equals(request.getBookingId())) || (b.getBookingId() != null && b.getBookingId().equals(request.getBookingId())));
        if (!bookingBelongsToUser) {
            throw new SecurityException("Cross-user access denied: booking does not belong to the authenticated user");
        }

        request.setUserId(currentUser.getId());
        Users.Booking cancelledBooking = bookingService.cancelBooking(request);
        return ResponseEntity.ok(cancelledBooking);
    }

    @GetMapping("/refunds")
    public ResponseEntity<List<Users.Booking>> getUserRefunds(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestParam(required = false) String userId) {
        Users currentUser = authSessionService.authenticate(authHeader);

        // Enforce ownership: reject attempts to list another user's refunds
        if (userId != null && !userId.trim().isEmpty() && !userId.trim().equals(currentUser.getId())) {
            throw new SecurityException("Cross-user access denied: cannot list another user's refunds");
        }

        List<Users.Booking> refunds = bookingService.getUserRefunds(currentUser.getId());
        return ResponseEntity.ok(refunds);
    }

    @GetMapping("/refunds/{refundId}")
    public ResponseEntity<Users.Booking> getRefundDetails(
            @PathVariable String refundId,
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestParam(required = false) String userId) {
        Users currentUser = authSessionService.authenticate(authHeader);

        // Enforce ownership: reject attempts to view another user's refund details
        if (userId != null && !userId.trim().isEmpty() && !userId.trim().equals(currentUser.getId())) {
            throw new SecurityException("Cross-user access denied: cannot view another user's refund details");
        }

        Users.Booking refund = bookingService.getRefundDetails(currentUser.getId(), refundId);
        return ResponseEntity.ok(refund);
    }
}
