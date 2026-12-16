package com.example.model

data class AcademyChapter(
    val id: String,
    val title: String,
    val shortTitle: String,
    val description: String
)

data class AcademyLesson(
    val id: Int,
    val title: String,
    val level: String, // مقدماتی، متوسط، پیشرفته، فوق‌پیشرفته
    val description: String,
    val objectiveText: String,
    val initialProject: CircuitProject,
    val isVipOnly: Boolean = false,
    val validationHint: String,
    val category: String = "مبانی مدار و سیگنال",
    val durationMinutes: Int = 10,
    val theoryNote: String = "",
    val wiringSteps: List<String> = emptyList(),
    /** برنامه‌ی نردبانی آماده؛ اگر خالی نباشد هنگام بارگذاری آزمایش در تب PLC جایگزین می‌شود */
    val plcProgram: List<LadderRung> = emptyList()
)

object AcademyChapters {
    val ch1 = AcademyChapter("ch1", "مبانی مدار و سیگنال", "مبانی", "فاز و نول، شستی‌ها، کلیدها و چراغ‌های نشانگر")
    val ch2 = AcademyChapter("ch2", "حفاظت و بی‌متال", "حفاظت", "فیوزها، MCB، شستی اضطراری و رله حرارتی")
    val ch3 = AcademyChapter("ch3", "خودنگهدار و فرمان", "فرمان", "مدارات Latch، چندنقطه‌ای، شستی دوبل و رله کمکی")
    val ch4 = AcademyChapter("ch4", "تایمرها و زمان‌سنجی", "تایمر", "تایمر تاخیر در وصل TON، قطع TOF و مدارات ترتیبی")
    val ch5 = AcademyChapter("ch5", "موتورها و قدرت سه‌فاز", "قدرت", "DOL، چپگرد-راستگرد، ستاره-مثلث و دالاندر")
    val ch6 = AcademyChapter("ch6", "سنسور و اتوماسیون", "سنسور", "میکروسوئیچ‌ها، سنسور القایی ۲۴V و تغذیه DC")
    val ch7 = AcademyChapter("ch7", "صنایع، پمپ و جرثقیل", "صنعتی", "پمپ‌های متناوب، نوار نقاله، تهویه و بالابر")
    val ch8 = AcademyChapter("ch8", "PLC لدر و عیب‌یابی", "PLC و خطا", "اتصال سخت‌افزار به I/O پی‌ال‌سی و تحلیل خطاهای تابلو")

    val all: List<AcademyChapter> = listOf(ch1, ch2, ch3, ch4, ch5, ch6, ch7, ch8)
}

/**
 * سازنده استاندارد مدارهای آزمایشگاهی با مختصات و ترمینال‌های معتبر IEC
 */
internal object LessonCircuitBuilder {
    fun phase(id: String = "l1", x: Float = 120f, y: Float = 60f, label: String = "فاز L") =
        CircuitComponent(id, ComponentType.AC_PHASE, label, x, y)

    fun neutral(id: String = "n1", x: Float = 120f, y: Float = 560f, label: String = "نول N") =
        CircuitComponent(id, ComponentType.AC_NEUTRAL, label, x, y)

    fun dcPlus(id: String = "dc_p", x: Float = 120f, y: Float = 60f, label: String = "+24V DC") =
        CircuitComponent(id, ComponentType.DC_PLUS, label, x, y)

    fun dcMinus(id: String = "dc_m", x: Float = 120f, y: Float = 540f, label: String = "0V DC") =
        CircuitComponent(id, ComponentType.DC_MINUS, label, x, y)

    fun mcb(id: String = "qf1", x: Float = 120f, y: Float = 150f, label: String = "فیوز QF1", closed: Boolean = true) =
        CircuitComponent(id, ComponentType.CIRCUIT_BREAKER_MCB, label, x, y, isClosedOrPressed = closed)

    fun fuse(id: String = "fu1", x: Float = 120f, y: Float = 150f, label: String = "فیوز FU1", closed: Boolean = true) =
        CircuitComponent(id, ComponentType.FUSE, label, x, y, isClosedOrPressed = closed)

    fun eStop(id: String = "sb0", x: Float = 120f, y: Float = 240f, label: String = "اضطراری S0") =
        CircuitComponent(id, ComponentType.EMERGENCY_STOP, label, x, y)

    fun overload(id: String = "fr1", x: Float = 120f, y: Float = 330f, label: String = "بی‌متال FR1") =
        CircuitComponent(id, ComponentType.BIMETAL_OVERLOAD, label, x, y)

    fun stopBtn(id: String = "sb1", x: Float = 120f, y: Float = 320f, label: String = "استپ SB1", plcTag: String = "") =
        CircuitComponent(id, ComponentType.PUSH_BUTTON_NC, label, x, y, plcTagBinding = plcTag)

    fun startBtn(id: String = "sb2", x: Float = 120f, y: Float = 420f, label: String = "استارت SB2", plcTag: String = "") =
        CircuitComponent(id, ComponentType.PUSH_BUTTON_NO, label, x, y, plcTagBinding = plcTag)

