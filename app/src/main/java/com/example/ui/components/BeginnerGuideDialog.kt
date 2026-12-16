package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.SimYarGoldVip
import com.example.ui.theme.SimYarSemanticInfo
import com.example.ui.theme.SimYarSemanticRunning
import com.example.ui.theme.SimYarSemanticWarning
import com.example.util.PersianUtils
import com.example.viewmodel.AppNavScreen

private enum class GuideCategory(val title: String) {
    ALL("همه بخش‌ها"),
    QUICK_START("شروع سریع"),
    CIRCUIT("طراحی مدار"),
    PLC("شبیه‌ساز PLC"),
    ACADEMY("آموزشگاه و بانک"),
    PROJECTS("پروژه و تنظیمات"),
    BASICS("اصطلاحات و عیب‌یابی")
}

private data class GuideStep(
    val title: String,
    val detail: String
)

private data class GuideModule(
    val id: String,
    val category: GuideCategory,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val steps: List<GuideStep>,
    val proTip: String,
    val targetScreen: AppNavScreen? = null,
    val targetButtonLabel: String? = null
)

@Composable
fun BeginnerGuideDialog(
    onDismiss: () -> Unit,
    onNavigateToSection: (AppNavScreen) -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val primaryColor = MaterialTheme.colorScheme.primary
    val runningGreen = if (isDark) SimYarSemanticRunning else Color(0xFF059669)
    val amberAccent = if (isDark) SimYarGoldVip else Color(0xFFD97706)
    val infoAccent = if (isDark) SimYarSemanticInfo else Color(0xFF0284C7)

    var selectedCategory by remember { mutableStateOf(GuideCategory.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var expandedId by remember { mutableStateOf<String?>("mod_overview") }

    val modules = remember(primaryColor, runningGreen, amberAccent, infoAccent) {
        listOf(
            GuideModule(
                id = "mod_overview",
                category = GuideCategory.QUICK_START,
                title = "۱. نقشه راه سریع و آشنایی با بخش‌های سیمیار",
                subtitle = "معرفی ۵ بخش اصلی نوار پایین و مسیر یادگیری از صفر",
                icon = Icons.Outlined.AutoAwesome,
                accent = primaryColor,
                steps = listOf(
                    GuideStep(
                        title = "بخش «پروژه‌ها» (دکمه اول نوار پایین)",
                        detail = "تمام مدارهایی که ذخیره می‌کنید اینجا نگهداری می‌شوند. می‌توانید پروژه جدید بسازید، پروژه‌های قبلی را باز یا کپی کنید و خروجی JSON بگیرید."
                    ),
                    GuideStep(
                        title = "بخش «طراحی مدار» (بوم اصلی برق صنعتی)",
                        detail = "محیط کشیدن مدار فرمان و قدرت سه‌فاز و تک‌فاز است. از اینجا قطعات استاندارد را روی صفحه می‌گذارید، سیم‌کشی می‌کنید و مدار را زنده شبیه‌سازی می‌کنید."
                    ),
                    GuideStep(
                        title = "بخش «PLC» (برنامه‌نویسی نردبانی)",
                        detail = "شبیه‌ساز PLC استاندارد IEC 61131-3 است که با زبان لدر (Ladder) رانگ‌های منطقی، تایمر و شمارنده می‌سازید و ورودی/خروجی‌ها را تست می‌کنید."
                    ),
                    GuideStep(
                        title = "بخش «آموزشگاه» (دروس و آزمایش‌های عملی)",
                        detail = "بیش از ۱۰۰ درس و آزمایش طبقه‌بندی‌شده دارد. با یک لمس می‌توانید مدار آماده هر آزمایش را مستقیماً وارد بوم طراحی کنید و عملکرد آن را ببینید."
                    ),
                    GuideStep(
                        title = "بخش «تنظیمات» و «بانک قطعات IEC»",
                        detail = "تغییر تم تیره و روشن، فعال کردن اعداد فارسی، شبکه شطرنجی، لرزش لمسی و دسترسی به مرجع استاندارد پایه‌ها و کدهای تجهیزات برق صنعتی."
                    )
                ),
                proTip = "اگر کاملاً مبتدی هستید، ابتدا از بخش «آموزشگاه» یک آزمایش ساده مثل راه‌اندازی مستقیم موتور (DOL) را باز کنید و اجرای آن را روی بوم تماشا کنید."
            ),
            GuideModule(
                id = "mod_circuit",
                category = GuideCategory.CIRCUIT,
                title = "۲. راهنمای کامل بوم «طراحی مدار»",
                subtitle = "نحوه گذاشتن قطعه، سیم‌بندی، نام‌گذاری KM و شبیه‌سازی زنده",
                icon = Icons.Outlined.AccountTree,
                accent = runningGreen,
                steps = listOf(
                    GuideStep(
                        title = "گام اول: افزودن قطعه یا انتخاب قالب آماده",
                        detail = "از نوار ابزار پایین یا دکمه «قطعات» تجهیزات مورد نیاز (فاز، نول، فیوز MCB، شستی‌ها، کنتاکتور و موتور) را اضافه کنید؛ یا از آیکون قالب‌های بالا، مدار آماده DOL یا ستاره-مثلث را بارگذاری کنید."
                    ),
                    GuideStep(
                        title = "گام دوم: سیم‌بندی درست بین پایانه‌ها",
                        detail = "برای سیم کشیدن، روی دایره پایانه خروجی قطعه اول ضربه بزنید و سپس پایانه ورودی قطعه دوم را لمس کنید. سیم بلافاصله با مسیر تمیز کشیده می‌شود."
                    ),
                    GuideStep(
                        title = "گام سوم: حرکت آزاد و بزرگ‌نمایی بوم",
                        detail = "با یک انگشت روی فضای خالی صفحه حرکت کنید (Pan)، با دو انگشت بزرگ‌نمایی (Zoom) انجام دهید و هر زمان مدار از دید خارج شد دکمه «Fit / جاگیری در صفحه» را بزنید."
                    ),
                    GuideStep(
                        title = "گام چهارم: هماهنگ کردن برچسب (Tag) کنتاکتور و تایمر",
                        detail = "خیلی مهم: روی بوبین کنتاکتور ضربه بزنید و برچسب آن را مثلاً KM1 بگذارید. سپس تیغه کمکی خودنگهدار (13-14) را هم دقیقاً KM1 نام‌گذاری کنید تا با برق‌دار شدن بوبین، تیغه‌اش هم عمل کند."
                    ),
                    GuideStep(
                        title = "گام پنجم: اجرای شبیه‌سازی و تست شستی‌ها",
                        detail = "دکمه سبز «اجرا» را بزنید. سپس روی شستی استارت یا کلید MCB ضربه بزنید تا تغییر وضعیت دهد و مسیر جریان سبز رنگ و چرخش موتور را ببینید. در صورت اتصال کوتاه یا نقص مدار، پیام راهنما نمایش داده می‌شود."
                    )
                ),
                proTip = "برای حذف یا جابجایی دقیق یک سیم یا قطعه، ابتدا روی خود قطعه ضربه بزنید تا پنل ویرایش، چرخش، کپی و حذف باز شود.",
                targetScreen = AppNavScreen.CIRCUIT_DESIGNER,
                targetButtonLabel = "رفتن به بوم طراحی مدار"
            ),
            GuideModule(
                id = "mod_plc",
                category = GuideCategory.PLC,
                title = "۳. راهنمای کامل «شبیه‌ساز PLC نردبانی»",
                subtitle = "ساخت رانگ، شاخه موازی OR، تایمر، شمارنده و کنسول I/O",
                icon = Icons.Outlined.Memory,
                accent = amberAccent,
                steps = listOf(
                    GuideStep(
                        title = "درک ریل‌های لدر (چپ به راست)",
                        detail = "برق از ریل عمودی سمت چپ وارد کنتاکت‌های شرطی (ورودی‌ها مثل I0.0) می‌شود و در صورت برقراری شرط، بوبین خروجی (Q0.0)، تایمر یا شمارنده در سمت راست را فعال می‌کند."
                    ),
                    GuideStep(
                        title = "تفاوت حالت «تست» و «ویرایش» در نوار بالا",
                        detail = "در حالت «تست»، با لمس کنتاکت‌های ورودی (I0.x) می‌توانید وضعیت آن‌ها را سریع تغییر دهید. در حالت «ویرایش»، لمس هر قطعه (کنتاکت، بوبین، تایمر یا شمارنده) پنجره تغییر نوع، آدرس، زمان Preset و حذف را باز می‌کند."
                    ),
                    GuideStep(
                        title = "ساخت مدار خودنگهدار با «شاخه OR»",
                        detail = "برای ساخت خودنگهدار واقعی، زیر هر رانگ دکمه «شاخه OR» را بزنید، کنتاکت استارت (مثلاً I0.1) را انتخاب کنید و یک کنتاکت باز با آدرس خروجی (Q0.0) موازی با آن قرار دهید."
                    ),
                    GuideStep(
                        title = "ابزارهای اجرای برنامه: RUN، گام تکی، ریست و قالب‌ها",
                        detail = "با «اجرا RUN» اسکن پیوسته PLC شروع می‌شود. با «گام تکی» می‌توانید برنامه را فقط یک چرخه به جلو ببرید. دکمه «ریست حافظه» تمام تایمرها، شمارنده‌ها و خروجی‌ها را صفر می‌کند و «قالب‌های آماده» مدارهایی مثل چپگرد/راستگرد و شمارنده را آماده دارد."
                    ),
                    GuideStep(
                        title = "نوار تحریک سریع و تب «کنسول I/O و حافظه»",
                        detail = "در پایین بوم لدر می‌توانید بین حالت «کلید ماندگار» و «شستی لحظه‌ای» (مخصوص تست استارت/استپ) جابجا شوید. در تب «کنسول I/O و حافظه» هم دسترسی کامل به I0.0 تا I0.7، Q0.0 تا Q0.7، حافظه‌های M و جدول زنده تایمر/شمارنده دارید."
                    )
                ),
                proTip = "تایمر TON پس از وصل ماندن ورودی به اندازه زمان تنظیم‌شده خروجی می‌دهد، ولی تایمر TOF پس از قطع شدن ورودی، خروجی را برای مدت زمان Preset روشن نگه می‌دارد.",
                targetScreen = AppNavScreen.LADDER_PLC,
                targetButtonLabel = "رفتن به شبیه‌ساز PLC"
            ),
            GuideModule(
                id = "mod_academy",
                category = GuideCategory.ACADEMY,
                title = "۴. استفاده از «آموزشگاه عملی» و «بانک قطعات IEC»",
                subtitle = "یادگیری استانداردهای صنعتی و انتقال مستقیم تمرین‌ها روی بوم",
                icon = Icons.Outlined.School,
                accent = infoAccent,
                steps = listOf(
                    GuideStep(
                        title = "درس‌های طبقه‌بندی‌شده در آموزشگاه",
                        detail = "آموزشگاه شامل فصل‌های منظم از مبانی پایه برق تا مدارهای صنعتی، حفاظتی و PLC است. می‌توانید سطح خود را انتخاب کرده و فصل‌ها را به ترتیب بخوانید."
                    ),
                    GuideStep(
                        title = "باز کردن مدار آزمایش روی بوم طراحی",
                        detail = "داخل صفحه جزئیات بسیاری از آزمایش‌ها، دکمه اجرای عملی مدار وجود دارد تا مدار کامل درس روی بوم بارگذاری شود و بدون سیم‌بندی مجدد آن را تست و ویرایش کنید."
                    ),
                    GuideStep(
                        title = "مرجع استاندارد شماره‌گذاری در بانک قطعات",
                        detail = "از بخش تنظیمات وارد «بانک اطلاعات و استاندارد قطعات (IEC)» شوید تا کاربرد دقیق ترمینال‌ها مثل A1-A2 (بوبین)، 13-14 (باز)، 21-22 (بسته) و 95-96 (بیمتال) را یاد بگیرید."
                    )
                ),
                proTip = "قبل از طراحی مدار جدید از صفر، توضیحات مربوط به همان قطعه را در «بانک قطعات IEC» نگاه کنید تا شماره‌های ورودی و خروجی را اشتباه نبندید.",
                targetScreen = AppNavScreen.ACADEMY,
                targetButtonLabel = "ورود به آموزشگاه"
            ),
            GuideModule(
                id = "mod_projects",
                category = GuideCategory.PROJECTS,
                title = "۵. ذخیره «پروژه‌ها»، خروجی نقشه و «تنظیمات»",
                subtitle = "نگهداری مدارها، اشتراک‌گذاری PDF/PNG/JSON و شخصی‌سازی محیط",
                icon = Icons.Outlined.Folder,
                accent = primaryColor,
                steps = listOf(
                    GuideStep(
                        title = "ذخیره و مدیریت پروژه‌ها",
                        detail = "در بوم طراحی مدار دکمه «ذخیره» را بزنید تا مدار در لیست «پروژه‌ها» ثبت شود. در صفحه پروژه‌ها می‌توانید مدارها را جستجو، تکثیر یا حذف کنید."
                    ),
                    GuideStep(
                        title = "تهیه خروجی PDF، تصویر PNG و فایل JSON",
                        detail = "از آیکون PDF در بالای بوم طراحی مدار می‌توانید نقشه استاندارد مهندسی با جدول اطلاعات یا تصویر باکیفیت مدار را ذخیره و برای دیگران ارسال کنید."
                    ),
                    GuideStep(
                        title = "شخصی‌سازی محیط در تنظیمات",
                        detail = "در تب «تنظیمات» می‌توانید تم تیره (مناسب کار طولانی) یا روشن، اعداد فارسی، چسبیدن خودکار به شبکه شطرنجی (Snap to Grid) و لرزش لمسی را روشن یا خاموش کنید."
                    )
                ),
                proTip = "اگر می‌خواهید یک مدار موفق را تغییر دهید بدون اینکه نسخه اصلی خراب شود، در صفحه «پروژه‌ها» گزینه کپی آن را بزنید یا با نام جدید ذخیره کنید.",
                targetScreen = AppNavScreen.PROJECTS_LIST,
                targetButtonLabel = "مشاهده لیست پروژه‌ها"
            ),
            GuideModule(
                id = "mod_basics",
                category = GuideCategory.BASICS,
                title = "۶. واژه‌نامه مبتدی‌ها و چک‌لیست عیب‌یابی مدار",
                subtitle = "مفاهیم NO/NC، خودنگهدار، اینترلاک و رفع خطاهای رایج",
                icon = Icons.Outlined.HelpOutline,
                accent = SimYarSemanticWarning,
                steps = listOf(
                    GuideStep(
                        title = "تفاوت کنتاکت باز (NO) و کنتاکت بسته (NC)",
                        detail = "تیغه NO (مثل شستی استارت، پایه‌های 13-14) در حالت عادی قطع است و با فشار دادن وصل می‌شود. تیغه NC (مثل شستی استپ، پایه‌های 21-22) در حالت عادی وصل است و با فشار دادن قطع می‌شود."
                    ),
                    GuideStep(
                        title = "خودنگهدار (Self-Hold) و اینترلاک (Interlock) چیست؟",
                        detail = "خودنگهدار یک تیغه NO از کنتاکتور است که موازی با شستی استارت بسته می‌شود تا بعد از رها کردن دکمه استارت، کنتاکتور همچنان روشن بماند. اینترلاک یعنی گذاشتن تیغه NC کنتاکتور اول در مسیر کنتاکتور دوم تا دو جهت چپگرد و راستگرد همزمان وصل نشوند و اتصالی رخ ندهد."
                    ),
                    GuideStep(
                        title = "چرا با زدن دکمه استارت مدارم روشن نمی‌شود؟ (۴ بررسی فوری)",
                        detail = "۱) مطمئن شوید فیوز مینیاتوری (MCB) و کلیدهای محافظ بسته هستند.\n۲) بررسی کنید مسیر از فاز (L1) تا بوبین (A1) و از سر دیگر بوبین (A2) تا نول (N) کامل سیم‌بندی شده باشد.\n۳) نام تگ بوبین (مثلاً KM1) با تیغه‌های کمکی آن دقیقاً یکسان باشد.\n۴) در مدار قدرت موتور سه‌فاز، هر سه خط L1/L2/L3 به U/V/W متصل باشند."
                    )
                ),
                proTip = "از نوار خطای بالای بوم طراحی مدار کمک بگیرید؛ موتور شبیه‌ساز به صورت خودکار اتصالی فاز به نول یا ترمینال‌های بدون سیم را به شما اطلاع می‌دهد.",
                targetScreen = AppNavScreen.KNOWLEDGE_BASE,
                targetButtonLabel = "باز کردن بانک اطلاعات IEC"
            )
        )
    }

    val filteredModules = remember(modules, selectedCategory, searchQuery) {
        val q = searchQuery.trim()
        modules.filter { mod ->
            val matchCat = selectedCategory == GuideCategory.ALL || mod.category == selectedCategory
            val matchSearch = q.isBlank() ||
                mod.title.contains(q, ignoreCase = true) ||
                mod.subtitle.contains(q, ignoreCase = true) ||
                mod.proTip.contains(q, ignoreCase = true) ||
                mod.steps.any { it.title.contains(q, ignoreCase = true) || it.detail.contains(q, ignoreCase = true) }
            matchCat && matchSearch
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        BackHandler { onDismiss() }

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                // نوار بالای راهنمای جامع مبتدی‌ها
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 3.dp,
                    border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .statusBarsPadding()
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                IconButton(
                                    onClick = onDismiss,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .semantics { contentDescription = "بستن راهنما" }
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "راهنمای جامع کاربران مبتدی",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(99.dp))
                                                .background(runningGreen.copy(alpha = 0.16f))
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "شروع از صفر",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = runningGreen
                                            )
                                        }
                                    }
                                    Text(
                                        text = "آموزش کامل تمام بخش‌های سیمیار به زبان ساده",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .size(48.dp)
                                    .semantics { contentDescription = "بستن پنجره راهنما" }
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("جستجو در راهنما (مثلاً خودنگهدار، PLC، سیم‌بندی)...", fontSize = 12.sp) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            trailingIcon = if (searchQuery.isNotEmpty()) {
                                {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(
                                            imageVector = Icons.Outlined.Close,
                                            contentDescription = "پاک کردن جستجو",
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            } else null,
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = primaryColor,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("beginner_guide_search")
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(GuideCategory.entries) { cat ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = cat },
                                    label = {
                                        Text(
                                            text = cat.title,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = primaryColor.copy(alpha = 0.16f),
                                        selectedLabelColor = primaryColor
                                    )
                                )
                            }
                        }
                    }
                }

                // لیست بخش‌های راهنما
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .navigationBarsPadding(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (filteredModules.isEmpty()) {
                        item {
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.MenuBook,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "موردی با عبارت جستجوشده یافت نشد",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    } else {
                        items(filteredModules, key = { it.id }) { module ->
                            val isExpanded = expandedId == module.id || searchQuery.isNotBlank()
                            BeginnerModuleCard(
                                module = module,
                                expanded = isExpanded,
                                onToggleExpand = {
                                    expandedId = if (expandedId == module.id) null else module.id
                                },
                                onNavigateClick = module.targetScreen?.let { screen ->
                                    {
                                        onDismiss()
                                        onNavigateToSection(screen)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BeginnerModuleCard(
    module: GuideModule,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onNavigateClick: (() -> Unit)?
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            width = if (expanded) 1.25.dp else 1.dp,
            color = if (expanded) module.accent.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant
        ),
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("guide_card_${module.id}")
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleExpand() }
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(module.accent.copy(alpha = 0.08f), Color.Transparent)
                        )
                    )
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(module.accent.copy(alpha = 0.15f))
                            .border(1.dp, module.accent.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = module.icon,
                            contentDescription = null,
                            tint = module.accent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = module.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = module.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = if (expanded) "بستن بخش" else "باز کردن بخش",
                    tint = module.accent,
                    modifier = Modifier.size(24.dp)
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    module.steps.forEachIndexed { index, step ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                                .padding(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(module.accent.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = PersianUtils.toPersianDigits(index + 1),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = module.accent
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = step.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = step.detail,
                                    fontSize = 11.sp,
                                    lineHeight = 18.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // نکته طلایی مخصوص مبتدی‌ها
                    Row(
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(SimYarSemanticWarning.copy(alpha = 0.12f))
                            .border(1.dp, SimYarSemanticWarning.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lightbulb,
                            contentDescription = null,
                            tint = SimYarSemanticWarning,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "نکته کاربردی: ${module.proTip}",
                            fontSize = 11.sp,
                            lineHeight = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    if (onNavigateClick != null && !module.targetButtonLabel.isNullOrBlank()) {
                        OutlinedButton(
                            onClick = onNavigateClick,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, module.accent.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CheckCircleOutline,
                                contentDescription = null,
                                tint = module.accent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = module.targetButtonLabel,
                                color = module.accent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                                contentDescription = null,
                                tint = module.accent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
