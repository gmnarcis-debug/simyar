package com.example.model

import com.example.model.LessonCircuitBuilder.auxNc
import com.example.model.LessonCircuitBuilder.auxNo
import com.example.model.LessonCircuitBuilder.buzzer
import com.example.model.LessonCircuitBuilder.coil
import com.example.model.LessonCircuitBuilder.eStop
import com.example.model.LessonCircuitBuilder.lampGreen
import com.example.model.LessonCircuitBuilder.lampRed
import com.example.model.LessonCircuitBuilder.lampYellow
import com.example.model.LessonCircuitBuilder.mcb
import com.example.model.LessonCircuitBuilder.neutral
import com.example.model.LessonCircuitBuilder.overload
import com.example.model.LessonCircuitBuilder.phase
import com.example.model.LessonCircuitBuilder.selector
import com.example.model.LessonCircuitBuilder.startBtn
import com.example.model.LessonCircuitBuilder.stopBtn
import com.example.model.LessonCircuitBuilder.timerNc
import com.example.model.LessonCircuitBuilder.timerNo
import com.example.model.LessonCircuitBuilder.tofCoil
import com.example.model.LessonCircuitBuilder.tonCoil
import com.example.model.LessonCircuitBuilder.w

internal object AcademyChapter3And4 {
    private val c3 = AcademyChapters.ch3.title
    private val c4 = AcademyChapters.ch4.title

