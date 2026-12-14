package com.example.model

import com.example.model.LessonCircuitBuilder.auxNc
import com.example.model.LessonCircuitBuilder.auxNo
import com.example.model.LessonCircuitBuilder.buzzer
import com.example.model.LessonCircuitBuilder.coil
import com.example.model.LessonCircuitBuilder.dcMinus
import com.example.model.LessonCircuitBuilder.dcPlus
import com.example.model.LessonCircuitBuilder.eStop
import com.example.model.LessonCircuitBuilder.lampGreen
import com.example.model.LessonCircuitBuilder.lampRed
import com.example.model.LessonCircuitBuilder.lampYellow
import com.example.model.LessonCircuitBuilder.limitNc
import com.example.model.LessonCircuitBuilder.limitNo
import com.example.model.LessonCircuitBuilder.mainContacts
import com.example.model.LessonCircuitBuilder.mcb
import com.example.model.LessonCircuitBuilder.motor1P
import com.example.model.LessonCircuitBuilder.motor3P
import com.example.model.LessonCircuitBuilder.neutral
import com.example.model.LessonCircuitBuilder.overload
import com.example.model.LessonCircuitBuilder.phase
import com.example.model.LessonCircuitBuilder.proximity
import com.example.model.LessonCircuitBuilder.selector
import com.example.model.LessonCircuitBuilder.startBtn
import com.example.model.LessonCircuitBuilder.stopBtn
import com.example.model.LessonCircuitBuilder.timerNc
import com.example.model.LessonCircuitBuilder.timerNo
import com.example.model.LessonCircuitBuilder.tonCoil
import com.example.model.LessonCircuitBuilder.w

internal object AcademyChapter5And6 {
    private val c5 = AcademyChapters.ch5.title
    private val c6 = AcademyChapters.ch6.title

