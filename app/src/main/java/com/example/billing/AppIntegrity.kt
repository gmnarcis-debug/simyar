package com.example.billing

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import com.example.BuildConfig

/**
 * بررسی اصالت امضای APK برای جلوگیری از اجرای نسخه‌ی دستکاری‌شده/بازبسته‌بندی‌شده با قفل VIP باز.
 *
 * راه‌اندازی (یک‌بار، قبل از انتشار):
 *  1) SHA-256 گواهی امضای نسخه‌ی release را بگیرید:
 *       keytool -list -v -keystore my-upload-key.jks -alias upload      (خط SHA256)
 *     یا از روی APK نهایی:  apksigner verify --print-certs app-release.apk
 *  2) مقدار را (با یا بدون ":") در EXPECTED_CERT_SHA256 بگذارید؛ برای چند گواهی با کاما جدا کنید.
 *  3) APK نهایی را نصب و تست کنید که VIP/خرید درست کار می‌کند. مقدار اشتباه، VIP را برای همه قفل می‌کند.
 *
 * تا وقتی EXPECTED_CERT_SHA256 خالی است این بررسی غیرفعال است و رفتار برنامه تغییری نمی‌کند.
 * در نسخه‌ی debug هم همیشه غیرفعال است.
 */
object AppIntegrity {

    private const val TAG = "SimYarIntegrity"

    /** SHA-256 گواهی(های) امضای release؛ خالی = بررسی غیرفعال */
    private const val EXPECTED_CERT_SHA256 = ""

    @Volatile
    private var cached: Boolean? = null

    fun isSignatureValid(context: Context): Boolean {
        cached?.let { return it }
        val result = computeIsValid(context)
        cached = result
        return result
    }

    private fun computeIsValid(context: Context): Boolean {
        if (BuildConfig.DEBUG) return true
        if (SignatureMatcher.parseExpected(EXPECTED_CERT_SHA256).isEmpty()) return true
        return try {
            val digests = currentCertificateDigests(context)
            // اگر امضایی خوانده نشد (رفتار غیرعادی سیستم) به‌جای قفل‌کردن کاربر قانونی، اجازه می‌دهیم
            if (digests.isEmpty()) true else SignatureMatcher.matches(EXPECTED_CERT_SHA256, digests)
        } catch (e: Exception) {
            Log.w(TAG, "خطا در بررسی امضا: ${e.message}")
            true
        }
    }

    @Suppress("DEPRECATION")
    private fun currentCertificateDigests(context: Context): List<String> {
        val pm = context.packageManager
        val pkg = context.packageName
        val signatures = if (Build.VERSION.SDK_INT >= 28) {
            val info = pm.getPackageInfo(pkg, PackageManager.GET_SIGNING_CERTIFICATES)
            val signing = info.signingInfo ?: return emptyList()
            if (signing.hasMultipleSigners()) signing.apkContentsSigners else signing.signingCertificateHistory
        } else {
            pm.getPackageInfo(pkg, PackageManager.GET_SIGNATURES).signatures
        }
        return signatures?.map { SignatureMatcher.sha256Hex(it.toByteArray()) } ?: emptyList()
    }
}
