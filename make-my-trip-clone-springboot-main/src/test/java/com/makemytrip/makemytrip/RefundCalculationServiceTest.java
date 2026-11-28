package com.makemytrip.makemytrip;

import com.makemytrip.makemytrip.models.RefundCalculationResult;
import com.makemytrip.makemytrip.models.RefundStatus;
import com.makemytrip.makemytrip.models.Users.Booking;
import com.makemytrip.makemytrip.services.RefundCalculationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.*;

public class RefundCalculationServiceTest {

    private RefundCalculationService calculationService;

    @BeforeEach
    void setUp() {
        calculationService = new RefundCalculationService();
        calculationService.setStandardWindowHours(24);
        calculationService.setStandardRefundPercentage(50.0);
    }

    @Test
    @DisplayName("Should calculate exactly 50% refund when cancelled within 24 hours")
    void testStandard24HourRefundCalculation() {
        Booking booking = new Booking();
        booking.setId("BKG-101");
        booking.setTotalPrice(9000.0);
        booking.setOriginalAmount(9000.0);
        Instant reservationTime = Instant.now().minus(2, ChronoUnit.HOURS);
        booking.setCreatedAt(reservationTime.toString());

        RefundCalculationResult result = calculationService.calculateRefund(booking, Instant.now());

        assertNotNull(result);
        assertEquals(9000.0, result.getOriginalAmount(), 0.001);
        assertEquals(50.0, result.getRefundPercentage(), 0.001);
        assertEquals(4500.0, result.getRefundAmount(), 0.001);
        assertEquals(4500.0, result.getNonRefundableAmount(), 0.001);
        assertEquals(RefundStatus.PENDING, result.getStatus());
        assertEquals(RefundCalculationService.POLICY_STANDARD_24H, result.getPolicyId());
    }

    @Test
    @DisplayName("Should use originalAmount when totalPrice differs or was manipulated")
    void testUseOriginalAmount() {
        Booking booking = new Booking();
        booking.setId("BKG-102");
        booking.setTotalPrice(99999.0); // manipulated
        booking.setOriginalAmount(8500.0); // authentic original price
        booking.setCreatedAt(Instant.now().minus(5, ChronoUnit.HOURS).toString());

        RefundCalculationResult result = calculationService.calculateRefund(booking, Instant.now());

        assertEquals(8500.0, result.getOriginalAmount(), 0.001);
        assertEquals(4250.0, result.getRefundAmount(), 0.001);
        assertEquals(4250.0, result.getNonRefundableAmount(), 0.001);
    }

    @Test
    @DisplayName("Should handle odd amounts with correct BigDecimal two-decimal rounding")
    void testBigDecimalRoundingPrecision() {
        Booking booking = new Booking();
        booking.setId("BKG-103");
        booking.setTotalPrice(4567.89);
        booking.setOriginalAmount(4567.89);
        booking.setCreatedAt(Instant.now().minus(1, ChronoUnit.HOURS).toString());

        RefundCalculationResult result = calculationService.calculateRefund(booking, Instant.now());

        // 4567.89 * 50% = 2283.945 -> rounded half up = 2283.95
        assertEquals(2283.95, result.getRefundAmount(), 0.001);
        assertEquals(2283.94, result.getNonRefundableAmount(), 0.001);
        assertEquals(4567.89, result.getRefundAmount() + result.getNonRefundableAmount(), 0.001);
    }

    @Test
    @DisplayName("Should send for policy review when cancellation is outside 24 hour window")
    void testOutside24HoursRequiresReview() {
        Booking booking = new Booking();
        booking.setId("BKG-104");
        booking.setTotalPrice(6000.0);
        booking.setOriginalAmount(6000.0);
        Instant reservationTime = Instant.now().minus(25, ChronoUnit.HOURS);
        booking.setCreatedAt(reservationTime.toString());

        RefundCalculationResult result = calculationService.calculateRefund(booking, Instant.now());

        assertNotNull(result);
        assertEquals(6000.0, result.getOriginalAmount(), 0.001);
        assertEquals(0.0, result.getRefundPercentage(), 0.001);
        assertEquals(0.0, result.getRefundAmount(), 0.001);
        assertEquals(6000.0, result.getNonRefundableAmount(), 0.001);
        assertEquals(RefundStatus.REQUIRES_REVIEW, result.getStatus());
        assertEquals(RefundCalculationService.POLICY_MANUAL_REVIEW, result.getPolicyId());
    }

    @Test
    @DisplayName("Should qualify for 50% refund at exactly 24 hours boundary")
    void testExact24HoursBoundaryQualifies() {
        Booking booking = new Booking();
        booking.setId("BKG-BOUNDARY-1");
        booking.setOriginalAmount(10000.0);
        Instant reservationTime = Instant.parse("2026-11-14T10:00:00Z");
        Instant exact24HoursLater = Instant.parse("2026-11-15T10:00:00Z");
        booking.setCreatedAt(reservationTime.toString());

        RefundCalculationResult result = calculationService.calculateRefund(booking, exact24HoursLater);

        assertNotNull(result);
        assertEquals(5000.0, result.getRefundAmount(), 0.001);
        assertEquals(RefundStatus.PENDING, result.getStatus());
        assertEquals(RefundCalculationService.POLICY_STANDARD_24H, result.getPolicyId());
    }

    @Test
    @DisplayName("Should require review at 24 hours plus 1 second")
    void testPast24HoursByOneSecondRequiresReview() {
        Booking booking = new Booking();
        booking.setId("BKG-BOUNDARY-2");
        booking.setOriginalAmount(10000.0);
        Instant reservationTime = Instant.parse("2026-11-14T10:00:00Z");
        Instant past24HoursByOneSec = Instant.parse("2026-11-15T10:00:01Z");
        booking.setCreatedAt(reservationTime.toString());

        RefundCalculationResult result = calculationService.calculateRefund(booking, past24HoursByOneSec);

        assertNotNull(result);
        assertEquals(0.0, result.getRefundAmount(), 0.001);
        assertEquals(RefundStatus.REQUIRES_REVIEW, result.getStatus());
        assertEquals(RefundCalculationService.POLICY_MANUAL_REVIEW, result.getPolicyId());
    }

    @Test
    @DisplayName("Should reject null booking")
    void testNullBookingThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            calculationService.calculateRefund(null, Instant.now());
        });
    }
}