    fun selector(id: String = "sa1", x: Float = 120f, y: Float = 260f, label: String = "سلکتور SA1", closed: Boolean = false) =
        CircuitComponent(id, ComponentType.SELECTOR_SWITCH_2POS, label, x, y, isClosedOrPressed = closed)

    fun limitNo(id: String = "sq1", x: Float = 120f, y: Float = 340f, label: String = "میکروسوئیچ SQ1") =
        CircuitComponent(id, ComponentType.LIMIT_SWITCH_NO, label, x, y)

    fun limitNc(id: String = "sq2", x: Float = 120f, y: Float = 340f, label: String = "میکروسوئیچ SQ2") =
        CircuitComponent(id, ComponentType.LIMIT_SWITCH_NC, label, x, y)

    fun proximity(id: String = "bk1", x: Float = 120f, y: Float = 260f, label: String = "سنسور BK1") =
        CircuitComponent(id, ComponentType.PROXIMITY_SENSOR, label, x, y)

    fun coil(id: String = "km1", x: Float = 120f, y: Float = 520f, tag: String = "KM1", label: String = "بوبین $tag", plcTag: String = "") =
        CircuitComponent(id, ComponentType.CONTACTOR_COIL, label, x, y, tagBinding = tag, plcTagBinding = plcTag)

    fun auxNo(id: String = "km1_no", x: Float = 260f, y: Float = 420f, tag: String = "KM1", label: String = "تیغه $tag (13-14)") =
        CircuitComponent(id, ComponentType.CONTACTOR_NO_AUX, label, x, y, tagBinding = tag)

    fun auxNc(id: String = "km1_nc", x: Float = 260f, y: Float = 420f, tag: String = "KM1", label: String = "تیغه $tag (21-22)") =
        CircuitComponent(id, ComponentType.CONTACTOR_NC_AUX, label, x, y, tagBinding = tag)

    fun mainContacts(id: String = "km1_p", x: Float = 420f, y: Float = 280f, tag: String = "KM1", label: String = "قدرت $tag") =
        CircuitComponent(id, ComponentType.MAIN_POWER_CONTACTS_3P, label, x, y, tagBinding = tag)

    fun tonCoil(id: String = "kt1", x: Float = 260f, y: Float = 520f, tag: String = "KT1", delay: Float = 4f, label: String = "تایمر $tag (TON)") =
        CircuitComponent(id, ComponentType.TIMER_ON_DELAY_COIL, label, x, y, tagBinding = tag, delaySeconds = delay)

    fun tofCoil(id: String = "kt1", x: Float = 260f, y: Float = 520f, tag: String = "KT1", delay: Float = 4f, label: String = "تایمر $tag (TOF)") =
        CircuitComponent(id, ComponentType.TIMER_OFF_DELAY_COIL, label, x, y, tagBinding = tag, delaySeconds = delay)

    fun timerNo(id: String = "kt1_no", x: Float = 260f, y: Float = 380f, tag: String = "KT1", label: String = "تیغه $tag (NO)") =
        CircuitComponent(id, ComponentType.TIMER_NO_CONTACT, label, x, y, tagBinding = tag)

    fun timerNc(id: String = "kt1_nc", x: Float = 260f, y: Float = 380f, tag: String = "KT1", label: String = "تیغه $tag (NC)") =
        CircuitComponent(id, ComponentType.TIMER_NC_CONTACT, label, x, y, tagBinding = tag)

    fun lampGreen(id: String = "hl1", x: Float = 260f, y: Float = 520f, label: String = "سیگنال سبز") =
        CircuitComponent(id, ComponentType.PILOT_LAMP_GREEN, label, x, y)

    fun lampRed(id: String = "hl2", x: Float = 260f, y: Float = 520f, label: String = "سیگنال قرمز") =
        CircuitComponent(id, ComponentType.PILOT_LAMP_RED, label, x, y)

    fun lampYellow(id: String = "hl3", x: Float = 260f, y: Float = 520f, label: String = "سیگنال زرد") =
        CircuitComponent(id, ComponentType.PILOT_LAMP_YELLOW, label, x, y)

    fun buzzer(id: String = "ha1", x: Float = 380f, y: Float = 520f, label: String = "بوق هشدار") =
        CircuitComponent(id, ComponentType.ALARM_BUZZER, label, x, y)

    fun motor3P(id: String = "m1", x: Float = 420f, y: Float = 440f, tag: String = "KM1", label: String = "موتور M1") =
        CircuitComponent(id, ComponentType.MOTOR_3PHASE, label, x, y, tagBinding = tag)

    fun motor1P(id: String = "m1", x: Float = 260f, y: Float = 520f, label: String = "موتور تک‌فاز M1") =
        CircuitComponent(id, ComponentType.MOTOR_1PHASE, label, x, y)

    fun w(idx: Int, fc: String, ft: String, tc: String, tt: String) =
        WireConnection("w_$idx", fc, ft, tc, tt)
}

object AcademyLessonsData {
    val lessons: List<AcademyLesson> =
        AcademyChapter1And2.lessons +
            AcademyChapter3And4.lessons +
            AcademyChapter5And6.lessons +
            AcademyChapter7And8.lessons +
            AcademyChapter8PlcLinked.lessons
}
