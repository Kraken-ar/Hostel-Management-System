package com.softtechnology.hms.utils;

import java.util.ArrayList;
import java.util.List;

public final class ValidationUtils {

    private ValidationUtils() {}

    public static boolean isNullOrEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static boolean isValidEmail(String email) {
        if (isNullOrEmpty(email)) return false;
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    public static boolean isValidPhone(String phone) {
        if (isNullOrEmpty(phone)) return false;
        return phone.matches("^[+]?[\\d\\s\\-().]{7,20}$");
    }

    public static boolean isPositiveNumber(String value) {
        try {
            return Double.parseDouble(value) > 0;
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean isPositiveInteger(String value) {
        try {
            return Integer.parseInt(value) > 0;
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean isNonNegativeNumber(String value) {
        try {
            return Double.parseDouble(value) >= 0;
        } catch (Exception e) {
            return false;
        }
    }

    public static double parseDouble(String value, double defaultValue) {
        try {
            return Double.parseDouble(value);
        } catch (Exception e) {
            return defaultValue;
        }
    }

    public static int parseInt(String value, int defaultValue) {
        try {
            return Integer.parseInt(value);
        } catch (Exception e) {
            return defaultValue;
        }
    }

    public static List<String> validateRequired(Object... fieldValuePairs) {
        List<String> errors = new ArrayList<>();
        for (int i = 0; i < fieldValuePairs.length - 1; i += 2) {
            String fieldName = (String) fieldValuePairs[i];
            Object value = fieldValuePairs[i + 1];
            if (value == null || (value instanceof String s && s.trim().isEmpty())) {
                errors.add(fieldName + " is required");
            }
        }
        return errors;
    }

    public static String buildErrorMessage(List<String> errors) {
        return String.join("\n", errors);
    }
}
