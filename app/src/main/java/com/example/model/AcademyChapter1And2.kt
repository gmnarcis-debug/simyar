package com.example.model

import com.example.model.LessonCircuitBuilder.auxNc
import com.example.model.LessonCircuitBuilder.auxNo
import com.example.model.LessonCircuitBuilder.buzzer
import com.example.model.LessonCircuitBuilder.coil
import com.example.model.LessonCircuitBuilder.dcMinus
import com.example.model.LessonCircuitBuilder.dcPlus
import com.example.model.LessonCircuitBuilder.eStop
import com.example.model.LessonCircuitBuilder.fuse
import com.example.model.LessonCircuitBuilder.lampGreen
import com.example.model.LessonCircuitBuilder.lampRed
import com.example.model.LessonCircuitBuilder.lampYellow
import com.example.model.LessonCircuitBuilder.mcb
import com.example.model.LessonCircuitBuilder.motor1P
import com.example.model.LessonCircuitBuilder.neutral
import com.example.model.LessonCircuitBuilder.overload
import com.example.model.LessonCircuitBuilder.phase
import com.example.model.LessonCircuitBuilder.selector
import com.example.model.LessonCircuitBuilder.startBtn
import com.example.model.LessonCircuitBuilder.stopBtn
import com.example.model.LessonCircuitBuilder.w

internal object AcademyChapter1And2 {
    private val c1 = AcademyChapters.ch1.title
    private val c2 = AcademyChapters.ch2.title

