package com.example.billing

import android.app.Activity
import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import android.util.Log
import com.android.vending.billing.IInAppBillingService
import com.example.model.ComponentType
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.Json
import java.util.UUID

interface BillingRepository {
    val isVipUnlocked: StateFlow<Boolean>
    val skuPrice: StateFlow<String?>
    val isQueryingSku: StateFlow<Boolean>

    fun checkVipStatusOnAppStart(context: Context)
    fun refreshSkuDetails(context: Context, onResult: ((Boolean, String?) -> Unit)? = null)
    fun purchaseVip(context: Context, onResult: (Boolean, String) -> Unit)
    fun restorePurchases(context: Context, onResult: (Boolean, String) -> Unit)
    fun handleActivityResult(requestCode: Int, resultCode: Int, data: Intent?, onResult: (Boolean, String) -> Unit): Boolean
    fun setVipUnlocked(context: Context, unlocked: Boolean)
    fun unbind(context: Context)

    // بررسی محدودیت‌های نسخه رایگان
    fun isComponentTypeFree(type: ComponentType): Boolean
    fun isLessonFree(lessonIndex: Int): Boolean
    fun canCreateNewProject(currentCount: Int): Boolean
}

class BazaarBillingRepository(private val appContext: Context) : BillingRepository {

    companion object {
        private const val TAG = "SimYarBazaarBilling"

        // اطلاعات رسمی درگاه بازار
        const val BAZAAR_PACKAGE = "com.farsitel.bazaar"
        const val BAZAAR_BILLING_ACTION = "ir.cafebazaar.pardakht.InAppBillingService.BIND"
        const val SKU_VIP = "red.line.bargh_pro"
        const val RC_PURCHASE = 10091

        private const val PREF_NAME = "simyar_billing_prefs"
        private const val KEY_IS_VIP = "key_is_vip_unlocked"
        private const val KEY_LAST_KNOWN_PRICE = "key_last_known_price"
        private const val KEY_PURCHASE_DATA_JSON = "key_vip_purchase_data_json"
        private const val KEY_DATA_SIGNATURE = "key_vip_data_signature"
    }

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    // نسخه‌ی دستکاری‌شده (امضای نامعتبر) هرگز VIP نمی‌شود
    private val isAppAuthentic: Boolean by lazy { AppIntegrity.isSignatureValid(appContext) }

    private val _isVipUnlocked = MutableStateFlow(false)
    private fun setVipState(value: Boolean) {
        _isVipUnlocked.value = value && isAppAuthentic
    }
    override val isVipUnlocked: StateFlow<Boolean> = _isVipUnlocked.asStateFlow()

    private val _skuPrice = MutableStateFlow<String?>(null)
    override val skuPrice: StateFlow<String?> = _skuPrice.asStateFlow()

    private val _isQueryingSku = MutableStateFlow(false)
    override val isQueryingSku: StateFlow<Boolean> = _isQueryingSku.asStateFlow()

    @Volatile
    private var billingService: IInAppBillingService? = null
    @Volatile
    private var isBound = false
    private var currentDeveloperPayload: String = ""
    private var pendingPurchaseCallback: ((Boolean, String) -> Unit)? = null
    private var connectionDeferred: CompletableDeferred<IInAppBillingService?> = CompletableDeferred()

    // قطعات آزاد نسخه رایگان
    private val freeBaseComponents = setOf(
        ComponentType.AC_PHASE,
        ComponentType.AC_NEUTRAL,
        ComponentType.CIRCUIT_BREAKER_MCB,
        ComponentType.EMERGENCY_STOP,
        ComponentType.PUSH_BUTTON_NO,
        ComponentType.PUSH_BUTTON_NC,
        ComponentType.CONTACTOR_COIL,
        ComponentType.CONTACTOR_NO_AUX,
        ComponentType.PILOT_LAMP_GREEN,
        ComponentType.MOTOR_3PHASE
    )

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            Log.d(TAG, "سرویس پرداخت بازار متصل شد.")
            val binderService = IInAppBillingService.Stub.asInterface(service)
            billingService = binderService
            isBound = true
            if (!connectionDeferred.isCompleted) {
                connectionDeferred.complete(binderService)
            }

