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
import com.example.model.LessonCircuitBuilder.tofCoil
import com.example.model.LessonCircuitBuilder.tonCoil
import com.example.model.LessonCircuitBuilder.w

internal object AcademyChapter7And8 {
    private val c7 = AcademyChapters.ch7.title
    private val c8 = AcademyChapters.ch8.title

    val lessons: List<AcademyLesson> = listOf(
        // ==================== فصل ۷: صنایع، پمپ و جرثقیل (۸۱ تا ۹۳) ====================
        AcademyLesson(
            id = 81,
            title = "بوستر پمپ آبرسانی با پمپ اصلی و رزرو (Lead-Lag Pump)",
            level = "پیشرفته",
            category = c7,
            durationMinutes = 14,
            description = "اگر پمپ اول دچار تریپ بی‌متال شود، پمپ رزرو به‌صورت خودکار وارد مدار آبرسانی می‌شود.",
            objectiveText = "سوییچ خودکار به پمپ دوم در صورت خطا یا خاموشی پمپ اول.",
            initialProject = CircuitProject(
                id = "lesson_81",
                title = "آزمایش ۸۱: پمپ اصلی و رزرو",
                description = "پشتیبانی خودکار در ایستگاه پمپاژ",
                components = listOf(
                    phase(x = 170f, y = 40f),
                    overload(id = "fr1", x = 70f, y = 140f, label = "بی‌متال پمپ ۱"),
                    coil(id = "km1", x = 70f, y = 300f, tag = "K1", label = "پمپ ۱"),
                    auxNc(id = "km1_nc", x = 270f, y = 140f, tag = "K1"),
                    coil(id = "km2", x = 270f, y = 300f, tag = "K2", label = "پمپ رزرو ۲"),
                    lampYellow(id = "hl_bak", x = 400f, y = 300f, label = "فعال شدن رزرو"),
                    neutral(x = 180f, y = 440f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "fr1", "95"),
                    w(2, "fr1", "96", "km1", "A1"),
                    w(3, "l1", "L", "km1_nc", "21"),
                    w(4, "km1_nc", "22", "km2", "A1"),
                    w(5, "km1_nc", "22", "hl_bak", "X1"),
                    w(6, "km1", "A2", "n1", "N"),
                    w(7, "km2", "A2", "n1", "N"),
                    w(8, "hl_bak", "X2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "با تحریک بی‌متال پمپ ۱، پمپ رزرو ۲ بلافاصله روشن می‌شود."
        ),
        AcademyLesson(
            id = 82,
            title = "جرثقیل سقفی: کنترل بالا/پایین با حفاظت اضافه وزن",
            level = "پیشرفته",
            category = c7,
            durationMinutes = 14,
            description = "در بالابر کارگاهی هنگام بار بیش از حد (Overload)، حرکت رو به بالا قطع اما پایین آزاد است.",
            objectiveText = "قرار دادن سنسور وزن تنها سر راه کنتاکتور بالا (Hoist Up).",
            initialProject = CircuitProject(
                id = "lesson_82",
                title = "آزمایش ۸۲: بالابر با قفل اضافه بار",
                description = "قطع بالابری در اضافه‌وزن و آزادی فرود",
                components = listOf(
                    phase(x = 160f, y = 40f),
                    eStop(id = "s0", x = 160f, y = 120f, label = "توقف کل"),
                    overload(id = "fr_load", x = 70f, y = 220f, label = "سنسور اضافه‌وزن"),
                    startBtn(id = "sb_up", x = 70f, y = 320f, label = "شستی بالا"),
                    coil(id = "km_up", x = 70f, y = 430f, tag = "KM1", label = "موتور بالا"),
                    startBtn(id = "sb_dn", x = 250f, y = 320f, label = "شستی پایین"),
                    coil(id = "km_dn", x = 250f, y = 430f, tag = "KM2", label = "موتور پایین"),
                    neutral(x = 160f, y = 550f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "s0", "1"),
                    w(2, "s0", "2", "fr_load", "95"),
                    w(3, "fr_load", "96", "sb_up", "13"),
                    w(4, "sb_up", "14", "km_up", "A1"),
                    w(5, "s0", "2", "sb_dn", "13"),
                    w(6, "sb_dn", "14", "km_dn", "A1"),
                    w(7, "km_up", "A2", "n1", "N"),
                    w(8, "km_dn", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "در زمان اضافه‌وزن بالا رفتن غیرمجاز و پایین آوردن بار آزاد است."
        ),
        AcademyLesson(
            id = 83,
            title = "نوار نقاله دو بخش با ایمنی خطای نوار دوم",
            level = "پیشرفته",
            category = c7,
            durationMinutes = 12,
            description = "برای جلوگیری از انباشت مواد، اگر نوار خروجی تریپ بدهد نوار تغذیه نیز فوراً قطع می‌شود.",
            objectiveText = "استفاده از تیغه NO کنتاکتور نوار خروجی به‌عنوان شرط کار نوار تغذیه.",
            initialProject = CircuitProject(
                id = "lesson_83",
                title = "آزمایش ۸۳: قفل ایمنی دو نوار نقاله",
                description = "جلوگیری از سرریز مواد روی خط",
                components = listOf(
                    phase(x = 180f, y = 40f),
                    overload(id = "fr2", x = 270f, y = 140f, label = "بی‌متال نوار ۲"),
                    selector(id = "sa2", x = 270f, y = 240f, label = "کلید نوار ۲"),
                    coil(id = "km2", x = 270f, y = 360f, tag = "K2", label = "نوار خروجی"),
                    auxNo(id = "km2_no", x = 70f, y = 140f, tag = "K2"),
                    selector(id = "sa1", x = 70f, y = 240f, label = "کلید نوار ۱"),
                    coil(id = "km1", x = 70f, y = 360f, tag = "K1", label = "نوار تغذیه"),
                    neutral(x = 180f, y = 480f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "fr2", "95"),
                    w(2, "fr2", "96", "sa2", "IN"),
                    w(3, "sa2", "OUT", "km2", "A1"),
                    w(4, "l1", "L", "km2_no", "13"),
                    w(5, "km2_no", "14", "sa1", "IN"),
                    w(6, "sa1", "OUT", "km1", "A1"),
                    w(7, "km1", "A2", "n1", "N"),
                    w(8, "km2", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "با تریپ بی‌متال نوار ۲، نوار ۱ نیز متوقف می‌شود."
        ),
        AcademyLesson(
            id = 84,
            title = "کمپرسور باد کارگاه با کلید فشار (Pressure Switch)",
            level = "متوسط",
            category = c7,
            durationMinutes = 9,
            description = "کنترل فشار مخزن باد بین ۶ تا ۸ بار با پرشرسوئیچ و شیر برقی تخلیه اولیه.",
            objectiveText = "قطع و وصل خودکار موتور کمپرسور بر اساس وضعیت پرشرسوئیچ.",
            initialProject = CircuitProject(
                id = "lesson_84",
                title = "آزمایش ۸۴: کنترل فشار کمپرسور",
                description = "فرمان پرشرسوئیچ مخزن هوا",
                components = listOf(
                    phase(x = 140f, y = 40f),
                    mcb(id = "qf1", x = 140f, y = 130f),
                    overload(id = "fr1", x = 140f, y = 220f),
                    limitNc(id = "ps1", x = 140f, y = 320f, label = "پرشرسوئیچ ۸bar"),
                    coil(id = "km1", x = 140f, y = 430f, tag = "KM1", label = "موتور کمپرسور"),
                    neutral(x = 140f, y = 540f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "qf1", "IN"),
                    w(2, "qf1", "OUT", "fr1", "95"),
                    w(3, "fr1", "96", "ps1", "IN"),
                    w(4, "ps1", "OUT", "km1", "A1"),
                    w(5, "km1", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "با رسیدن فشار به ۸ بار و باز شدن پرشرسوئیچ، کمپرسور خاموش می‌شود."
        ),
        AcademyLesson(
            id = 85,
            title = "تهویه سوله و مکنده غبار (همگام با روشن بودن ماشین)",
            level = "متوسط",
            category = c7,
            durationMinutes = 10,
            description = "فن مکنده بلافاصله با دستگاه CNC روشن شده و با تاخیر ۵ ثانیه‌ای بعد از قطع آن خاموش شود.",
            objectiveText = "استفاده از تایمر TOF برای ادامه مکش گرد و غبار پس از توقف دستگاه.",
            initialProject = CircuitProject(
                id = "lesson_85",
                title = "آزمایش ۸۵: غبارگیر با تایمر تاخیر قطع",
                description = "پاکسازی کامل کانال مکش پس از کار",
                components = listOf(
                    phase(x = 170f, y = 40f),
                    selector(id = "sa_cnc", x = 60f, y = 150f, label = "دستگاه CNC"),
                    coil(id = "km_cnc", x = 60f, y = 300f, tag = "K1", label = "اسپیندل"),
                    tofCoil(id = "kt1", x = 190f, y = 300f, tag = "KT1", delay = 5f),
                    timerNo(id = "kt1_no", x = 320f, y = 150f, tag = "KT1"),
                    coil(id = "km_fan", x = 320f, y = 300f, tag = "K2", label = "مکنده غبار"),
                    neutral(x = 180f, y = 440f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sa_cnc", "IN"),
                    w(2, "sa_cnc", "OUT", "km_cnc", "A1"),
                    w(3, "sa_cnc", "OUT", "kt1", "A1"),
                    w(4, "l1", "L", "kt1_no", "13"),
                    w(5, "kt1_no", "14", "km_fan", "A1"),
                    w(6, "km_cnc", "A2", "n1", "N"),
                    w(7, "kt1", "A2", "n1", "N"),
                    w(8, "km_fan", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "پس از خاموش شدن اسپیندل، مکنده ۵ ثانیه به کار ادامه می‌دهد."
        ),
        AcademyLesson(
            id = 86,
            title = "مدار دیگ بخار: اینترلاک پمپ تغذیه، دمنده و مشعل",
            level = "فوق‌پیشرفته",
            category = c7,
            durationMinutes = 15,
            description = "مشعل تا زمانی که فن دمنده هوا (پیش‌دمش) به مدت ۵ ثانیه کار نکرده اجازه روشن شدن ندارد.",
            objectiveText = "ساخت توالی Pre-Purge ایمنی پیش از جرقه‌زنی مشعل.",
            initialProject = CircuitProject(
                id = "lesson_86",
                title = "آزمایش ۸۶: ایمنی مشعل دیگ بخار",
                description = "پیش‌دمش ۵ ثانیه‌ای قبل از احتراق",
                components = listOf(
                    phase(x = 190f, y = 40f),
                    limitNc(id = "sq_water", x = 50f, y = 140f, label = "حفاظت کم‌آبی"),
                    coil(id = "km_blow", x = 50f, y = 300f, tag = "K1", label = "فن دمنده"),
                    tonCoil(id = "kt_purge", x = 190f, y = 300f, tag = "KT1", delay = 5f, label = "زمان پیش‌دمش"),
                    timerNo(id = "kt_no", x = 330f, y = 140f, tag = "KT1"),
                    coil(id = "km_burn", x = 330f, y = 300f, tag = "K2", label = "شیر مشعل"),
                    neutral(x = 190f, y = 440f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sq_water", "IN"),
                    w(2, "sq_water", "OUT", "km_blow", "A1"),
                    w(3, "sq_water", "OUT", "kt_purge", "A1"),
                    w(4, "l1", "L", "kt_no", "13"),
                    w(5, "kt_no", "14", "km_burn", "A1"),
                    w(6, "km_blow", "A2", "n1", "N"),
                    w(7, "kt_purge", "A2", "n1", "N"),
                    w(8, "km_burn", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "اگر کم‌آبی رخ دهد هر دو خاموش می‌شوند؛ و در حالت سالم مشعل بعد از ۵ ثانیه روشن می‌شود."
        ),
        AcademyLesson(
            id = 87,
            title = "آسانسور کارگاهی دو توقفه (طبقه همکف و اول)",
            level = "فوق‌پیشرفته",
            category = c7,
            durationMinutes = 15,
            description = "فراخوانی کابین بین طبقه همکف و طبقه اول با ایمنی بسته بودن درب و میکروسوئیچ توقف.",
            objectiveText = "ترکیب اینترلاک درب، شستی فراخوان و توقف خودکار در هر طبقه.",
            initialProject = CircuitProject(
                id = "lesson_87",
                title = "آزمایش ۸۷: بالابر دو طبقه",
                description = "فرمان بالا/پایین با شرط درب بسته",
                components = listOf(
                    phase(x = 160f, y = 40f),
                    limitNo(id = "sq_door", x = 160f, y = 120f, label = "سوئیچ درب بسته"),
                    startBtn(id = "sb_f1", x = 70f, y = 220f, label = "طبقه ۱"),
                    startBtn(id = "sb_g", x = 250f, y = 220f, label = "همکف"),
                    limitNc(id = "sq_f1", x = 70f, y = 320f, label = "توقف بالا"),
                    limitNc(id = "sq_g", x = 250f, y = 320f, label = "توقف پایین"),
                    coil(id = "km_up", x = 70f, y = 430f, tag = "KM1", label = "بالا"),
                    coil(id = "km_dn", x = 250f, y = 430f, tag = "KM2", label = "پایین"),
                    neutral(x = 160f, y = 550f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sq_door", "IN"),
                    w(2, "sq_door", "OUT", "sb_f1", "13"),
                    w(3, "sq_door", "OUT", "sb_g", "13"),
                    w(4, "sb_f1", "14", "sq_f1", "IN"),
                    w(5, "sq_f1", "OUT", "km_up", "A1"),
                    w(6, "sb_g", "14", "sq_g", "IN"),
                    w(7, "sq_g", "OUT", "km_dn", "A1"),
                    w(8, "km_up", "A2", "n1", "N"),
                    w(9, "km_dn", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "بدون بسته شدن سوئیچ درب هیچ حرکتی انجام نمی‌شود."
        ),
        AcademyLesson(
            id = 88,
            title = "مدار چیلر و برج خنک‌کن (شرط جریان آب پمپ کندانسور)",
            level = "پیشرفته",
            category = c7,
            durationMinutes = 12,
            description = "کمپرسور چیلر تنها در صورتی روشن می‌شود که فن برج و پمپ آب هر دو در حال کار باشند.",
            objectiveText = "سری کردن تیغه‌های تایید پمپ (K1) و فلو-سوئیچ در مسیر کمپرسور (K2).",
            initialProject = CircuitProject(
                id = "lesson_88",
                title = "آزمایش ۸۸: اینترلاک چیلر و فلو-سوئیچ",
                description = "حفاظت یخ‌زدگی اواپراتور",
                components = listOf(
                    phase(x = 170f, y = 40f),
                    selector(id = "sa_pump", x = 60f, y = 140f, label = "روشن پمپ"),
                    coil(id = "km_pump", x = 60f, y = 300f, tag = "K1", label = "پمپ آب"),
                    auxNo(id = "km_pump_no", x = 260f, y = 140f, tag = "K1"),
                    limitNo(id = "sq_flow", x = 260f, y = 240f, label = "فلوسوئیچ آب"),
                    coil(id = "km_comp", x = 260f, y = 360f, tag = "K2", label = "کمپرسور چیلر"),
                    neutral(x = 170f, y = 490f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sa_pump", "IN"),
                    w(2, "sa_pump", "OUT", "km_pump", "A1"),
                    w(3, "l1", "L", "km_pump_no", "13"),
                    w(4, "km_pump_no", "14", "sq_flow", "IN"),
                    w(5, "sq_flow", "OUT", "km_comp", "A1"),
                    w(6, "km_pump", "A2", "n1", "N"),
                    w(7, "km_comp", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "قطع شدن پمپ یا فلوسوئیچ فوراً کمپرسور K2 را متوقف می‌کند."
        ),
        AcademyLesson(
            id = 89,
            title = "تزریق کلر متناسب با روشن بودن پمپ چاه",
            level = "متوسط",
            category = c7,
            durationMinutes = 8,
            description = "تغذیه پمپ دوزینگ کلرزنی همزمان و پیرو کنتاکتور پمپ اصلی آب.",
            objectiveText = "فعال شدن دوزینگ پمپ تنها هنگام کارکرد پمپ چاه و کلید انتخابگر.",
            initialProject = CircuitProject(
                id = "lesson_89",
                title = "آزمایش ۸۹: سیستم کلرزنی همزمان",
                description = "تزریق مواد پیرو پمپ اصلی",
                components = listOf(
                    phase(x = 160f, y = 40f),
                    selector(id = "sa_well", x = 60f, y = 150f, label = "استارت چاه"),
                    coil(id = "km_well", x = 60f, y = 300f, tag = "K1", label = "پمپ چاه"),
                    auxNo(id = "km_no", x = 250f, y = 150f, tag = "K1"),
                    selector(id = "sa_cl", x = 250f, y = 240f, label = "کلید کلر", closed = true),
                    coil(id = "km_cl", x = 250f, y = 350f, tag = "K2", label = "دوزینگ کلر"),
                    neutral(x = 160f, y = 470f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sa_well", "IN"),
                    w(2, "sa_well", "OUT", "km_well", "A1"),
                    w(3, "l1", "L", "km_no", "13"),
                    w(4, "km_no", "14", "sa_cl", "IN"),
                    w(5, "sa_cl", "OUT", "km_cl", "A1"),
                    w(6, "km_well", "A2", "n1", "N"),
                    w(7, "km_cl", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "تا پمپ چاه K1 روشن نشود دوزینگ کلر فعال نمی‌شود."
        ),
        AcademyLesson(
            id = 90,
            title = "مدار روشنایی معابر و سوله با تایمر نجومی/فتوسل",
            level = "مقدماتی",
            category = c7,
            durationMinutes = 8,
            description = "فرمان کنتاکتور روشنایی محوطه کارخانه با سنسور نور (فتوسل) و کلید دستی تعمیرات.",
            objectiveText = "کنترل بار روشنایی از طریق کنتاکتور و انتخابگر اتومات/دستی.",
            initialProject = CircuitProject(
                id = "lesson_90",
                title = "آزمایش ۹۰: تابلوی روشنایی محوطه",
                description = "فرمان فتوسل + کلید تست روز",
                components = listOf(
                    phase(x = 160f, y = 40f),
                    limitNo(id = "sq_photo", x = 70f, y = 160f, label = "سنسور فتوسل"),
                    selector(id = "sa_man", x = 250f, y = 160f, label = "تست دستی"),
                    coil(id = "km1", x = 160f, y = 300f, tag = "KM1", label = "کنتاکتور نور"),
                    lampYellow(id = "hl_all", x = 310f, y = 300f, label = "پروژکتورها"),
                    neutral(x = 160f, y = 440f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sq_photo", "IN"),
                    w(2, "l1", "L", "sa_man", "IN"),
                    w(3, "sq_photo", "OUT", "km1", "A1"),
                    w(4, "sa_man", "OUT", "km1", "A1"),
                    w(5, "km1", "A1", "hl_all", "X1"),
                    w(6, "km1", "A2", "n1", "N"),
                    w(7, "hl_all", "X2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "با تاریکی (تحریک فتوسل) یا کلید دستی پروژکتورها روشن می‌شوند."
        ),
        AcademyLesson(
            id = 91,
            title = "سوییچ خودکار برق شهر و ژنراتور (ATS مقدماتی)",
            level = "فوق‌پیشرفته",
            category = c7,
            durationMinutes = 16,
            description = "تابلوی چنج‌اور اتوماتیک با تاخیر ۳ ثانیه‌ای وصل ژنراتور و اینترلاک کامل دو منبع.",
            objectiveText = "تضمین عدم اتصال همزمان کنتاکتور شهر (K_GRID) و ژنراتور (K_GEN).",
            initialProject = CircuitProject(
                id = "lesson_91",
                title = "آزمایش ۹۱: تابلوی ATS شهر/ژنراتور",
                description = "اینترلاک دو منبع + تاخیر انتقال",
                components = listOf(
                    phase(x = 180f, y = 40f),
                    selector(id = "sa_grid", x = 60f, y = 140f, label = "برق شهر", closed = true),
                    auxNc(id = "kgen_nc", x = 60f, y = 240f, tag = "KGEN"),
                    coil(id = "k_grid", x = 60f, y = 370f, tag = "KGRID", label = "کنتاکتور شهر"),
                    auxNc(id = "kgrid_nc", x = 250f, y = 140f, tag = "KGRID"),
                    tonCoil(id = "kt_ats", x = 250f, y = 240f, tag = "KT1", delay = 3f),
                    timerNo(id = "kt_no", x = 380f, y = 140f, tag = "KT1"),
                    coil(id = "k_gen", x = 380f, y = 370f, tag = "KGEN", label = "کنتاکتور ژنراتور"),
                    neutral(x = 200f, y = 500f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sa_grid", "IN"),
                    w(2, "sa_grid", "OUT", "kgen_nc", "21"),
                    w(3, "kgen_nc", "22", "k_grid", "A1"),
                    w(4, "l1", "L", "kgrid_nc", "21"),
                    w(5, "kgrid_nc", "22", "kt_ats", "A1"),
                    w(6, "kgrid_nc", "22", "kt_no", "13"),
                    w(7, "kt_no", "14", "k_gen", "A1"),
                    w(8, "k_grid", "A2", "n1", "N"),
                    w(9, "kt_ats", "A2", "n1", "N"),
                    w(10, "k_gen", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "با قطع کلید برق شهر، پس از ۳ ثانیه کنتاکتور ژنراتور وصل می‌شود."
        ),
        AcademyLesson(
            id = 92,
            title = "تغذیه سیستم هیدرولیک: پمپ روغن و شیر برقی بارگیری",
            level = "پیشرفته",
            category = c7,
            durationMinutes = 11,
            description = "موتور هیدرولیک ابتدا بدون بار روشن شده و پس از ۳ ثانیه شیر برقی فشار وارد مدار می‌شود.",
            objectiveText = "کاهش گشتاور استارت هیدرولیک با تاخیر در وصل شیر برقی.",
            initialProject = CircuitProject(
                id = "lesson_92",
                title = "آزمایش ۹۲: استارت بی‌بار هیدرولیک",
                description = "تاخیر فشار پس از استارت پمپ روغن",
                components = listOf(
                    phase(x = 170f, y = 40f),
                    selector(id = "sa_hyd", x = 60f, y = 150f),
                    coil(id = "km_pump", x = 60f, y = 300f, tag = "K1", label = "پمپ هیدرولیک"),
                    tonCoil(id = "kt1", x = 190f, y = 300f, tag = "KT1", delay = 3f),
                    timerNo(id = "kt1_no", x = 320f, y = 150f, tag = "KT1"),
                    coil(id = "km_valve", x = 320f, y = 300f, tag = "K2", label = "شیر بارگیری"),
                    neutral(x = 180f, y = 440f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sa_hyd", "IN"),
                    w(2, "sa_hyd", "OUT", "km_pump", "A1"),
                    w(3, "sa_hyd", "OUT", "kt1", "A1"),
                    w(4, "l1", "L", "kt1_no", "13"),
                    w(5, "kt1_no", "14", "km_valve", "A1"),
                    w(6, "km_pump", "A2", "n1", "N"),
                    w(7, "kt1", "A2", "n1", "N"),
                    w(8, "km_valve", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "شیر فشار ۳ ثانیه پس از شروع چرخش پمپ فعال می‌گردد."
        ),
        AcademyLesson(
            id = 93,
            title = "خطر معکوس شدن فاز یا افت ولتاژ (شبیه‌ساز رله کنترل فاز)",
            level = "فوق‌پیشرفته",
            category = c7,
            durationMinutes = 12,
            description = "نحوه قرارگیری تیغه رله کنترل فاز در سرخط تغذیه فرمان جهت حفاظت کل تابلو.",
            objectiveText = "تست قطع اضطراری تمام موتورها هنگام بروز خطای شبکه تغذیه.",
            initialProject = CircuitProject(
                id = "lesson_93",
                title = "آزمایش ۹۳: حفاظت رله کنترل فاز",
                description = "قطع کل فرمان در عدم تقارن فاز",
                components = listOf(
                    phase(x = 160f, y = 40f),
                    limitNc(id = "phase_rel", x = 160f, y = 140f, label = "رله کنترل فاز"),
                    selector(id = "sa1", x = 80f, y = 260f),
                    coil(id = "km1", x = 80f, y = 390f, tag = "KM1"),
                    lampGreen(id = "hl_ok", x = 250f, y = 390f, label = "فاز سالم"),
                    neutral(x = 160f, y = 510f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "phase_rel", "IN"),
                    w(2, "phase_rel", "OUT", "sa1", "IN"),
                    w(3, "phase_rel", "OUT", "hl_ok", "X1"),
                    w(4, "sa1", "OUT", "km1", "A1"),
                    w(5, "km1", "A2", "n1", "N"),
                    w(6, "hl_ok", "X2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "تحریک رله کنترل فاز باید چراغ سلامت و کنتاکتور را قطع کند."
        ),

        // ==================== فصل ۸: PLC لدر و عیب‌یابی صنعتی (۹۴ تا ۱۰۵) ====================
        AcademyLesson(
            id = 94,
            title = "اتصال ورودی فیزیکی I0.0 و خروجی Q0.0 به شبیه‌ساز PLC",
            level = "پیشرفته",
            category = c8,
            durationMinutes = 12,
            description = "نگاشت شستی روی بوم مدار به بیت ورودی I0.0 و بوبین خروجی به بیت Q0.0 پی‌ال‌سی.",
            objectiveText = "بررسی تگ‌های PLC و هماهنگی دوطرفه با تب شبیه‌ساز لدر PLC.",
            initialProject = CircuitProject(
                id = "lesson_94",
                title = "آزمایش ۹۴: ارتباط بوم و PLC",
                description = "ناهمگامی و اتصال I0.0 / Q0.0",
                components = listOf(
                    dcPlus(x = 100f, y = 50f),
                    startBtn(id = "sb_i0", x = 100f, y = 180f, label = "ورودی I0.0", plcTag = "I0.0"),
                    dcMinus(x = 100f, y = 310f),
                    phase(x = 280f, y = 50f),
                    coil(id = "km_q0", x = 280f, y = 180f, tag = "KM1", label = "خروجی Q0.0", plcTag = "Q0.0"),
                    neutral(x = 280f, y = 310f)
                ),
                wires = listOf(
                    w(1, "dc_p", "+24V", "sb_i0", "13"),
                    w(2, "sb_i0", "14", "dc_m", "0V"),
                    w(3, "l1", "L", "km_q0", "A1"),
                    w(4, "km_q0", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "برچسب‌های PLC در پنل مشخصات قطعه را با جدول I/O تب PLC مقایسه کنید."
        ),
        AcademyLesson(
            id = 95,
            title = "شبیه‌سازی رله ایمنی دوکاناله PLC (استپ I0.0 + استارت I0.1)",
            level = "پیشرفته",
            category = c8,
            durationMinutes = 12,
            description = "سیم‌کشی استاندارد کارت ورودی پی‌ال‌سی با منبع ۲۴VDC برای دو شستی فرمان.",
            objectiveText = "اتصال صحیح شستی NC استپ به I0.0 و NO استارت به I0.1.",
            initialProject = CircuitProject(
                id = "lesson_95",
                title = "آزمایش ۹۵: سیم‌کشی ورودی کارت PLC",
                description = "ورودی‌های I0.0 و I0.1 با تغذیه ۲۴V",
                components = listOf(
                    dcPlus(x = 160f, y = 40f),
                    stopBtn(id = "sb_stop", x = 70f, y = 170f, label = "استپ I0.0", plcTag = "I0.0"),
                    startBtn(id = "sb_start", x = 250f, y = 170f, label = "استارت I0.1", plcTag = "I0.1"),
                    lampGreen(id = "di0", x = 70f, y = 310f, label = "LED ورودی ۰"),
                    lampYellow(id = "di1", x = 250f, y = 310f, label = "LED ورودی ۱"),
                    dcMinus(x = 160f, y = 440f)
                ),
                wires = listOf(
                    w(1, "dc_p", "+24V", "sb_stop", "21"),
                    w(2, "sb_stop", "22", "di0", "X1"),
                    w(3, "di0", "X2", "dc_m", "0V"),
                    w(4, "dc_p", "+24V", "sb_start", "13"),
                    w(5, "sb_start", "14", "di1", "X1"),
                    w(6, "di1", "X2", "dc_m", "0V")
                )
            ),
            isVipOnly = true,
            validationHint = "LED ورودی استپ (NC) در حالت عادی روشن است (منطق Fail-Safe)."
        ),
        AcademyLesson(
            id = 96,
            title = "تحلیل کارت خروجی رله‌ای PLC و حفاظت کنتاکتور",
            level = "پیشرفته",
            category = c8,
            durationMinutes = 13,
            description = "محافظت از رله داخلی کارت خروجی PLC در برابر جریان هجومی بوبین‌های بزرگ.",
            objectiveText = "تغذیه بوبین کنتاکتور از طریق خروجی رله واسط متصل به Q0.0.",
            initialProject = CircuitProject(
                id = "lesson_96",
                title = "آزمایش ۹۶: بافر خروجی PLC",
                description = "رله واسط محافظ کارت Q0.0",
                components = listOf(
                    dcPlus(x = 80f, y = 40f),
                    selector(id = "q0_sim", x = 80f, y = 150f, label = "ترانزیستور Q0.0", closed = false),
                    coil(id = "ka_buf", x = 80f, y = 290f, tag = "KA1", label = "رله واسط ۲۴V", plcTag = "Q0.0"),
                    dcMinus(x = 80f, y = 420f),
                    phase(x = 280f, y = 40f),
                    auxNo(id = "ka_no", x = 280f, y = 150f, tag = "KA1"),
                    coil(id = "km_big", x = 280f, y = 290f, tag = "KM1", label = "کنتاکتور ۱۰۰A"),
                    neutral(x = 280f, y = 420f)
                ),
                wires = listOf(
                    w(1, "dc_p", "+24V", "q0_sim", "IN"),
                    w(2, "q0_sim", "OUT", "ka_buf", "A1"),
                    w(3, "ka_buf", "A2", "dc_m", "0V"),
                    w(4, "l1", "L", "ka_no", "13"),
                    w(5, "ka_no", "14", "km_big", "A1"),
                    w(6, "km_big", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "خروجی ۲۴V مستقیماً رله کوچک KA1 را تحریک و کنتاکتور قدرت را می‌بندد."
        ),
        AcademyLesson(
            id = 97,
            title = "عیب‌یابی خطای ۱: قطع نول مشترک مدار فرمان (Floating Neutral)",
            level = "پیشرفته",
            category = c8,
            durationMinutes = 10,
            description = "وقتی سیم نول اصلی از ترمینال جدا شود، هیچ‌کدام از بوبین‌ها و چراغ‌ها کار نمی‌کنند.",
            objectiveText = "یافتن سیم قطع‌شده نول در مدار زیر و تکمیل آن برای رفع عیب.",
            initialProject = CircuitProject(
                id = "lesson_97",
                title = "آزمایش ۹۷: عیب‌یابی قطع نول",
                description = "پیدا کردن مسیر باز به نول N",
                components = listOf(
                    phase(x = 140f, y = 50f),
                    mcb(id = "qf1", x = 140f, y = 150f),
                    selector(id = "sa1", x = 140f, y = 260f, closed = true),
                    coil(id = "km1", x = 80f, y = 390f, tag = "KM1"),
                    lampGreen(id = "hl1", x = 230f, y = 390f),
                    neutral(x = 140f, y = 520f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "qf1", "IN"),
                    w(2, "qf1", "OUT", "sa1", "IN"),
                    w(3, "sa1", "OUT", "km1", "A1"),
                    w(4, "sa1", "OUT", "hl1", "X1")
                )
            ),
            isVipOnly = true,
            validationHint = "پایه‌های A2 کنتاکتور و X2 چراغ را به نول N متصل کنید تا عیب برطرف شود."
        ),
        AcademyLesson(
            id = 98,
            title = "عیب‌یابی خطای ۲: اتصال کوتاه فاز به نول و حفاظت فیوز",
            level = "متوسط",
            category = c8,
            durationMinutes = 9,
            description = "شناسایی خطای سیم‌کشی اشتباه که باعث اتصال مستقیم فاز و نول می‌شود.",
            objectiveText = "اصلاح سیم‌کشی اشتباه چراغ سیگنال بدون ایجاد اتصال کوتاه.",
            initialProject = CircuitProject(
                id = "lesson_98",
                title = "آزمایش ۹۸: تشخیص اتصال کوتاه",
                description = "ایمن‌سازی خطای سیم‌بندی",
                components = listOf(
                    phase(x = 140f, y = 50f),
                    fuse(id = "fu1", x = 140f, y = 160f),
                    startBtn(id = "sb1", x = 140f, y = 280f),
                    lampRed(id = "hl2", x = 140f, y = 400f),
                    neutral(x = 140f, y = 520f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "fu1", "IN"),
                    w(2, "fu1", "OUT", "sb1", "13"),
                    w(3, "sb1", "14", "hl2", "X1"),
                    w(4, "hl2", "X2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "مطمئن شوید بین فاز و نول حتماً یک بار (چراغ یا بوبین) وجود دارد."
        ),
        AcademyLesson(
            id = 99,
            title = "عیب‌یابی خطای ۳: تگ ناهمسان بوبین و تیغه کمکی",
            level = "متوسط",
            category = c8,
            durationMinutes = 9,
            description = "چرا خودنگهدار کار نمی‌کند؟ بررسی خطای رایج نام‌گذاری اشتباه تگ تیغه کمکی.",
            objectiveText = "اصلاح تگ تیغه کمکی در پنل مشخصات از KM2 به KM1 تا خودنگهدار کار کند.",
            initialProject = CircuitProject(
                id = "lesson_99",
                title = "آزمایش ۹۹: خطای تگ‌گذاری خودنگهدار",
                description = "رفع عیب عمل نکردن Latch",
                components = listOf(
                    phase(x = 140f, y = 40f),
                    stopBtn(id = "sb1", x = 140f, y = 140f),
                    startBtn(id = "sb2", x = 70f, y = 260f),
                    auxNo(id = "km_wrong", x = 230f, y = 260f, tag = "KM2", label = "تگ اشتباه!"),
                    coil(id = "km1", x = 140f, y = 390f, tag = "KM1"),
                    neutral(x = 140f, y = 510f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sb1", "21"),
                    w(2, "sb1", "22", "sb2", "13"),
                    w(3, "sb1", "22", "km_wrong", "13"),
                    w(4, "sb2", "14", "km1", "A1"),
                    w(5, "km_wrong", "14", "km1", "A1"),
                    w(6, "km1", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "تیغه کمکی را انتخاب کرده و از بخش «تگ و زمان» تگ آن را به KM1 تغییر دهید."
        ),
        AcademyLesson(
            id = 100,
            title = "عیب‌یابی خطای ۴: بسته نشدن فیوز یا تریپ باقی‌مانده بی‌متال",
            level = "متوسط",
            category = c8,
            durationMinutes = 8,
            description = "بررسی زنجیره تغذیه ابتدایی تابلو هنگام استارت نخوردن هیچ‌یک از تجهیزات.",
            objectiveText = "بستن کلید MCB و بررسی تغییر وضعیت مدار از قطع به آماده.",
            initialProject = CircuitProject(
                id = "lesson_100",
                title = "آزمایش ۱۰۰: چک‌لیست استارت تابلو",
                description = "تست کلیدهای حفاظتی ابتدای خط",
                components = listOf(
                    phase(x = 140f, y = 40f),
                    mcb(id = "qf1", x = 140f, y = 140f, label = "MCB باز است!", closed = false),
                    eStop(id = "s0", x = 140f, y = 240f),
                    overload(id = "fr1", x = 140f, y = 340f),
                    coil(id = "km1", x = 140f, y = 450f, tag = "KM1"),
                    neutral(x = 140f, y = 560f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "qf1", "IN"),
                    w(2, "qf1", "OUT", "s0", "1"),
                    w(3, "s0", "2", "fr1", "95"),
                    w(4, "fr1", "96", "km1", "A1"),
                    w(5, "km1", "A2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "در حالت اجرا، کلید مینیاتوری QF1 را لمس کنید تا مدار وصل شود."
        ),
        AcademyLesson(
            id = 101,
            title = "مدار خودنگهدار ۲۴VDC به همراه فرمان ۲۳۰VAC (تابلو ترکیبی)",
            level = "پیشرفته",
            category = c8,
            durationMinutes = 12,
            description = "استفاده از فرمان ایمن ۲۴ ولت DC برای کلیدهای اپراتور و انتقال به بار ۲۳۰ ولت.",
            objectiveText = "جداسازی کامل مدار شستی‌ها (۲۴V) از مدار موتور (۲۳۰V).",
            initialProject = CircuitProject(
                id = "lesson_101",
                title = "آزمایش ۱۰۱: تابلو فرمان ۲۴V ایزوله",
                description = "استاندارد ایمنی ماشین‌آلات مدرن",
                components = listOf(
                    dcPlus(x = 90f, y = 40f),
                    stopBtn(id = "sb1", x = 90f, y = 130f),
                    startBtn(id = "sb2", x = 30f, y = 240f),
                    auxNo(id = "ka_no", x = 150f, y = 240f, tag = "KA1"),
                    coil(id = "ka1", x = 90f, y = 370f, tag = "KA1", label = "رله ۲۴V"),
                    dcMinus(x = 90f, y = 490f),
                    phase(x = 300f, y = 40f),
                    auxNo(id = "ka_p", x = 300f, y = 180f, tag = "KA1"),
                    motor1P(id = "m1", x = 300f, y = 340f),
                    neutral(x = 300f, y = 490f)
                ),
                wires = listOf(
                    w(1, "dc_p", "+24V", "sb1", "21"),
                    w(2, "sb1", "22", "sb2", "13"),
                    w(3, "sb1", "22", "ka_no", "13"),
                    w(4, "sb2", "14", "ka1", "A1"),
                    w(5, "ka_no", "14", "ka1", "A1"),
                    w(6, "ka1", "A2", "dc_m", "0V"),
                    w(7, "l1", "L", "ka_p", "13"),
                    w(8, "ka_p", "14", "m1", "L"),
                    w(9, "m1", "N", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "ایزولاسیون کامل ولتاژ اپراتور از برق شهر رعایت شده است."
        ),
        AcademyLesson(
            id = 102,
            title = "تشخیص ترتیب فاز اشتباه (پیشگیری از چرخش معکوس پمپ)",
            level = "فوق‌پیشرفته",
            category = c8,
            durationMinutes = 12,
            description = "پمپ‌های سانتریفیوژ و اسکرو در صورت چرخش معکوس آسیب می‌بینند یا دبی نمی‌دهند.",
            objectiveText = "اصلاح تگ یا مدار جهت اطمینان از چرخش راستگرد (CW) موتور M1.",
            initialProject = CircuitProject(
                id = "lesson_102",
                title = "آزمایش ۱۰۲: اصلاح جهت چرخش پمپ",
                description = "کنترل جهت دوران موتور سه‌فاز",
                components = listOf(
                    phase(x = 140f, y = 50f),
                    selector(id = "sa1", x = 140f, y = 150f, closed = true),
                    coil(id = "km1", x = 70f, y = 280f, tag = "KM1"),
                    mainContacts(id = "km1_p", x = 230f, y = 170f, tag = "KM1"),
                    motor3P(id = "m1", x = 230f, y = 320f, tag = "KM1"),
                    neutral(x = 140f, y = 420f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sa1", "IN"),
                    w(2, "sa1", "OUT", "km1", "A1"),
                    w(3, "km1", "A2", "n1", "N"),
                    w(4, "l1", "L", "km1_p", "L1"),
                    w(5, "km1_p", "T1", "m1", "U")
                )
            ),
            isVipOnly = true,
            validationHint = "چرخش راستگرد موتور را روی بوم بررسی کنید."
        ),
        AcademyLesson(
            id = 103,
            title = "تایمر چشمک‌زن PLC با یک تایمر و سنسور بازخورد",
            level = "فوق‌پیشرفته",
            category = c8,
            durationMinutes = 14,
            description = "طراحی هشدار متناوب خرابی (Fault Blinker) جهت تمایز خطای بحرانی از خطای عادی.",
            objectiveText = "ساخت مدار چشمک‌زن خطا با کلید شبیه‌ساز خرابی و بوق.",
            initialProject = CircuitProject(
                id = "lesson_103",
                title = "آزمایش ۱۰۳: فلاشر خطای بحرانی",
                description = "آلارم چشمک‌زن تابلو",
                components = listOf(
                    phase(x = 180f, y = 40f),
                    selector(id = "sa_err", x = 180f, y = 120f, label = "تحریک خطا"),
                    timerNc(id = "kt2_nc", x = 70f, y = 220f, tag = "KT2"),
                    tonCoil(id = "kt1", x = 70f, y = 350f, tag = "KT1", delay = 2f),
                    timerNo(id = "kt1_no", x = 270f, y = 220f, tag = "KT1"),
                    tonCoil(id = "kt2", x = 270f, y = 350f, tag = "KT2", delay = 2f),
                    lampRed(id = "hl2", x = 400f, y = 350f, label = "چراغ بحرانی"),
                    neutral(x = 200f, y = 480f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "sa_err", "IN"),
                    w(2, "sa_err", "OUT", "kt2_nc", "21"),
                    w(3, "kt2_nc", "22", "kt1", "A1"),
                    w(4, "sa_err", "OUT", "kt1_no", "13"),
                    w(5, "kt1_no", "14", "kt2", "A1"),
                    w(6, "kt1_no", "14", "hl2", "X1"),
                    w(7, "kt1", "A2", "n1", "N"),
                    w(8, "kt2", "A2", "n1", "N"),
                    w(9, "hl2", "X2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "با بستن کلید خطا، چراغ قرمز به‌صورت متناوب چشمک می‌زند."
        ),
        AcademyLesson(
            id = 104,
            title = "مدار تابلوی استاندارد صنعتی کامل (فرمان + قدرت + سیگنال + حفاظت)",
            level = "فوق‌پیشرفته",
            category = c8,
            durationMinutes = 18,
            description = "پروژه جامع ترکیب فیوز مینیاتوری، اضطراری، بی‌متال، خودنگهدار، چراغ کار و خطا و موتور.",
            objectiveText = "اجرای کامل تابلو DOL استاندارد و تست تک‌تک وضعیت‌های کار و خطا.",
            initialProject = CircuitProject(
                id = "lesson_104",
                title = "آزمایش ۱۰۴: پروژه جامع تابلو صنعتی",
                description = "تابلو استاندارد با تمام نشانگرها",
                components = listOf(
                    phase(x = 160f, y = 40f),
                    mcb(id = "qf1", x = 160f, y = 130f),
                    eStop(id = "s0", x = 160f, y = 220f),
                    overload(id = "fr1", x = 160f, y = 310f),
                    stopBtn(id = "sb1", x = 160f, y = 400f),
                    startBtn(id = "sb2", x = 70f, y = 500f),
                    auxNo(id = "km1_no", x = 230f, y = 500f, tag = "KM1"),
                    coil(id = "km1", x = 70f, y = 620f, tag = "KM1"),
                    lampGreen(id = "hl1", x = 230f, y = 620f, label = "کارکرد"),
                    mainContacts(id = "km1_p", x = 380f, y = 260f, tag = "KM1"),
                    motor3P(id = "m1", x = 380f, y = 460f, tag = "KM1"),
                    neutral(x = 160f, y = 740f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "qf1", "IN"),
                    w(2, "qf1", "OUT", "s0", "1"),
                    w(3, "s0", "2", "fr1", "95"),
                    w(4, "fr1", "96", "sb1", "21"),
                    w(5, "sb1", "22", "sb2", "13"),
                    w(6, "sb1", "22", "km1_no", "13"),
                    w(7, "sb2", "14", "km1", "A1"),
                    w(8, "km1_no", "14", "km1", "A1"),
                    w(9, "km1", "A1", "hl1", "X1"),
                    w(10, "km1", "A2", "n1", "N"),
                    w(11, "hl1", "X2", "n1", "N"),
                    w(12, "l1", "L", "km1_p", "L1"),
                    w(13, "km1_p", "T1", "m1", "U")
                )
            ),
            isVipOnly = true,
            validationHint = "تمامی حفاظت‌ها و چراغ کارکرد را در زمان اجرای موتور تست کنید."
        ),
        AcademyLesson(
            id = 105,
            title = "آزمون نهایی: طراحی و راه‌اندازی ایستگاه اتوماسیون کامل",
            level = "فوق‌پیشرفته",
            category = c8,
            durationMinutes = 20,
            description = "پروژه پایانی آموزشگاه: ترکیب حفاظت بی‌متال، تایمر تاخیری، دو کنتاکتور و سیگنال‌دهی کامل.",
            objectiveText = "راه‌اندازی موتور اول با تایمر و ورود خودکار موتور دوم پس از ۳ ثانیه.",
            initialProject = CircuitProject(
                id = "lesson_105",
                title = "آزمایش ۱۰۵: آزمون پایانی مهندسی",
                description = "خط تمام‌اتوماتیک دو موتوره با تایمر",
                components = listOf(
                    phase(x = 180f, y = 40f),
                    mcb(id = "qf1", x = 180f, y = 120f),
                    overload(id = "fr1", x = 180f, y = 210f),
                    stopBtn(id = "sb1", x = 180f, y = 300f),
                    startBtn(id = "sb2", x = 60f, y = 400f),
                    auxNo(id = "km1_no", x = 190f, y = 400f, tag = "K1"),
                    coil(id = "km1", x = 60f, y = 520f, tag = "K1", label = "موتور اول"),
                    tonCoil(id = "kt1", x = 190f, y = 520f, tag = "KT1", delay = 3f),
                    timerNo(id = "kt1_no", x = 330f, y = 400f, tag = "KT1"),
                    coil(id = "km2", x = 330f, y = 520f, tag = "K2", label = "موتور دوم"),
                    lampGreen(id = "hl_ok", x = 450f, y = 520f, label = "خط فعال"),
                    neutral(x = 220f, y = 650f)
                ),
                wires = listOf(
                    w(1, "l1", "L", "qf1", "IN"),
                    w(2, "qf1", "OUT", "fr1", "95"),
                    w(3, "fr1", "96", "sb1", "21"),
                    w(4, "sb1", "22", "sb2", "13"),
                    w(5, "sb1", "22", "km1_no", "13"),
                    w(6, "sb2", "14", "km1", "A1"),
                    w(7, "km1_no", "14", "km1", "A1"),
                    w(8, "km1", "A1", "kt1", "A1"),
                    w(9, "sb1", "22", "kt1_no", "13"),
                    w(10, "kt1_no", "14", "km2", "A1"),
                    w(11, "kt1_no", "14", "hl_ok", "X1"),
                    w(12, "km1", "A2", "n1", "N"),
                    w(13, "kt1", "A2", "n1", "N"),
                    w(14, "km2", "A2", "n1", "N"),
                    w(15, "hl_ok", "X2", "n1", "N")
                )
            ),
            isVipOnly = true,
            validationHint = "پس از زدن استارت، K1 روشن و ۳ ثانیه بعد K2 و چراغ خط فعال می‌شوند."
        )
    )
}