    val lessons: List<AcademyLesson> = listOf(
        // ==================== فصل ۱: مبانی مدار و سیگنال (۱ تا ۱۴) ====================
        AcademyLesson(
            id = 1,
            title = "روشن کردن چراغ سیگنال با شستی NO",
            level = "مقدماتی",
            category = c1,
            durationMinutes = 5,
            description = "آشنایی با فاز، نول، شستی استارت نرمال باز (NO) و بستن حلقه جریان الکتریکی.",
            objectiveText = "سیم‌کشی از خروجی شستی (14) به چراغ سیگنال (X1) و اتصال پایه X2 به نول.",
            theoryNote = "در مدارات فرمان، جریان تنها زمانی برقرار می‌شود که مسیر بسته از فاز تا نول بدون قطع‌شدگی برقرار باشد.",
            wiringSteps = listOf(
                "خروجی ۱۴ شستی SB1 را به X1 چراغ HL1 وصل کنید.",
                "خروجی X2 چراغ HL1 را به نول N ببندید.",
                "شبیه‌ساز را اجرا کرده و شستی SB1 را لمس کنید."
            ),
            initialProject = CircuitProject(
                id = "lesson_1",
                title = "آزمایش ۱: چراغ سیگنال ساده",
                description = "اتصال مدار پایه فرمان با شستی NO",
                components = listOf(
                    phase(y = 80f),
                    startBtn(id = "sb1", y = 210f, label = "شستی SB1"),
                    lampGreen(id = "hl1", x = 120f, y = 340f, label = "چراغ HL1"),
                    neutral(y = 470f)
                ),
                wires = listOf(w(1, "l1", "L", "sb1", "13"))
            ),
            isVipOnly = false,
            validationHint = "ترمینال‌های X1 و X2 چراغ باید به مدار و نول متصل شوند."
        ),
        AcademyLesson(
            id = 2,
            title = "مدار خودنگهدار کنتاکتور (Self-Hold Latch)",
            level = "مقدماتی",
            category = c1,
            durationMinutes = 8,
            description = "یادگیری نقش کلیدی تیغه باز ۱۳-۱۴ کنتاکتور به‌صورت موازی با شستی استارت.",
            objectiveText = "اجرای مدار DOL و تست نگه‌داشتن بوبین پس از رها کردن شستی استارت.",
            theoryNote = "با برق‌دار شدن بوبین KM1، تیغه کمکی ۱۳-۱۴ بسته شده و مسیر جایگزین جریان را برقرار نگه می‌دارد.",
            wiringSteps = listOf(
                "شبیه‌سازی را اجرا کنید و مطمئن شوید فیوز QF1 بسته است.",
                "شستی استارت SB2 را لمس کنید تا بوبین KM1 روشن شود.",
                "با فشردن شستی استپ SB1 مدار را قطع کنید."
            ),
            initialProject = DefaultCircuitTemplates.createDirectOnlineStarter(),
            isVipOnly = false,
            validationHint = "تیغه کمکی KM1 (13-14) باید موازی شستی استارت SB2 باشد."
        ),
        AcademyLesson(
            id = 3,
            title = "حفاظت حرارتی الکتروموتور با رله بی‌متال",
            level = "متوسط",
            category = c1,
            durationMinutes = 8,
            description = "مسیر عبور جریان از کنتاکت بسته ۹۵-۹۶ بی‌متال جهت قطع اضطراری در اضافه‌بار.",
            objectiveText = "تست عملکرد بی‌متال و مشاهده قطع بوبین KM1 هنگام تحریک حرارتی.",
            theoryNote = "کنتاکت ۹۵-۹۶ (NC) رله حرارتی همیشه در ابتدای مدار فرمان و سری با استپ بسته می‌شود.",
            wiringSteps = listOf(
                "مدار آماده را شبیه‌سازی کنید تا کنتاکتور KM1 روشن شود.",
                "روی رله بی‌متال FR1 ضربه بزنید تا خطای اضافه‌بار شبیه‌سازی شود.",
                "بررسی کنید تغذیه بوبین بلافاصله قطع شود."
            ),
            initialProject = CircuitProject(
                id = "lesson_3",
                title = "آزمایش ۳: حفاظت با بی‌متال",
                description = "آشنایی با کنتاکت ۹۵-۹۶ رله حرارتی",
                components = listOf(
                    phase(y = 60f),
                    overload(id = "ol1", y = 180f, label = "بی‌متال FR1"),
                    stopBtn(id = "sb1", y = 300f, label = "استپ SB1"),
                    coil(id = "km1", y = 430f, tag = "KM1"),
                    neutral(y = 550f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "ol1", "95"),
                    w(2, "ol1", "96", "sb1", "21"),
                    w(3, "sb1", "22", "km1", "A1"),
                    w(4, "km1", "A2", "n1", "N")
                )
            ),
            isVipOnly = false,
            validationHint = "با تحریک بی‌متال، تغذیه بوبین کنتاکتور باید قطع شود."
        ),
        AcademyLesson(
            id = 4,
            title = "کنترل مدار از دو نقطه مجزا (استارت موازی / استپ سری)",
            level = "متوسط",
            category = c1,
            durationMinutes = 10,
            description = "اصول سیم‌کشی چند ایستگاه فرمان در سالن‌های صنعتی بزرگ.",
            objectiveText = "اتصال دو شستی استارت به‌صورت موازی (OR) و دو استپ به‌صورت سری (AND).",
            theoryNote = "در منطق فرمان صنعتی، فرمان توقف (NC) همیشه سری و فرمان شروع (NO) موازی بسته می‌شوند.",
            wiringSteps = listOf(
                "مدار را اجرا کرده و با استارت ۱ بوبین را فعال کنید.",
                "سپس با استارت ۲ آزمایش را تکرار کنید.",
                "بررسی کنید فشردن هرکدام از استپ‌ها مدار را قطع کند."
            ),
            initialProject = CircuitProject(
                id = "lesson_4",
                title = "آزمایش ۴: کنترل از دو نقطه",
                description = "استارت و استپ دوگانه",
                components = listOf(
                    phase(y = 60f),
                    stopBtn(id = "sb1", y = 160f, label = "استپ ۱"),
                    stopBtn(id = "sb2", y = 260f, label = "استپ ۲"),
                    startBtn(id = "sb3", x = 60f, y = 380f, label = "استارت ۱"),
                    startBtn(id = "sb4", x = 220f, y = 380f, label = "استارت ۲"),
                    coil(id = "km1", y = 510f, tag = "KM1"),
                    neutral(y = 630f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sb1", "21"),
                    w(2, "sb1", "22", "sb2", "21"),
                    w(3, "sb2", "22", "sb3", "13"),
                    w(4, "sb2", "22", "sb4", "13"),
                    w(5, "sb3", "14", "km1", "A1"),
                    w(6, "sb4", "14", "km1", "A1"),
                    w(7, "km1", "A2", "n1", "N")
                )
            ),
            isVipOnly = false,
            validationHint = "هر کدام از شستی‌های استارت باید بوبین را فعال کنند."
        ),
        AcademyLesson(
            id = 5,
            title = "اینترلاک الکتریکی چپگرد و راستگرد",
            level = "پیشرفته",
            category = c1,
            durationMinutes = 12,
            description = "جلوگیری قطعی از اتصال فاز به فاز با تیغه‌های بسته (NC) متقابل بین دو کنتاکتور.",
            objectiveText = "تست قفل الکتریکی متقابل بین KM1 و KM2 در مدار فرمان.",
            theoryNote = "تیغه NC کنتاکتور KM2 سر راه بوبین KM1 قرار می‌گیرد و برعکس تا هرگز همزمان وصل نشوند.",
            wiringSteps = listOf(
                "شبیه‌سازی را اجرا کنید و استارت راستگرد را بزنید.",
                "در حال روشن بودن KM1، استارت چپگرد را تست کنید و ببینید بوبین KM2 وصل نمی‌شود.",
                "استپ کلی را زده و مسیر دیگر را امتحان کنید."
            ),
            initialProject = CircuitProject(
                id = "lesson_5",
                title = "آزمایش ۵: چپگرد و راستگرد",
                description = "اینترلاک متقابل حفاظتی",
                components = listOf(
                    phase(x = 160f, y = 60f),
                    stopBtn(id = "sb_stop", x = 160f, y = 150f, label = "استپ کلی"),
                    startBtn(id = "sb_fwd", x = 70f, y = 260f, label = "استارت راستگرد"),
                    startBtn(id = "sb_rev", x = 250f, y = 260f, label = "استارت چپگرد"),
                    auxNc(id = "km2_nc", x = 70f, y = 380f, tag = "KM2", label = "اینترلاک KM2"),
                    auxNc(id = "km1_nc", x = 250f, y = 380f, tag = "KM1", label = "اینترلاک KM1"),
                    coil(id = "km1_coil", x = 70f, y = 500f, tag = "KM1", label = "راستگرد KM1"),
                    coil(id = "km2_coil", x = 250f, y = 500f, tag = "KM2", label = "چپگرد KM2"),
                    neutral(x = 160f, y = 620f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sb_stop", "21"),
                    w(2, "sb_stop", "22", "sb_fwd", "13"),
                    w(3, "sb_stop", "22", "sb_rev", "13"),
                    w(4, "sb_fwd", "14", "km2_nc", "21"),
                    w(5, "km2_nc", "22", "km1_coil", "A1"),
                    w(6, "sb_rev", "14", "km1_nc", "21"),
                    w(7, "km1_nc", "22", "km2_coil", "A1"),
                    w(8, "km1_coil", "A2", "n1", "N"),
                    w(9, "km2_coil", "A2", "n1", "N")
                )
            ),
            isVipOnly = false,
            validationHint = "هنگام روشن بودن راستگرد، استارت چپگرد نباید KM2 را فعال کند."
        ),
        AcademyLesson(
            id = 6,
            title = "کنترل دائم چراغ سیگنال با کلید سلکتور دوحالته",
            level = "مقدماتی",
            category = c1,
            durationMinutes = 6,
            description = "تفاوت عملکرد کلید گردان ماندگار (Selector Switch) با شستی لحظه‌ای.",
            objectiveText = "اتصال سلکتور SA1 در مسیر تغذیه لامپ زرد هشدار.",
            initialProject = CircuitProject(
                id = "lesson_6",
                title = "آزمایش ۶: سلکتور دوحالته",
                description = "کلید ماندگار تابلو برق",
                components = listOf(
                    phase(y = 70f),
                    selector(id = "sa1", y = 190f, label = "سلکتور SA1"),
                    lampYellow(id = "hl3", x = 120f, y = 320f, label = "سیگنال زرد"),
                    neutral(y = 450f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sa1", "IN"),
                    w(2, "sa1", "OUT", "hl3", "X1"),
                    w(3, "hl3", "X2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "با یک بار لمس سلکتور، لامپ باید تا تغییر حالت بعدی روشن بماند."
        ),
        AcademyLesson(
            id = 7,
            title = "چراغ سیگنال معکوس با شستی NC (نشانگر قطع)",
            level = "مقدماتی",
            category = c1,
            durationMinutes = 6,
            description = "درک رفتار تیغه نرمال بسته (۲۱-۲۲) در وضعیت عادی و هنگام فشردن.",
            objectiveText = "سیم‌کشی چراغ قرمز از طریق شستی NC به‌گونه‌ای که در حالت آزاد روشن باشد.",
            initialProject = CircuitProject(
                id = "lesson_7",
                title = "آزمایش ۷: عملکرد تیغه NC",
                description = "قطع مدار هنگام فشردن شستی",
                components = listOf(
                    phase(y = 70f),
                    stopBtn(id = "sb1", y = 190f, label = "شستی NC"),
                    lampRed(id = "hl2", x = 120f, y = 320f, label = "چراغ قرمز HL2"),
                    neutral(y = 450f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sb1", "21"),
                    w(2, "sb1", "22", "hl2", "X1"),
                    w(3, "hl2", "X2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "پیش از فشردن شستی چراغ روشن است و با فشردن آن خاموش می‌شود."
        ),
        AcademyLesson(
            id = 8,
            title = "گیت منطقی AND با دو شستی استارت سری",
            level = "مقدماتی",
            category = c1,
            durationMinutes = 7,
            description = "پیاده‌سازی مدار ایمنی دودستی پرس صنعتی با سری کردن دو شستی NO.",
            objectiveText = "تکمیل مدار به‌گونه‌ای که تنها با فشردن همزمان هر دو شستی چراغ روشن شود.",
            initialProject = CircuitProject(
                id = "lesson_8",
                title = "آزمایش ۸: منطق AND فرمان",
                description = "فرمان ایمنی دو دستی",
                components = listOf(
                    phase(y = 60f),
                    startBtn(id = "sb1", y = 170f, label = "شستی چپ"),
                    startBtn(id = "sb2", y = 280f, label = "شستی راست"),
                    lampGreen(id = "hl1", x = 120f, y = 390f, label = "چراغ تایید"),
                    neutral(y = 510f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sb1", "13"),
                    w(2, "sb1", "14", "sb2", "13"),
                    w(3, "sb2", "14", "hl1", "X1")
                )
            ),
            isVipOnly = true,
            validationHint = "ترمینال X2 چراغ را به نول متصل کنید."
        ),
        AcademyLesson(
            id = 9,
            title = "گیت منطقی OR با دو کلید سلکتور موازی",
            level = "مقدماتی",
            category = c1,
            durationMinutes = 7,
            description = "تغذیه بار مشترک از دو مسیر فرمان مستقل به‌صورت موازی.",
            objectiveText = "فعال‌سازی بوق هشدار با تحریک هرکدام از دو سلکتور SA1 یا SA2.",
            initialProject = CircuitProject(
                id = "lesson_9",
                title = "آزمایش ۹: منطق OR فرمان",
                description = "تحریک بار از دو شاخه موازی",
                components = listOf(
                    phase(x = 160f, y = 60f),
                    selector(id = "sa1", x = 70f, y = 200f, label = "سلکتور A"),
                    selector(id = "sa2", x = 250f, y = 200f, label = "سلکتور B"),
                    buzzer(id = "ha1", x = 160f, y = 360f, label = "بوق هشدار HA1"),
                    neutral(x = 160f, y = 490f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sa1", "IN"),
                    w(2, "l1", "L", "sa2", "IN"),
                    w(3, "sa1", "OUT", "ha1", "X1"),
                    w(4, "sa2", "OUT", "ha1", "X1"),
                    w(5, "ha1", "X2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "بستن هرکدام از کلیدها باید بوق هشدار را فعال کند."
        ),
        AcademyLesson(
            id = 10,
            title = "نمایش همزمان وضعیت روشن/خاموش (چراغ سبز و قرمز)",
            level = "متوسط",
            category = c1,
            durationMinutes = 8,
            description = "استفاده همزمان از تیغه NO برای چراغ کارکرد (سبز) و NC برای چراغ توقف (قرمز).",
            objectiveText = "اتصال دو چراغ سیگنال به تیغه‌های کمکی یک کنتاکتور واحد.",
            initialProject = CircuitProject(
                id = "lesson_10",
                title = "آزمایش ۱۰: نشانگر دوگانه تابلو",
                description = "سیگنال‌دهی کامل وضعیت کار و توقف",
                components = listOf(
                    phase(x = 180f, y = 50f),
                    selector(id = "sa1", x = 60f, y = 170f, label = "کلید KM1"),
                    coil(id = "km1", x = 60f, y = 320f, tag = "KM1"),
                    auxNo(id = "km1_no", x = 200f, y = 170f, tag = "KM1"),
                    auxNc(id = "km1_nc", x = 330f, y = 170f, tag = "KM1"),
                    lampGreen(id = "hl1", x = 200f, y = 320f, label = "روشن (سبز)"),
                    lampRed(id = "hl2", x = 330f, y = 320f, label = "خاموش (قرمز)"),
                    neutral(x = 180f, y = 460f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sa1", "IN"),
                    w(2, "sa1", "OUT", "km1", "A1"),
                    w(3, "km1", "A2", "n1", "N"),
                    w(4, "l1", "L", "km1_no", "13"),
                    w(5, "km1_no", "14", "hl1", "X1"),
                    w(6, "hl1", "X2", "n1", "N"),
                    w(7, "l1", "L", "km1_nc", "21"),
                    w(8, "km1_nc", "22", "hl2", "X1"),
                    w(9, "hl2", "X2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "با وصل کلید، چراغ قرمز خاموش و چراغ سبز روشن می‌شود."
        ),
        AcademyLesson(
            id = 11,
            title = "مدار تغذیه DC ۲۴ ولت و سیگنال صنعتی",
            level = "مقدماتی",
            category = c1,
            durationMinutes = 6,
            description = "آشنایی با منابع تغذیه ایمن ۲۴ ولت DC در مدارات فرمان و PLC.",
            objectiveText = "بستن حلقه تغذیه بین ترمینال +24V و 0V از طریق کلید فرمان.",
            initialProject = CircuitProject(
                id = "lesson_11",
                title = "آزمایش ۱۱: مدار فرمان ۲۴VDC",
                description = "کار با ولتاژ ایمن فرمان DC",
                components = listOf(
                    dcPlus(y = 70f),
                    startBtn(id = "sb1", y = 190f, label = "شستی ۲۴V"),
                    lampYellow(id = "hl1", x = 120f, y = 320f, label = "سیگنال DC"),
                    dcMinus(y = 450f)
                ),
                wires = listOf(
                    w(1, "dc_p", "+24V", "sb1", "13"),
                    w(2, "sb1", "14", "hl1", "X1"),
                    w(3, "hl1", "X2", "dc_m", "0V")
                )
            ),
            isVipOnly = true,
            validationHint = "برقراری مسیر +24V تا 0V چراغ را روشن می‌کند."
        ),
        AcademyLesson(
            id = 12,
            title = "راه‌اندازی موتور تک‌فاز با کلید دوحالته و فیوز",
            level = "مقدماتی",
            category = c1,
            durationMinutes = 7,
            description = "کنترل مستقیم یک پمپ یا فن تک‌فاز ۲۳۰ ولت از طریق کلید مینیاتوری و سلکتور.",
            objectiveText = "تکمیل مدار تغذیه موتور تک‌فاز و بررسی حفاظت مینیاتوری.",
            initialProject = CircuitProject(
                id = "lesson_12",
                title = "آزمایش ۱۲: فن تک‌فاز ۲۳۰V",
                description = "تغذیه بار تک‌فاز موتور",
                components = listOf(
                    phase(y = 60f),
                    mcb(id = "qf1", y = 160f),
                    selector(id = "sa1", y = 260f),
                    motor1P(id = "m1", x = 120f, y = 380f),
                    neutral(y = 510f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "qf1", "IN"),
                    w(2, "qf1", "OUT", "sa1", "IN"),
                    w(3, "sa1", "OUT", "m1", "L"),
                    w(4, "m1", "N", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "با بستن فیوز و سلکتور، موتور تک‌فاز روشن می‌شود."
        ),
        AcademyLesson(
            id = 13,
            title = "شستی لحظه‌ای بدون خودنگهدار (حالت Jogging)",
            level = "مقدماتی",
            category = c1,
            durationMinutes = 7,
            description = "کاربرد حالت ضربه‌ای (اینچینگ) برای تنظیم مکانیکی دستگاه‌های چاپ و بسته‌بندی.",
            objectiveText = "راه‌اندازی کنتاکتور تنها در زمان نگه داشتن شستی Jog.",
            initialProject = CircuitProject(
                id = "lesson_13",
                title = "آزمایش ۱۳: فرمان ضربه‌ای Jog",
                description = "کنترل لحظه‌ای بدون خودنگهدار",
                components = listOf(
                    phase(y = 60f),
                    mcb(id = "qf1", y = 160f),
                    startBtn(id = "sb_jog", y = 270f, label = "شستی JOG"),
                    coil(id = "km1", y = 390f, tag = "KM1"),
                    lampGreen(id = "hl1", x = 260f, y = 390f, label = "نشانگر JOG"),
                    neutral(y = 520f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "qf1", "IN"),
                    w(2, "qf1", "OUT", "sb_jog", "13"),
                    w(3, "sb_jog", "14", "km1", "A1"),
                    w(4, "sb_jog", "14", "hl1", "X1"),
                    w(5, "km1", "A2", "n1", "N"),
                    w(6, "hl1", "X2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "کنتاکتور فقط هنگام فشرده بودن شستی JOG فعال است."
        ),
        AcademyLesson(
            id = 14,
            title = "نشانگر آماده به کار (Standby Lamp) قبل از استارت",
            level = "متوسط",
            category = c1,
            durationMinutes = 8,
            description = "طراحی چراغ زرد جهت اطلاع‌رسانی وجود برق در مدار فرمان پیش از روشن شدن موتور.",
            objectiveText = "اتصال چراغ زرد به خروجی کلید مینیاتوری و تیغه بسته کنتاکتور.",
            initialProject = CircuitProject(
                id = "lesson_14",
                title = "آزمایش ۱۴: نشانگر آماده به کار",
                description = "چراغ Standby تابلو",
                components = listOf(
                    phase(x = 160f, y = 50f),
                    mcb(id = "qf1", x = 160f, y = 140f),
                    startBtn(id = "sb1", x = 80f, y = 260f, label = "استارت"),
                    coil(id = "km1", x = 80f, y = 390f, tag = "KM1"),
                    auxNc(id = "km1_nc", x = 260f, y = 260f, tag = "KM1"),
                    lampYellow(id = "hl3", x = 260f, y = 390f, label = "آماده به کار"),
                    neutral(x = 160f, y = 520f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "qf1", "IN"),
                    w(2, "qf1", "OUT", "sb1", "13"),
                    w(3, "sb1", "14", "km1", "A1"),
                    w(4, "km1", "A2", "n1", "N"),
                    w(5, "qf1", "OUT", "km1_nc", "21"),
                    w(6, "km1_nc", "22", "hl3", "X1"),
                    w(7, "hl3", "X2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "وقتی فیوز وصل و موتور خاموش است، چراغ زرد باید روشن باشد."
        ),

        // ==================== فصل ۲: حفاظت و بی‌متال (۱۵ تا ۲۸) ====================
        AcademyLesson(
            id = 15,
            title = "حفاظت اتصال کوتاه با فیوز ذوب‌شونده (Fuse)",
            level = "مقدماتی",
            category = c2,
            durationMinutes = 6,
            description = "آشنایی با کاربرد فیوز کاردی یا شیشه‌ای در حفاظت خط فرمان.",
            objectiveText = "تست قطع تغذیه مدار با باز کردن فیوز FU1 در حین کار.",
            initialProject = CircuitProject(
                id = "lesson_15",
                title = "آزمایش ۱۵: حفاظت فیوز خط",
                description = "نقش فیوز در مدار فرمان",
                components = listOf(
                    phase(y = 60f),
                    fuse(id = "fu1", y = 160f, label = "فیوز FU1"),
                    selector(id = "sa1", y = 270f),
                    coil(id = "km1", y = 390f, tag = "KM1"),
                    neutral(y = 510f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "fu1", "IN"),
                    w(2, "fu1", "OUT", "sa1", "IN"),
                    w(3, "sa1", "OUT", "km1", "A1"),
                    w(4, "km1", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "باز کردن فیوز باید بلافاصله مدار را بی‌برق کند."
        ),
        AcademyLesson(
            id = 16,
            title = "ایمنی شستی قارچی اضطراری (Emergency Stop)",
            level = "مقدماتی",
            category = c2,
            durationMinutes = 7,
            description = "محل صحیح نصب شستی قارچی E-Stop مطابق استاندارد ISO 13850.",
            objectiveText = "قطع کل مدار با یک ضربه به E-Stop و نیاز به ریست دستی.",
            initialProject = CircuitProject(
                id = "lesson_16",
                title = "آزمایش ۱۶: شستی اضطراری",
                description = "قطع ایمن کل خط فرمان",
                components = listOf(
                    phase(y = 60f),
                    eStop(id = "sb0", y = 160f),
                    selector(id = "sa1", y = 270f),
                    coil(id = "km1", y = 390f, tag = "KM1"),
                    lampRed(id = "hl2", x = 260f, y = 390f, label = "تغذیه سالم"),
                    neutral(y = 510f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sb0", "1"),
                    w(2, "sb0", "2", "sa1", "IN"),
                    w(3, "sa1", "OUT", "km1", "A1"),
                    w(4, "sb0", "2", "hl2", "X1"),
                    w(5, "km1", "A2", "n1", "N"),
                    w(6, "hl2", "X2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "با زدن E-Stop باید هم بوبین و هم چراغ تغذیه خاموش شوند."
        ),
        AcademyLesson(
            id = 17,
            title = "مدار آلارم صوتی هنگام تریپ بی‌متال",
            level = "متوسط",
            category = c2,
            durationMinutes = 9,
            description = "اعلان خطر فوری به اپراتور هنگام اضافه بار حرارتی موتور.",
            objectiveText = "تغذیه بوق هشدار و چراغ قرمز هنگام قطع مسیر عادی فرمان.",
            initialProject = CircuitProject(
                id = "lesson_17",
                title = "آزمایش ۱۷: آلارم خطای بی‌متال",
                description = "اعلان صوتی و نوری اضافه بار",
                components = listOf(
                    phase(x = 160f, y = 50f),
                    mcb(id = "qf1", x = 160f, y = 140f),
                    overload(id = "fr1", x = 80f, y = 250f),
                    coil(id = "km1", x = 80f, y = 390f, tag = "KM1"),
                    auxNc(id = "km1_nc", x = 260f, y = 250f, tag = "KM1", label = "کنترل خطا"),
                    buzzer(id = "ha1", x = 260f, y = 390f, label = "بوق تریپ"),
                    neutral(x = 160f, y = 520f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "qf1", "IN"),
                    w(2, "qf1", "OUT", "fr1", "95"),
                    w(3, "fr1", "96", "km1", "A1"),
                    w(4, "km1", "A2", "n1", "N"),
                    w(5, "qf1", "OUT", "km1_nc", "21"),
                    w(6, "km1_nc", "22", "ha1", "X1"),
                    w(7, "ha1", "X2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "با تریپ بی‌متال، KM1 قطع شده و بوق هشدار فعال می‌گردد."
        ),
        AcademyLesson(
            id = 18,
            title = "حفاظت دوگانه فیوز و کلید مینیاتوری (Back-up Protection)",
            level = "متوسط",
            category = c2,
            durationMinutes = 8,
            description = "ترکیب حفاظت حرارتی-مغناطیسی MCB با فیوز سریع ذوب‌شونده در مدارات حساس.",
            objectiveText = "بستن سری FU1 و QF1 پیش از مدار فرمان و تست ایزولاسیون.",
            initialProject = CircuitProject(
                id = "lesson_18",
                title = "آزمایش ۱۸: حفاظت سری دوگانه",
                description = "هماهنگی فیوز و مینیاتوری",
                components = listOf(
                    phase(y = 50f),
                    fuse(id = "fu1", y = 140f),
                    mcb(id = "qf1", y = 240f),
                    selector(id = "sa1", y = 340f),
                    lampGreen(id = "hl1", x = 120f, y = 440f),
                    neutral(y = 550f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "fu1", "IN"),
                    w(2, "fu1", "OUT", "qf1", "IN"),
                    w(3, "qf1", "OUT", "sa1", "IN"),
                    w(4, "sa1", "OUT", "hl1", "X1"),
                    w(5, "hl1", "X2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "تنها زمانی بار تغذیه می‌شود که هر دو عنصر حفاظتی وصل باشند."
        ),
        AcademyLesson(
            id = 19,
            title = "مدار قطع اضطراری دوقلو (دو ایستگاه E-Stop)",
            level = "متوسط",
            category = c2,
            durationMinutes = 8,
            description = "نصب دو شستی قارچی اضطراری در ابتدا و انتهای خط نوار نقاله به‌صورت سری.",
            objectiveText = "سری کردن شستی‌های S0_1 و S0_2 و بررسی قطع کامل فرمان.",
            initialProject = CircuitProject(
                id = "lesson_19",
                title = "آزمایش ۱۹: اضطراری دوقلو",
                description = "ایمنی خط تولید طویل",
                components = listOf(
                    phase(y = 50f),
                    eStop(id = "s0_1", y = 140f, label = "اضطراری ۱"),
                    eStop(id = "s0_2", y = 240f, label = "اضطراری ۲"),
                    selector(id = "sa1", y = 340f),
                    coil(id = "km1", y = 450f, tag = "KM1"),
                    neutral(y = 560f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "s0_1", "1"),
                    w(2, "s0_1", "2", "s0_2", "1"),
                    w(3, "s0_2", "2", "sa1", "IN"),
                    w(4, "sa1", "OUT", "km1", "A1"),
                    w(5, "km1", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "فشردن هرکدام از دو E-Stop باید مدار را قطع کند."
        ),
        AcademyLesson(
            id = 20,
            title = "اینترلاک حفاظتی درب تابلو با میکروسوئیچ",
            level = "متوسط",
            category = c2,
            durationMinutes = 9,
            description = "قطع خودکار مدار فرمان در صورت باز شدن درب تابلو برق جهت ایمنی تکنسین.",
            objectiveText = "قرار دادن میکروسوئیچ NC درب تابلو در ابتدای خط فرمان.",
            initialProject = CircuitProject(
                id = "lesson_20",
                title = "آزمایش ۲۰: سوئیچ ایمنی درب",
                description = "ایمنی پرسنل تعمیر و نگهداری",
                components = listOf(
                    phase(y = 50f),
                    mcb(id = "qf1", y = 140f),
                    LessonCircuitBuilder.limitNc(id = "sq_door", y = 240f, label = "سوئیچ درب SQ"),
                    startBtn(id = "sb1", y = 340f),
                    coil(id = "km1", y = 450f, tag = "KM1"),
                    neutral(y = 560f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "qf1", "IN"),
                    w(2, "qf1", "OUT", "sq_door", "IN"),
                    w(3, "sq_door", "OUT", "sb1", "13"),
                    w(4, "sb1", "14", "km1", "A1"),
                    w(5, "km1", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "با باز شدن میکروسوئیچ درب، بوبین دیگر اجازه استارت ندارد."
        ),
        AcademyLesson(
            id = 21,
            title = "حفاظت خطای دو موتور با بی‌متال مشترک و مجزا",
            level = "متوسط",
            category = c2,
            durationMinutes = 10,
            description = "سری کردن دو تیغه ۹۵-۹۶ برای توقف همزمان خط در صورت اضافه بار هریک از دو موتور.",
            objectiveText = "اتصال سری FR1 و FR2 سر راه کنتاکتورهای همکار.",
            initialProject = CircuitProject(
                id = "lesson_21",
                title = "آزمایش ۲۱: حفاظت جفت موتور",
                description = "قطع خط همزمان در اضافه بار",
                components = listOf(
                    phase(x = 160f, y = 50f),
                    overload(id = "fr1", x = 160f, y = 140f, label = "بی‌متال M1"),
                    overload(id = "fr2", x = 160f, y = 240f, label = "بی‌متال M2"),
                    selector(id = "sa1", x = 160f, y = 340f),
                    coil(id = "km1", x = 80f, y = 460f, tag = "K1"),
                    coil(id = "km2", x = 240f, y = 460f, tag = "K2"),
                    neutral(x = 160f, y = 570f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "fr1", "95"),
                    w(2, "fr1", "96", "fr2", "95"),
                    w(3, "fr2", "96", "sa1", "IN"),
                    w(4, "sa1", "OUT", "km1", "A1"),
                    w(5, "sa1", "OUT", "km2", "A1"),
                    w(6, "km1", "A2", "n1", "N"),
                    w(7, "km2", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "تریپ هرکدام از دو بی‌متال باید هر دو کنتاکتور را متوقف کند."
        ),
        AcademyLesson(
            id = 22,
            title = "مدار بازگشت خودکار خطا پس از قطع اضطراری (Anti-Auto-Restart)",
            level = "پیشرفته",
            category = c2,
            durationMinutes = 11,
            description = "جلوگیری از روشن شدن ناگهانی دستگاه پس از آزاد کردن قارچی اضطراری.",
            objectiveText = "استفاده از خودنگهدار شستی‌دار تا پس از ریست E-Stop نیاز به استارت مجدد باشد.",
            initialProject = CircuitProject(
                id = "lesson_22",
                title = "آزمایش ۲۲: جلوگیری از استارت ناخواسته",
                description = "ایمنی ریست دستی (Zero-Voltage Release)",
                components = listOf(
                    phase(x = 140f, y = 50f),
                    eStop(id = "s0", x = 140f, y = 140f),
                    startBtn(id = "sb2", x = 80f, y = 260f, label = "استارت SB2"),
                    auxNo(id = "km1_no", x = 230f, y = 260f, tag = "KM1"),
                    coil(id = "km1", x = 140f, y = 390f, tag = "KM1"),
                    neutral(x = 140f, y = 510f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "s0", "1"),
                    w(2, "s0", "2", "sb2", "13"),
                    w(3, "s0", "2", "km1_no", "13"),
                    w(4, "sb2", "14", "km1", "A1"),
                    w(5, "km1_no", "14", "km1", "A1"),
                    w(6, "km1", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "بعد از بازگرداندن S0، موتور تا فشردن مجدد SB2 نباید روشن شود."
        ),
        AcademyLesson(
            id = 23,
            title = "چراغ تست سلامت فیوز (Fuse Blown Indicator)",
            level = "متوسط",
            category = c2,
            durationMinutes = 8,
            description = "نحوه تشخیص سوختن فیوز فرمان روی درب تابلو با چراغ آلارم.",
            objectiveText = "نصب چراغ سیگنال جهت نمایش وضعیت قطع بودن مدار حفاظتی.",
            initialProject = CircuitProject(
                id = "lesson_23",
                title = "آزمایش ۲۳: نشانگر خرابی فیوز",
                description = "عیب‌یابی سریع فیوز سوخته",
                components = listOf(
                    phase(x = 160f, y = 50f),
                    fuse(id = "fu1", x = 80f, y = 160f),
                    lampGreen(id = "hl1", x = 80f, y = 300f, label = "فیوز سالم"),
                    lampRed(id = "hl2", x = 240f, y = 300f, label = "تغذیه ورودی سالم"),
                    neutral(x = 160f, y = 440f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "fu1", "IN"),
                    w(2, "fu1", "OUT", "hl1", "X1"),
                    w(3, "hl1", "X2", "n1", "N"),
                    w(4, "l1", "L", "hl2", "X1"),
                    w(5, "hl2", "X2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "با قطع فیوز FU1 چراغ سبز خاموش می‌شود."
        ),
        AcademyLesson(
            id = 24,
            title = "جداکننده تغذیه فرمان از مدار قدرت (Control Isolation)",
            level = "متوسط",
            category = c2,
            durationMinutes = 9,
            description = "تعبیه MCB مستقل فرمان جهت تست بدون برق‌دار شدن الکتروموتور قدرت.",
            objectiveText = "راه‌اندازی بوبین KM1 بدون وصل کردن کلید تغذیه اصلی قدرت.",
            initialProject = CircuitProject(
                id = "lesson_24",
                title = "آزمایش ۲۴: ایزولاسیون فرمان و قدرت",
                description = "تست سرد تابلو برق (Cold Test)",
                components = listOf(
                    phase(x = 120f, y = 50f, label = "فاز فرمان"),
                    mcb(id = "qf_ctrl", x = 120f, y = 150f, label = "MCB فرمان"),
                    selector(id = "sa1", x = 120f, y = 260f),
                    coil(id = "km1", x = 120f, y = 380f, tag = "KM1"),
                    neutral(x = 120f, y = 500f),
                    phase(id = "l_pwr", x = 320f, y = 50f, label = "فاز قدرت"),
                    mcb(id = "qf_pwr", x = 320f, y = 150f, label = "MCB قدرت", closed = false),
                    LessonCircuitBuilder.mainContacts(id = "km1_p", x = 320f, y = 270f, tag = "KM1"),
                    LessonCircuitBuilder.motor3P(id = "m1", x = 320f, y = 420f, tag = "KM1")
                ),
                wires = listOf(
                    w(1, "l1", "L", "qf_ctrl", "IN"),
                    w(2, "qf_ctrl", "OUT", "sa1", "IN"),
                    w(3, "sa1", "OUT", "km1", "A1"),
                    w(4, "km1", "A2", "n1", "N"),
                    w(5, "l_pwr", "L", "qf_pwr", "IN"),
                    w(6, "qf_pwr", "OUT", "km1_p", "L1"),
                    w(7, "km1_p", "T1", "m1", "U")
                )
            ),
            isVipOnly = true,
            validationHint = "در حالت تست سرد، بوبین عمل می‌کند اما موتور تا وصل QF قدرت روشن نمی‌شود."
        ),
        AcademyLesson(
            id = 25,
            title = "مدار آلارم چندگانه (نوری + صوتی با کلید قطع بوق)",
            level = "پیشرفته",
            category = c2,
            durationMinutes = 10,
            description = "امکان خاموش کردن بوق مزاحم توسط اپراتور در حالی که چراغ خطا همچنان روشن بماند.",
            objectiveText = "افزودن کلید قطع آژیر روی شاخه موازی چراغ خطا.",
            initialProject = CircuitProject(
                id = "lesson_25",
                title = "آزمایش ۲۵: سایلنس آژیر (Alarm Mute)",
                description = "تفکیک آژیر صوتی و چراغ خطا",
                components = listOf(
                    phase(x = 180f, y = 50f),
                    selector(id = "sa_fault", x = 180f, y = 150f, label = "شبیه‌ساز خطا"),
                    lampRed(id = "hl2", x = 90f, y = 320f, label = "چراغ خطا"),
                    selector(id = "sa_mute", x = 270f, y = 240f, label = "کلید بوق", closed = true),
                    buzzer(id = "ha1", x = 270f, y = 360f, label = "بوق خطا"),
                    neutral(x = 180f, y = 490f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sa_fault", "IN"),
                    w(2, "sa_fault", "OUT", "hl2", "X1"),
                    w(3, "sa_fault", "OUT", "sa_mute", "IN"),
                    w(4, "sa_mute", "OUT", "ha1", "X1"),
                    w(5, "hl2", "X2", "n1", "N"),
                    w(6, "ha1", "X2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "با باز کردن کلید بوق، چراغ خطا همچنان روشن می‌ماند."
        ),
        AcademyLesson(
            id = 26,
            title = "حفاظت اینترلاک دمایی ترانسفورماتور و فن خنک‌کننده",
            level = "متوسط",
            category = c2,
            durationMinutes = 9,
            description = "روشن شدن فن خنک‌کننده تابلو هنگام افزایش دما و قطع بار در دمای بحرانی.",
            objectiveText = "مدیریت دو مرحله هشدار و تریپ در تابلوهای قدرت.",
            initialProject = CircuitProject(
                id = "lesson_26",
                title = "آزمایش ۲۶: ترموستات تابلو",
                description = "کنترل فن و قطع اضطراری دما",
                components = listOf(
                    phase(x = 160f, y = 50f),
                    selector(id = "sa_temp1", x = 80f, y = 170f, label = "سنسور ۶۰°C"),
                    motor1P(id = "fan", x = 80f, y = 320f, label = "فن تابلو"),
                    overload(id = "fr_temp2", x = 250f, y = 170f, label = "قطع ۹۰°C"),
                    coil(id = "km1", x = 250f, y = 320f, tag = "KM1", label = "کنتاکتور بار"),
                    neutral(x = 160f, y = 470f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sa_temp1", "IN"),
                    w(2, "sa_temp1", "OUT", "fan", "L"),
                    w(3, "fan", "N", "n1", "N"),
                    w(4, "l1", "L", "fr_temp2", "95"),
                    w(5, "fr_temp2", "96", "km1", "A1"),
                    w(6, "km1", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "در مرحله ۶۰ درجه فن روشن و در ۹۰ درجه کنتاکتور قطع شود."
        ),
        AcademyLesson(
            id = 27,
            title = "ایمنی دکمه‌های توقف بدون نیاز به کلید اضطراری",
            level = "مقدماتی",
            category = c2,
            durationMinutes = 6,
            description = "بررسی تفاوت عملکرد شستی لحظه‌ای NC با شستی قارچی قفل‌شونده E-Stop.",
            objectiveText = "مقایسه بازگشت خودکار SB1 در برابر قفل‌شدن S0.",
            initialProject = CircuitProject(
                id = "lesson_27",
                title = "آزمایش ۲۷: مقایسه Stop و E-Stop",
                description = "رفتار لحظه‌ای در برابر قفل مکانیکی",
                components = listOf(
                    phase(x = 160f, y = 50f),
                    eStop(id = "s0", x = 160f, y = 150f),
                    stopBtn(id = "sb1", x = 160f, y = 260f),
                    lampGreen(id = "hl1", x = 160f, y = 370f),
                    neutral(x = 160f, y = 480f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "s0", "1"),
                    w(2, "s0", "2", "sb1", "21"),
                    w(3, "sb1", "22", "hl1", "X1"),
                    w(4, "hl1", "X2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "شستی قارچی پس از لمس قفل می‌ماند تا دوباره لمس شود."
        ),
        AcademyLesson(
            id = 28,
            title = "مدار تست لامپ‌ها (Lamp Test) روی درب تابلو",
            level = "پیشرفته",
            category = c2,
            durationMinutes = 10,
            description = "طراحی کلید آزمایش برای بررسی سالم بودن همزمان تمامی چراغ‌های سیگنال تابلو.",
            objectiveText = "روشن کردن همزمان ۳ چراغ سبز، زرد و قرمز با یک شستی Lamp Test.",
            initialProject = CircuitProject(
                id = "lesson_28",
                title = "آزمایش ۲۸: تست همزمان چراغ‌ها",
                description = "استاندارد تابلوهای صنعتی (Lamp Test)",
                components = listOf(
                    phase(x = 180f, y = 50f),
                    startBtn(id = "sb_test", x = 180f, y = 150f, label = "تست چراغ"),
                    lampGreen(id = "hl1", x = 60f, y = 310f, label = "سبز"),
                    lampYellow(id = "hl2", x = 180f, y = 310f, label = "زرد"),
                    lampRed(id = "hl3", x = 300f, y = 310f, label = "قرمز"),
                    neutral(x = 180f, y = 450f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sb_test", "13"),
                    w(2, "sb_test", "14", "hl1", "X1"),
                    w(3, "sb_test", "14", "hl2", "X1"),
                    w(4, "sb_test", "14", "hl3", "X1"),
                    w(5, "hl1", "X2", "n1", "N"),
                    w(6, "hl2", "X2", "n1", "N"),
                    w(7, "hl3", "X2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "با فشردن شستی تست، هر سه چراغ باید همزمان روشن شوند."
        )
    )
}