    val lessons: List<AcademyLesson> = listOf(
        // ==================== فصل ۵: موتورها و قدرت سه‌فاز (۵۵ تا ۶۷) ====================
        AcademyLesson(
            id = 55,
            title = "مدار کامل قدرت و فرمان DOL الکتروموتور سه‌فاز",
            level = "متوسط",
            category = c5,
            durationMinutes = 11,
            description = "اتصال همزمان مدار فرمان تک‌فاز و تیغه‌های قدرت کنتاکتور جهت چرخش موتور سه‌فاز.",
            objectiveText = "راه‌اندازی الکتروموتور M1 با کنتاکتور KM1 و مشاهده چرخش روتور.",
            initialProject = CircuitProject(
                id = "lesson_55",
                title = "آزمایش ۵۵: قدرت و فرمان DOL",
                description = "یکپارچه‌سازی فرمان و قدرت سه‌فاز",
                components = listOf(
                    phase(x = 80f, y = 40f),
                    stopBtn(id = "sb1", x = 80f, y = 130f),
                    startBtn(id = "sb2", x = 80f, y = 230f),
                    auxNo(id = "km1_no", x = 210f, y = 230f, tag = "KM1"),
                    coil(id = "km1", x = 80f, y = 360f, tag = "KM1"),
                    neutral(x = 80f, y = 480f),
                    phase(id = "l_pwr", x = 370f, y = 40f, label = "ورودی قدرت"),
                    mainContacts(id = "km1_p", x = 370f, y = 180f, tag = "KM1"),
                    motor3P(id = "m1", x = 370f, y = 340f, tag = "KM1")
                ),
                wires = listOf(
                    w(1, "l1", "L", "sb1", "21"),
                    w(2, "sb1", "22", "sb2", "13"),
                    w(3, "sb1", "22", "km1_no", "13"),
                    w(4, "sb2", "14", "km1", "A1"),
                    w(5, "km1_no", "14", "km1", "A1"),
                    w(6, "km1", "A2", "n1", "N"),
                    w(7, "l_pwr", "L", "km1_p", "L1"),
                    w(8, "km1_p", "T1", "m1", "U")
                )
            ),
            isVipOnly = true,
            validationHint = "با روشن شدن بوبین KM1، تیغه‌های قدرت بسته شده و موتور می‌چرخد."
        ),
        AcademyLesson(
            id = 56,
            title = "راه‌اندازی ستاره-مثلث اتوماتیک با تایمر TON",
            level = "پیشرفته",
            category = c5,
            durationMinutes = 14,
            description = "کاهش جریان هجومی راه‌اندازی موتورهای بالای ۵.۵ کیلووات با تغییر اتصال سیم‌پیچ.",
            objectiveText = "تنظیم تایمر ستاره-مثلث و پایش انتقال وضعیت کنتاکتورها.",
            initialProject = DefaultCircuitTemplates.createStarDeltaStarter(),
            isVipOnly = true,
            validationHint = "ابتدا کنتاکتور ستاره و اصلی روشن و پس از اتمام تایمر به مثلث سوئیچ می‌شود."
        ),
        AcademyLesson(
            id = 57,
            title = "اینترلاک الکتریکی ستاره و مثلث با تایمر",
            level = "پیشرفته",
            category = c5,
            durationMinutes = 14,
            description = "جلوگیری قطعی از وصل همزمان کنتاکتور ستاره (K2) و مثلث (K3) در لحظه سوئیچ.",
            objectiveText = "تعبیه تیغه‌های بسته K2 و K3 در مسیر یکدیگر همراه با تیغه‌های تایمر KT1.",
            initialProject = CircuitProject(
                id = "lesson_57",
                title = "آزمایش ۵۷: اینترلاک ستاره-مثلث",
                description = "ایمنی سوئیچ بین K2 و K3",
                components = listOf(
                    phase(x = 200f, y = 40f),
                    selector(id = "sa1", x = 50f, y = 140f),
                    tonCoil(id = "kt1", x = 50f, y = 300f, tag = "KT1", delay = 4f),
                    timerNc(id = "kt1_nc", x = 180f, y = 140f, tag = "KT1"),
                    auxNc(id = "k3_nc", x = 180f, y = 240f, tag = "K3", label = "اینترلاک K3"),
                    coil(id = "k2", x = 180f, y = 360f, tag = "K2", label = "ستاره K2"),
                    timerNo(id = "kt1_no", x = 320f, y = 140f, tag = "KT1"),
                    auxNc(id = "k2_nc", x = 320f, y = 240f, tag = "K2", label = "اینترلاک K2"),
                    coil(id = "k3", x = 320f, y = 360f, tag = "K3", label = "مثلث K3"),
                    neutral(x = 200f, y = 480f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sa1", "IN"),
                    w(2, "sa1", "OUT", "kt1", "A1"),
                    w(3, "sa1", "OUT", "kt1_nc", "21"),
                    w(4, "kt1_nc", "22", "k3_nc", "21"),
                    w(5, "k3_nc", "22", "k2", "A1"),
                    w(6, "sa1", "OUT", "kt1_no", "13"),
                    w(7, "kt1_no", "14", "k2_nc", "21"),
                    w(8, "k2_nc", "22", "k3", "A1"),
                    w(9, "kt1", "A2", "n1", "N"),
                    w(10, "k2", "A2", "n1", "N"),
                    w(11, "k3", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "K2 و K3 هرگز نباید همزمان برق‌دار شوند."
        ),
        AcademyLesson(
            id = 58,
            title = "مدار چپگرد-راستگرد موتور سه‌فاز با قدرت و خودنگهدار",
            level = "پیشرفته",
            category = c5,
            durationMinutes = 15,
            description = "تغییر ترتیب دو فاز ورودی به موتور سه‌فاز برای معکوس کردن جهت دوران محور.",
            objectiveText = "راه‌اندازی چپگرد و راستگرد کامل با موتور و نمایشگرهای جهت.",
            initialProject = CircuitProject(
                id = "lesson_58",
                title = "آزمایش ۵۸: چپگرد-راستگرد با موتور",
                description = "مدار فرمان + خروجی چرخش CW/CCW",
                components = listOf(
                    phase(x = 160f, y = 40f),
                    stopBtn(id = "sb0", x = 160f, y = 120f),
                    startBtn(id = "sb_cw", x = 50f, y = 220f, label = "راستگرد"),
                    auxNo(id = "km1_no", x = 140f, y = 220f, tag = "KM1"),
                    startBtn(id = "sb_ccw", x = 250f, y = 220f, label = "چپگرد"),
                    auxNo(id = "km2_no", x = 340f, y = 220f, tag = "KM2"),
                    auxNc(id = "km2_nc", x = 80f, y = 320f, tag = "KM2"),
                    auxNc(id = "km1_nc", x = 280f, y = 320f, tag = "KM1"),
                    coil(id = "km1", x = 80f, y = 430f, tag = "KM1"),
                    coil(id = "km2", x = 280f, y = 430f, tag = "KM2", label = "بوبین KM2 چپگرد"),
                    neutral(x = 180f, y = 550f),
                    phase(id = "l_pwr", x = 490f, y = 40f, label = "ورودی قدرت"),
                    mainContacts(id = "km1_p", x = 430f, y = 180f, tag = "KM1", label = "قدرت راستگرد"),
                    mainContacts(id = "km2_p", x = 550f, y = 180f, tag = "KM2", label = "قدرت چپگرد"),
                    motor3P(id = "m1", x = 490f, y = 360f, tag = "KM1")
                ),
                wires = listOf(
                    w(1, "l1", "L", "sb0", "21"),
                    w(2, "sb0", "22", "sb_cw", "13"),
                    w(3, "sb0", "22", "km1_no", "13"),
                    w(4, "sb0", "22", "sb_ccw", "13"),
                    w(5, "sb0", "22", "km2_no", "13"),
                    w(6, "sb_cw", "14", "km2_nc", "21"),
                    w(7, "km1_no", "14", "km2_nc", "21"),
                    w(8, "km2_nc", "22", "km1", "A1"),
                    w(9, "sb_ccw", "14", "km1_nc", "21"),
                    w(10, "km2_no", "14", "km1_nc", "21"),
                    w(11, "km1_nc", "22", "km2", "A1"),
                    w(12, "km1", "A2", "n1", "N"),
                    w(13, "km2", "A2", "n1", "N"),
                    w(14, "l_pwr", "L", "km1_p", "L1"),
                    w(15, "l_pwr", "L", "km2_p", "L1"),
                    w(16, "km1_p", "T1", "m1", "U"),
                    w(17, "km2_p", "T1", "m1", "U")
                )
            ),
            isVipOnly = true,
            validationHint = "هنگام تغییر جهت از راستگرد به چپگرد، اینترلاک از اتصال کوتاه جلوگیری می‌کند."
        ),
        AcademyLesson(
            id = 59,
            title = "مدار موتور دالاندر دو سرعته (کند و تند)",
            level = "فوق‌پیشرفته",
            category = c5,
            durationMinutes = 16,
            description = "مدار فرمان کنتاکتور دور کند (K1) در برابر جفت کنتاکتور دور تند (K2+K3).",
            objectiveText = "برقراری اینترلاک حفاظتی بین حالت دور کند و حالت دور تند موتور دالاندر.",
            initialProject = CircuitProject(
                id = "lesson_59",
                title = "آزمایش ۵۹: موتور دالاندر دوسرعته",
                description = "فرمان کنتاکتورهای K1 و K2/K3",
                components = listOf(
                    phase(x = 190f, y = 40f),
                    stopBtn(id = "sb0", x = 190f, y = 120f),
                    startBtn(id = "sb_low", x = 70f, y = 220f, label = "دور کند"),
                    startBtn(id = "sb_high", x = 270f, y = 220f, label = "دور تند"),
                    auxNc(id = "k2_nc", x = 70f, y = 320f, tag = "K2"),
                    auxNc(id = "k1_nc", x = 270f, y = 320f, tag = "K1"),
                    coil(id = "k1", x = 70f, y = 440f, tag = "K1", label = "دور کند K1"),
                    coil(id = "k2", x = 220f, y = 440f, tag = "K2", label = "ستاره تند K2"),
                    coil(id = "k3", x = 350f, y = 440f, tag = "K3", label = "تغذیه تند K3"),
                    neutral(x = 200f, y = 560f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sb0", "21"),
                    w(2, "sb0", "22", "sb_low", "13"),
                    w(3, "sb0", "22", "sb_high", "13"),
                    w(4, "sb_low", "14", "k2_nc", "21"),
                    w(5, "k2_nc", "22", "k1", "A1"),
                    w(6, "sb_high", "14", "k1_nc", "21"),
                    w(7, "k1_nc", "22", "k2", "A1"),
                    w(8, "k1_nc", "22", "k3", "A1"),
                    w(9, "k1", "A2", "n1", "N"),
                    w(10, "k2", "A2", "n1", "N"),
                    w(11, "k3", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "در دور تند هر دو کنتاکتور K2 و K3 همزمان وصل و از K1 قفل می‌شوند."
        ),
        AcademyLesson(
            id = 60,
            title = "موتور دو سرعته با دو سیم‌پیچ مجزا (Two-Winding Motor)",
            level = "پیشرفته",
            category = c5,
            durationMinutes = 13,
            description = "راه‌اندازی موتورهایی با دو بوبین مجزای ۴ قطب و ۶ قطب توسط دو کنتاکتور مستقل.",
            objectiveText = "کنترل انحصاری سرعت ۱ و سرعت ۲ بدون امکان روشن شدن همزمان.",
            initialProject = CircuitProject(
                id = "lesson_60",
                title = "آزمایش ۶۰: دو سیم‌پیچ مستقل",
                description = "انتخاب سرعت با دو کنتاکتور مجزا",
                components = listOf(
                    phase(x = 160f, y = 40f),
                    overload(id = "fr1", x = 70f, y = 130f, label = "بی‌متال ۱"),
                    overload(id = "fr2", x = 250f, y = 130f, label = "بی‌متال ۲"),
                    selector(id = "sa1", x = 70f, y = 240f, label = "سرعت ۱"),
                    selector(id = "sa2", x = 250f, y = 240f, label = "سرعت ۲"),
                    auxNc(id = "k2_nc", x = 70f, y = 340f, tag = "K2"),
                    auxNc(id = "k1_nc", x = 250f, y = 340f, tag = "K1"),
                    coil(id = "k1", x = 70f, y = 450f, tag = "K1"),
                    coil(id = "k2", x = 250f, y = 450f, tag = "K2"),
                    neutral(x = 160f, y = 560f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "fr1", "95"),
                    w(2, "l1", "L", "fr2", "95"),
                    w(3, "fr1", "96", "sa1", "IN"),
                    w(4, "fr2", "96", "sa2", "IN"),
                    w(5, "sa1", "OUT", "k2_nc", "21"),
                    w(6, "k2_nc", "22", "k1", "A1"),
                    w(7, "sa2", "OUT", "k1_nc", "21"),
                    w(8, "k1_nc", "22", "k2", "A1"),
                    w(9, "k1", "A2", "n1", "N"),
                    w(10, "k2", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "حفاظت حرارتی هر سیم‌پیچ با بی‌متال جداگانه تامین شده است."
        ),
        AcademyLesson(
            id = 61,
            title = "ترمز جریان مستقیم (DC Injection Braking)",
            level = "فوق‌پیشرفته",
            category = c5,
            durationMinutes = 15,
            description = "تزریق موقت DC به سیم‌پیچ موتور پس از قطع AC جهت توقف سریع اره یا سانتریفیوژ.",
            objectiveText = "فعال شدن کنتاکتور ترمز K_BR به مدت ۴ ثانیه بلافاصله پس از استپ.",
            initialProject = CircuitProject(
                id = "lesson_61",
                title = "آزمایش ۶۱: ترمز تزریق DC",
                description = "توقف سریع روتور با تایمر ترمز",
                components = listOf(
                    phase(x = 180f, y = 40f),
                    selector(id = "sa_run", x = 60f, y = 150f, label = "کار موتور"),
                    coil(id = "km1", x = 60f, y = 300f, tag = "KM1", label = "تغذیه AC"),
                    auxNc(id = "km1_nc", x = 220f, y = 150f, tag = "KM1"),
                    tonCoil(id = "kt_br", x = 350f, y = 300f, tag = "KT1", delay = 4f, label = "تایمر ترمز"),
                    timerNc(id = "kt_nc", x = 220f, y = 240f, tag = "KT1"),
                    coil(id = "k_br", x = 220f, y = 360f, tag = "KBR", label = "کنتاکتور ترمز"),
                    neutral(x = 200f, y = 490f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sa_run", "IN"),
                    w(2, "sa_run", "OUT", "km1", "A1"),
                    w(3, "l1", "L", "km1_nc", "21"),
                    w(4, "km1_nc", "22", "kt_nc", "21"),
                    w(5, "km1_nc", "22", "kt_br", "A1"),
                    w(6, "kt_nc", "22", "k_br", "A1"),
                    w(7, "km1", "A2", "n1", "N"),
                    w(8, "k_br", "A2", "n1", "N"),
                    w(9, "kt_br", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "با قطع KM1، ترمز به مدت ۴ ثانیه فعال شده و سپس قطع می‌شود."
        ),
        AcademyLesson(
            id = 62,
            title = "راه‌اندازی نرم الکتروموتور با سافت استارتر و بای‌پاس",
            level = "فوق‌پیشرفته",
            category = c5,
            durationMinutes = 14,
            description = "کنتاکتور بای‌پاس پس از رسیدن موتور به دور نامی جهت کاهش تلفات تریستوری وارد مدار می‌شود.",
            objectiveText = "تاخیر ۵ ثانیه‌ای از زمان استارت سافت‌استارتر تا وصل کنتاکتور Bypass.",
            initialProject = CircuitProject(
                id = "lesson_62",
                title = "آزمایش ۶۲: سافت استارتر و بای‌پاس",
                description = "شبیه‌سازی کنتاکتور Bypass",
                components = listOf(
                    phase(x = 180f, y = 40f),
                    selector(id = "sa_start", x = 60f, y = 150f, label = "فرمان استارت"),
                    coil(id = "k_soft", x = 60f, y = 310f, tag = "KS", label = "سافت استارتر"),
                    tonCoil(id = "kt_ramp", x = 200f, y = 310f, tag = "KT1", delay = 5f, label = "زمان راه‌اندازی"),
                    timerNo(id = "kt_no", x = 330f, y = 150f, tag = "KT1"),
                    coil(id = "k_bypass", x = 330f, y = 310f, tag = "KBP", label = "کنتاکتور بای‌پاس"),
                    neutral(x = 200f, y = 440f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sa_start", "IN"),
                    w(2, "sa_start", "OUT", "k_soft", "A1"),
                    w(3, "sa_start", "OUT", "kt_ramp", "A1"),
                    w(4, "l1", "L", "kt_no", "13"),
                    w(5, "kt_no", "14", "k_bypass", "A1"),
                    w(6, "k_soft", "A2", "n1", "N"),
                    w(7, "kt_ramp", "A2", "n1", "N"),
                    w(8, "k_bypass", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "۵ ثانیه پس از شروع، کنتاکتور بای‌پاس KBP وصل می‌شود."
        ),
        AcademyLesson(
            id = 63,
            title = "تغییر جهت خودکار با وقفه زمانی (Auto-Reverse with Pause)",
            level = "فوق‌پیشرفته",
            category = c5,
            durationMinutes = 15,
            description = "جلوگیری از شوک مکانیکی گیربکس با ایجاد ۳ ثانیه توقف بین راستگرد و چپگرد (مثال: میکسر صنعتی).",
            objectiveText = "تغذیه چرخه راستگرد -> مکث -> چپگرد با تایمر.",
            initialProject = CircuitProject(
                id = "lesson_63",
                title = "آزمایش ۶۳: میکسر راستگرد/مکث/چپگرد",
                description = "توقف ایمن پیش از معکوس شدن دور",
                components = listOf(
                    phase(x = 200f, y = 40f),
                    selector(id = "sa1", x = 40f, y = 150f),
                    timerNc(id = "kt1_nc", x = 40f, y = 260f, tag = "KT1"),
                    coil(id = "km1", x = 40f, y = 390f, tag = "KM1", label = "راستگرد"),
                    tonCoil(id = "kt1", x = 180f, y = 390f, tag = "KT1", delay = 4f, label = "زمان راستگرد"),
                    timerNo(id = "kt1_no", x = 320f, y = 150f, tag = "KT1"),
                    tonCoil(id = "kt2", x = 320f, y = 270f, tag = "KT2", delay = 3f, label = "تایمر مکث"),
                    timerNo(id = "kt2_no", x = 450f, y = 150f, tag = "KT2"),
                    coil(id = "km2", x = 450f, y = 390f, tag = "KM2", label = "چپگرد"),
                    neutral(x = 240f, y = 510f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sa1", "IN"),
                    w(2, "sa1", "OUT", "kt1_nc", "21"),
                    w(3, "kt1_nc", "22", "km1", "A1"),
                    w(4, "sa1", "OUT", "kt1", "A1"),
                    w(5, "sa1", "OUT", "kt1_no", "13"),
                    w(6, "kt1_no", "14", "kt2", "A1"),
                    w(7, "sa1", "OUT", "kt2_no", "13"),
                    w(8, "kt2_no", "14", "km2", "A1"),
                    w(9, "km1", "A2", "n1", "N"),
                    w(10, "kt1", "A2", "n1", "N"),
                    w(11, "kt2", "A2", "n1", "N"),
                    w(12, "km2", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "ابتدا KM1 روشن، پس از ۴ ثانیه قطع و پس از ۳ ثانیه مکث، KM2 وصل می‌شود."
        ),
        AcademyLesson(
            id = 64,
            title = "راه‌اندازی موتور تک‌فاز با کلید گریز از مرکز و خازن",
            level = "متوسط",
            category = c5,
            durationMinutes = 9,
            description = "مدار فرمان کنتاکتوری موتورهای تک‌فاز سنگین (پمپ آب و کمپرسور هوا).",
            objectiveText = "استفاده از کنتاکتور قدرت و استارت/استپ برای موتور تک‌فاز.",
            initialProject = CircuitProject(
                id = "lesson_64",
                title = "آزمایش ۶۴: فرمان کنتاکتوری موتور تک‌فاز",
                description = "جایگزینی کلید ساده با کنتاکتور و رله حرارتی",
                components = listOf(
                    phase(x = 140f, y = 40f),
                    overload(id = "fr1", x = 140f, y = 130f),
                    stopBtn(id = "sb1", x = 140f, y = 230f),
                    startBtn(id = "sb2", x = 70f, y = 340f),
                    auxNo(id = "km1_no", x = 220f, y = 340f, tag = "KM1"),
                    coil(id = "km1", x = 70f, y = 460f, tag = "KM1"),
                    motor1P(id = "m1", x = 250f, y = 460f),
                    neutral(x = 140f, y = 570f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "fr1", "95"),
                    w(2, "fr1", "96", "sb1", "21"),
                    w(3, "sb1", "22", "sb2", "13"),
                    w(4, "sb1", "22", "km1_no", "13"),
                    w(5, "sb2", "14", "km1", "A1"),
                    w(6, "km1_no", "14", "km1", "A1"),
                    w(7, "km1", "A1", "m1", "L"),
                    w(8, "km1", "A2", "n1", "N"),
                    w(9, "m1", "N", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "موتور تک‌فاز با زدن استارت روشن و با زدن استپ یا بی‌متال متوقف شود."
        ),
        AcademyLesson(
            id = 65,
            title = "بانک خازنی اتوماتیک یک‌پله با کنتاکتور خازنی",
            level = "پیشرفته",
            category = c5,
            durationMinutes = 11,
            description = "اصلاح ضریب توان (Cos φ) با وارد کردن پله خازنی چند ثانیه بعد از استارت موتور.",
            objectiveText = "فعال شدن کنتاکتور خازن KC1 با تاخیر ۳ ثانیه‌ای پس از کنتاکتور موتور.",
            initialProject = CircuitProject(
                id = "lesson_65",
                title = "آزمایش ۶۵: اصلاح ضریب توان با تایمر",
                description = "ورود تاخیری پله خازن",
                components = listOf(
                    phase(x = 180f, y = 40f),
                    selector(id = "sa1", x = 60f, y = 150f),
                    coil(id = "km1", x = 60f, y = 300f, tag = "KM1", label = "موتور اصلی"),
                    tonCoil(id = "kt1", x = 190f, y = 300f, tag = "KT1", delay = 3f),
                    timerNo(id = "kt1_no", x = 320f, y = 150f, tag = "KT1"),
                    coil(id = "kc1", x = 320f, y = 300f, tag = "KC1", label = "کنتاکتور خازن"),
                    neutral(x = 180f, y = 440f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sa1", "IN"),
                    w(2, "sa1", "OUT", "km1", "A1"),
                    w(3, "sa1", "OUT", "kt1", "A1"),
                    w(4, "l1", "L", "kt1_no", "13"),
                    w(5, "kt1_no", "14", "kc1", "A1"),
                    w(6, "km1", "A2", "n1", "N"),
                    w(7, "kt1", "A2", "n1", "N"),
                    w(8, "kc1", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "پس از پایدار شدن دور موتور، کنتاکتور خازن KC1 وارد مدار می‌شود."
        ),
        AcademyLesson(
            id = 66,
            title = "مدار راه‌اندازی موتور با مقاومت روتور (پله‌ای دو مرحله‌ای)",
            level = "فوق‌پیشرفته",
            category = c5,
            durationMinutes = 14,
            description = "کاهش جریان راه‌اندازی موتورهای روتور سیم‌پیچی شده با اتصال کوتاه کردن تدریجی مقاومت‌ها.",
            objectiveText = "اتصال دو پله کنتاکتور میان‌بُر مقاومت با تایمرهای ۳ و ۶ ثانیه.",
            initialProject = CircuitProject(
                id = "lesson_66",
                title = "آزمایش ۶۶: استارتر روتور مقاومتی",
                description = "حذف دو پله‌ای مقاومت راه‌اندازی",
                components = listOf(
                    phase(x = 200f, y = 40f),
                    selector(id = "sa1", x = 50f, y = 140f),
                    coil(id = "k_main", x = 50f, y = 300f, tag = "KM1", label = "اصلی استاتور"),
                    tonCoil(id = "kt1", x = 180f, y = 300f, tag = "KT1", delay = 3f),
                    timerNo(id = "kt1_no", x = 310f, y = 140f, tag = "KT1"),
                    coil(id = "k_step1", x = 310f, y = 300f, tag = "K2", label = "پله ۱ مقاومت"),
                    tonCoil(id = "kt2", x = 430f, y = 300f, tag = "KT2", delay = 3f),
                    timerNo(id = "kt2_no", x = 560f, y = 140f, tag = "KT2"),
                    coil(id = "k_step2", x = 560f, y = 300f, tag = "K3", label = "پله ۲ نهایی"),
                    neutral(x = 280f, y = 440f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sa1", "IN"),
                    w(2, "sa1", "OUT", "k_main", "A1"),
                    w(3, "sa1", "OUT", "kt1", "A1"),
                    w(4, "l1", "L", "kt1_no", "13"),
                    w(5, "kt1_no", "14", "k_step1", "A1"),
                    w(6, "kt1_no", "14", "kt2", "A1"),
                    w(7, "l1", "L", "kt2_no", "13"),
                    w(8, "kt2_no", "14", "k_step2", "A1"),
                    w(9, "k_main", "A2", "n1", "N"),
                    w(10, "kt1", "A2", "n1", "N"),
                    w(11, "k_step1", "A2", "n1", "N"),
                    w(12, "kt2", "A2", "n1", "N"),
                    w(13, "k_step2", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "پله‌های K2 و K3 به ترتیب با تاخیر ۳ ثانیه وارد مدار شوند."
        ),
        AcademyLesson(
            id = 67,
            title = "چپگرد و راستگرد موتور سه‌فاز با لیمیت‌سوئیچ انتهایی",
            level = "پیشرفته",
            category = c5,
            durationMinutes = 13,
            description = "متوقف کردن حرکت موتور در انتهای ریل چپ یا راست توسط میکروسوئیچ‌های SQ1 و SQ2.",
            objectiveText = "قرار دادن میکروسوئیچ‌های NC در شاخه‌های چپگرد و راستگرد.",
            initialProject = CircuitProject(
                id = "lesson_67",
                title = "آزمایش ۶۷: محدودکننده کورس چپ و راست",
                description = "حفاظت انتهای کورس مکانیکی",
                components = listOf(
                    phase(x = 160f, y = 40f),
                    startBtn(id = "sb_l", x = 70f, y = 140f, label = "حرکت چپ"),
                    startBtn(id = "sb_r", x = 250f, y = 140f, label = "حرکت راست"),
                    limitNc(id = "sq_l", x = 70f, y = 250f, label = "انتهای چپ SQ1"),
                    limitNc(id = "sq_r", x = 250f, y = 250f, label = "انتهای راست SQ2"),
                    coil(id = "km1", x = 70f, y = 380f, tag = "KM1", label = "چپ"),
                    coil(id = "km2", x = 250f, y = 380f, tag = "KM2", label = "راست"),
                    neutral(x = 160f, y = 500f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sb_l", "13"),
                    w(2, "l1", "L", "sb_r", "13"),
                    w(3, "sb_l", "14", "sq_l", "IN"),
                    w(4, "sq_l", "OUT", "km1", "A1"),
                    w(5, "sb_r", "14", "sq_r", "IN"),
                    w(6, "sq_r", "OUT", "km2", "A1"),
                    w(7, "km1", "A2", "n1", "N"),
                    w(8, "km2", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "با برخورد به SQ1 حرکت چپ متوقف می‌شود اما حرکت راست آزاد است."
        ),

        // ==================== فصل ۶: سنسور و اتوماسیون (۶۸ تا ۸۰) ====================
        AcademyLesson(
            id = 68,
            title = "آشنایی با سنسور القایی ۲۴ ولت DC (Proximity Sensor)",
            level = "متوسط",
            category = c6,
            durationMinutes = 9,
            description = "تشخیص بدون تماس قطعات فلزی روی نوار نقاله با سنسور سه‌سیمه PNP.",
            objectiveText = "تغذیه +24V و 0V سنسور و اتصال خروجی OUT به چراغ سیگنال.",
            initialProject = CircuitProject(
                id = "lesson_68",
                title = "آزمایش ۶۸: سنسور القایی ۲۴VDC",
                description = "آشنایی با پایه‌های V+، GND و OUT",
                components = listOf(
                    dcPlus(x = 120f, y = 50f),
                    proximity(id = "bk1", x = 120f, y = 190f),
                    lampGreen(id = "hl1", x = 260f, y = 310f, label = "تشخیص فلز"),
                    dcMinus(x = 120f, y = 440f)
                ),
                wires = listOf(
                    w(1, "dc_p", "+24V", "bk1", "V+"),
                    w(2, "bk1", "GND", "dc_m", "0V"),
                    w(3, "bk1", "OUT", "hl1", "X1"),
                    w(4, "hl1", "X2", "dc_m", "0V")
                )
            ),
            isVipOnly = true,
            validationHint = "با تحریک سنسور BK1 چراغ سیگنال روشن می‌شود."
        ),
        AcademyLesson(
            id = 69,
            title = "فرمان رله واسط ۲۴VDC توسط سنسور القایی",
            level = "متوسط",
            category = c6,
            durationMinutes = 10,
            description = "استفاده از رله ۲۴ ولت جهت ایزوله کردن سنسور از کنتاکتور قدرت ۲۳۰ ولت.",
            objectiveText = "تغذیه رله KA1 از خروجی سنسور و فرمان دادن به چراغ قدرت.",
            initialProject = CircuitProject(
                id = "lesson_69",
                title = "آزمایش ۶۹: رله واسط سنسور",
                description = "مبدل سطح سیگنال ۲۴VDC به ۲۳۰VAC",
                components = listOf(
                    dcPlus(x = 80f, y = 50f),
                    proximity(id = "bk1", x = 80f, y = 180f),
                    coil(id = "ka1", x = 80f, y = 320f, tag = "KA1", label = "رله ۲۴V"),
                    dcMinus(x = 80f, y = 450f),
                    phase(x = 280f, y = 50f),
                    auxNo(id = "ka1_no", x = 280f, y = 180f, tag = "KA1"),
                    lampYellow(id = "hl3", x = 280f, y = 320f, label = "شیر برقی ۲۳۰V"),
                    neutral(x = 280f, y = 450f)
                ),
                wires = listOf(
                    w(1, "dc_p", "+24V", "bk1", "V+"),
                    w(2, "bk1", "GND", "dc_m", "0V"),
                    w(3, "bk1", "OUT", "ka1", "A1"),
                    w(4, "ka1", "A2", "dc_m", "0V"),
                    w(5, "l1", "L", "ka1_no", "13"),
                    w(6, "ka1_no", "14", "hl3", "X1"),
                    w(7, "hl3", "X2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "با تحریک سنسور، رله KA1 وصل و شیر برقی ۲۳۰ ولت فعال می‌شود."
        ),
        AcademyLesson(
            id = 70,
            title = "تشخیص حضور قطعه با دو سنسور سری (سنسور طول)",
            level = "پیشرفته",
            category = c6,
            durationMinutes = 11,
            description = "تشخیص قطعات بلند یا هم‌راستا روی نقاله با قرار دادن دو سنسور یا میکروسوئیچ متوالی.",
            objectiveText = "فعال شدن عملگر تایید تنها زمانی که هر دو ورودی همزمان تحریک شوند.",
            initialProject = CircuitProject(
                id = "lesson_70",
                title = "آزمایش ۷۰: کنترل اندازه با دو سنسور",
                description = "گیت AND سنسورهای خط تولید",
                components = listOf(
                    dcPlus(x = 140f, y = 40f),
                    limitNo(id = "sq1", x = 140f, y = 150f, label = "سنسور ۱"),
                    limitNo(id = "sq2", x = 140f, y = 260f, label = "سنسور ۲"),
                    coil(id = "ka1", x = 140f, y = 380f, tag = "KA1"),
                    dcMinus(x = 140f, y = 490f)
                ),
                wires = listOf(
                    w(1, "dc_p", "+24V", "sq1", "IN"),
                    w(2, "sq1", "OUT", "sq2", "IN"),
                    w(3, "sq2", "OUT", "ka1", "A1"),
                    w(4, "ka1", "A2", "dc_m", "0V")
                )
            ),
            isVipOnly = true,
            validationHint = "هر دو سنسور SQ1 و SQ2 باید همزمان فعال باشند تا KA1 وصل شود."
        ),
        AcademyLesson(
            id = 71,
            title = "عملکرد لیمیت سوئیچ NO در شروع چرخه (Home Position)",
            level = "متوسط",
            category = c6,
            durationMinutes = 8,
            description = "جلوگیری از استارت دستگاه تا زمانی که جک یا واگن در نقطه صفر مکانیکی (Home) قرار نگیرد.",
            objectiveText = "سری کردن میکروسوئیچ Home با شستی استارت چرخه.",
            initialProject = CircuitProject(
                id = "lesson_71",
                title = "آزمایش ۷۱: شرط نقطه صفر (Home)",
                description = "اجازه شروع فقط در موقعیت اولیه",
                components = listOf(
                    phase(x = 140f, y = 50f),
                    limitNo(id = "sq_home", x = 140f, y = 150f, label = "سنسور Home"),
                    startBtn(id = "sb_cycle", x = 140f, y = 260f, label = "شروع چرخه"),
                    coil(id = "km1", x = 140f, y = 380f, tag = "KM1"),
                    neutral(x = 140f, y = 490f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sq_home", "IN"),
                    w(2, "sq_home", "OUT", "sb_cycle", "13"),
                    w(3, "sb_cycle", "14", "km1", "A1"),
                    w(4, "km1", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "بدون فعال شدن SQ_Home دکمه شروع عمل نمی‌کند."
        ),
        AcademyLesson(
            id = 72,
            title = "شمارنده چرخه تاخیری با سنسور و تایمر (Jam Detection)",
            level = "فوق‌پیشرفته",
            category = c6,
            durationMinutes = 13,
            description = "تشخیص گیر کردن بطری یا قطعه جلوی سنسور نوار نقاله بیش از ۳ ثانیه و توقف نقاله.",
            objectiveText = "فعال شدن تایمر هنگام تحریک مداوم سنسور و روشن شدن آلارم گرفتگی.",
            initialProject = CircuitProject(
                id = "lesson_72",
                title = "آزمایش ۷۲: تشخیص گرفتگی خط (Jam)",
                description = "آلارم ماندگاری طولانی جلوی سنسور",
                components = listOf(
                    phase(x = 160f, y = 40f),
                    limitNo(id = "sq_jam", x = 60f, y = 150f, label = "سنسور عبور"),
                    tonCoil(id = "kt1", x = 60f, y = 290f, tag = "KT1", delay = 3f),
                    timerNo(id = "kt1_no", x = 250f, y = 150f, tag = "KT1"),
                    buzzer(id = "ha1", x = 250f, y = 290f, label = "آلارم گرفتگی"),
                    neutral(x = 160f, y = 430f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sq_jam", "IN"),
                    w(2, "sq_jam", "OUT", "kt1", "A1"),
                    w(3, "l1", "L", "kt1_no", "13"),
                    w(4, "kt1_no", "14", "ha1", "X1"),
                    w(5, "kt1", "A2", "n1", "N"),
                    w(6, "ha1", "X2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "اگر سنسور بیش از ۳ ثانیه فعال بماند بوق گرفتگی به صدا درآید."
        ),
        AcademyLesson(
            id = 73,
            title = "کنترل اتوماتیک درب صنعتی با دو میکروسوئیچ باز و بسته",
            level = "پیشرفته",
            category = c6,
            durationMinutes = 13,
            description = "باز و بسته شدن کرکره یا درب سوله با توقف خودکار در انتهای مسیر بالا و پایین.",
            objectiveText = "فرمان موتور بازکن و بسته‌کن با قطع‌کن انتهایی بالا و پایین.",
            initialProject = CircuitProject(
                id = "lesson_73",
                title = "آزمایش ۷۳: درب اتوماتیک صنعتی",
                description = "کنترل چپ/راست با حد بالا و پایین",
                components = listOf(
                    phase(x = 160f, y = 40f),
                    startBtn(id = "sb_open", x = 70f, y = 140f, label = "باز کردن"),
                    startBtn(id = "sb_close", x = 250f, y = 140f, label = "بستن"),
                    limitNc(id = "sq_top", x = 70f, y = 250f, label = "حد بالا"),
                    limitNc(id = "sq_bot", x = 250f, y = 250f, label = "حد پایین"),
                    coil(id = "km_open", x = 70f, y = 380f, tag = "KM1", label = "موتور بالا"),
                    coil(id = "km_close", x = 250f, y = 380f, tag = "KM2", label = "موتور پایین"),
                    neutral(x = 160f, y = 500f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sb_open", "13"),
                    w(2, "l1", "L", "sb_close", "13"),
                    w(3, "sb_open", "14", "sq_top", "IN"),
                    w(4, "sq_top", "OUT", "km_open", "A1"),
                    w(5, "sb_close", "14", "sq_bot", "IN"),
                    w(6, "sq_bot", "OUT", "km_close", "A1"),
                    w(7, "km_open", "A2", "n1", "N"),
                    w(8, "km_close", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "در حد بالا موتور بازکن و در حد پایین موتور بسته‌کن قطع می‌شوند."
        ),
        AcademyLesson(
            id = 74,
            title = "سنسور سطح مایع (فلوتر تک‌پل پرکن مخزن)",
            level = "متوسط",
            category = c6,
            durationMinutes = 8,
            description = "روشن کردن پمپ تغذیه وقتی سطح آب پایین است و قطع هنگام پر شدن مخزن.",
            objectiveText = "استفاده از میکروسوئیچ NC فلوتر به‌صورت مستقیم در مدار پمپ.",
            initialProject = CircuitProject(
                id = "lesson_74",
                title = "آزمایش ۷۴: کنترل سطح مخزن پرکن",
                description = "قطع خودکار پمپ هنگام پر شدن",
                components = listOf(
                    phase(x = 140f, y = 50f),
                    selector(id = "sa_auto", x = 140f, y = 150f, label = "کلید اتومات", closed = true),
                    limitNc(id = "sq_full", x = 140f, y = 260f, label = "فلوتر سطح بالا"),
                    coil(id = "km_pump", x = 140f, y = 380f, tag = "KM1", label = "پمپ پرکن"),
                    neutral(x = 140f, y = 490f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sa_auto", "IN"),
                    w(2, "sa_auto", "OUT", "sq_full", "IN"),
                    w(3, "sq_full", "OUT", "km_pump", "A1"),
                    w(4, "km_pump", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "وقتی فلوتر سطح بالا تحریک شود پمپ باید قطع گردد."
        ),
        AcademyLesson(
            id = 75,
            title = "کنترل سطح مخزن با دو فلوتر (حفاظت خشک‌کار نکردن پمپ)",
            level = "پیشرفته",
            category = c6,
            durationMinutes = 12,
            description = "جلوگیری از سوختن پمپ در صورت خالی بودن چاه مبدا و قطع در زمان پر شدن مخزن مقصد.",
            objectiveText = "سری کردن سنسور پر بودن چاه (NO) با سنسور پر شدن مخزن (NC).",
            initialProject = CircuitProject(
                id = "lesson_75",
                title = "آزمایش ۷۵: حفاظت خشک‌کار پمپ",
                description = "هماهنگی چاه مبدا و مخزن مقصد",
                components = listOf(
                    phase(x = 150f, y = 40f),
                    limitNo(id = "sq_well", x = 150f, y = 140f, label = "سطح آب چاه"),
                    limitNc(id = "sq_tank", x = 150f, y = 250f, label = "حد بالای مخزن"),
                    coil(id = "km1", x = 150f, y = 370f, tag = "KM1", label = "پمپ چاه"),
                    lampRed(id = "hl2", x = 300f, y = 370f, label = "پمپ در حال کار"),
                    neutral(x = 150f, y = 490f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sq_well", "IN"),
                    w(2, "sq_well", "OUT", "sq_tank", "IN"),
                    w(3, "sq_tank", "OUT", "km1", "A1"),
                    w(4, "sq_tank", "OUT", "hl2", "X1"),
                    w(5, "km1", "A2", "n1", "N"),
                    w(6, "hl2", "X2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "پمپ فقط وقتی آب در چاه هست و مخزن پر نشده روشن می‌شود."
        ),
        AcademyLesson(
            id = 76,
            title = "اینترلاک حفاظتی پرده نوری دستگاه پرس (Light Curtain)",
            level = "پیشرفته",
            category = c6,
            durationMinutes = 11,
            description = "توقف فوری جک پرس در صورت عبور دست اپراتور از مقابل سنسور نوری ایمنی.",
            objectiveText = "قرار دادن رله سنسور نوری در زنجیره ایمنی فرمان پرس.",
            initialProject = CircuitProject(
                id = "lesson_76",
                title = "آزمایش ۷۶: ایمنی پرده نوری",
                description = "حفاظت جان اپراتور دستگاه پرس",
                components = listOf(
                    dcPlus(x = 140f, y = 40f),
                    limitNc(id = "sq_curtain", x = 140f, y = 140f, label = "پرده نوری NC"),
                    startBtn(id = "sb_press", x = 140f, y = 250f, label = "پدال پرس"),
                    coil(id = "ka_press", x = 140f, y = 370f, tag = "KA1", label = "شیر هیدرولیک"),
                    dcMinus(x = 140f, y = 480f)
                ),
                wires = listOf(
                    w(1, "dc_p", "+24V", "sq_curtain", "IN"),
                    w(2, "sq_curtain", "OUT", "sb_press", "13"),
                    w(3, "sb_press", "14", "ka_press", "A1"),
                    w(4, "ka_press", "A2", "dc_m", "0V")
                )
            ),
            isVipOnly = true,
            validationHint = "قطع شدن پرده نوری باید اجازه کارکرد شیر هیدرولیک را بگیرد."
        ),
        AcademyLesson(
            id = 77,
            title = "کنترل خط برش اتوماتیک با میکروسوئیچ شمارش طول",
            level = "پیشرفته",
            category = c6,
            durationMinutes = 12,
            description = "توقف نقاله تغذیه ورق و فعال شدن تیغه برش هنگام رسیدن ورق به لیمیت‌سوئیچ انتهایی.",
            objectiveText = "خاموش کردن فیدر و وصل رله گیوتین به محض برخورد ورق به SQ1.",
            initialProject = CircuitProject(
                id = "lesson_77",
                title = "آزمایش ۷۷: خط برش اتوماتیک",
                description = "هماهنگی تغذیه و گیوتین برش",
                components = listOf(
                    phase(x = 170f, y = 40f),
                    limitNc(id = "sq_cut_nc", x = 70f, y = 160f, label = "توقف فیدر"),
                    coil(id = "km_feed", x = 70f, y = 310f, tag = "K1", label = "موتور فیدر"),
                    limitNo(id = "sq_cut_no", x = 270f, y = 160f, label = "سنسور طول"),
                    coil(id = "km_blade", x = 270f, y = 310f, tag = "K2", label = "تیغه برش"),
                    neutral(x = 170f, y = 450f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sq_cut_nc", "IN"),
                    w(2, "sq_cut_nc", "OUT", "km_feed", "A1"),
                    w(3, "l1", "L", "sq_cut_no", "IN"),
                    w(4, "sq_cut_no", "OUT", "km_blade", "A1"),
                    w(5, "km_feed", "A2", "n1", "N"),
                    w(6, "km_blade", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "هنگام برش، فیدر متوقف شده و تیغه برش فعال می‌شود."
        ),
        AcademyLesson(
            id = 78,
            title = "سیستم توزین و پرکن کیسه با سنسور حد وزن",
            level = "پیشرفته",
            category = c6,
            durationMinutes = 11,
            description = "بستن دریچه سیلو به محض رسیدن وزن کیسه به حد تنظیمی و ارسال سیگنال تخلیه.",
            objectiveText = "ترکیب خودنگهدار شستی شروع پرکن با کنتاکت NC لودسل.",
            initialProject = CircuitProject(
                id = "lesson_78",
                title = "آزمایش ۷۸: کیسه پرکن اتوماتیک",
                description = "قطع فرمان تغذیه با رله وزن",
                components = listOf(
                    phase(x = 160f, y = 40f),
                    limitNc(id = "sq_weight", x = 160f, y = 130f, label = "رله حد وزن"),
                    startBtn(id = "sb_fill", x = 70f, y = 240f, label = "شروع پرکن"),
                    auxNo(id = "km1_no", x = 250f, y = 240f, tag = "KM1"),
                    coil(id = "km1", x = 160f, y = 370f, tag = "KM1", label = "دریچه سیلو"),
                    neutral(x = 160f, y = 490f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sq_weight", "IN"),
                    w(2, "sq_weight", "OUT", "sb_fill", "13"),
                    w(3, "sq_weight", "OUT", "km1_no", "13"),
                    w(4, "sb_fill", "14", "km1", "A1"),
                    w(5, "km1_no", "14", "km1", "A1"),
                    w(6, "km1", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "با رسیدن به وزن هدف (تحریک SQ_Weight)، دریچه بسته می‌شود."
        ),
        AcademyLesson(
            id = 79,
            title = "تست سنسور القایی با مدار ۲۴V و آژیر خطای تغذیه",
            level = "متوسط",
            category = c6,
            durationMinutes = 9,
            description = "تشخیص سلامت ولتاژ تغذیه DC و خروجی سنسور روی میز تست کارگاه.",
            objectiveText = "نصب چراغ سلامت ۲۴V و نمایشگر تحریک خروجی سنسور BK1.",
            initialProject = CircuitProject(
                id = "lesson_79",
                title = "آزمایش ۷۹: میز تست سنسورها",
                description = "تست عملکرد سنسور ۲۴ ولت",
                components = listOf(
                    dcPlus(x = 160f, y = 40f),
                    lampYellow(id = "hl_pwr", x = 60f, y = 220f, label = "تغذیه ۲۴V"),
                    proximity(id = "bk1", x = 230f, y = 150f),
                    lampGreen(id = "hl_out", x = 230f, y = 310f, label = "خروجی سنسور"),
                    dcMinus(x = 160f, y = 450f)
                ),
                wires = listOf(
                    w(1, "dc_p", "+24V", "hl_pwr", "X1"),
                    w(2, "hl_pwr", "X2", "dc_m", "0V"),
                    w(3, "dc_p", "+24V", "bk1", "V+"),
                    w(4, "bk1", "GND", "dc_m", "0V"),
                    w(5, "bk1", "OUT", "hl_out", "X1"),
                    w(6, "hl_out", "X2", "dc_m", "0V")
                )
            ),
            isVipOnly = true,
            validationHint = "چراغ زرد همیشه نشانگر وجود ۲۴V و چراغ سبز نشانگر تحریک سنسور است."
        ),
        AcademyLesson(
            id = 80,
            title = "فلاشینگ دوطرفه نقاله با سنسور چپ و راست",
            level = "فوق‌پیشرفته",
            category = c6,
            durationMinutes = 14,
            description = "حرکت رفت و برگشت مداوم شاتل جابجایی کالا بین دو ایستگاه سنسور القایی.",
            objectiveText = "خودنگهدار چپگرد و راستگرد با شکستن مسیر توسط سنسور انتهای کورس.",
            initialProject = CircuitProject(
                id = "lesson_80",
                title = "آزمایش ۸۰: شاتل رفت و برگشت",
                description = "اتوماسیون حرکت مداوم بین دو سنسور",
                components = listOf(
                    phase(x = 180f, y = 40f),
                    startBtn(id = "sb_go", x = 70f, y = 140f, label = "شروع رفت"),
                    limitNc(id = "sq_end", x = 70f, y = 250f, label = "انتهای مسیر"),
                    coil(id = "km1", x = 70f, y = 380f, tag = "KM1", label = "موتور رفت"),
                    limitNo(id = "sq_ret", x = 270f, y = 140f, label = "شروع برگشت"),
                    limitNc(id = "sq_home", x = 270f, y = 250f, label = "سنسور مبدأ"),
                    coil(id = "km2", x = 270f, y = 380f, tag = "KM2", label = "موتور برگشت"),
                    neutral(x = 180f, y = 500f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sb_go", "13"),
                    w(2, "sb_go", "14", "sq_end", "IN"),
                    w(3, "sq_end", "OUT", "km1", "A1"),
                    w(4, "l1", "L", "sq_ret", "IN"),
                    w(5, "sq_ret", "OUT", "sq_home", "IN"),
                    w(6, "sq_home", "OUT", "km2", "A1"),
                    w(7, "km1", "A2", "n1", "N"),
                    w(8, "km2", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "در انتهای رفت دستور برگشت فعال شده و در مبدأ متوقف می‌شود."
        )
    )
}