            // بلافاصله بررسی وضعیت خریدها و استعلام قیمت
            scope.launch {
                queryPurchasesInternal(appContext)
                fetchSkuDetailsInternal(appContext)
            }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            Log.d(TAG, "اتصال به سرویس پرداخت بازار قطع شد.")
            billingService = null
            isBound = false
            connectionDeferred = CompletableDeferred()
        }
    }

    init {
        // خواندن کش محلی در بدو اجرا همراه با اعتبارسنجی آفلاین امضا و رسید
        val prefs = appContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val savedPurchaseJson = prefs.getString(KEY_PURCHASE_DATA_JSON, null)
        val savedSignature = prefs.getString(KEY_DATA_SIGNATURE, null)

        var isOfflineVipValid = false
        if (!savedPurchaseJson.isNullOrBlank() && !savedSignature.isNullOrBlank()) {
            val verified = Security.verifyPurchase(Security.BAZAAR_PUBLIC_KEY, savedPurchaseJson, savedSignature)
            if (verified) {
                try {
                    val purchase = json.decodeFromString<PurchaseData>(savedPurchaseJson)
                    val expectedAppId = appContext.packageName
                    if (purchase.productId == SKU_VIP &&
                        purchase.purchaseState == 0 &&
                        (purchase.packageName.isNullOrBlank() || purchase.packageName == expectedAppId) &&
                        !purchase.purchaseToken.isNullOrBlank()
                    ) {
                        isOfflineVipValid = true
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "خطا در پارس رسید آفلاین ذخیره‌شده: ${e.message}")
                }
            }
        }

        setVipState(isOfflineVipValid)
        _skuPrice.value = prefs.getString(KEY_LAST_KNOWN_PRICE, null)

        // اتصال ایمن به سرویس بازار
        bindToBazaarService(appContext)
    }

    private fun bindToBazaarService(context: Context) {
        if (isBound && billingService != null) return

        if (!isBazaarInstalled(context)) {
            Log.w(TAG, "اپلیکیشن بازار روی دستگاه نصب نیست.")
            return
        }

        try {
            val serviceIntent = Intent(BAZAAR_BILLING_ACTION).apply {
                setPackage(BAZAAR_PACKAGE)
            }
            context.bindService(serviceIntent, serviceConnection, Context.BIND_AUTO_CREATE)
        } catch (e: Exception) {
            Log.e(TAG, "خطا در bind شدن به سرویس بازار: ${e.message}")
        }
    }

    override fun unbind(context: Context) {
        if (isBound) {
            try {
                context.unbindService(serviceConnection)
            } catch (e: Exception) {
                Log.w(TAG, "خطا در unbind سرویس بازار: ${e.message}")
            } finally {
                isBound = false
                billingService = null
                connectionDeferred = CompletableDeferred()
            }
        }
    }

    private suspend fun awaitConnectedService(context: Context, timeoutMs: Long = 5000L): IInAppBillingService? {
        billingService?.let { return it }

        bindToBazaarService(context)
        return withTimeoutOrNull(timeoutMs) {
            if (billingService != null) {
                billingService
            } else {
                connectionDeferred.await()
            }
        } ?: billingService
    }

    private fun findActivity(context: Context): Activity? {
        var ctx: Context? = context
        while (ctx is android.content.ContextWrapper) {
            if (ctx is Activity) return ctx
            ctx = ctx.baseContext
        }
        return null
    }

    private fun isBazaarInstalled(context: Context): Boolean {
        return try {
            context.packageManager.getPackageInfo(BAZAAR_PACKAGE, 0)
            true
        } catch (e: Exception) {
            false
        }
    }

    override fun checkVipStatusOnAppStart(context: Context) {
        scope.launch {
            queryPurchasesInternal(context)
        }
    }

    override fun refreshSkuDetails(context: Context, onResult: ((Boolean, String?) -> Unit)?) {
        scope.launch {
            _isQueryingSku.value = true
            val success = fetchSkuDetailsInternal(context)
            _isQueryingSku.value = false
            withContext(Dispatchers.Main) {
                onResult?.invoke(success, _skuPrice.value)
            }
        }
    }

    private suspend fun queryPurchasesInternal(context: Context): Boolean {
        return withContext(Dispatchers.IO) {
            val service = awaitConnectedService(context, timeoutMs = 4000L)
            if (service == null) {
                Log.w(TAG, "سرویس بازار آماده نیست، استفاده از کش آفلاین تاییدشده.")
                return@withContext _isVipUnlocked.value
            }

            try {
                // بررسی پشتیبانی بیلینگ در بازار
                val isSupported = service.isBillingSupported(3, context.packageName, "inapp")
                if (isSupported != BillingResponseCodes.RESULT_OK) {
                    Log.w(TAG, "پرداخت بازار پشتیبانی نمی‌شود (کد: $isSupported)")
                    return@withContext false
                }

                val ownedItems = service.getPurchases(3, context.packageName, "inapp", null)
                val responseCode = ownedItems?.getInt("RESPONSE_CODE", BillingResponseCodes.RESULT_ERROR)
                    ?: BillingResponseCodes.RESULT_ERROR

                if (responseCode == BillingResponseCodes.RESULT_OK && ownedItems != null) {
                    val purchaseDataList = ownedItems.getStringArrayList("INAPP_PURCHASE_DATA_LIST") ?: arrayListOf()
                    val signatureList = ownedItems.getStringArrayList("INAPP_DATA_SIGNATURE_LIST") ?: arrayListOf()

                    var hasValidVip = false
                    var validPurchaseJson: String? = null
                    var validSignature: String? = null

                    val expectedAppId = context.packageName

                    for (i in purchaseDataList.indices) {
                        val purchaseJson = purchaseDataList[i]
                        val signature = signatureList.getOrNull(i) ?: ""

                        // اعتبارسنجی دقیق امضای دیجیتال بازار
                        val isSignatureValid = Security.verifyPurchase(Security.BAZAAR_PUBLIC_KEY, purchaseJson, signature)
                        if (isSignatureValid) {
                            try {
                                val purchase = json.decodeFromString<PurchaseData>(purchaseJson)
                                if (purchase.productId == SKU_VIP &&
                                    purchase.purchaseState == 0 &&
                                    (purchase.packageName.isNullOrBlank() || purchase.packageName == expectedAppId) &&
                                    !purchase.purchaseToken.isNullOrBlank()
                                ) {
                                    hasValidVip = true
                                    validPurchaseJson = purchaseJson
                                    validSignature = signature
                                    break
                                }
                            } catch (e: Exception) {
                                Log.e(TAG, "خطا در پارس رسید خرید: ${e.message}")
                            }
                        } else {
                            Log.e(TAG, "امضای یکی از خریدهای دریافتی معتبر نبود و رد شد.")
                        }
                    }

                    // به‌روزرسانی وضعیت VIP و ذخیره رسید و امضا در SharedPreferences
                    val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                    prefs.edit()
                        .putBoolean(KEY_IS_VIP, hasValidVip)
                        .putString(KEY_PURCHASE_DATA_JSON, validPurchaseJson)
                        .putString(KEY_DATA_SIGNATURE, validSignature)
                        .apply()

                    withContext(Dispatchers.Main) {
                        setVipState(hasValidVip)
                    }
                    return@withContext hasValidVip
                } else {
                    Log.w(TAG, "پاسخ دریافت خریدهای بازار موفق نبود (کد: $responseCode)")
                    return@withContext false
                }
            } catch (e: Exception) {
                Log.e(TAG, "خطای استعلام خریدها از بازار: ${e.message}")
                return@withContext false
            }
        }
    }

    private suspend fun fetchSkuDetailsInternal(context: Context): Boolean {
        return withContext(Dispatchers.IO) {
            val service = awaitConnectedService(context, timeoutMs = 4000L) ?: return@withContext false

            try {
                val queryBundle = Bundle().apply {
                    putStringArrayList("ITEM_ID_LIST", arrayListOf(SKU_VIP))
                }
                val skuDetailsBundle = service.getSkuDetails(3, context.packageName, "inapp", queryBundle)
                val responseCode = skuDetailsBundle?.getInt("RESPONSE_CODE", BillingResponseCodes.RESULT_ERROR)
                    ?: BillingResponseCodes.RESULT_ERROR

                if (responseCode == BillingResponseCodes.RESULT_OK && skuDetailsBundle != null) {
                    val detailsList = skuDetailsBundle.getStringArrayList("DETAILS_LIST") ?: arrayListOf()
                    for (detailJson in detailsList) {
                        try {
                            val sku = json.decodeFromString<SkuDetails>(detailJson)
                            if (sku.productId == SKU_VIP && sku.price.isNotBlank()) {
                                _skuPrice.value = sku.price
                                // ذخیره در کش
                                context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                                    .edit()
                                    .putString(KEY_LAST_KNOWN_PRICE, sku.price)
                                    .apply()
                                return@withContext true
                            }
                        } catch (e: Exception) {
                            Log.e(TAG, "خطا در پارس مشخصات محصول: ${e.message}")
                        }
                    }
                }
                false
            } catch (e: Exception) {
                Log.e(TAG, "خطای دریافت قیمت از بازار: ${e.message}")
                false
            }
        }
    }

    override fun purchaseVip(context: Context, onResult: (Boolean, String) -> Unit) {
        if (!isBazaarInstalled(context)) {
            onResult(false, "برنامه بازار روی دستگاه شما نصب نیست. لطفاً ابتدا بازار را نصب کنید.")
            return
        }

        val activity = findActivity(context)
        if (activity == null) {
            onResult(false, "خطا: دسترسی به اکتیویتی برای شروع درگاه پرداخت میسر نشد.")
            return
        }

        // فقط از طریق pendingPurchaseCallback پاسخ ارسال می‌شود تا کال‌بک دوبار اجرا نگردد
        pendingPurchaseCallback = onResult

        scope.launch {
            val service = awaitConnectedService(context, timeoutMs = 5000L)
            if (service == null) {
                withContext(Dispatchers.Main) {
                    val cb = pendingPurchaseCallback
                    pendingPurchaseCallback = null
                    cb?.invoke(false, "اتصال به سرویس بازار برقرار نشد. لطفاً چند لحظه بعد تلاش کنید.")
                }
                return@launch
            }

            try {
                // بررسی ساپورت
                val supported = service.isBillingSupported(3, context.packageName, "inapp")
                if (supported != BillingResponseCodes.RESULT_OK) {
                    val errorMsg = BillingResponseCodes.getPersianErrorMessage(supported)
                    withContext(Dispatchers.Main) {
                        val cb = pendingPurchaseCallback
                        pendingPurchaseCallback = null
                        cb?.invoke(false, errorMsg)
                    }
                    return@launch
                }

                currentDeveloperPayload = UUID.randomUUID().toString()
                val buyIntentBundle = service.getBuyIntent(
                    3,
                    context.packageName,
                    SKU_VIP,
                    "inapp",
                    currentDeveloperPayload
                )

                val responseCode = buyIntentBundle?.getInt("RESPONSE_CODE", BillingResponseCodes.RESULT_ERROR)
                    ?: BillingResponseCodes.RESULT_ERROR

                if (responseCode == BillingResponseCodes.RESULT_OK && buyIntentBundle != null) {
                    val pendingIntent = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                        buyIntentBundle.getParcelable("BUY_INTENT", PendingIntent::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        buyIntentBundle.getParcelable<PendingIntent>("BUY_INTENT")
                    }

                    if (pendingIntent != null) {
                        // فراخوانی قطعی در ترد اصلی (Dispatchers.Main)
                        withContext(Dispatchers.Main) {
                            try {
                                activity.startIntentSenderForResult(
                                    pendingIntent.intentSender,
                                    RC_PURCHASE,
                                    Intent(),
                                    0,
                                    0,
                                    0
                                )
                            } catch (e: Exception) {
                                Log.e(TAG, "خطا در startIntentSenderForResult: ${e.message}")
                                val cb = pendingPurchaseCallback
                                pendingPurchaseCallback = null
                                cb?.invoke(false, "خطا در اجرای درگاه بازار: ${e.message}")
                            }
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            val cb = pendingPurchaseCallback
                            pendingPurchaseCallback = null
                            cb?.invoke(false, "اینتنت خرید از بازار دریافت نشد.")
                        }
                    }
                } else if (responseCode == BillingResponseCodes.RESULT_ITEM_ALREADY_OWNED) {
                    // محصول قبلاً خریداری شده است
                    val restored = queryPurchasesInternal(context)
                    withContext(Dispatchers.Main) {
                        val cb = pendingPurchaseCallback
                        pendingPurchaseCallback = null
                        if (restored) {
                            cb?.invoke(true, "شما قبلاً این محصول را خریداری کرده‌اید. نسخه VIP فعال شد.")
                        } else {
                            cb?.invoke(false, "محصول در حساب بازار شما موجود است، اما اعتبارسنجی ناموفق بود.")
                        }
                    }
                } else {
                    val err = BillingResponseCodes.getPersianErrorMessage(responseCode)
                    withContext(Dispatchers.Main) {
                        val cb = pendingPurchaseCallback
                        pendingPurchaseCallback = null
                        cb?.invoke(false, err)
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "خطا در شروع فرایند خرید: ${e.message}")
                withContext(Dispatchers.Main) {
                    val cb = pendingPurchaseCallback
                    pendingPurchaseCallback = null
                    cb?.invoke(false, "خطا در شروع پرداخت: ${e.message}")
                }
            }
        }
    }

    override fun handleActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?,
        onResult: (Boolean, String) -> Unit
    ): Boolean {
        if (requestCode != RC_PURCHASE) return false

        // یک نقطه مرکزی برای ارسال پاسخ: اگر دیالوگ خرید منتظر نتیجه است، نتیجه به همان داده می‌شود
        // (تا دیالوگ بعد از خرید موفق بسته شود)، در غیر این صورت به کال‌بک اکتیویتی.
        val finishWithResult: (Boolean, String) -> Unit = { success, message ->
            val pending = pendingPurchaseCallback
            pendingPurchaseCallback = null
            if (pending != null) pending(success, message) else onResult(success, message)
        }

        if (resultCode == Activity.RESULT_CANCELED) {
            finishWithResult(false, "فرآیند خرید توسط شما لغو شد.")
            return true
        }

        if (data == null) {
            // در صورت قطع شدن Intent، یکبار getPurchases از سرور بازار استعلام می‌شود
            scope.launch {
                val restored = queryPurchasesInternal(appContext)
                withContext(Dispatchers.Main) {
                    if (restored) {
                        finishWithResult(true, "خرید نسخه طلایی تایید شد.")
                    } else {
                        finishWithResult(false, "داده‌های خرید دریافت نشد.")
                    }
                }
            }
            return true
        }

        val responseCode = data.getIntExtra("RESPONSE_CODE", BillingResponseCodes.RESULT_OK)
        if (responseCode != BillingResponseCodes.RESULT_OK) {
            val err = BillingResponseCodes.getPersianErrorMessage(responseCode)
            finishWithResult(false, err)
            return true
        }

        val purchaseDataJson = data.getStringExtra("INAPP_PURCHASE_DATA") ?: ""
        val dataSignature = data.getStringExtra("INAPP_DATA_SIGNATURE") ?: ""

        if (purchaseDataJson.isBlank() || dataSignature.isBlank()) {
            // تلاش برای استعلام مجدد از بازار در صورت مفقود شدن دیتا در اینتنت
            scope.launch {
                val restored = queryPurchasesInternal(appContext)
                withContext(Dispatchers.Main) {
                    if (restored) {
                        finishWithResult(true, "خرید طلایی از حساب بازار تایید شد.")
                    } else {
                        finishWithResult(false, "اطلاعات رسید خرید یا امضای بازار ناقص است.")
                    }
                }
            }
            return true
        }

        // اعتبارسنجی قطعی با کلید RSA عمومی بازار
        val verified = Security.verifyPurchase(Security.BAZAAR_PUBLIC_KEY, purchaseDataJson, dataSignature)
        if (!verified) {
            Log.e(TAG, "امضای رسید خرید نامعتبر است!")
            finishWithResult(false, "خطای امنیتی: امضای دیجیتال خرید با کلید عمومی بازار مطابقت ندارد.")
            return true
        }

        try {
            val purchase = json.decodeFromString<PurchaseData>(purchaseDataJson)

            // بررسی SKU
            if (purchase.productId != SKU_VIP) {
                finishWithResult(false, "کد محصول نامعتبر است (${purchase.productId}).")
                return true
            }

            // بررسی وضعیت خرید (باید 0 باشد: Purchased)
            if (purchase.purchaseState != 0) {
                finishWithResult(false, "وضعیت خرید معتبر نیست (کد وضعیت: ${purchase.purchaseState}).")
                return true
            }

            // بررسی پکیج‌نیم اپلیکیشن با رسید
            val expectedAppId = appContext.packageName
            if (!purchase.packageName.isNullOrBlank() && purchase.packageName != expectedAppId) {
                Log.e(TAG, "پکیج‌نیم رسید (${purchase.packageName}) با اپ ($expectedAppId) تطابق ندارد.")
                finishWithResult(false, "خطای امنیتی: شناسه بسته اپلیکیشن با رسید خرید مطابقت ندارد.")
                return true
            }

            // بررسی purchaseToken غیرخالی
            if (purchase.purchaseToken.isNullOrBlank()) {
                Log.e(TAG, "توکن خرید خالی است.")
                finishWithResult(false, "خطای امنیتی: توکن خرید معتبر نیست.")
                return true
            }

            // بررسی Developer Payload در صورت وجود
            if (currentDeveloperPayload.isNotBlank() && purchase.developerPayload != currentDeveloperPayload) {
                Log.w(TAG, "هشدار: developerPayload تطابق ندارد.")
            }

            // ذخیره رسید و امضا در حافظه برای تایید آفلاین پایدار
            val prefs = appContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            prefs.edit()
                .putBoolean(KEY_IS_VIP, true)
                .putString(KEY_PURCHASE_DATA_JSON, purchaseDataJson)
                .putString(KEY_DATA_SIGNATURE, dataSignature)
                .apply()

            setVipState(true)

            // انجام یک بار getPurchases مطمئن در پس‌زمینه
            scope.launch {
                queryPurchasesInternal(appContext)
            }

            finishWithResult(true, "خرید نسخه طلایی سیمیار با موفقیت انجام شد و فعال گردید.")
        } catch (e: Exception) {
            Log.e(TAG, "خطا در ارزیابی نهایی خرید: ${e.message}")
            finishWithResult(false, "خطا در بررسی رسید: ${e.message}")
        }

        return true
    }

    override fun restorePurchases(context: Context, onResult: (Boolean, String) -> Unit) {
        if (!isBazaarInstalled(context)) {
            onResult(false, "برنامه بازار روی دستگاه شما نصب نیست.")
            return
        }

        scope.launch {
            val success = queryPurchasesInternal(context)
            withContext(Dispatchers.Main) {
                if (success) {
                    onResult(true, "اشتراک طلایی با موفقیت از بازار بازیابی شد.")
                } else {
                    onResult(false, "خریدی برای این حساب کاربری در بازار یافت نشد.")
                }
            }
        }
    }

    override fun setVipUnlocked(context: Context, unlocked: Boolean) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_IS_VIP, unlocked).apply()
        setVipState(unlocked)
    }

    override fun isComponentTypeFree(type: ComponentType): Boolean {
        if (_isVipUnlocked.value) return true
        return freeBaseComponents.contains(type)
    }

    override fun isLessonFree(lessonIndex: Int): Boolean {
        if (_isVipUnlocked.value) return true
        return lessonIndex < 5 // ۵ درس اول رایگان است
    }

    override fun canCreateNewProject(currentCount: Int): Boolean {
        if (_isVipUnlocked.value) return true
        return currentCount < 3 // سقف ۳ پروژه برای کاربر رایگان
    }
}
