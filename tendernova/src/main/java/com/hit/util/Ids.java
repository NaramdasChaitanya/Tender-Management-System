package com.hit.util;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public final class Ids {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final char[] ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789".toCharArray();
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("yyyyMMdd");

    private Ids() { }

    public static String tenderRef()  { return "TND-" + LocalDate.now().format(DAY) + "-" + suffix(); }
    public static String bidRef()     { return "BID-" + LocalDate.now().format(DAY) + "-" + suffix(); }
    public static String awardRef()   { return "AWD-" + LocalDate.now().format(DAY) + "-" + suffix(); }

    private static String suffix() {
        StringBuilder sb = new StringBuilder(5);
        for (int i = 0; i < 5; i++) sb.append(ALPHABET[RANDOM.nextInt(ALPHABET.length)]);
        return sb.toString();
    }
}