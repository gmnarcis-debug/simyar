package com.example.billing

import kotlinx.serialization.Serializable

/**
 * اطلاعات خرید برگشتی از مایکت (INAPP_PURCHASE_DATA)
 */
@Serializable
data class PurchaseData(
    val orderId: String? = null,
    val packageName: String? = null,
    val productId: String,
    val purchaseTime: Long = 0L,
    val purchaseState: Int = 0, // 0 = Purchased, 1 = Canceled, 2 = Refunded
    val developerPayload: String? = null,
    val purchaseToken: String? = null
)

/**
 * اطلاعات کاتالوگ محصول (SKU Details)
 */
@Serializable
data class SkuDetails(
    val productId: String,
    val type: String = "inapp",
    val price: String = "",
    val title: String = "",
    val description: String = ""
)

/**
 * کدهای خطای رسمی و پاسخ‌های استاندارد مایکت
 */
object BillingResponseCodes {
    const val RESULT_OK = 0
    const val RESULT_USER_CANCELED = 1
    const val RESULT_SERVICE_UNAVAILABLE = 2
    const val RESULT_BILLING_UNAVAILABLE = 3
    const val RESULT_ITEM_UNAVAILABLE = 4
    const val RESULT_DEVELOPER_ERROR = 5
    const val RESULT_ERROR = 6
    const val RESULT_ITEM_ALREADY_OWNED = 7
    const val RESULT_ITEM_NOT_OWNED = 8

    fun getPersianErrorMessage(responseCode: Int): String {
        return when (responseCode) {
            RESULT_USER_CANCELED -> "فرآیند خرید توسط شما لغو گردید."
            RESULT_SERVICE_UNAVAILABLE -> "سرویس مایکت در دسترس نیست یا اتصال اینترنت برقرار نمی‌باشد."
            RESULT_BILLING_UNAVAILABLE -> "امکان خرید با حساب کاربری فعلی شما در مایکت وجود ندارد (لطفاً لاگین کنید)."
            RESULT_ITEM_UNAVAILABLE -> "این محصول در فروشگاه مایکت یافت نشد یا در دسترس نیست."
            RESULT_DEVELOPER_ERROR -> "خطای پارامترهای درخواست خرید در ارتباط با مایکت."
            RESULT_ERROR -> "خطای ناشناخته در ارتباط با درگاه پرداخت مایکت."
            RESULT_ITEM_ALREADY_OWNED -> "شما قبلاً این محصول را خریداری کرده‌اید. در حال فعال‌سازی اشتراک..."
            RESULT_ITEM_NOT_OWNED -> "رسید معتبری برای این محصول در حساب شما یافت نشد."
            else -> "خطا در فرآیند پرداخت (کد خطا: $responseCode)"
        }
    }
}
