package com.hit.util;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class Dates {
    private static final DateTimeFormatter DISPLAY = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");
    private static final DateTimeFormatter DISPLAY_DATE = DateTimeFormatter.ofPattern("dd MMM yyyy");

    private Dates() { }

    public static String fmt(Timestamp ts) { return ts == null ? "" : ts.toLocalDateTime().format(DISPLAY); }
    public static String fmtDate(java.sql.Date d) { return d == null ? "" : d.toLocalDate().format(DISPLAY_DATE); }

    public static LocalDateTime parse(String value) {
        if (value == null || value.isBlank()) return null;
        String v = value.trim();
        LocalDateTime parsed = tryParse(v, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        if (parsed != null) return parsed;
        LocalDate date = tryParseDate(v, DateTimeFormatter.ISO_LOCAL_DATE);
        if (date != null) return date.atTime(23, 59);
        parsed = tryParse(v, DISPLAY);
        if (parsed != null) return parsed;
        date = tryParseDate(v, DISPLAY_DATE);
        return date == null ? null : date.atTime(23, 59);
    }

    /** Parses either an ISO date (yyyy-MM-dd) or the display date (dd MMM yyyy). */
    public static LocalDate parseDate(String value) {
        if (value == null || value.isBlank()) return null;
        String v = value.trim();
        LocalDate date = tryParseDate(v, DateTimeFormatter.ISO_LOCAL_DATE);
        return date != null ? date : tryParseDate(v, DISPLAY_DATE);
    }

    private static LocalDateTime tryParse(String value, DateTimeFormatter formatter) {
        try { return LocalDateTime.parse(value, formatter); } catch (Exception e) { return null; }
    }

    private static LocalDate tryParseDate(String value, DateTimeFormatter formatter) {
        try { return LocalDate.parse(value, formatter); } catch (Exception e) { return null; }
    }

    public static Timestamp ts(String value) {
        LocalDateTime dt = parse(value);
        return dt == null ? null : Timestamp.valueOf(dt);
    }

    public static Timestamp now() { return Timestamp.valueOf(LocalDateTime.now()); }

    public static String remaining(String deadline) {
        LocalDateTime dt = parse(deadline);
        if (dt == null) return "";
        long minutes = java.time.Duration.between(LocalDateTime.now(), dt).toMinutes();
        if (minutes < 0) return "closed";
        if (minutes < 60) return minutes + " min";
        long hours = minutes / 60;
        if (hours < 48) return hours + " h";
        return (hours / 24) + " days";
    }
}