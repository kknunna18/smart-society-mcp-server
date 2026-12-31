package com.example.smartsocietymcp.tools;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class McpToolInputValidatorTest {

    @Test
    void rejectsMissingOrNonPositiveSocietyId() {
        assertThrows(IllegalArgumentException.class,
                () -> McpToolInputValidator.positiveId(null, "societyId"));
        assertThrows(IllegalArgumentException.class,
                () -> McpToolInputValidator.positiveId(0L, "societyId"));
        assertThrows(IllegalArgumentException.class,
                () -> McpToolInputValidator.positiveId(-2L, "societyId"));
    }

    @Test
    void normalizesEmailWithoutChangingOtherResidentIdentifiers() {
        assertEquals("ravi.kumar@example.com",
                McpToolInputValidator.email(" Ravi.Kumar@Example.com "));
        assertEquals("A-101",
                McpToolInputValidator.requiredText(" A-101 ", "apartmentNumber", 50));
    }

    @Test
    void rejectsInvalidEmailAndMissingRegistrationId() {
        assertThrows(IllegalArgumentException.class,
                () -> McpToolInputValidator.email("not-an-email"));
        assertThrows(IllegalArgumentException.class,
                () -> McpToolInputValidator.registrationId(" "));
    }

    @Test
    void rejectsOversizedResidentFields() {
        assertThrows(IllegalArgumentException.class,
                () -> McpToolInputValidator.requiredText("x".repeat(101), "firstName", 100));
    }
}
