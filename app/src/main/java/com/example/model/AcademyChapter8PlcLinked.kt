package com.example.model

import com.example.model.LessonCircuitBuilder.auxNo
import com.example.model.LessonCircuitBuilder.coil
import com.example.model.LessonCircuitBuilder.dcMinus
import com.example.model.LessonCircuitBuilder.dcPlus
import com.example.model.LessonCircuitBuilder.lampGreen
import com.example.model.LessonCircuitBuilder.lampRed
import com.example.model.LessonCircuitBuilder.lampYellow
import com.example.model.LessonCircuitBuilder.limitNo
import com.example.model.LessonCircuitBuilder.neutral
import com.example.model.LessonCircuitBuilder.phase
import com.example.model.LessonCircuitBuilder.selector
import com.example.model.LessonCircuitBuilder.startBtn
import com.example.model.LessonCircuitBuilder.stopBtn
import com.example.model.LessonCircuitBuilder.timerNo
import com.example.model.LessonCircuitBuilder.tonCoil
import com.example.model.LessonCircuitBuilder.w

/**
 * آزمایش‌های ۱۰۶ تا ۱۱۱: اتصال دوطرفه‌ی PLC و مدار فرمان
 * (خروجی‌های Q بوبین/تایمر/چراغ مدار را تحریک می‌کنند و ورودی‌های I از وضعیت قطعات مدار خوانده می‌شوند).
 * هر آزمایش برنامه‌ی نردبانی مخصوص خودش را همراه دارد که هنگام بارگذاری آزمایش در تب PLC قرار می‌گیرد.
 */
internal object AcademyChapter8PlcLinked {
    private val c8 = AcademyChapters.ch8.title

    private fun template(id: String): List<LadderRung> =
        DefaultCircuitTemplates.createPlcTemplates().first { it.id == id }.rungs

    private fun CircuitComponent.withPlc(tag: String): CircuitComponent = copy(plcTagBinding = tag)

    private val runBoth = "برای اجرا، هم شبیه‌ساز مدار و هم شبیه‌ساز PLC را روشن کنید."

