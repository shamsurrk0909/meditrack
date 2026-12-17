package com.airtribe.meditrack.util;

import com.airtribe.meditrack.exception.InvalidDataException;

/** Central input validation. */
public final class Validator {
    private Validator() { }

    public static String text(String value, String field) {
        if (value == null || value.isBlank()) throw new InvalidDataException(field + " is required");
        if (value.matches("(?s).*[,;\\r\\n].*")) {
            throw new InvalidDataException(field + " cannot contain commas, semicolons or newlines");
        }
        return value.trim();
    }

    public static int age(int age) {
        if (age < 0 || age > 120) throw new InvalidDataException("Age must be 0-120");
        return age;
    }

    public static String phone(String phone) {
        if (phone == null || !phone.matches("\\d{10}")) {
            throw new InvalidDataException("Phone must be 10 digits");
        }
        return phone;
    }

    public static double amount(double value) {
        if (!Double.isFinite(value) || value < 0) throw new InvalidDataException("Amount must be 0 or more");
        return value;
    }
}
