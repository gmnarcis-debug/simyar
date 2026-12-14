package com.example.model

import kotlinx.serialization.Serializable

@Serializable
enum class ComponentType(
    val persianName: String,
    val category: String,
    val defaultPrefix: String
) {
    // تغذیه و منابع
    AC_PHASE("فاز تک‌پل (Phase L)", "تغذیه", "L"),
    AC_NEUTRAL("نول (Neutral N)", "تغذیه", "N"),
    DC_PLUS("مثبت (+24V DC)", "تغذیه", "+24V"),
    DC_MINUS("منفی (0V DC)", "تغذیه", "0V"),
    EARTH("ارت حفاظتی (PE)", "تغذیه", "PE"),

    // تجهیزات حفاظتی
    CIRCUIT_BREAKER_MCB("کلید مینیاتوری (MCB)", "حفاظت", "QF"),
    FUSE("فیوز ذوب‌شونده (Fuse)", "حفاظت", "FU"),
    BIMETAL_OVERLOAD("رله حرارتی بی‌متال (Overload Relay)", "حفاظت", "FR"),
    EMERGENCY_STOP("شستی قارچی اضطراری (E-Stop)", "حفاظت", "SB0"),

    // تجهیزات فرمان و شستی‌ها
    PUSH_BUTTON_NO("شستی استارت (Start NO)", "فرمان", "SB"),
    PUSH_BUTTON_NC("شستی استپ (Stop NC)", "فرمان", "SB"),
    SELECTOR_SWITCH_2POS("کلید سلکتوری دوحالته (Selector Switch)", "فرمان", "SA"),

    // سنسورها و لیمیت سوئیچ‌ها
    LIMIT_SWITCH_NO("میکروسوئیچ نرمال باز (Limit Switch NO)", "فرمان", "SQ"),
    LIMIT_SWITCH_NC("میکروسوئیچ نرمال بسته (Limit Switch NC)", "فرمان", "SQ"),
    PROXIMITY_SENSOR("سنسور القایی (Proximity)", "فرمان", "BK"),

    // کنتاکتورها و تیغه‌ها
    CONTACTOR_COIL("بوبین کنتاکتور (Contactor Coil)", "عملگر", "KM"),
    CONTACTOR_NO_AUX("تیغه کمکی باز (Aux NO 13-14)", "تیغه‌ها", "KM"),
    CONTACTOR_NC_AUX("تیغه کمکی بسته (Aux NC 21-22)", "تیغه‌ها", "KM"),
    MAIN_POWER_CONTACTS_3P("تیغه‌های قدرت کنتاکتور (Main Contacts)", "قدرت", "KM"),

    // تایمرها
    TIMER_ON_DELAY_COIL("بوبین تایمر تاخیر در وصل (Timer TON)", "عملگر", "KT"),
    TIMER_OFF_DELAY_COIL("بوبین تایمر تاخیر در قطع (Timer TOF)", "عملگر", "KT"),
    TIMER_NO_CONTACT("تیغه تایمر نرمال باز (Timer Contact NO)", "تیغه‌ها", "KT"),
    TIMER_NC_CONTACT("تیغه تایمر نرمال بسته (Timer Contact NC)", "تیغه‌ها", "KT"),

    // نشانگرها و آلارم
    PILOT_LAMP_GREEN("چراغ سیگنال سبز (Pilot Lamp Green)", "سیگنال", "HL"),
    PILOT_LAMP_RED("چراغ سیگنال قرمز (Pilot Lamp Red)", "سیگنال", "HL"),
    PILOT_LAMP_YELLOW("چراغ سیگنال زرد (Pilot Lamp Yellow)", "سیگنال", "HL"),
    ALARM_BUZZER("بوق هشدار صوتی (Alarm Buzzer)", "سیگنال", "HA"),

    // بارهای الکتروموتوری
    MOTOR_3PHASE("الکتروموتور سه‌فاز (3-Phase Motor)", "بار قدرت", "M"),
    MOTOR_1PHASE("الکتروموتور تک‌فاز (Single Phase Motor)", "بار قدرت", "M")
}

@Serializable
data class Terminal(
    val id: String,
    val name: String,
    val relX: Float,
    val relY: Float,
    val isSource: Boolean = false,
    val voltageType: VoltageType = VoltageType.CONTROL_AC
)

@Serializable
enum class VoltageType {
    CONTROL_AC,
    POWER_3P,
    DC_24V,
    NEUTRAL,
    GROUND
}

@Serializable
data class TechnicalSpecs(
    val ratedVoltage: String = "230 V AC (50 Hz)",
    val ratedCurrent: String = "10 A",
    val contactsNO: Int = 1,
    val contactsNC: Int = 0,
    val powerRating: String = "-",
    val standardCode: String = "IEC 60947",
    val manufacturerModel: String = "استاندارد صنعتی"
)

