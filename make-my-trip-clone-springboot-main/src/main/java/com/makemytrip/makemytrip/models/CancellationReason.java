package com.makemytrip.makemytrip.models;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class CancellationReason {
    public static final String CHANGE_IN_TRAVEL_PLANS = "Change in travel plans";
    public static final String FOUND_A_BETTER_ALTERNATIVE = "Found a better alternative";
    public static final String FLIGHT_OR_HOTEL_SCHEDULE_CHANGE = "Flight or hotel schedule change";
    public static final String PERSONAL_REASONS = "Personal reasons";
    public static final String MEDICAL_EMERGENCY = "Medical emergency";
    public static final String DUPLICATE_BOOKING = "Duplicate booking";
    public static final String INCORRECT_BOOKING_DETAILS = "Incorrect booking details";
    public static final String OTHER = "Other";

    public static final List<String> ALLOWED_REASONS = Collections.unmodifiableList(Arrays.asList(
            CHANGE_IN_TRAVEL_PLANS,
            FOUND_A_BETTER_ALTERNATIVE,
            FLIGHT_OR_HOTEL_SCHEDULE_CHANGE,
            PERSONAL_REASONS,
            MEDICAL_EMERGENCY,
            DUPLICATE_BOOKING,
            INCORRECT_BOOKING_DETAILS,
            OTHER
    ));

    public static boolean isValid(String reason) {
        if (reason == null || reason.trim().isEmpty()) {
            return false;
        }
        return ALLOWED_REASONS.contains(reason.trim());
    }
}

