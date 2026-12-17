package com.hit.util;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class HashUtilTest {

    @Test
    void sha256MatchesKnownVector() {
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
                HashUtil.sha256("abc"));
    }

    @Test
    void submissionHashIsDeterministic() {
        String a = HashUtil.submissionHash(1L, 2L, new BigDecimal("100.00"), 1700000000000L);
        String b = HashUtil.submissionHash(1L, 2L, new BigDecimal("100.00"), 1700000000000L);
        assertEquals(a, b);
        assertEquals(64, a.length());
    }

    @Test
    void submissionHashBindsTheAmount() {
        assertNotEquals(
                HashUtil.submissionHash(1L, 2L, new BigDecimal("100.00"), 1L),
                HashUtil.submissionHash(1L, 2L, new BigDecimal("101.00"), 1L));
    }
}