    val lessons: List<AcademyLesson> = listOf(
        // ==================== فصل ۳: خودنگهدار و فرمان (۲۹ تا ۴۱) ====================
        AcademyLesson(
            id = 29,
            title = "مدار یکی پس از دیگری (ترتیب استارت اجباری)",
            level = "متوسط",
            category = c3,
            durationMinutes = 10,
            description = "کنتاکتور دوم تنها پس از وصل بودن کنتاکتور اول اجازه استارت دارد (مثال: نوار نقاله تغذیه و آسیاب).",
            objectiveText = "قرار دادن تیغه NO کنتاکتور K1 در مسیر استارت کنتاکتور K2.",
            initialProject = CircuitProject(
                id = "lesson_29",
                title = "آزمایش ۲۹: یکی پس از دیگری",
                description = "استارت ترتیبی دو کنتاکتور",
                components = listOf(
                    phase(x = 180f, y = 40f),
                    stopBtn(id = "sb0", x = 180f, y = 120f, label = "استپ کل"),
                    startBtn(id = "sb1", x = 60f, y = 230f, label = "استارت K1"),
                    auxNo(id = "km1_latch", x = 170f, y = 230f, tag = "K1"),
                    coil(id = "km1", x = 80f, y = 370f, tag = "K1"),
                    auxNo(id = "km1_inter", x = 310f, y = 160f, tag = "K1", label = "اجازه K1"),
                    startBtn(id = "sb2", x = 310f, y = 260f, label = "استارت K2"),
                    coil(id = "km2", x = 310f, y = 380f, tag = "K2"),
                    neutral(x = 180f, y = 500f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sb0", "21"),
                    w(2, "sb0", "22", "sb1", "13"),
                    w(3, "sb0", "22", "km1_latch", "13"),
                    w(4, "sb1", "14", "km1", "A1"),
                    w(5, "km1_latch", "14", "km1", "A1"),
                    w(6, "sb0", "22", "km1_inter", "13"),
                    w(7, "km1_inter", "14", "sb2", "13"),
                    w(8, "sb2", "14", "km2", "A1"),
                    w(9, "km1", "A2", "n1", "N"),
                    w(10, "km2", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "پیش از روشن شدن K1، فشردن استارت K2 نباید آن را روشن کند."
        ),
        AcademyLesson(
            id = 30,
            title = "مدار یکی به جای دیگری (سوئیچ متقابل دو پمپ)",
            level = "متوسط",
            category = c3,
            durationMinutes = 10,
            description = "هنگامی که پمپ دوم روشن شود، پمپ اول به صورت خودکار از مدار خارج می‌گردد.",
            objectiveText = "استفاده از تیغه NC کنتاکتور رقیب در مسیر تغذیه کنتاکتور دیگر.",
            initialProject = CircuitProject(
                id = "lesson_30",
                title = "آزمایش ۳۰: یکی به جای دیگری",
                description = "حذف خودکار بوبین اول با استارت بوبین دوم",
                components = listOf(
                    phase(x = 170f, y = 40f),
                    stopBtn(id = "sb0", x = 170f, y = 130f),
                    startBtn(id = "sb1", x = 70f, y = 240f, label = "پمپ ۱"),
                    startBtn(id = "sb2", x = 270f, y = 240f, label = "پمپ ۲"),
                    auxNc(id = "km2_nc", x = 70f, y = 350f, tag = "KM2"),
                    auxNc(id = "km1_nc", x = 270f, y = 350f, tag = "KM1"),
                    coil(id = "km1", x = 70f, y = 460f, tag = "KM1"),
                    coil(id = "km2", x = 270f, y = 460f, tag = "KM2"),
                    neutral(x = 170f, y = 570f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sb0", "21"),
                    w(2, "sb0", "22", "sb1", "13"),
                    w(3, "sb0", "22", "sb2", "13"),
                    w(4, "sb1", "14", "km2_nc", "21"),
                    w(5, "km2_nc", "22", "km1", "A1"),
                    w(6, "sb2", "14", "km1_nc", "21"),
                    w(7, "km1_nc", "22", "km2", "A1"),
                    w(8, "km1", "A2", "n1", "N"),
                    w(9, "km2", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "تنها یکی از دو کنتاکتور در لحظه فعال باقی می‌ماند."
        ),
        AcademyLesson(
            id = 31,
            title = "تغییر وضعیت دستی/اتوماتیک با کلید سلکتور (HOA)",
            level = "متوسط",
            category = c3,
            durationMinutes = 9,
            description = "جداسازی مد دستی (Hand) و اتوماتیک (Auto) در تابلوهای پمپاژ و تهویه.",
            objectiveText = "ساخت شاخه بای‌پاس دستی در کنار مسیر فرمان اتوماتیک.",
            initialProject = CircuitProject(
                id = "lesson_31",
                title = "آزمایش ۳۱: انتخابگر دستی/اتوماتیک",
                description = "مد کنترل دوحالته HOA",
                components = listOf(
                    phase(x = 170f, y = 50f),
                    selector(id = "sa_hand", x = 70f, y = 180f, label = "مد دستی"),
                    selector(id = "sa_auto", x = 260f, y = 180f, label = "مد اتومات"),
                    startBtn(id = "sb_auto", x = 260f, y = 300f, label = "فلوتر/سنسور"),
                    coil(id = "km1", x = 170f, y = 430f, tag = "KM1"),
                    neutral(x = 170f, y = 540f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sa_hand", "IN"),
                    w(2, "l1", "L", "sa_auto", "IN"),
                    w(3, "sa_hand", "OUT", "km1", "A1"),
                    w(4, "sa_auto", "OUT", "sb_auto", "13"),
                    w(5, "sb_auto", "14", "km1", "A1"),
                    w(6, "km1", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "در حالت دستی بدون نیاز به سنسور کنتاکتور وصل می‌شود."
        ),
        AcademyLesson(
            id = 32,
            title = "توقف با اولویت استپ (Stop Priority Circuit)",
            level = "متوسط",
            category = c3,
            durationMinutes = 8,
            description = "درک تفاوت قرارگیری استپ پیش از خودنگهدار (اولویت قطع) در برابر بعد از آن.",
            objectiveText = "بررسی قطع مطمئن بوبین حتی در صورت گیر کردن مکانیکی شستی استارت.",
            initialProject = CircuitProject(
                id = "lesson_32",
                title = "آزمایش ۳۲: اولویت قطع (Stop Priority)",
                description = "محل استاندارد شستی استپ",
                components = listOf(
                    phase(x = 150f, y = 50f),
                    stopBtn(id = "sb1", x = 150f, y = 150f, label = "استپ اولویت‌دار"),
                    startBtn(id = "sb2", x = 70f, y = 270f),
                    auxNo(id = "km1_no", x = 240f, y = 270f, tag = "KM1"),
                    coil(id = "km1", x = 150f, y = 400f, tag = "KM1"),
                    neutral(x = 150f, y = 520f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sb1", "21"),
                    w(2, "sb1", "22", "sb2", "13"),
                    w(3, "sb1", "22", "km1_no", "13"),
                    w(4, "sb2", "14", "km1", "A1"),
                    w(5, "km1_no", "14", "km1", "A1"),
                    w(6, "km1", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "فشردن استپ در هر حالتی تغذیه بوبین و خودنگهدار را قطع می‌کند."
        ),
        AcademyLesson(
            id = 33,
            title = "مدار کنترل با دو نوع استارت: لحظه‌ای و دائم (Jog + Latch)",
            level = "پیشرفته",
            category = c3,
            durationMinutes = 11,
            description = "امکان تست لحظه‌ای موتور برای تنظیم دستگاه و سپس راه‌اندازی دائم با شستی دیگر.",
            objectiveText = "جداسازی مسیر خودنگهدار توسط کنتاکت NC شستی Jog یا کلید کمکی.",
            initialProject = CircuitProject(
                id = "lesson_33",
                title = "آزمایش ۳۳: استارت دائم + ضربه‌ای",
                description = "ترکیب مد کار دائم و Jog",
                components = listOf(
                    phase(x = 170f, y = 40f),
                    stopBtn(id = "sb0", x = 170f, y = 120f),
                    startBtn(id = "sb_run", x = 70f, y = 220f, label = "استارت دائم"),
                    auxNo(id = "km1_no", x = 210f, y = 220f, tag = "KM1"),
                    startBtn(id = "sb_jog", x = 330f, y = 220f, label = "شستی JOG"),
                    coil(id = "km1", x = 170f, y = 370f, tag = "KM1"),
                    neutral(x = 170f, y = 490f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sb0", "21"),
                    w(2, "sb0", "22", "sb_run", "13"),
                    w(3, "sb0", "22", "km1_no", "13"),
                    w(4, "sb0", "22", "sb_jog", "13"),
                    w(5, "sb_run", "14", "km1", "A1"),
                    w(6, "km1_no", "14", "km1", "A1"),
                    w(7, "sb_jog", "14", "km1", "A1"),
                    w(8, "km1", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "استارت دائم بوبین را قفل می‌کند تا شستی استپ زده شود."
        ),
        AcademyLesson(
            id = 34,
            title = "تکثیر سیگنال با رله کمکی (Auxiliary Contactor Multiplier)",
            level = "متوسط",
            category = c3,
            durationMinutes = 8,
            description = "استفاده از یک رله کمکی KA1 برای فرمان دادن همزمان به ۳ بخش مجزا.",
            objectiveText = "فرمان دادن به چراغ کار، بوبین پمپ و هشدار با یک رله کمکی.",
            initialProject = CircuitProject(
                id = "lesson_34",
                title = "آزمایش ۳۴: رله تکثیر فرمان",
                description = "فرمان‌دهی همزمان به چند خروجی",
                components = listOf(
                    phase(x = 180f, y = 40f),
                    selector(id = "sa1", x = 60f, y = 160f),
                    coil(id = "ka1", x = 60f, y = 300f, tag = "KA1", label = "رله KA1"),
                    auxNo(id = "ka1_1", x = 200f, y = 160f, tag = "KA1"),
                    auxNo(id = "ka1_2", x = 330f, y = 160f, tag = "KA1"),
                    lampGreen(id = "hl1", x = 200f, y = 300f, label = "خروجی ۱"),
                    lampYellow(id = "hl2", x = 330f, y = 300f, label = "خروجی ۲"),
                    neutral(x = 180f, y = 440f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sa1", "IN"),
                    w(2, "sa1", "OUT", "ka1", "A1"),
                    w(3, "ka1", "A2", "n1", "N"),
                    w(4, "l1", "L", "ka1_1", "13"),
                    w(5, "ka1_1", "14", "hl1", "X1"),
                    w(6, "hl1", "X2", "n1", "N"),
                    w(7, "l1", "L", "ka1_2", "13"),
                    w(8, "ka1_2", "14", "hl2", "X1"),
                    w(9, "hl2", "X2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "با فعال شدن KA1 هر دو خروجی مستقل باید همزمان روشن شوند."
        ),
        AcademyLesson(
            id = 35,
            title = "توالی خروج عکس (First-In Last-Out Shutdown)",
            level = "پیشرفته",
            category = c3,
            durationMinutes = 12,
            description = "در خطوط انتقال، دستگاه دوم تا زمانی که دستگاه اول خاموش نشده نباید متوقف شود.",
            objectiveText = "بای‌پاس شستی استپ موتور اول تا زمان روشن بودن موتور دوم.",
            initialProject = CircuitProject(
                id = "lesson_35",
                title = "آزمایش ۳۵: خاموش‌کردن ترتیبی",
                description = "قفل توقف برای تخلیه کامل خط",
                components = listOf(
                    phase(x = 180f, y = 40f),
                    stopBtn(id = "sb1_stop", x = 70f, y = 140f, label = "استپ M1"),
                    auxNo(id = "km2_lock", x = 190f, y = 140f, tag = "K2", label = "قفل K2"),
                    startBtn(id = "sb1_start", x = 70f, y = 260f, label = "استارت M1"),
                    coil(id = "km1", x = 70f, y = 390f, tag = "K1"),
                    stopBtn(id = "sb2_stop", x = 320f, y = 140f, label = "استپ M2"),
                    startBtn(id = "sb2_start", x = 320f, y = 260f, label = "استارت M2"),
                    coil(id = "km2", x = 320f, y = 390f, tag = "K2"),
                    neutral(x = 180f, y = 520f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sb1_stop", "21"),
                    w(2, "l1", "L", "km2_lock", "13"),
                    w(3, "sb1_stop", "22", "sb1_start", "13"),
                    w(4, "km2_lock", "14", "sb1_start", "13"),
                    w(5, "sb1_start", "14", "km1", "A1"),
                    w(6, "l1", "L", "sb2_stop", "21"),
                    w(7, "sb2_stop", "22", "sb2_start", "13"),
                    w(8, "sb2_start", "14", "km2", "A1"),
                    w(9, "km1", "A2", "n1", "N"),
                    w(10, "km2", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "وقتی K2 فعال است، استپ M1 به تنهایی K1 را قطع نمی‌کند."
        ),
        AcademyLesson(
            id = 36,
            title = "کنترل ۳ ایستگاه استارت و استپ در طبقات ساختمان",
            level = "متوسط",
            category = c3,
            durationMinutes = 9,
            description = "گسترش منطق کنترل چندنقطه‌ای به ۳ طبقه برای بالابر یا هواکش مرکزی.",
            objectiveText = "سری کردن ۳ استپ و موازی کردن ۳ استارت به همراه خودنگهدار.",
            initialProject = CircuitProject(
                id = "lesson_36",
                title = "آزمایش ۳۶: کنترل ۳ نقطه‌ای",
                description = "سه استپ سری و سه استارت موازی",
                components = listOf(
                    phase(x = 180f, y = 40f),
                    stopBtn(id = "s1", x = 180f, y = 120f, label = "استپ ۱"),
                    stopBtn(id = "s2", x = 180f, y = 210f, label = "استپ ۲"),
                    stopBtn(id = "s3", x = 180f, y = 300f, label = "استپ ۳"),
                    startBtn(id = "b1", x = 50f, y = 400f, label = "استارت ۱"),
                    startBtn(id = "b2", x = 180f, y = 400f, label = "استارت ۲"),
                    startBtn(id = "b3", x = 310f, y = 400f, label = "استارت ۳"),
                    coil(id = "km1", x = 180f, y = 510f, tag = "KM1"),
                    neutral(x = 180f, y = 610f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "s1", "21"),
                    w(2, "s1", "22", "s2", "21"),
                    w(3, "s2", "22", "s3", "21"),
                    w(4, "s3", "22", "b1", "13"),
                    w(5, "s3", "22", "b2", "13"),
                    w(6, "s3", "22", "b3", "13"),
                    w(7, "b1", "14", "km1", "A1"),
                    w(8, "b2", "14", "km1", "A1"),
                    w(9, "b3", "14", "km1", "A1"),
                    w(10, "km1", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "از هر سه نقطه امکان استارت و از هر سه نقطه امکان توقف وجود دارد."
        ),
        AcademyLesson(
            id = 37,
            title = "مدار خودنگهدار با قابلیت اولویت روشن (Set-Dominant Latch)",
            level = "پیشرفته",
            category = c3,
            durationMinutes = 10,
            description = "قرار دادن شستی استارت به عنوان مسیر مسلط در صورت فشردن همزمان استپ و استارت.",
            objectiveText = "مقایسه مدارهای Reset-Dominant و Set-Dominant.",
            initialProject = CircuitProject(
                id = "lesson_37",
                title = "آزمایش ۳۷: مدار Set-Dominant",
                description = "اولویت دستور وصل در فرمان",
                components = listOf(
                    phase(x = 160f, y = 50f),
                    startBtn(id = "sb_set", x = 70f, y = 200f, label = "استارت مسلط"),
                    stopBtn(id = "sb_rst", x = 240f, y = 160f, label = "استپ"),
                    auxNo(id = "km1_no", x = 240f, y = 270f, tag = "KM1"),
                    coil(id = "km1", x = 160f, y = 390f, tag = "KM1"),
                    neutral(x = 160f, y = 500f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sb_set", "13"),
                    w(2, "l1", "L", "sb_rst", "21"),
                    w(3, "sb_rst", "22", "km1_no", "13"),
                    w(4, "sb_set", "14", "km1", "A1"),
                    w(5, "km1_no", "14", "km1", "A1"),
                    w(6, "km1", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "در این آرایش فشردن استارت مستقیماً بوبین را تغذیه می‌کند."
        ),
        AcademyLesson(
            id = 38,
            title = "چپگرد و راستگرد سریع با شستی دوبل مکانیکی",
            level = "پیشرفته",
            category = c3,
            durationMinutes = 11,
            description = "تعویض مستقیم جهت موتور بدون نیاز به زدن شستی استپ میانی.",
            objectiveText = "تست قطع کنتاکتور فعال و وصل همزمان جهت مقابل.",
            initialProject = CircuitProject(
                id = "lesson_38",
                title = "آزمایش ۳۸: تعویض جهت مستقیم",
                description = "کاربرد تیغه‌های دوبل NO/NC",
                components = listOf(
                    phase(x = 160f, y = 40f),
                    stopBtn(id = "sb_off", x = 160f, y = 120f, label = "توقف"),
                    startBtn(id = "sb_fwd", x = 70f, y = 220f, label = "راستگرد"),
                    startBtn(id = "sb_rev", x = 250f, y = 220f, label = "چپگرد"),
                    auxNc(id = "km2_nc", x = 70f, y = 330f, tag = "KM2"),
                    auxNc(id = "km1_nc", x = 250f, y = 330f, tag = "KM1"),
                    coil(id = "km1", x = 70f, y = 450f, tag = "KM1"),
                    coil(id = "km2", x = 250f, y = 450f, tag = "KM2"),
                    neutral(x = 160f, y = 570f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sb_off", "21"),
                    w(2, "sb_off", "22", "sb_fwd", "13"),
                    w(3, "sb_off", "22", "sb_rev", "13"),
                    w(4, "sb_fwd", "14", "km2_nc", "21"),
                    w(5, "km2_nc", "22", "km1", "A1"),
                    w(6, "sb_rev", "14", "km1_nc", "21"),
                    w(7, "km1_nc", "22", "km2", "A1"),
                    w(8, "km1", "A2", "n1", "N"),
                    w(9, "km2", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "به تیغه‌های اینترلاک متقابل توجه کنید تا هرگز همزمان وصل نشوند."
        ),
        AcademyLesson(
            id = 39,
            title = "مدار قفل انتخابگر وضعیت (Exclusive Mode Selector)",
            level = "متوسط",
            category = c3,
            durationMinutes = 9,
            description = "انتخاب انحصاری بین دو خط تولید A و B با تضمین روشن نشدن همزمان.",
            objectiveText = "کنترل خط A و خط B با قفل تیغه‌های متقابل.",
            initialProject = CircuitProject(
                id = "lesson_39",
                title = "آزمایش ۳۹: انتخاب خط A یا B",
                description = "جلوگیری از همزمانی دو خط بار",
                components = listOf(
                    phase(x = 160f, y = 40f),
                    selector(id = "sa_a", x = 70f, y = 160f, label = "انتخاب خط A"),
                    selector(id = "sa_b", x = 250f, y = 160f, label = "انتخاب خط B"),
                    auxNc(id = "km_b_nc", x = 70f, y = 280f, tag = "KMB"),
                    auxNc(id = "km_a_nc", x = 250f, y = 280f, tag = "KMA"),
                    coil(id = "kma", x = 70f, y = 410f, tag = "KMA", label = "خط A"),
                    coil(id = "kmb", x = 250f, y = 410f, tag = "KMB", label = "خط B"),
                    neutral(x = 160f, y = 530f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sa_a", "IN"),
                    w(2, "l1", "L", "sa_b", "IN"),
                    w(3, "sa_a", "OUT", "km_b_nc", "21"),
                    w(4, "km_b_nc", "22", "kma", "A1"),
                    w(5, "sa_b", "OUT", "km_a_nc", "21"),
                    w(6, "km_a_nc", "22", "kmb", "A1"),
                    w(7, "kma", "A2", "n1", "N"),
                    w(8, "kmb", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "روشن کردن خط اول، خط دوم را غیرفعال نگه می‌دارد."
        ),
        AcademyLesson(
            id = 40,
            title = "تابلوی کنترل محلی و از راه دور (Local / Remote)",
            level = "پیشرفته",
            category = c3,
            durationMinutes = 11,
            description = "انتقال کنترل موتور از تابلوی کنار دستگاه به اتاق کنترل مرکزی (PLC Room).",
            objectiveText = "تغییر وضعیت سوئیچ انتخابگر و بررسی غیرفعال شدن شستی محلی.",
            initialProject = CircuitProject(
                id = "lesson_40",
                title = "آزمایش ۴۰: فرمان محلی / اتاق کنترل",
                description = "معماری تابلوهای Local/Remote",
                components = listOf(
                    phase(x = 160f, y = 40f),
                    selector(id = "sa_loc", x = 70f, y = 160f, label = "محلی Local"),
                    selector(id = "sa_rem", x = 250f, y = 160f, label = "مرکزی Remote"),
                    startBtn(id = "sb_loc", x = 70f, y = 280f, label = "استارت محلی"),
                    startBtn(id = "sb_rem", x = 250f, y = 280f, label = "استارت کنترل"),
                    coil(id = "km1", x = 160f, y = 420f, tag = "KM1"),
                    neutral(x = 160f, y = 530f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sa_loc", "IN"),
                    w(2, "l1", "L", "sa_rem", "IN"),
                    w(3, "sa_loc", "OUT", "sb_loc", "13"),
                    w(4, "sa_rem", "OUT", "sb_rem", "13"),
                    w(5, "sb_loc", "14", "km1", "A1"),
                    w(6, "sb_rem", "14", "km1", "A1"),
                    w(7, "km1", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "تنها شستی مربوط به مد انتخاب‌شده قادر به روشن کردن بوبین است."
        ),
        AcademyLesson(
            id = 41,
            title = "مدار خودنگهدار با چراغ نمایشگر قفل فرمان",
            level = "مقدماتی",
            category = c3,
            durationMinutes = 7,
            description = "نمایش فعال بودن حافظه فرمان روی تابلو همراه با حفاظت مینیاتوری.",
            objectiveText = "اتصال چراغ سبز به خروجی خودنگهدار و تست قطع آن با استپ.",
            initialProject = CircuitProject(
                id = "lesson_41",
                title = "آزمایش ۴۱: حافظه رله با سیگنال",
                description = "تکمیل زنجیره خودنگهدار",
                components = listOf(
                    phase(x = 150f, y = 50f),
                    mcb(id = "qf1", x = 150f, y = 140f),
                    stopBtn(id = "sb1", x = 150f, y = 230f),
                    startBtn(id = "sb2", x = 70f, y = 340f),
                    auxNo(id = "km1_no", x = 230f, y = 340f, tag = "KM1"),
                    coil(id = "km1", x = 70f, y = 460f, tag = "KM1"),
                    lampGreen(id = "hl1", x = 230f, y = 460f, label = "مدار قفل"),
                    neutral(x = 150f, y = 570f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "qf1", "IN"),
                    w(2, "qf1", "OUT", "sb1", "21"),
                    w(3, "sb1", "22", "sb2", "13"),
                    w(4, "sb1", "22", "km1_no", "13"),
                    w(5, "sb2", "14", "km1", "A1"),
                    w(6, "km1_no", "14", "km1", "A1"),
                    w(7, "km1", "A1", "hl1", "X1"),
                    w(8, "km1", "A2", "n1", "N"),
                    w(9, "hl1", "X2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "با زدن استارت، چراغ و بوبین روشن می‌مانند."
        ),

        // ==================== فصل ۴: تایمرها و زمان‌سنجی (۴۲ تا ۵۴) ====================
        AcademyLesson(
            id = 42,
            title = "آشنایی با تایمر تاخیر در وصل (On-Delay TON)",
            level = "متوسط",
            category = c4,
            durationMinutes = 8,
            description = "نحوه عملکرد بوبین تایمر TON و بسته شدن تیغه NO پس از اتمام شمارش.",
            objectiveText = "تغذیه تایمر KT1 با سلکتور و مشاهده روشن شدن چراغ پس از ۳ ثانیه.",
            initialProject = CircuitProject(
                id = "lesson_42",
                title = "آزمایش ۴۲: تایمر تاخیر در وصل",
                description = "شمارش زمان با بوبین TON",
                components = listOf(
                    phase(x = 160f, y = 50f),
                    selector(id = "sa1", x = 60f, y = 170f),
                    tonCoil(id = "kt1", x = 60f, y = 310f, tag = "KT1", delay = 3f),
                    timerNo(id = "kt1_no", x = 250f, y = 170f, tag = "KT1"),
                    lampGreen(id = "hl1", x = 250f, y = 310f, label = "خروجی تایمر"),
                    neutral(x = 160f, y = 450f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sa1", "IN"),
                    w(2, "sa1", "OUT", "kt1", "A1"),
                    w(3, "kt1", "A2", "n1", "N"),
                    w(4, "l1", "L", "kt1_no", "13"),
                    w(5, "kt1_no", "14", "hl1", "X1"),
                    w(6, "hl1", "X2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "پس از طی ۳ ثانیه، چراغ سیگنال سبز روشن می‌شود."
        ),
        AcademyLesson(
            id = 43,
            title = "آشنایی با تایمر تاخیر در قطع (Off-Delay TOF)",
            level = "متوسط",
            category = c4,
            durationMinutes = 9,
            description = "روشن ماندن خروجی برای مدت معین پس از قطع شدن فرمان ورودی (مثال: فن خنک‌کننده).",
            objectiveText = "تغذیه چراغ با تیغه تایمر TOF و مشاهده ادامه کارکرد پس از قطع سلکتور.",
            initialProject = CircuitProject(
                id = "lesson_43",
                title = "آزمایش ۴۳: تایمر تاخیر در قطع",
                description = "نگهداری زمان پس از قطع",
                components = listOf(
                    phase(x = 160f, y = 50f),
                    selector(id = "sa1", x = 60f, y = 170f),
                    tofCoil(id = "kt1", x = 60f, y = 310f, tag = "KT1", delay = 4f),
                    timerNo(id = "kt1_no", x = 250f, y = 170f, tag = "KT1"),
                    lampYellow(id = "hl3", x = 250f, y = 310f, label = "فن تاخیری"),
                    neutral(x = 160f, y = 450f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sa1", "IN"),
                    w(2, "sa1", "OUT", "kt1", "A1"),
                    w(3, "kt1", "A2", "n1", "N"),
                    w(4, "l1", "L", "kt1_no", "13"),
                    w(5, "kt1_no", "14", "hl3", "X1"),
                    w(6, "hl3", "X2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "تیغه تایمر TOF پس از قطع کلید مدتی وصل باقی می‌ماند."
        ),
        AcademyLesson(
            id = 44,
            title = "روشن ماندن خودکار برای زمان محدود (One-Shot Pulse)",
            level = "پیشرفته",
            category = c4,
            durationMinutes = 10,
            description = "با زدن استارت، کنتاکتور روشن شده و پس از ۵ ثانیه به‌طور خودکار توسط تایمر خاموش می‌شود.",
            objectiveText = "قرار دادن تیغه NC تایمر KT1 سر راه بوبین خودنگهدار KM1.",
            initialProject = CircuitProject(
                id = "lesson_44",
                title = "آزمایش ۴۴: خاموش‌کن خودکار زمانی",
                description = "توقف اتوماتیک پس از پایان تایمر",
                components = listOf(
                    phase(x = 160f, y = 40f),
                    timerNc(id = "kt1_nc", x = 160f, y = 130f, tag = "KT1"),
                    startBtn(id = "sb2", x = 70f, y = 240f),
                    auxNo(id = "km1_no", x = 250f, y = 240f, tag = "KM1"),
                    coil(id = "km1", x = 70f, y = 370f, tag = "KM1"),
                    tonCoil(id = "kt1", x = 250f, y = 370f, tag = "KT1", delay = 5f),
                    neutral(x = 160f, y = 490f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "kt1_nc", "21"),
                    w(2, "kt1_nc", "22", "sb2", "13"),
                    w(3, "kt1_nc", "22", "km1_no", "13"),
                    w(4, "sb2", "14", "km1", "A1"),
                    w(5, "km1_no", "14", "km1", "A1"),
                    w(6, "km1", "A1", "kt1", "A1"),
                    w(7, "km1", "A2", "n1", "N"),
                    w(8, "kt1", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "پس از ۵ ثانیه، تیغه KT1 باز شده و بوبین KM1 خاموش می‌شود."
        ),
        AcademyLesson(
            id = 45,
            title = "راه‌اندازی ترتیبی دو موتور با تایمر (Sequential Start)",
            level = "پیشرفته",
            category = c4,
            durationMinutes = 11,
            description = "موتور اول بلافاصله و موتور دوم ۴ ثانیه بعد جهت جلوگیری از افت ولتاژ شبکه روشن می‌شوند.",
            objectiveText = "کاهش جریان هجومی کل با فاصله انداختن بین استارت موتورها.",
            initialProject = CircuitProject(
                id = "lesson_45",
                title = "آزمایش ۴۵: استارت تاخیری موتور دوم",
                description = "مدیریت بار شبکه با تایمر",
                components = listOf(
                    phase(x = 180f, y = 40f),
                    selector(id = "sa1", x = 60f, y = 160f),
                    coil(id = "km1", x = 60f, y = 300f, tag = "K1"),
                    tonCoil(id = "kt1", x = 190f, y = 300f, tag = "KT1", delay = 4f),
                    timerNo(id = "kt1_no", x = 320f, y = 160f, tag = "KT1"),
                    coil(id = "km2", x = 320f, y = 300f, tag = "K2"),
                    neutral(x = 180f, y = 440f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sa1", "IN"),
                    w(2, "sa1", "OUT", "km1", "A1"),
                    w(3, "sa1", "OUT", "kt1", "A1"),
                    w(4, "l1", "L", "kt1_no", "13"),
                    w(5, "kt1_no", "14", "km2", "A1"),
                    w(6, "km1", "A2", "n1", "N"),
                    w(7, "kt1", "A2", "n1", "N"),
                    w(8, "km2", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "ابتدا K1 و پس از ۴ ثانیه K2 فعال می‌گردد."
        ),
        AcademyLesson(
            id = 46,
            title = "راه‌اندازی آبشاری ۳ موتور با دو تایمر (Cascade Control)",
            level = "پیشرفته",
            category = c4,
            durationMinutes = 12,
            description = "روشن شدن پله‌ای سه خط سنگ‌شکن یا کمپرسور با تاخیر ۳ و ۶ ثانیه.",
            objectiveText = "زنجیره کردن دو تایمر KT1 و KT2 برای ۳ کنتاکتور.",
            initialProject = CircuitProject(
                id = "lesson_46",
                title = "آزمایش ۴۶: استارت آبشاری ۳ پله",
                description = "زنجیره تایمرهای KT1 و KT2",
                components = listOf(
                    phase(x = 200f, y = 40f),
                    selector(id = "sa1", x = 40f, y = 150f),
                    coil(id = "km1", x = 40f, y = 290f, tag = "K1"),
                    tonCoil(id = "kt1", x = 160f, y = 290f, tag = "KT1", delay = 3f),
                    timerNo(id = "kt1_no", x = 280f, y = 150f, tag = "KT1"),
                    coil(id = "km2", x = 280f, y = 290f, tag = "K2"),
                    tonCoil(id = "kt2", x = 400f, y = 290f, tag = "KT2", delay = 3f),
                    timerNo(id = "kt2_no", x = 520f, y = 150f, tag = "KT2"),
                    coil(id = "km3", x = 520f, y = 290f, tag = "K3"),
                    neutral(x = 260f, y = 440f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sa1", "IN"),
                    w(2, "sa1", "OUT", "km1", "A1"),
                    w(3, "sa1", "OUT", "kt1", "A1"),
                    w(4, "l1", "L", "kt1_no", "13"),
                    w(5, "kt1_no", "14", "km2", "A1"),
                    w(6, "kt1_no", "14", "kt2", "A1"),
                    w(7, "l1", "L", "kt2_no", "13"),
                    w(8, "kt2_no", "14", "km3", "A1"),
                    w(9, "km1", "A2", "n1", "N"),
                    w(10, "kt1", "A2", "n1", "N"),
                    w(11, "km2", "A2", "n1", "N"),
                    w(12, "kt2", "A2", "n1", "N"),
                    w(13, "km3", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "K1، سپس K2 و در نهایت K3 به ترتیب روشن می‌شوند."
        ),
        AcademyLesson(
            id = 47,
            title = "مدار چشمک‌زن صنعتی (Flasher Circuit) با دو تایمر",
            level = "فوق‌پیشرفته",
            category = c4,
            durationMinutes = 13,
            description = "ایجاد پالس متناوب روشن و خاموش برای چراغ خطر یا آلارم تابلو برق.",
            objectiveText = "ساخت حلقه فیدبک بین تایمر KT1 و KT2 جهت نوسان مداوم.",
            initialProject = CircuitProject(
                id = "lesson_47",
                title = "آزمایش ۴۷: فلاشر دو تایمره",
                description = "نوسان‌ساز پالس فرمان",
                components = listOf(
                    phase(x = 180f, y = 40f),
                    selector(id = "sa1", x = 180f, y = 130f),
                    timerNc(id = "kt2_nc", x = 80f, y = 230f, tag = "KT2"),
                    tonCoil(id = "kt1", x = 80f, y = 360f, tag = "KT1", delay = 2f),
                    timerNo(id = "kt1_no", x = 270f, y = 230f, tag = "KT1"),
                    tonCoil(id = "kt2", x = 270f, y = 360f, tag = "KT2", delay = 2f),
                    lampRed(id = "hl2", x = 400f, y = 360f, label = "چراغ چشمک‌زن"),
                    neutral(x = 200f, y = 490f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sa1", "IN"),
                    w(2, "sa1", "OUT", "kt2_nc", "21"),
                    w(3, "kt2_nc", "22", "kt1", "A1"),
                    w(4, "sa1", "OUT", "kt1_no", "13"),
                    w(5, "kt1_no", "14", "kt2", "A1"),
                    w(6, "kt1_no", "14", "hl2", "X1"),
                    w(7, "kt1", "A2", "n1", "N"),
                    w(8, "kt2", "A2", "n1", "N"),
                    w(9, "hl2", "X2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "چراغ قرمز باید به‌صورت دوره‌ای روشن و خاموش شود."
        ),
        AcademyLesson(
            id = 48,
            title = "پیش‌اخطار صوتی ۵ ثانیه‌ای قبل از استارت نوار نقاله",
            level = "پیشرفته",
            category = c4,
            durationMinutes = 11,
            description = "آژیر ایمنی کارگاه پیش از حرکت دستگاه به صدا درآمده و پس از تاخیر، موتور روشن می‌شود.",
            objectiveText = "فعال‌سازی بوق هنگام شمارش تایمر و انتقال تغذیه به کنتاکتور پس از پایان زمان.",
            initialProject = CircuitProject(
                id = "lesson_48",
                title = "آزمایش ۴۸: آژیر پیش‌استارت ایمنی",
                description = "هشدار صوتی قبل از به حرکت درآمدن خط",
                components = listOf(
                    phase(x = 180f, y = 40f),
                    selector(id = "sa1", x = 60f, y = 150f, label = "استارت خط"),
                    tonCoil(id = "kt1", x = 60f, y = 320f, tag = "KT1", delay = 4f),
                    timerNc(id = "kt1_nc", x = 200f, y = 150f, tag = "KT1"),
                    buzzer(id = "ha1", x = 200f, y = 320f, label = "آژیر ایمنی"),
                    timerNo(id = "kt1_no", x = 340f, y = 150f, tag = "KT1"),
                    coil(id = "km1", x = 340f, y = 320f, tag = "KM1", label = "موتور نقاله"),
                    neutral(x = 200f, y = 460f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sa1", "IN"),
                    w(2, "sa1", "OUT", "kt1", "A1"),
                    w(3, "sa1", "OUT", "kt1_nc", "21"),
                    w(4, "kt1_nc", "22", "ha1", "X1"),
                    w(5, "sa1", "OUT", "kt1_no", "13"),
                    w(6, "kt1_no", "14", "km1", "A1"),
                    w(7, "kt1", "A2", "n1", "N"),
                    w(8, "ha1", "X2", "n1", "N"),
                    w(9, "km1", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "ابتدا بوق به مدت ۴ ثانیه فعال است، سپس بوق قطع و موتور روشن می‌شود."
        ),
        AcademyLesson(
            id = 49,
            title = "پاکسازی پس از توقف (Post-Purge Fan Timer)",
            level = "پیشرفته",
            category = c4,
            durationMinutes = 10,
            description = "ادامه کار فن یا پمپ روغن‌کاری به مدت چند ثانیه پس از خاموش کردن مشعل یا اسپیندل.",
            objectiveText = "بهره‌گیری از تایمر TOF روی شاخه پمپ روغن یا فن.",
            initialProject = CircuitProject(
                id = "lesson_49",
                title = "آزمایش ۴۹: خنک‌کاری پس از توقف",
                description = "تایمر TOF برای فن پس‌دور",
                components = listOf(
                    phase(x = 180f, y = 40f),
                    selector(id = "sa1", x = 60f, y = 160f, label = "فرمان مشعل"),
                    coil(id = "km_main", x = 60f, y = 310f, tag = "K1", label = "مشعل اصلی"),
                    tofCoil(id = "kt1", x = 200f, y = 310f, tag = "KT1", delay = 5f),
                    timerNo(id = "kt1_no", x = 330f, y = 160f, tag = "KT1"),
                    coil(id = "km_fan", x = 330f, y = 310f, tag = "K2", label = "فن تخلیه"),
                    neutral(x = 180f, y = 450f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sa1", "IN"),
                    w(2, "sa1", "OUT", "km_main", "A1"),
                    w(3, "sa1", "OUT", "kt1", "A1"),
                    w(4, "l1", "L", "kt1_no", "13"),
                    w(5, "kt1_no", "14", "km_fan", "A1"),
                    w(6, "km_main", "A2", "n1", "N"),
                    w(7, "kt1", "A2", "n1", "N"),
                    w(8, "km_fan", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "پس از خاموش شدن K1، فن K2 باید ۵ ثانیه بیشتر روشن بماند."
        ),
        AcademyLesson(
            id = 50,
            title = "ضد لرزش سیگنال (Debounce Timer) برای سنسورها",
            level = "پیشرفته",
            category = c4,
            durationMinutes = 10,
            description = "فیلتر کردن تحریک‌های خیلی کوتاه سنسور یا کلیدهای مکانیکی با تایمر ۳ ثانیه‌ای.",
            objectiveText = "فعال شدن خروجی تنها در صورت پایدار ماندن سیگنال ورودی.",
            initialProject = CircuitProject(
                id = "lesson_50",
                title = "آزمایش ۵۰: فیلتر تاخیری سنسور",
                description = "حذف تحریک‌های لحظه‌ای کاذب",
                components = listOf(
                    phase(x = 160f, y = 50f),
                    startBtn(id = "sb_in", x = 60f, y = 170f, label = "سیگنال ورودی"),
                    tonCoil(id = "kt1", x = 60f, y = 310f, tag = "KT1", delay = 3f),
                    timerNo(id = "kt1_no", x = 250f, y = 170f, tag = "KT1"),
                    lampGreen(id = "hl1", x = 250f, y = 310f, label = "سیگنال پایدار"),
                    neutral(x = 160f, y = 450f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sb_in", "13"),
                    w(2, "sb_in", "14", "kt1", "A1"),
                    w(3, "kt1", "A2", "n1", "N"),
                    w(4, "l1", "L", "kt1_no", "13"),
                    w(5, "kt1_no", "14", "hl1", "X1"),
                    w(6, "hl1", "X2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "لمس کوتاه شستی چراغ را روشن نمی‌کند؛ باید ۳ ثانیه نگه داشته شود."
        ),
        AcademyLesson(
            id = 51,
            title = "تاخیر در راه‌اندازی مجدد پس از قطع برق (Restart Delay)",
            level = "پیشرفته",
            category = c4,
            durationMinutes = 10,
            description = "محافظت از کمپرسورهای برودتی در برابر استارت مجدد فوری پس از قطع برق.",
            objectiveText = "ایجاد وقفه ۵ ثانیه‌ای پیش از اجازه دادن به وصل کنتاکتور کمپرسور.",
            initialProject = CircuitProject(
                id = "lesson_51",
                title = "آزمایش ۵۱: محافظ کمپرسور زمانی",
                description = "وقفه اجباری وصل مجدد",
                components = listOf(
                    phase(x = 160f, y = 40f),
                    mcb(id = "qf1", x = 60f, y = 150f),
                    tonCoil(id = "kt1", x = 60f, y = 290f, tag = "KT1", delay = 5f),
                    timerNo(id = "kt1_no", x = 250f, y = 150f, tag = "KT1"),
                    coil(id = "km1", x = 250f, y = 290f, tag = "KM1", label = "کمپرسور"),
                    neutral(x = 160f, y = 430f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "qf1", "IN"),
                    w(2, "qf1", "OUT", "kt1", "A1"),
                    w(3, "qf1", "OUT", "kt1_no", "13"),
                    w(4, "kt1_no", "14", "km1", "A1"),
                    w(5, "kt1", "A2", "n1", "N"),
                    w(6, "km1", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "پس از وصل برق ۵ ثانیه طول می‌کشد تا کمپرسور وصل شود."
        ),
        AcademyLesson(
            id = 52,
            title = "کنترل چرخشی دو چراغ با تایمر تاخیر (Alternating Timer)",
            level = "متوسط",
            category = c4,
            durationMinutes = 9,
            description = "تغییر خودکار از چراغ سبز به چراغ زرد پس از سپری شدن زمان تایمر.",
            objectiveText = "استفاده از هر دو کنتاکت NO و NC یک تایمر واحد.",
            initialProject = CircuitProject(
                id = "lesson_52",
                title = "آزمایش ۵۲: سوئیچ زمانی دو خروجی",
                description = "بهره برداری از تیغه‌های باز و بسته تایمر",
                components = listOf(
                    phase(x = 180f, y = 40f),
                    selector(id = "sa1", x = 60f, y = 150f),
                    tonCoil(id = "kt1", x = 60f, y = 300f, tag = "KT1", delay = 4f),
                    timerNc(id = "kt1_nc", x = 200f, y = 150f, tag = "KT1"),
                    timerNo(id = "kt1_no", x = 330f, y = 150f, tag = "KT1"),
                    lampGreen(id = "hl1", x = 200f, y = 300f, label = "فاز اول"),
                    lampYellow(id = "hl3", x = 330f, y = 300f, label = "فاز دوم"),
                    neutral(x = 200f, y = 440f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sa1", "IN"),
                    w(2, "sa1", "OUT", "kt1", "A1"),
                    w(3, "sa1", "OUT", "kt1_nc", "21"),
                    w(4, "sa1", "OUT", "kt1_no", "13"),
                    w(5, "kt1_nc", "22", "hl1", "X1"),
                    w(6, "kt1_no", "14", "hl3", "X1"),
                    w(7, "kt1", "A2", "n1", "N"),
                    w(8, "hl1", "X2", "n1", "N"),
                    w(9, "hl3", "X2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "ابتدا سبز روشن است و پس از ۴ ثانیه خاموش شده و زرد روشن می‌شود."
        ),
        AcademyLesson(
            id = 53,
            title = "مدار چراغ راهنمای ترافیکی ساده دوحالته",
            level = "پیشرفته",
            category = c4,
            durationMinutes = 11,
            description = "زمان‌بندی تغییر از وضعیت قرمز به سبز و توقف در انتهای چرخه.",
            objectiveText = "ترکیب دو تایمر و سه چراغ سیگنال برای کنترل عبور.",
            initialProject = CircuitProject(
                id = "lesson_53",
                title = "آزمایش ۵۳: سیگنال ترافیکی کارخانه",
                description = "زمان‌بندی چراغ عبور و توقف",
                components = listOf(
                    phase(x = 200f, y = 40f),
                    selector(id = "sa1", x = 50f, y = 140f),
                    tonCoil(id = "kt1", x = 50f, y = 300f, tag = "KT1", delay = 3f),
                    timerNc(id = "kt1_nc", x = 180f, y = 140f, tag = "KT1"),
                    lampRed(id = "hl_r", x = 180f, y = 300f, label = "ایست"),
                    timerNo(id = "kt1_no", x = 310f, y = 140f, tag = "KT1"),
                    lampGreen(id = "hl_g", x = 310f, y = 300f, label = "عبور"),
                    neutral(x = 180f, y = 440f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sa1", "IN"),
                    w(2, "sa1", "OUT", "kt1", "A1"),
                    w(3, "sa1", "OUT", "kt1_nc", "21"),
                    w(4, "sa1", "OUT", "kt1_no", "13"),
                    w(5, "kt1_nc", "22", "hl_r", "X1"),
                    w(6, "kt1_no", "14", "hl_g", "X1"),
                    w(7, "kt1", "A2", "n1", "N"),
                    w(8, "hl_r", "X2", "n1", "N"),
                    w(9, "hl_g", "X2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "پس از اتمام شمارش KT1 وضعیت عبور از قرمز به سبز تغییر کند."
        ),
        AcademyLesson(
            id = 54,
            title = "تایمر حفاظت زمان کار بیش از حد (Max Run-Time Cutoff)",
            level = "فوق‌پیشرفته",
            category = c4,
            durationMinutes = 12,
            description = "توقف ایمن پمپ یا ماردون اگر کارکرد مداوم از ۱۰ ثانیه تجاوز کند.",
            objectiveText = "باز شدن مدار خودنگهدار در پایان زمان تایمر و ثبت وضعیت خطا.",
            initialProject = CircuitProject(
                id = "lesson_54",
                title = "آزمایش ۵۴: محدودیت زمان کارکرد",
                description = "تایمر قطع‌کن ایمنی (Watchdog)",
                components = listOf(
                    phase(x = 180f, y = 40f),
                    timerNc(id = "kt1_nc", x = 180f, y = 120f, tag = "KT1"),
                    startBtn(id = "sb1", x = 60f, y = 230f),
                    auxNo(id = "km1_no", x = 200f, y = 230f, tag = "KM1"),
                    coil(id = "km1", x = 60f, y = 360f, tag = "KM1"),
                    tonCoil(id = "kt1", x = 200f, y = 360f, tag = "KT1", delay = 8f),
                    timerNo(id = "kt1_no", x = 330f, y = 230f, tag = "KT1"),
                    lampRed(id = "hl2", x = 330f, y = 360f, label = "خطای زمان"),
                    neutral(x = 180f, y = 490f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "kt1_nc", "21"),
                    w(2, "kt1_nc", "22", "sb1", "13"),
                    w(3, "kt1_nc", "22", "km1_no", "13"),
                    w(4, "sb1", "14", "km1", "A1"),
                    w(5, "km1_no", "14", "km1", "A1"),
                    w(6, "km1", "A1", "kt1", "A1"),
                    w(7, "l1", "L", "kt1_no", "13"),
                    w(8, "kt1_no", "14", "hl2", "X1"),
                    w(9, "km1", "A2", "n1", "N"),
                    w(10, "kt1", "A2", "n1", "N"),
                    w(11, "hl2", "X2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "پس از ۸ ثانیه مدار کارکرد قطع می‌شود."
        )
    )
}
