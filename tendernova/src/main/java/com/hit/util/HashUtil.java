package com.hit.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public final class HashUtil {
    private HashUtil() { }

    public static String sha256(String value) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Submission hash binds amount, supplier, tender and timestamp together. */
    public static String submissionHash(long tenderId, long supplierId, java.math.BigDecimal amount, long epochMillis) {
        return sha256(tenderId + "|" + supplierId + "|" + amount.toPlainString() + "|" + epochMillis);
    }
}