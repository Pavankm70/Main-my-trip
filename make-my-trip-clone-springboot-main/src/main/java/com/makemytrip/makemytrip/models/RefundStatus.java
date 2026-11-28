package com.makemytrip.makemytrip.models;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class RefundStatus {
    public static final String PENDING = "PENDING";
    public static final String PROCESSED = "PROCESSED";
    public static final String COMPLETED = "COMPLETED";
    public static final String REQUIRES_REVIEW = "REQUIRES_REVIEW";
    public static final String FAILED = "FAILED";

    public static final List<String> ALL_STATUSES = Collections.unmodifiableList(Arrays.asList(
            PENDING,
            PROCESSED,
            COMPLETED,
            REQUIRES_REVIEW,
            FAILED
    ));

    public static boolean isValid(String status) {
        if (status == null || status.trim().isEmpty()) {
            return false;
        }
        return ALL_STATUSES.contains(status.trim().toUpperCase());
    }

    /**
     * Validates whether transition from currentStatus to targetStatus is permitted.
     * Enforces that terminal states (COMPLETED, FAILED) cannot be transitioned away from.
     */
    public static boolean isValidTransition(String currentStatus, String targetStatus) {
        if (!isValid(targetStatus)) {
            return false;
        }
        if (currentStatus == null || currentStatus.trim().isEmpty()) {
            return true;
        }
        String current = currentStatus.trim().toUpperCase();
        String target = targetStatus.trim().toUpperCase();

        if (current.equals(target)) {
            return true;
        }

        switch (current) {
            case PENDING:
                return target.equals(PROCESSED) || target.equals(REQUIRES_REVIEW) || target.equals(FAILED);
            case REQUIRES_REVIEW:
                return target.equals(PROCESSED) || target.equals(FAILED);
            case PROCESSED:
                return target.equals(COMPLETED) || target.equals(FAILED);
            case COMPLETED:
            case FAILED:
                return false;
            default:
                return false;
        }
    }
}