@Serializable
data class CircuitComponent(
    val id: String,
    val type: ComponentType,
    val label: String,
    val x: Float,
    val y: Float,
    val rotation: Float = 0f, // زاویه چرخش: 0, 90, 180, 270
    val isLocked: Boolean = false, // قفل موقعیت روی بوم
    val isClosedOrPressed: Boolean = false,
    val isEnergized: Boolean = false,
    val tagBinding: String = "", // نام تگ بوبین مرتبط (KM1, KM2, KT1)
    val plcTagBinding: String = "", // اتصال به ورودی یا خروجی PLC مانند I0.0 یا Q0.0
    val interlockTag: String = "", // تگ اینترلاک حفاظتی متقابل KM2 با KM1
    val delaySeconds: Float = 3f,
    val currentTimerProgress: Float = 0f,
    val motorRotationDirection: MotorDirection = MotorDirection.STOPPED,
    val specs: TechnicalSpecs = TechnicalSpecs()
) {
    fun getTerminals(): List<Terminal> {
        val baseList = when (type) {
            ComponentType.AC_PHASE -> listOf(
                Terminal("L", "L", 40f, 60f, isSource = true, voltageType = VoltageType.CONTROL_AC)
            )
            ComponentType.AC_NEUTRAL -> listOf(
                Terminal("N", "N", 40f, 60f, isSource = false, voltageType = VoltageType.NEUTRAL)
            )
            ComponentType.DC_PLUS -> listOf(
                Terminal("+24V", "+24V", 40f, 60f, isSource = true, voltageType = VoltageType.DC_24V)
            )
            ComponentType.DC_MINUS -> listOf(
                Terminal("0V", "0V", 40f, 60f, isSource = false, voltageType = VoltageType.NEUTRAL)
            )
            ComponentType.EARTH -> listOf(
                Terminal("PE", "PE", 40f, 60f, isSource = false, voltageType = VoltageType.GROUND)
            )
            ComponentType.PUSH_BUTTON_NO, ComponentType.CONTACTOR_NO_AUX, ComponentType.TIMER_NO_CONTACT -> listOf(
                Terminal("13", "13", 20f, 40f),
                Terminal("14", "14", 80f, 40f)
            )
            ComponentType.PUSH_BUTTON_NC, ComponentType.CONTACTOR_NC_AUX, ComponentType.TIMER_NC_CONTACT -> listOf(
                Terminal("21", "21", 20f, 40f),
                Terminal("22", "22", 80f, 40f)
            )
            ComponentType.EMERGENCY_STOP -> listOf(
                Terminal("1", "1", 20f, 40f),
                Terminal("2", "2", 80f, 40f)
            )
            ComponentType.CIRCUIT_BREAKER_MCB, ComponentType.FUSE, ComponentType.SELECTOR_SWITCH_2POS,
            ComponentType.LIMIT_SWITCH_NO, ComponentType.LIMIT_SWITCH_NC -> listOf(
                Terminal("IN", "1", 20f, 40f),
                Terminal("OUT", "2", 80f, 40f)
            )
            ComponentType.BIMETAL_OVERLOAD -> listOf(
                Terminal("95", "95", 20f, 40f),
                Terminal("96", "96", 80f, 40f)
            )
            ComponentType.CONTACTOR_COIL, ComponentType.TIMER_ON_DELAY_COIL, ComponentType.TIMER_OFF_DELAY_COIL -> listOf(
                Terminal("A1", "A1", 20f, 40f),
                Terminal("A2", "A2", 80f, 40f)
            )
            ComponentType.PILOT_LAMP_GREEN, ComponentType.PILOT_LAMP_RED,
            ComponentType.PILOT_LAMP_YELLOW, ComponentType.ALARM_BUZZER -> listOf(
                Terminal("X1", "X1", 20f, 40f),
                Terminal("X2", "X2", 80f, 40f)
            )
            ComponentType.PROXIMITY_SENSOR -> listOf(
                Terminal("V+", "+", 20f, 25f),
                Terminal("OUT", "OUT", 80f, 40f),
                Terminal("GND", "-", 20f, 55f)
            )
            ComponentType.MAIN_POWER_CONTACTS_3P -> listOf(
                Terminal("L1", "1", 20f, 20f),
                Terminal("T1", "2", 80f, 20f),
                Terminal("L2", "3", 20f, 40f),
                Terminal("T2", "4", 80f, 40f),
                Terminal("L3", "5", 20f, 60f),
                Terminal("T3", "6", 80f, 60f)
            )
            ComponentType.MOTOR_3PHASE -> listOf(
                Terminal("U", "U1", 20f, 25f),
                Terminal("V", "V1", 20f, 45f),
                Terminal("W", "W1", 20f, 65f),
                Terminal("PE", "PE", 50f, 75f)
            )
            ComponentType.MOTOR_1PHASE -> listOf(
                Terminal("L", "L", 20f, 30f),
                Terminal("N", "N", 20f, 60f)
            )
        }

        // اعمال دوران ترمینال‌ها در صورت چرخش قطعه
        if (rotation == 0f) return baseList
        val cx = 50f
        val cy = 40f
        val rad = Math.toRadians(rotation.toDouble())
        val cos = Math.cos(rad).toFloat()
        val sin = Math.sin(rad).toFloat()
        return baseList.map { term ->
            val dx = term.relX - cx
            val dy = term.relY - cy
            val nx = cx + (dx * cos - dy * sin)
            val ny = cy + (dx * sin + dy * cos)
            term.copy(relX = nx, relY = ny)
        }
    }
}

@Serializable
enum class MotorDirection {
    STOPPED,
    CLOCKWISE,       // راستگرد CW
    COUNTER_CLOCKWISE // چپگرد CCW
}

@Serializable
data class WireConnection(
    val id: String,
    val fromComponentId: String,
    val fromTerminalId: String,
    val toComponentId: String,
    val toTerminalId: String,
    val isEnergized: Boolean = false,
    val wireColorHex: String = "#00E5FF"
)

@Serializable
data class CircuitProject(
    val id: String,
    val title: String,
    val description: String,
    val components: List<CircuitComponent>,
    val wires: List<WireConnection>,
    val designerName: String = "مهندس طراح برق",
    val createdAt: Long = System.currentTimeMillis()
)
