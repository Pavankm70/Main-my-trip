package com.makemytrip.makemytrip.services;

import com.makemytrip.makemytrip.models.RefundCalculationResult;
import com.makemytrip.makemytrip.models.RefundStatus;
import com.makemytrip.makemytrip.models.Users.Booking;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

@Service
public class RefundCalculationService {

    public static final String POLICY_STANDARD_24H = "STANDARD_24H_50_PERCENT";
    public static final String POLICY_MANUAL_REVIEW = "MANUAL_POLICY_REVIEW";

    @Value("${makemytrip.refund.standard-window-hours:24}")
    private long standardWindowHours;

    @Value("${makemytrip.refund.standard-percentage:50.0}")
    private double standardRefundPercentage;

    @Value("${makemytrip.refund.expected-timeline:Estimated 5-7 business days}")
    private String standardExpectedTimeline;

    @Value("${makemytrip.refund.review-timeline:Pending administrative policy review (1-2 business days)}")
    private String reviewExpectedTimeline;

    /**
     * Calculates the refund based on booking creation timestamp and the original booking amount.
     * Uses BigDecimal with standard 2 decimal places rounding to ensure financial accuracy.
     */
    public RefundCalculationResult calculateRefund(Booking booking, Instant cancellationTime) {
        if (booking == null) {
            throw new IllegalArgumentException("Booking cannot be null");
        }

        // 1. Determine original booking amount using BigDecimal
        double rawAmount = booking.getOriginalAmount() != null && booking.getOriginalAmount() > 0 
                ? booking.getOriginalAmount() 
                : booking.getTotalPrice();
        
        if (rawAmount < 0) {
            rawAmount = 0.0;
        }

        BigDecimal originalAmount = BigDecimal.valueOf(rawAmount).setScale(2, RoundingMode.HALF_UP);

        // 2. Determine booking reservation timestamp
        Instant reservationTime = resolveReservationTimestamp(booking);

        // 3. Calculate elapsed duration
        Duration elapsed = Duration.between(reservationTime, cancellationTime != null ? cancellationTime : Instant.now());
        Duration policyWindow = Duration.ofHours(standardWindowHours);
        boolean withinStandardWindow = elapsed.isNegative() || elapsed.compareTo(policyWindow) <= 0;

        String bookingRef = booking.getId() != null ? booking.getId() : booking.getBookingId();

        // 4. Match against configured policy
        if (withinStandardWindow) {
            // Standard rule: 50% refund within configured window (default 24h)
            BigDecimal percentage = BigDecimal.valueOf(standardRefundPercentage).setScale(2, RoundingMode.HALF_UP);
            BigDecimal refundAmount = originalAmount.multiply(percentage)
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

            // Ensure refund amount is clamped between 0.0 and originalAmount
            if (refundAmount.compareTo(BigDecimal.ZERO) < 0) {
                refundAmount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            }
            if (refundAmount.compareTo(originalAmount) > 0) {
                refundAmount = originalAmount;
            }

            BigDecimal nonRefundableAmount = originalAmount.subtract(refundAmount);

            return new RefundCalculationResult(
                    bookingRef,
                    originalAmount.doubleValue(),
                    percentage.doubleValue(),
                    refundAmount.doubleValue(),
                    nonRefundableAmount.doubleValue(),
                    POLICY_STANDARD_24H,
                    "50% refund applied for cancellation within " + standardWindowHours + " hours of reservation.",
                    RefundStatus.PENDING,
                    standardExpectedTimeline
            );
        } else {
            // Unmatched policy: Send for policy review instead of silently inventing an arbitrary percentage
            return new RefundCalculationResult(
                    bookingRef,
                    originalAmount.doubleValue(),
                    0.0,
                    0.0,
                    originalAmount.doubleValue(),
                    POLICY_MANUAL_REVIEW,
                    "Cancellation request outside standard " + standardWindowHours + "-hour policy window. Flagged for administrative policy review.",
                    RefundStatus.REQUIRES_REVIEW,
                    reviewExpectedTimeline
            );
        }
    }

    /**
     * Resolves the reservation timestamp from createdAt or falls back to date string.
     */
    public Instant resolveReservationTimestamp(Booking booking) {
        if (booking.getCreatedAt() != null && !booking.getCreatedAt().trim().isEmpty()) {
            try {
                return Instant.parse(booking.getCreatedAt().trim());
            } catch (Exception ignored) {}
        }

        if (booking.getDate() != null && !booking.getDate().trim().isEmpty()) {
            try {
                LocalDate localDate = LocalDate.parse(booking.getDate().trim());
                return localDate.atStartOfDay().toInstant(ZoneOffset.UTC);
            } catch (Exception ignored) {}
        }

        // Fallback to now if unparseable
        return Instant.now();
    }

    public long getStandardWindowHours() {
        return standardWindowHours;
    }

    public void setStandardWindowHours(long standardWindowHours) {
        this.standardWindowHours = standardWindowHours;
    }

    public double getStandardRefundPercentage() {
        return standardRefundPercentage;
    }

    public void setStandardRefundPercentage(double standardRefundPercentage) {
        this.standardRefundPercentage = standardRefundPercentage;
    }
}

