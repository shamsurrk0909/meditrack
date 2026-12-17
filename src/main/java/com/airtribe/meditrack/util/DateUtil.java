package com.airtribe.meditrack.util;

import com.airtribe.meditrack.exception.InvalidDataException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public final class DateUtil {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private DateUtil() { }

    public static String format(LocalDateTime time) { return time.format(FORMAT); }

    public static LocalDateTime parse(String text) {
        try {
            return LocalDateTime.parse(text.trim(), FORMAT);
        } catch (DateTimeParseException e) {
            throw new InvalidDataException("Use date format yyyy-MM-dd HH:mm", e);
        }
    }
}
