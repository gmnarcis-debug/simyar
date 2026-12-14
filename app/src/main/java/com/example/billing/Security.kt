package com.example.billing

import android.util.Base64
import android.util.Log
import java.security.KeyFactory
import java.security.NoSuchAlgorithmException
import java.security.PublicKey
import java.security.Signature
import java.security.spec.InvalidKeySpecException
import java.security.spec.X509EncodedKeySpec

/**
 * اعتبارسنجی امضای دیجیتال خریدهای درون‌برنامه‌ای مایکت با الگوریتم SHA1withRSA
 */
object Security {
    private const val TAG = "SimYarBillingSecurity"
    private const val KEY_FACTORY_ALGORITHM = "RSA"
    private const val SIGNATURE_ALGORITHM = "SHA1withRSA"

    /**
     * کلید عمومی رسمی مایکت برای سیمیار (Base64 RSA)
     */
    const val MYKET_PUBLIC_KEY: String =
        "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCIz0z2eLRrvFgqSenhbmCGvqWr/lGKlF5Fp4ARDwryAxLmiWwKNb3QCxmbGVCRR6S4vNfUZNlHv6IdO787d239gQiAhx/EIAfjIglsJSlrj7PKfxsHajUZzMaxYLVyh1PIIyt6VOG9HSgle1Ty1zHyAmof2FSg8xs8x4HxkgEePQIDAQAB"

    /**
     * اعتبارسنجی تطابق امضای دریافت شده از مایکت با داده‌های خرید
     *
     * @param publicKey کلید عمومی Base64
     * @param signedData رشته JSON داده‌های خرید (INAPP_PURCHASE_DATA)
     * @param signature امضای رمزنگاری‌شده Base64 (INAPP_DATA_SIGNATURE)
     * @return true در صورت اصالت امضا و تایید رسمی مایکت
     */
    fun verifyPurchase(publicKey: String, signedData: String, signature: String): Boolean {
        if (signedData.isBlank() || publicKey.isBlank() || signature.isBlank()) {
            Log.e(TAG, "اطلاعات خرید یا امضا خالی است.")
            return false
        }

        return try {
            val key = generatePublicKey(publicKey) ?: return false
            verify(key, signedData, signature)
        } catch (e: Exception) {
            Log.e(TAG, "خطا در فرآیند اعتبارسنجی امضای خرید: ${e.message}")
            false
        }
    }

    private fun generatePublicKey(encodedPublicKey: String): PublicKey? {
        return try {
            val decodedKey = Base64.decode(encodedPublicKey, Base64.DEFAULT)
            val keyFactory = KeyFactory.getInstance(KEY_FACTORY_ALGORITHM)
            keyFactory.generatePublic(X509EncodedKeySpec(decodedKey))
        } catch (e: NoSuchAlgorithmException) {
            Log.e(TAG, "الگوریتم RSA در این دستگاه یافت نشد: ${e.message}")
            null
        } catch (e: InvalidKeySpecException) {
            Log.e(TAG, "کلید عمومی نامعتبر است: ${e.message}")
            null
        } catch (e: IllegalArgumentException) {
            Log.e(TAG, "رشته Base64 کلید عمومی مخدوش است: ${e.message}")
            null
        }
    }

    private fun verify(publicKey: PublicKey, signedData: String, signature: String): Boolean {
        return try {
            val sig = Signature.getInstance(SIGNATURE_ALGORITHM)
            sig.initVerify(publicKey)
            sig.update(signedData.toByteArray(Charsets.UTF_8))
            val signatureBytes = Base64.decode(signature, Base64.DEFAULT)
            if (!sig.verify(signatureBytes)) {
                Log.e(TAG, "امضای دیجیتال خرید با کلید عمومی مایکت همخوانی ندارد.")
                false
            } else {
                true
            }
        } catch (e: Exception) {
            Log.e(TAG, "خطای اعتبارسنجی امضا: ${e.message}")
            false
        }
    }
}
