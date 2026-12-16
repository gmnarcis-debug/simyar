package com.example.billing

import java.security.MessageDigest

/**
 * منطق خالص (بدون وابستگی به اندروید) مقایسه‌ی اثر انگشت گواهی امضای برنامه.
 */
object SignatureMatcher {

    /** هر رشته‌ی hex را به حروف کوچک و بدون ":" و فاصله درمی‌آورد. */
    fun normalize(hex: String): String =
        hex.filter { it.isLetterOrDigit() }.lowercase()

    /** فهرست جداشده با کاما/فاصله/خط جدید را به مجموعه‌ی اثر انگشت‌های نرمال‌شده تبدیل می‌کند. */
    fun parseExpected(csv: String): Set<String> =
        csv.split(',', ';', '\n', ' ')
            .map { normalize(it) }
            .filter { it.isNotEmpty() }
            .toSet()

    fun sha256Hex(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes)
            .joinToString("") { "%02x".format(it) }

    /**
     * اگر فهرست مورد انتظار خالی باشد بررسی غیرفعال است (true).
     * در غیر این صورت باید دست‌کم یکی از گواهی‌های فعلی برنامه با فهرست مطابقت داشته باشد.
     */
    fun matches(expectedCsv: String, actualDigestsHex: Collection<String>): Boolean {
        val expected = parseExpected(expectedCsv)
        if (expected.isEmpty()) return true
        return actualDigestsHex.any { normalize(it) in expected }
    }
}