    val lessons: List<AcademyLesson> = listOf(
        // ---------------------------------------------------------------- ۱۰۶
        AcademyLesson(
            id = 106,
            title = "کنتاکتور و چراغ با خروجی‌های PLC (راه‌اندازی خودنگهدار در لدر)",
            level = "پیشرفته",
            category = c8,
            durationMinutes = 14,
            description = "خروجی Q0.0 بوبین KM1، خروجی Q0.1 چراغ کار و خروجی Q0.2 رله KA1 را مستقیماً تحریک می‌کنند. $runBoth",
            objectiveText = "دیدن اثر مستقیم برنامه‌ی لدر روی بوبین، تیغه‌ی کمکی و چراغ‌های مدار.",
            theoryNote = "وقتی تگ PLC یک بوبین یا چراغ روی خروجی (Q) تنظیم شود، روشن‌شدن همان بیت در لدر آن قطعه را در مدار تحریک می‌کند؛ تیغه‌های وابسته به بوبین هم عمل می‌کنند.",
            wiringSteps = listOf(
                "شستی‌های استپ (I0.0) و استارت (I0.1) از تغذیه ۲۴ولت به LED نشانگر وصل شده‌اند.",
                "روی تایمر PLC، پس از ۵ ثانیه خروجی Q0.2 (رله KA1) فعال می‌شود.",
                "تیغه‌ی کمکی KM1 چراغ زرد را از مدار فاز تغذیه می‌کند."
            ),
            initialProject = CircuitProject(
                id = "lesson_106",
                title = "آزمایش ۱۰۶: کنتاکتور و چراغ با خروجی PLC",
                description = "استپ I0.0، استارت I0.1، خروجی‌های Q0.0 تا Q0.2",
                components = listOf(
                    dcPlus(x = 140f, y = 40f),
                    stopBtn(id = "sb_stop", x = 70f, y = 150f, label = "استپ I0.0", plcTag = "I0.0"),
                    startBtn(id = "sb_start", x = 220f, y = 150f, label = "استارت I0.1", plcTag = "I0.1"),
                    lampGreen(id = "di0", x = 70f, y = 280f, label = "LED ورودی ۰"),
                    lampYellow(id = "di1", x = 220f, y = 280f, label = "LED ورودی ۱"),
                    dcMinus(x = 140f, y = 410f),
                    phase(x = 430f, y = 40f),
                    coil(id = "km1", x = 380f, y = 150f, tag = "KM1", label = "بوبین KM1 (Q0.0)", plcTag = "Q0.0"),
                    lampGreen(id = "hl_run", x = 490f, y = 150f, label = "چراغ کار (Q0.1)").withPlc("Q0.1"),
                    coil(id = "ka1", x = 600f, y = 150f, tag = "KA1", label = "رله KA1 (Q0.2)", plcTag = "Q0.2"),
                    auxNo(id = "km1_no", x = 380f, y = 280f, tag = "KM1"),
                    lampYellow(id = "hl_aux", x = 380f, y = 410f, label = "چراغ تیغه KM1"),
                    neutral(x = 490f, y = 540f)
                ),
                wires = listOf(
                    w(1, "dc_p", "+24V", "sb_stop", "21"),
                    w(2, "sb_stop", "22", "di0", "X1"),
                    w(3, "di0", "X2", "dc_m", "0V"),
                    w(4, "dc_p", "+24V", "sb_start", "13"),
                    w(5, "sb_start", "14", "di1", "X1"),
                    w(6, "di1", "X2", "dc_m", "0V"),
                    w(7, "km1", "A2", "n1", "N"),
                    w(8, "hl_run", "X2", "n1", "N"),
                    w(9, "ka1", "A2", "n1", "N"),
                    w(10, "l1", "L", "km1_no", "13"),
                    w(11, "km1_no", "14", "hl_aux", "X1"),
                    w(12, "hl_aux", "X2", "n1", "N")
                )
            ),
            plcProgram = DefaultCircuitTemplates.createDefaultLadderProgram(),
            isVipOnly = true,
            validationHint = "با زدن استارت، KM1 و چراغ کار روشن می‌شوند و پس از ۵ ثانیه KA1 فعال می‌شود؛ با استپ همه خاموش می‌شوند."
        ),
        // ---------------------------------------------------------------- ۱۰۷
        AcademyLesson(
            id = 107,
            title = "چراغ چشمک‌زن مداری با دو تایمر PLC (فلاشر)",
            level = "پیشرفته",
            category = c8,
            durationMinutes = 12,
            description = "دو تایمر TON در لدر خروجی Q0.0 را هر ثانیه روشن و خاموش می‌کنند. $runBoth",
            objectiveText = "ساخت نوسان‌ساز با دو تایمر و اتصال خروجی آن به چراغ روی بوم مدار.",
            theoryNote = "تایمر اول روشن‌ماندن و تایمر دوم خاموش‌ماندن را تعیین می‌کند؛ تیغه‌ی NC تایمر دوم، تایمر اول را ریست می‌کند و چرخه تکرار می‌شود.",
            wiringSteps = listOf(
                "کلید فعال‌ساز SA1 به ورودی I0.0 وصل است.",
                "چراغ قرمز با تگ Q0.0 فقط از طرف نول سیم‌کشی شده است و فرمان آن از PLC می‌آید."
            ),
            initialProject = CircuitProject(
                id = "lesson_107",
                title = "آزمایش ۱۰۷: فلاشر با تایمر PLC",
                description = "کلید فعال‌ساز I0.0 و چراغ چشمک‌زن Q0.0",
                components = listOf(
                    dcPlus(x = 100f, y = 40f),
                    selector(id = "sa_en", x = 100f, y = 150f, label = "کلید فعال‌ساز I0.0").withPlc("I0.0"),
                    lampGreen(id = "di0", x = 100f, y = 280f, label = "LED ورودی ۰"),
                    dcMinus(x = 100f, y = 410f),
                    lampRed(id = "hl_flash", x = 330f, y = 150f, label = "چراغ چشمک‌زن (Q0.0)").withPlc("Q0.0"),
                    neutral(x = 330f, y = 410f)
                ),
                wires = listOf(
                    w(1, "dc_p", "+24V", "sa_en", "IN"),
                    w(2, "sa_en", "OUT", "di0", "X1"),
                    w(3, "di0", "X2", "dc_m", "0V"),
                    w(4, "hl_flash", "X2", "n1", "N")
                )
            ),
            plcProgram = template("tpl_blinker"),
            isVipOnly = true,
            validationHint = "با وصل‌کردن کلید فعال‌ساز، چراغ قرمز هر ثانیه یک‌بار روشن و خاموش می‌شود."
        ),
        // ---------------------------------------------------------------- ۱۰۸
        AcademyLesson(
            id = 108,
            title = "شمارنده‌ی قطعات خط بسته‌بندی با PLC (CTU + ریست)",
            level = "پیشرفته",
            category = c8,
            durationMinutes = 12,
            description = "هر بار میکروسوئیچ SQ1 (ورودی I0.0) فشرده شود شمارنده یکی زیاد می‌شود؛ پس از ۵ قطعه چراغ «بسته کامل» (Q0.0) روشن می‌شود. $runBoth",
            objectiveText = "شمارش پالس ورودی و ریست‌کردن شمارنده با شستی I0.1.",
            theoryNote = "شمارنده‌ی CTU فقط روی لبه‌ی بالارونده‌ی ورودی می‌شمارد؛ پس هر بار فشردن و رهاکردن یک قطعه حساب می‌شود.",
            wiringSteps = listOf(
                "میکروسوئیچ SQ1 قطعه‌ی عبوری را به ورودی I0.0 می‌دهد.",
                "شستی ریست به ورودی I0.1 وصل است و خروجی Q0.0 چراغ بسته‌ی کامل را روشن می‌کند."
            ),
            initialProject = CircuitProject(
                id = "lesson_108",
                title = "آزمایش ۱۰۸: شمارنده‌ی خط بسته‌بندی",
                description = "سنسور قطعه I0.0، ریست I0.1، بسته کامل Q0.0",
                components = listOf(
                    dcPlus(x = 140f, y = 40f),
                    limitNo(id = "sq_part", x = 70f, y = 150f, label = "میکروسوئیچ قطعه I0.0").withPlc("I0.0"),
                    startBtn(id = "sb_rst", x = 220f, y = 150f, label = "ریست I0.1", plcTag = "I0.1"),
                    lampGreen(id = "di0", x = 70f, y = 280f, label = "LED ورودی ۰"),
                    lampYellow(id = "di1", x = 220f, y = 280f, label = "LED ورودی ۱"),
                    dcMinus(x = 140f, y = 410f),
                    lampGreen(id = "hl_full", x = 400f, y = 150f, label = "بسته کامل (Q0.0)").withPlc("Q0.0"),
                    neutral(x = 400f, y = 410f)
                ),
                wires = listOf(
                    w(1, "dc_p", "+24V", "sq_part", "IN"),
                    w(2, "sq_part", "OUT", "di0", "X1"),
                    w(3, "di0", "X2", "dc_m", "0V"),
                    w(4, "dc_p", "+24V", "sb_rst", "13"),
                    w(5, "sb_rst", "14", "di1", "X1"),
                    w(6, "di1", "X2", "dc_m", "0V"),
                    w(7, "hl_full", "X2", "n1", "N")
                )
            ),
            plcProgram = template("tpl_counter"),
            isVipOnly = true,
            validationHint = "پس از ۵ بار فشردن و رهاکردن SQ1 چراغ بسته‌ی کامل روشن می‌شود و با ریست خاموش می‌شود."
        ),
        // ---------------------------------------------------------------- ۱۰۹
        AcademyLesson(
            id = 109,
            title = "تحریک تایمر مداری (KT1) با خروجی PLC",
            level = "پیشرفته",
            category = c8,
            durationMinutes = 10,
            description = "خروجی Q0.0 بوبین تایمر مداری KT1 را تحریک می‌کند و پس از ۳ ثانیه تیغه‌ی KT1 چراغ سبز را روشن می‌کند. $runBoth",
            objectiveText = "ترکیب تایمر سخت‌افزاری مدار با فرمان PLC.",
            theoryNote = "بوبین تایمر روی بوم مدار هم مثل هر بوبین دیگر می‌تواند با خروجی PLC تحریک شود و تأخیر آن در مدار اعمال می‌شود.",
            wiringSteps = listOf(
                "کلید SA1 ورودی I0.0 است و خروجی Q0.0 بوبین تایمر KT1 را تحریک می‌کند.",
                "تیغه‌ی NO تایمر چراغ سبز را از فاز تغذیه می‌کند."
            ),
            initialProject = CircuitProject(
                id = "lesson_109",
                title = "آزمایش ۱۰۹: تایمر مداری با فرمان PLC",
                description = "I0.0 → Q0.0 → تایمر KT1 (۳ ثانیه) → چراغ",
                components = listOf(
                    dcPlus(x = 100f, y = 40f),
                    selector(id = "sa_en", x = 100f, y = 150f, label = "کلید SA1 (I0.0)").withPlc("I0.0"),
                    lampGreen(id = "di0", x = 100f, y = 280f, label = "LED ورودی ۰"),
                    dcMinus(x = 100f, y = 410f),
                    phase(x = 400f, y = 40f),
                    tonCoil(id = "kt1", x = 330f, y = 150f, tag = "KT1", delay = 3f, label = "تایمر KT1 (Q0.0)").withPlc("Q0.0"),
                    timerNo(id = "kt1_no", x = 460f, y = 150f, tag = "KT1"),
                    lampGreen(id = "hl_done", x = 460f, y = 280f, label = "چراغ پایان تأخیر"),
                    neutral(x = 400f, y = 410f)
                ),
                wires = listOf(
                    w(1, "dc_p", "+24V", "sa_en", "IN"),
                    w(2, "sa_en", "OUT", "di0", "X1"),
                    w(3, "di0", "X2", "dc_m", "0V"),
                    w(4, "kt1", "A2", "n1", "N"),
                    w(5, "l1", "L", "kt1_no", "13"),
                    w(6, "kt1_no", "14", "hl_done", "X1"),
                    w(7, "hl_done", "X2", "n1", "N")
                )
            ),
            plcProgram = listOf(
                LadderRung(
                    id = "kt_r1",
                    rungNumber = 1,
                    comment = "کلید I0.0 بوبین تایمر مداری KT1 را از طریق Q0.0 تحریک می‌کند",
                    contacts = listOf(
                        LadderElement("kt_c1", LadderElementType.NO_CONTACT, "I0.0", comment = "کلید SA1")
                    ),
                    coils = listOf(
                        LadderElement("kt_q1", LadderElementType.NORMAL_COIL, "Q0.0", comment = "بوبین تایمر KT1")
                    )
                )
            ),
            isVipOnly = true,
            validationHint = "با وصل‌کردن SA1، سه ثانیه بعد چراغ سبز روشن می‌شود؛ با قطع آن بلافاصله خاموش می‌شود."
        ),
        // ---------------------------------------------------------------- ۱۱۰
        AcademyLesson(
            id = 110,
            title = "چپگرد و راستگرد با اینترلاک نرم‌افزاری در PLC",
            level = "فوق‌پیشرفته",
            category = c8,
            durationMinutes = 15,
            description = "راستگرد Q0.0 (KM1) و چپگرد Q0.1 (KM2) با اینترلاک در لدر؛ هر دو هرگز هم‌زمان فعال نمی‌شوند. $runBoth",
            objectiveText = "بررسی اینترلاک متقابل در برنامه‌ی لدر و نمایش جهت با تیغه‌های کمکی.",
            theoryNote = "علاوه بر اینترلاک نرم‌افزاری، در تابلوی واقعی باید اینترلاک مکانیکی یا تیغه‌ی NC سری با بوبین هم وجود داشته باشد.",
            wiringSteps = listOf(
                "ورودی‌ها: استپ I0.0، راستگرد I0.1، چپگرد I0.2.",
                "تیغه‌ی کمکی KM1 چراغ سبز راستگرد و تیغه‌ی KM2 چراغ قرمز چپگرد را روشن می‌کند."
            ),
            initialProject = CircuitProject(
                id = "lesson_110",
                title = "آزمایش ۱۱۰: چپگرد و راستگرد با PLC",
                description = "I0.0 استپ، I0.1 راستگرد، I0.2 چپگرد؛ Q0.0 و Q0.1",
                components = listOf(
                    dcPlus(x = 190f, y = 40f),
                    stopBtn(id = "sb_stop", x = 60f, y = 150f, label = "استپ I0.0", plcTag = "I0.0"),
                    startBtn(id = "sb_fwd", x = 190f, y = 150f, label = "راستگرد I0.1", plcTag = "I0.1"),
                    startBtn(id = "sb_rev", x = 320f, y = 150f, label = "چپگرد I0.2", plcTag = "I0.2"),
                    lampGreen(id = "di0", x = 60f, y = 280f, label = "LED ورودی ۰"),
                    lampYellow(id = "di1", x = 190f, y = 280f, label = "LED ورودی ۱"),
                    lampYellow(id = "di2", x = 320f, y = 280f, label = "LED ورودی ۲"),
                    dcMinus(x = 190f, y = 410f),
                    phase(x = 560f, y = 40f),
                    coil(id = "km1", x = 500f, y = 150f, tag = "KM1", label = "راستگرد KM1 (Q0.0)", plcTag = "Q0.0"),
                    coil(id = "km2", x = 630f, y = 150f, tag = "KM2", label = "چپگرد KM2 (Q0.1)", plcTag = "Q0.1"),
                    auxNo(id = "km1_no", x = 500f, y = 280f, tag = "KM1"),
                    auxNo(id = "km2_no", x = 630f, y = 280f, tag = "KM2"),
                    lampGreen(id = "hl_fwd", x = 500f, y = 410f, label = "جهت راست"),
                    lampRed(id = "hl_rev", x = 630f, y = 410f, label = "جهت چپ"),
                    neutral(x = 560f, y = 540f)
                ),
                wires = listOf(
                    w(1, "dc_p", "+24V", "sb_stop", "21"),
                    w(2, "sb_stop", "22", "di0", "X1"),
                    w(3, "di0", "X2", "dc_m", "0V"),
                    w(4, "dc_p", "+24V", "sb_fwd", "13"),
                    w(5, "sb_fwd", "14", "di1", "X1"),
                    w(6, "di1", "X2", "dc_m", "0V"),
                    w(7, "dc_p", "+24V", "sb_rev", "13"),
                    w(8, "sb_rev", "14", "di2", "X1"),
                    w(9, "di2", "X2", "dc_m", "0V"),
                    w(10, "km1", "A2", "n1", "N"),
                    w(11, "km2", "A2", "n1", "N"),
                    w(12, "l1", "L", "km1_no", "13"),
                    w(13, "l1", "L", "km2_no", "13"),
                    w(14, "km1_no", "14", "hl_fwd", "X1"),
                    w(15, "km2_no", "14", "hl_rev", "X1"),
                    w(16, "hl_fwd", "X2", "n1", "N"),
                    w(17, "hl_rev", "X2", "n1", "N")
                )
            ),
            plcProgram = template("tpl_fwd_rev"),
            isVipOnly = true,
            validationHint = "با راستگرد فقط KM1 و چراغ سبز روشن است؛ تا استپ نزنید فرمان چپگرد اثری ندارد (و برعکس)."
        ),
        // ---------------------------------------------------------------- ۱۱۱
        AcademyLesson(
            id = 111,
            title = "فیدبک تیغه‌ی کمکی کنتاکتور به ورودی PLC (I0.2)",
            level = "فوق‌پیشرفته",
            category = c8,
            durationMinutes = 14,
            description = "تیغه‌ی کمکی KM1 به ورودی I0.2 وصل است؛ وقتی کنتاکتور واقعاً عمل کند چراغ تأیید (Q0.1) روشن می‌شود. $runBoth",
            objectiveText = "خواندن وضعیت قطعه‌ی مدار به‌عنوان ورودی PLC و استفاده از آن در منطق لدر.",
            theoryNote = "در تابلوی واقعی، تیغه‌ی کمکی به ورودی PLC داده می‌شود تا برنامه مطمئن شود کنتاکتور واقعاً وصل شده است، نه این‌که فقط فرمان آن صادر شده باشد.",
            wiringSteps = listOf(
                "خروجی Q0.0 بوبین KM1 را تحریک می‌کند.",
                "تیغه‌ی کمکی KM1 با تگ I0.2 وضعیت خود را به PLC برمی‌گرداند و Q0.1 چراغ تأیید را روشن می‌کند."
            ),
            initialProject = CircuitProject(
                id = "lesson_111",
                title = "آزمایش ۱۱۱: فیدبک کنتاکتور به PLC",
                description = "استپ I0.0، استارت I0.1، فیدبک I0.2، Q0.0 و Q0.1",
                components = listOf(
                    dcPlus(x = 190f, y = 40f),
                    stopBtn(id = "sb_stop", x = 60f, y = 150f, label = "استپ I0.0", plcTag = "I0.0"),
                    startBtn(id = "sb_start", x = 190f, y = 150f, label = "استارت I0.1", plcTag = "I0.1"),
                    auxNo(id = "km1_fb", x = 320f, y = 150f, tag = "KM1", label = "تیغه فیدبک KM1 (I0.2)").withPlc("I0.2"),
                    lampGreen(id = "di0", x = 60f, y = 280f, label = "LED ورودی ۰"),
                    lampYellow(id = "di1", x = 190f, y = 280f, label = "LED ورودی ۱"),
                    lampYellow(id = "di2", x = 320f, y = 280f, label = "LED ورودی ۲"),
                    dcMinus(x = 190f, y = 410f),
                    coil(id = "km1", x = 500f, y = 150f, tag = "KM1", label = "بوبین KM1 (Q0.0)", plcTag = "Q0.0"),
                    lampGreen(id = "hl_ok", x = 610f, y = 150f, label = "تأیید وصل (Q0.1)").withPlc("Q0.1"),
                    neutral(x = 555f, y = 410f)
                ),
                wires = listOf(
                    w(1, "dc_p", "+24V", "sb_stop", "21"),
                    w(2, "sb_stop", "22", "di0", "X1"),
                    w(3, "di0", "X2", "dc_m", "0V"),
                    w(4, "dc_p", "+24V", "sb_start", "13"),
                    w(5, "sb_start", "14", "di1", "X1"),
                    w(6, "di1", "X2", "dc_m", "0V"),
                    w(7, "dc_p", "+24V", "km1_fb", "13"),
                    w(8, "km1_fb", "14", "di2", "X1"),
                    w(9, "di2", "X2", "dc_m", "0V"),
                    w(10, "km1", "A2", "n1", "N"),
                    w(11, "hl_ok", "X2", "n1", "N")
                )
            ),
            plcProgram = listOf(
                DefaultCircuitTemplates.createDefaultLadderProgram().first().copy(
                    id = "fb_r1",
                    comment = "استپ I0.0 + استارت I0.1 با خودنگهدار Q0.0 (بوبین KM1)"
                ),
                LadderRung(
                    id = "fb_r2",
                    rungNumber = 2,
                    comment = "چراغ تأیید فقط وقتی تیغه‌ی کمکی واقعاً بسته شده باشد (I0.2)",
                    contacts = listOf(
                        LadderElement("fb_c2", LadderElementType.NO_CONTACT, "I0.2", comment = "فیدبک KM1")
                    ),
                    coils = listOf(
                        LadderElement("fb_q2", LadderElementType.NORMAL_COIL, "Q0.1", comment = "چراغ تأیید")
                    )
                )
            ),
            isVipOnly = true,
            validationHint = "پس از استارت، Q0.0 بوبین را وصل می‌کند، تیغه‌ی کمکی I0.2 را فعال می‌کند و چراغ تأیید روشن می‌شود."
        )
    )
}
