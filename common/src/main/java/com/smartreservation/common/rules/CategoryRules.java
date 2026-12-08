package com.smartreservation.common.rules;

import com.smartreservation.common.enums.UserCategory;

/**
 * Booking limits that depend on the member's category. Enforced in the core service under the
 * resource lock, so the API and the SOAP service cannot bypass them.
 */
public record CategoryRules(int maxHours, int advanceDays) {

    private static final int UNLIMITED_HOURS = 100_000;
    private static final int UNLIMITED_DAYS = 36_500;

    public static CategoryRules of(UserCategory category) {
        return switch (category) {
            case OWNER, STAFF -> new CategoryRules(UNLIMITED_HOURS, UNLIMITED_DAYS);
            case PROFESSOR -> new CategoryRules(8, 30);
            case STUDENT -> new CategoryRules(8, 7);
            case FREELANCER -> new CategoryRules(8, 14);
            case EXTERNAL_MEMBER -> new CategoryRules(4, 7);
        };
    }
}