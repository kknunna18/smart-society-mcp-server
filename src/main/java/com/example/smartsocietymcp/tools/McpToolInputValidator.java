package com.example.smartsocietymcp.tools;

import java.util.Locale;
import java.util.regex.Pattern;

final class McpToolInputValidator {
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private McpToolInputValidator() { }

    static Long positiveId(Long value, String field) {
        if (value == null || value <= 0) throw new IllegalArgumentException(field + " must be a positive number.");
        return value;
    }

    static String requiredText(String value, String field, int maxLength) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " is required.");
        String normalized = value.trim();
        if (normalized.length() > maxLength) throw new IllegalArgumentException(field + " exceeds " + maxLength + " characters.");
        return normalized;
    }

    static String email(String value) {
        String normalized = requiredText(value, "accountEmail", 254).toLowerCase(Locale.ROOT);
        if (!EMAIL.matcher(normalized).matches()) throw new IllegalArgumentException("accountEmail must be a valid email address.");
        return normalized;
    }

    /**
     * Converts common speech-to-text renderings of an apartment identifier into a
     * stable literal. Existing identifiers such as A-101 are returned unchanged.
     * This deliberately supports only unambiguous spoken letter/digit forms.
     */
    static String apartmentNumber(String value) {
        String normalized = requiredText(value, "apartmentNumber", 50)
                .toUpperCase(Locale.ROOT)
                .replaceAll("\\s+", " ")
                .trim();
        normalized = normalized.replaceFirst("^(?:ALPHABET|LETTER) ([A-Z])(?: |$)", "$1 ");
        normalized = normalized.replaceAll("(?i)\\bDASH\\b", "-");
        normalized = normalized.replaceAll("(?i)\\bHYPHEN\\b", "-");
        normalized = normalized.replaceAll("(?i)\\bZERO\\b", "0");
        normalized = normalized.replaceAll("(?i)\\bONE\\b", "1");
        normalized = normalized.replaceAll("(?i)\\bTWO\\b", "2");
        normalized = normalized.replaceAll("(?i)\\bTHREE\\b", "3");
        normalized = normalized.replaceAll("(?i)\\bFOUR\\b", "4");
        normalized = normalized.replaceAll("(?i)\\bFIVE\\b", "5");
        normalized = normalized.replaceAll("(?i)\\bSIX\\b", "6");
        normalized = normalized.replaceAll("(?i)\\bSEVEN\\b", "7");
        normalized = normalized.replaceAll("(?i)\\bEIGHT\\b", "8");
        normalized = normalized.replaceAll("(?i)\\bNINE\\b", "9");
        normalized = normalized.replaceAll(" - ", "-").replaceAll(" -", "-").replaceAll("- ", "-");
        normalized = normalized.replaceAll(" +", "");
        if (!normalized.matches("[A-Z0-9]+(?:-[A-Z0-9]+)*")) {
            throw new IllegalArgumentException("apartmentNumber must be a valid apartment identifier.");
        }
        return normalized;
    }

    static String registrationId(String value) {
        return requiredText(value, "registrationId", 64);
    }

    static String phone(String value) {
        if (value == null || value.isBlank()) return null;
        String literal = requiredText(value, "phone", 30);
        if (!literal.matches("\\\\+?[0-9][0-9 ()-]{5,28}")) {
            throw new IllegalArgumentException("phone must contain a valid phone number; do not provide spoken number words.");
        }
        long digits = literal.chars().filter(Character::isDigit).count();
        if (digits < 7 || digits > 15) throw new IllegalArgumentException("phone must contain 7 to 15 digits.");
        return literal;
    }

    static String optionalText(String value, String field, int maxLength) {
        if (value == null || value.isBlank()) return null;
        return requiredText(value, field, maxLength);
    }
}
