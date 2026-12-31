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
    void normalizesSpokenApartmentIdentifiersWithoutChangingTheirLetterOrDigits() {
        assertEquals("A-101", McpToolInputValidator.apartmentNumber("A-101"));
        assertEquals("A-101", McpToolInputValidator.apartmentNumber("A dash one zero one"));
        assertEquals("A-101", McpToolInputValidator.apartmentNumber("alphabet A dash one zero one"));
        assertEquals("A-101", McpToolInputValidator.apartmentNumber("letter A hyphen 1 0 1"));
        assertEquals("B-204", McpToolInputValidator.apartmentNumber("B dash two zero four"));
    }

    @Test
    void rejectsAmbiguousOrInvalidApartmentIdentifiers() {
        assertThrows(IllegalArgumentException.class,
                () -> McpToolInputValidator.apartmentNumber("A/101"));
        assertThrows(IllegalArgumentException.class,
                () -> McpToolInputValidator.apartmentNumber(" "));
    }

    @Test
    void rejectsInvalidEmailAndMissingRegistrationId() {
        assertThrows(IllegalArgumentException.class,
                () -> McpToolInputValidator.email("not-an-email"));
        assertThrows(IllegalArgumentException.class,
                () -> McpToolInputValidator.registrationId(" "));
    }

    @Test
    void validatesPhoneDigitsWithoutChangingTheirOrderOrFormatting() {
        assertEquals("83903291564", McpToolInputValidator.phone("83903291564"));
        assertEquals("+91 83903-291564", McpToolInputValidator.phone("+91 83903-291564"));
        assertThrows(IllegalArgumentException.class, () -> McpToolInputValidator.phone("eight three nine zero"));
        assertThrows(IllegalArgumentException.class, () -> McpToolInputValidator.phone("12345"));
    }

    @Test
    void rejectsOversizedResidentFields() {
        assertThrows(IllegalArgumentException.class,
                () -> McpToolInputValidator.requiredText("x".repeat(101), "firstName", 100));
    }
}
