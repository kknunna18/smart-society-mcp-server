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

    static String registrationId(String value) {\n        return requiredText(value, "registrationId", 64);\n    }\n\n    static String optionalText(String value, String field, int maxLength) {
        if (value == null || value.isBlank()) return null;
        return requiredText(value, field, maxLength);
    }
}