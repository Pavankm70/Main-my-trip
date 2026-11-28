package com.makemytrip.makemytrip.services;
import com.makemytrip.makemytrip.models.*;
import com.makemytrip.makemytrip.models.Users.Booking;
import com.makemytrip.makemytrip.repositories.UserRepository;
import com.makemytrip.makemytrip.repositories.FlightRepository;
import com.makemytrip.makemytrip.repositories.HotelRepository;
import com.mongodb.client.result.UpdateResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class BookingService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FlightRepository flightRepository;

    @Autowired
    private HotelRepository hotelRepository;

    @Autowired
    private RefundCalculationService refundCalculationService;

    @Autowired
    private MongoTemplate mongoTemplate;

    public Booking bookFlight(String userId,String flightId,int seats,double price){
        if(seats <= 0){
            throw new RuntimeException("Invalid number of seats");
        }
        Optional<Users> usersOptional =userRepository.findById(userId);
        Optional<Flight> flightOptional =flightRepository.findById(flightId);
        if(usersOptional.isPresent() && flightOptional.isPresent()){
            Users user=usersOptional.get();
            Flight flight=flightOptional.get();
            if(flight.getAvailableSeats() >= seats){
                flight.setAvailableSeats(flight.getAvailableSeats()- seats);
                flightRepository.save(flight);

                double validatedPrice = price > 0 ? price : (flight.getPrice() * seats);
                Booking booking=new Booking();
                booking.setId(UUID.randomUUID().toString());
                booking.setType("Flight");
                booking.setBookingId(flightId);
                booking.setDate(LocalDate.now().toString());
                booking.setCreatedAt(Instant.now().toString());
                booking.setQuantity(seats);
                booking.setTotalPrice(validatedPrice);
                booking.setOriginalAmount(validatedPrice);
                booking.setBookingStatus("CONFIRMED");
                user.getBookings().add(booking);
                userRepository.save(user);
                return booking;
            }else {
                throw new RuntimeException("Not enough seats available");
            }
        }
        throw new RuntimeException("User or flight not found");
    }

    public Booking bookhotel(String userId,String hotelId,int rooms,double price){
        if(rooms <= 0){
            throw new RuntimeException("Invalid number of rooms");
        }
        Optional<Users> usersOptional =userRepository.findById(userId);
        Optional<Hotel> hotelOptional = hotelRepository.findById(hotelId);
        if(usersOptional.isPresent() && hotelOptional.isPresent()){
            Users user=usersOptional.get();
            Hotel hotel=hotelOptional.get();
            if(hotel.getAvailableRooms() >= rooms){
                hotel.setAvailableRooms(hotel.getAvailableRooms()- rooms);
                hotelRepository.save(hotel);

                double validatedPrice = price > 0 ? price : (hotel.getPricePerNight() * rooms);
                Booking booking=new Booking();
                booking.setId(UUID.randomUUID().toString());
                booking.setType("Hotel");
                booking.setBookingId(hotelId);
                booking.setDate(LocalDate.now().toString());
                booking.setCreatedAt(Instant.now().toString());
                booking.setQuantity(rooms);
                booking.setTotalPrice(validatedPrice);
                booking.setOriginalAmount(validatedPrice);
                booking.setBookingStatus("CONFIRMED");
                user.getBookings().add(booking);
                userRepository.save(user);
                return booking;
            }else {
                throw new RuntimeException("Not enough rooms available");
            }
        }
        throw new RuntimeException("User or hotel not found");
    }

    /**
     * Previews refund calculation without executing cancellation.
     */
    public RefundCalculationResult previewCancellation(String userId, String bookingIdentifier) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID is required");
        }
        if (bookingIdentifier == null || bookingIdentifier.trim().isEmpty()) {
            throw new IllegalArgumentException("Booking ID is required");
        }

        Users user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        Booking booking = findMatchingBooking(user, bookingIdentifier);
        if (booking == null) {
            throw new RuntimeException("Booking not found for user: " + userId + " with id: " + bookingIdentifier);
        }

        if ("CANCELLED".equalsIgnoreCase(booking.getBookingStatus())) {
            throw new IllegalStateException("Booking is already cancelled");
        }

        return refundCalculationService.calculateRefund(booking, Instant.now());
    }

    /**
     * Executes booking cancellation, restores inventory, and sets refund tracker state.
     */
    public synchronized Booking cancelBooking(CancellationRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Cancellation request body is required");
        }
        if (request.getUserId() == null || request.getUserId().trim().isEmpty()) {
            throw new IllegalArgumentException("User ID is required");
        }
        if (request.getBookingId() == null || request.getBookingId().trim().isEmpty()) {
            throw new IllegalArgumentException("Booking ID is required");
        }

        // Validate reason against predefined list
        if (!CancellationReason.isValid(request.getReason())) {
            throw new IllegalArgumentException("Invalid cancellation reason. Must be one of the predefined options.");
        }

        Users user = userRepository.findById(request.getUserId().trim())
                .orElseThrow(() -> new RuntimeException("User not found with id: " + request.getUserId()));

        Booking booking = findMatchingBooking(user, request.getBookingId().trim());
        if (booking == null) {
            throw new RuntimeException("Booking not found for user: " + request.getUserId() + " with id: " + request.getBookingId());
        }

        // Prevent double cancellation
        if ("CANCELLED".equalsIgnoreCase(booking.getBookingStatus())) {
            throw new IllegalStateException("Booking is already cancelled and cannot be cancelled again");
        }

        // Calculate refund
        Instant cancellationInstant = Instant.now();
        RefundCalculationResult calcResult = refundCalculationService.calculateRefund(booking, cancellationInstant);
        String refundId = "REF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String cancellationNote = request.getCancellationNote() != null ? request.getCancellationNote().trim() : "";

        // Atomic conditional update on MongoDB:
        // Transition from non-CANCELLED state to CANCELLED atomically in the database
        Criteria idMatch = booking.getId() != null
                ? Criteria.where("id").is(booking.getId())
                : Criteria.where("bookingId").is(booking.getBookingId());

        Criteria bookingElemCriteria = new Criteria().andOperator(
                idMatch,
                Criteria.where("bookingStatus").ne("CANCELLED")
        );

        Query atomicQuery = new Query(Criteria.where("_id").is(user.getId())
                .and("bookings").elemMatch(bookingElemCriteria));

        Update atomicUpdate = new Update()
                .set("bookings.$.bookingStatus", "CANCELLED")
                .set("bookings.$.cancellationReason", request.getReason().trim())
                .set("bookings.$.cancellationNote", cancellationNote)
                .set("bookings.$.cancelledAt", cancellationInstant.toString())
                .set("bookings.$.refundId", refundId)
                .set("bookings.$.refundStatus", calcResult.getStatus())
                .set("bookings.$.originalAmount", calcResult.getOriginalAmount())
                .set("bookings.$.refundPercentage", calcResult.getRefundPercentage())
                .set("bookings.$.refundAmount", calcResult.getRefundAmount())
                .set("bookings.$.nonRefundableAmount", calcResult.getNonRefundableAmount())
                .set("bookings.$.refundPolicyId", calcResult.getPolicyId())
                .set("bookings.$.expectedRefundAt", calcResult.getExpectedTimeline())
                .set("bookings.$.refundUpdatedAt", cancellationInstant.toString());

        UpdateResult result = mongoTemplate.updateFirst(atomicQuery, atomicUpdate, Users.class);

        // Ensure only ONE request can successfully transition the booking and restore inventory
        if (result.getModifiedCount() == 0) {
            Users fresh = userRepository.findById(user.getId()).orElse(user);
            Booking freshBooking = findMatchingBooking(fresh, request.getBookingId().trim());
            if (freshBooking != null && "CANCELLED".equalsIgnoreCase(freshBooking.getBookingStatus())) {
                throw new IllegalStateException("Booking is already cancelled and cannot be cancelled again");
            }
            throw new IllegalStateException("Concurrent cancellation conflict: booking state could not be updated");
        }

        // Restore inventory exactly once based on booking type
        restoreInventory(booking);

        // Update local object representation for response
        booking.setBookingStatus("CANCELLED");
        booking.setCancellationReason(request.getReason().trim());
        booking.setCancellationNote(cancellationNote);
        booking.setCancelledAt(cancellationInstant.toString());
        booking.setRefundId(refundId);
        booking.setRefundStatus(calcResult.getStatus());
        booking.setOriginalAmount(calcResult.getOriginalAmount());
        booking.setRefundPercentage(calcResult.getRefundPercentage());
        booking.setRefundAmount(calcResult.getRefundAmount());
        booking.setNonRefundableAmount(calcResult.getNonRefundableAmount());
        booking.setRefundPolicyId(calcResult.getPolicyId());
        booking.setExpectedRefundAt(calcResult.getExpectedTimeline());
        booking.setRefundUpdatedAt(cancellationInstant.toString());

        return booking;
    }

    /**
     * Retrieves all cancelled bookings and refund records for a user.
     */
    public List<Booking> getUserRefunds(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID is required");
        }
        Users user = userRepository.findById(userId.trim())
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        List<Booking> cancelledBookings = new ArrayList<>();
        if (user.getBookings() != null) {
            for (Booking b : user.getBookings()) {
                if ("CANCELLED".equalsIgnoreCase(b.getBookingStatus())) {
                    cancelledBookings.add(b);
                }
            }
        }
        return cancelledBookings;
    }

    /**
     * Retrieves a single refund by refundId for a specific user.
     */
    public Booking getRefundDetails(String userId, String refundId) {
        if (userId == null || refundId == null) {
            throw new IllegalArgumentException("User ID and Refund ID are required");
        }
        Users user = userRepository.findById(userId.trim())
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        if (user.getBookings() != null) {
            for (Booking b : user.getBookings()) {
                if (refundId.equalsIgnoreCase(b.getRefundId())) {
                    return b;
                }
            }
        }
        throw new RuntimeException("Refund not found with ID: " + refundId);
    }

    /**
     * Retrieves all refunds across the platform for administrative oversight.
     */
    public List<RefundSummaryDTO> getAllRefundsForAdmin(String adminUserId) {
        validateAdminUser(adminUserId);

        List<RefundSummaryDTO> summaries = new ArrayList<>();
        List<Users> allUsers = userRepository.findAll();

        for (Users u : allUsers) {
            if (u.getBookings() != null) {
                for (Booking b : u.getBookings()) {
                    if ("CANCELLED".equalsIgnoreCase(b.getBookingStatus())) {
                        RefundSummaryDTO dto = new RefundSummaryDTO();
                        dto.setUserId(u.getId());
                        dto.setUserEmail(u.getEmail());
                        dto.setUserName(u.getFirstName() + " " + u.getLastName());
                        dto.setBookingId(b.getId() != null ? b.getId() : b.getBookingId());
                        dto.setBookingType(b.getType());
                        dto.setRefundId(b.getRefundId());
                        dto.setRefundStatus(b.getRefundStatus());
                        dto.setOriginalAmount(b.getOriginalAmount() != null ? b.getOriginalAmount() : b.getTotalPrice());
                        dto.setRefundPercentage(b.getRefundPercentage() != null ? b.getRefundPercentage() : 0.0);
                        dto.setRefundAmount(b.getRefundAmount() != null ? b.getRefundAmount() : 0.0);
                        dto.setNonRefundableAmount(b.getNonRefundableAmount() != null ? b.getNonRefundableAmount() : 0.0);
                        dto.setCancellationReason(b.getCancellationReason());
                        dto.setCancellationNote(b.getCancellationNote());
                        dto.setCancelledAt(b.getCancelledAt());
                        dto.setExpectedRefundAt(b.getExpectedRefundAt());
                        dto.setRefundUpdatedAt(b.getRefundUpdatedAt());
                        dto.setRefundPolicyId(b.getRefundPolicyId());
                        dto.setRefundUpdatedBy(b.getRefundUpdatedBy());
                        summaries.add(dto);
                    }
                }
            }
        }
        return summaries;
    }

    /**
     * Authorized administrative update of refund status.
     * Enforces valid state machine transitions and audit notes.
     */
    public synchronized Booking updateRefundStatus(String adminUserId, String refundId, String newStatus, String note) {
        validateAdminUser(adminUserId);

        if (!RefundStatus.isValid(newStatus)) {
            throw new IllegalArgumentException("Invalid refund status: " + newStatus + ". Allowed: " + RefundStatus.ALL_STATUSES);
        }

        String targetStatus = newStatus.trim().toUpperCase();

        List<Users> allUsers = userRepository.findAll();
        for (Users u : allUsers) {
            if (u.getBookings() != null) {
                for (Booking b : u.getBookings()) {
                    if (refundId.equalsIgnoreCase(b.getRefundId())) {
                        String currentStatus = b.getRefundStatus();
                        if (!RefundStatus.isValidTransition(currentStatus, targetStatus)) {
                            throw new IllegalStateException("Invalid refund status transition from " + currentStatus + " to " + targetStatus);
                        }

                        b.setRefundStatus(targetStatus);
                        b.setRefundUpdatedAt(Instant.now().toString());
                        b.setRefundUpdatedBy(adminUserId);
                        if (note != null && !note.trim().isEmpty()) {
                            String currentNote = b.getCancellationNote() != null ? b.getCancellationNote() : "";
                            b.setCancellationNote(currentNote.isEmpty() ? note.trim() : currentNote + " | Admin Note: " + note.trim());
                        }
                        userRepository.save(u);
                        return b;
                    }
                }
            }
        }
        throw new RuntimeException("Refund record not found with ID: " + refundId);
    }

    private void validateAdminUser(String adminUserId) {
        if (adminUserId == null || adminUserId.trim().isEmpty()) {
            throw new SecurityException("Unauthorized: Admin user ID is required");
        }
        Users adminUser = userRepository.findById(adminUserId.trim())
                .orElseThrow(() -> new SecurityException("Unauthorized: Admin user not found"));

        if (!"ADMIN".equalsIgnoreCase(adminUser.getRole())) {
            throw new SecurityException("Unauthorized: User does not have administrative privileges");
        }
    }

    private void restoreInventory(Booking booking) {
        if ("Flight".equalsIgnoreCase(booking.getType())) {
            mongoTemplate.updateFirst(
                    Query.query(Criteria.where("_id").is(booking.getBookingId())),
                    new Update().inc("availableSeats", booking.getQuantity()),
                    Flight.class
            );
        } else if ("Hotel".equalsIgnoreCase(booking.getType())) {
            mongoTemplate.updateFirst(
                    Query.query(Criteria.where("_id").is(booking.getBookingId())),
                    new Update().inc("availableRooms", booking.getQuantity()),
                    Hotel.class
            );
        }
    }

    private Booking findMatchingBooking(Users user, String identifier) {
        if (user.getBookings() == null) {
            return null;
        }
        // First match by unique id
        for (Booking b : user.getBookings()) {
            if (b.getId() != null && b.getId().equals(identifier)) {
                return b;
            }
        }
        // Backward compatibility fallback to bookingId
        for (Booking b : user.getBookings()) {
            if (b.getBookingId() != null && b.getBookingId().equals(identifier)) {
                return b;
            }
        }
        return null;
    }
}