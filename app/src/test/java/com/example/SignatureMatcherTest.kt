package com.example

import com.example.billing.SignatureMatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SignatureMatcherTest {

    private val digest = "AB:CD:EF:01:23:45:67:89:AB:CD:EF:01:23:45:67:89:AB:CD:EF:01:23:45:67:89:AB:CD:EF:01:23:45:67:89"
    private val plain = "abcdef0123456789abcdef0123456789abcdef0123456789abcdef0123456789"

    @Test
    fun emptyExpectedDisablesTheCheck() {
        assertTrue(SignatureMatcher.matches("", listOf("anything")))
        assertTrue(SignatureMatcher.matches("  ,  ; ", emptyList()))
    }

    @Test
    fun colonSeparatedAndUpperCaseDigestsMatchPlainLowerCase() {
        assertEquals(plain, SignatureMatcher.normalize(digest))
        assertTrue(SignatureMatcher.matches(digest, listOf(plain)))
        assertTrue(SignatureMatcher.matches(plain, listOf(digest)))
    }

    @Test
    fun mismatchedOrMissingCertificateIsRejected() {
        assertFalse(SignatureMatcher.matches(plain, listOf("0".repeat(64))))
        assertFalse(SignatureMatcher.matches(plain, emptyList()))
    }

    @Test
    fun anyOfSeveralExpectedCertificatesIsAccepted() {
        val other = "1".repeat(64)
        assertTrue(SignatureMatcher.matches("$other, $plain", listOf(plain)))
        assertEquals(setOf(other, plain), SignatureMatcher.parseExpected("$other\n$digest"))
    }

    @Test
    fun sha256HexIsLowerCaseHexOf64Chars() {
        val h = SignatureMatcher.sha256Hex("abc".toByteArray())
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", h)
    }
}
