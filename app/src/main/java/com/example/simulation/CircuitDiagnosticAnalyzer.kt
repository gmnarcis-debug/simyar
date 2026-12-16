package com.example.simulation

import com.example.model.CircuitComponent
import com.example.model.ComponentType
import com.example.model.MotorDirection
import com.example.model.WireConnection
import com.example.util.PersianUtils
import java.util.LinkedList
import java.util.Queue

enum class DiagnosticSeverity {
    VALID,
    WARNING,
    ERROR
}

data class CircuitDiagnosticIssue(
    val code: String,
    val title: String,
    val cause: String,
    val solution: String,
    val relatedComponentIds: List<String> = emptyList()
)

data class CircuitDiagnosticReport(
    val severity: DiagnosticSeverity,
    val headline: String,
    val summary: String,
    val issues: List<CircuitDiagnosticIssue> = emptyList(),
    val isCircuitValid: Boolean = issues.isEmpty()
)

/**
 * تحلیل‌گر تخصصی صحت مدار فرمان و قدرت روی بوم طراحی
 * - تشخیص قطعی خطاهای بحرانی (اتصال کوتاه، تداخل اینترلاک، نبود تغذیه یا نول)
 * - شناسایی اشکالات سیم‌بندی (ترمینال‌های رهاشده، تگ نامرتبط تیغه، حلقه باز)
 * - ارائه علت دقیق مشکل و راهکار عملی اصلاح برای کاربر
 */
class CircuitDiagnosticAnalyzer {

    private val loadTypesRequiringNeutral = setOf(
        ComponentType.CONTACTOR_COIL,
        ComponentType.TIMER_ON_DELAY_COIL,
        ComponentType.TIMER_OFF_DELAY_COIL,
        ComponentType.PILOT_LAMP_GREEN,
        ComponentType.PILOT_LAMP_RED,
        ComponentType.PILOT_LAMP_YELLOW,
        ComponentType.ALARM_BUZZER,
        ComponentType.MOTOR_1PHASE,
        ComponentType.PROXIMITY_SENSOR
    )

    private val allLoadTypes = loadTypesRequiringNeutral + ComponentType.MOTOR_3PHASE

    // بارهایی که می‌توانند مستقیماً با خروجی PLC (Q0.0 ...) تحریک شوند و نیازی به سیم‌کشی ندارند
    private val plcDrivableTypes = setOf(
        ComponentType.CONTACTOR_COIL,
        ComponentType.TIMER_ON_DELAY_COIL,
        ComponentType.TIMER_OFF_DELAY_COIL,
        ComponentType.PILOT_LAMP_GREEN,
        ComponentType.PILOT_LAMP_RED,
        ComponentType.PILOT_LAMP_YELLOW,
        ComponentType.ALARM_BUZZER
    )

    private fun isPlcDriven(comp: CircuitComponent): Boolean =
        comp.type in plcDrivableTypes && comp.plcTagBinding.trim().uppercase().startsWith("Q")

    fun analyze(
        components: List<CircuitComponent>,
        wires: List<WireConnection>,
        simResult: CircuitSimulationEngine.SimStepResult
    ): CircuitDiagnosticReport {
        val issues = mutableListOf<CircuitDiagnosticIssue>()

        if (components.isEmpty()) {
            issues += CircuitDiagnosticIssue(
                code = "EMPTY_CIRCUIT",
                title = "بوم طراحی خالی است",
                cause = "هیچ قطعه‌ای روی بوم قرار داده نشده است تا جریان الکتریکی شبیه‌سازی شود.",
                solution = "از نوار ابزار پایین یا دکمه «+ قطعه»، تجهیزات تغذیه (فاز و نول)، فرمان و مصرف‌کننده را اضافه و سیم‌بندی کنید یا از منوی بالا یک قالب آماده باز نمایید."
            )
            return buildErrorReport(issues)
        }

        if (wires.isEmpty() && components.none { isPlcDriven(it) }) {
            issues += CircuitDiagnosticIssue(
                code = "NO_WIRES",
                title = "هیچ سیم‌بندی انجام نشده است",
                cause = "قطعات روی بوم قرار دارند اما بین ترمینال‌های آن‌ها هیچ سیمی کشیده نشده است.",
                solution = "روی دایره ترمینال خروجی یک قطعه ضربه بزنید و سپس ترمینال قطعه بعدی را لمس کنید تا سیم کشیده شود و حلقه مدار کامل گردد."
            )
            return buildErrorReport(issues)
        }

        val powerSources = components.filter {
            it.type == ComponentType.AC_PHASE || it.type == ComponentType.DC_PLUS
        }
        val neutralSources = components.filter {
            it.type == ComponentType.AC_NEUTRAL || it.type == ComponentType.DC_MINUS
        }
        val hasAcPhase = components.any { it.type == ComponentType.AC_PHASE }
        val hasAcNeutral = components.any { it.type == ComponentType.AC_NEUTRAL }
        val hasDcPlus = components.any { it.type == ComponentType.DC_PLUS }
        val hasDcMinus = components.any { it.type == ComponentType.DC_MINUS }
        val loads = components.filter { it.type in allLoadTypes }
        val loadsRequiringNeutral = components.filter { it.type in loadTypesRequiringNeutral && !isPlcDriven(it) }
        val onlyPlcDrivenLoads = loads.isNotEmpty() && loads.all { isPlcDriven(it) }

        // ۱. بررسی اتصال کوتاه واقعی در لحظه اجرا
        if (simResult.isShortCircuit) {
            issues += CircuitDiagnosticIssue(
                code = "SHORT_CIRCUIT",
                title = "اتصال کوتاه مستقیم (Short Circuit)",
                cause = "بین خط تغذیه (فاز L یا +24V) و خط برگشت (نول N یا 0V) مسیر مستقیم بدون عبور از مصرف‌کننده (بوبین، چراغ یا موتور) برقرار شده است.",
                solution = "سیم مستقیمی که فاز را به نول یا خروجی شستی/کلید را مستقیم به نول وصل کرده حذف کنید. حتماً یک مصرف‌کننده (بوبین KM، چراغ سیگنال یا موتور) را به‌صورت سری بین فرمان و نول قرار دهید."
            )
        }

        // ۲. بررسی تداخل اینترلاک حفاظتی متقابل
        if (simResult.isInterlockViolation) {
            val activeCoilsText = if (simResult.energizedCoilTags.isNotEmpty()) {
                simResult.energizedCoilTags.joinToString(" و ")
            } else {
                "کنتاکتورهای متقابل"
            }
            issues += CircuitDiagnosticIssue(
                code = "INTERLOCK_VIOLATION",
                title = "خطای تداخل اینترلاک حفاظتی (Interlock)",
                cause = "بوبین‌های $activeCoilsText هم‌زمان برق‌دار شده‌اند. در مدارهای چپگرد/راستگرد یا ستاره/مثلث، هم‌زمانی دو کنتاکتور متقابل باعث اتصال کوتاه سه‌فاز می‌شود.",
                solution = "یک تیغه کمکی بسته (NC 21-22) با تگ کنتاکتور مقابل را به‌صورت سری قبل از بوبین هر کنتاکتور ببندید (مثلاً تیغه NC با تگ KM2 در مسیر بوبین KM1 و بالعکس)."
            )
        }

        // ۳. نبود منبع تغذیه یا نول یا تطابق نداشتن AC/DC
        if (powerSources.isEmpty() && !onlyPlcDrivenLoads) {
            issues += CircuitDiagnosticIssue(
                code = "MISSING_POWER_SOURCE",
                title = "منبع تغذیه (فاز یا +24V) وجود ندارد",
                cause = "در مدار هیچ منبع تغذیه اصلی (فاز تک‌پل L یا مثبت +24V DC) قرار داده نشده است.",
                solution = "قطعه «فاز تک‌پل (L)» برای مدار AC یا «مثبت (+24V DC)» برای مدار DC را به بوم اضافه و به ورودی مدار فرمان متصل کنید."
            )
        }

        if (loadsRequiringNeutral.isNotEmpty() && neutralSources.isEmpty()) {
            issues += CircuitDiagnosticIssue(
                code = "MISSING_NEUTRAL",
                title = "سیم برگشت (نول N یا 0V) وجود ندارد",
                cause = "مدار دارای مصرف‌کننده (بوبین، تایمر، چراغ یا موتور تک‌فاز) است اما منبع نول (N) یا منفی (0V) برای بستن حلقه جریان در مدار نیست.",
                solution = "قطعه «نول (N)» یا «منفی (0V DC)» را اضافه کنید و ترمینال‌های برگشت (A2 بوبین‌ها، X2 چراغ‌ها یا N موتور) را به آن سیم‌بندی نمایید."
            )
        }

        if (hasAcPhase && !hasAcNeutral && hasDcMinus && !hasDcPlus) {
            issues += CircuitDiagnosticIssue(
                code = "VOLTAGE_MISMATCH_AC_DC",
                title = "ناسازگاری منبع تغذیه AC و DC",
                cause = "از فاز متناوب (AC L) همراه با منفی جریان مستقیم (0V DC) استفاده شده و نول AC (N) در مدار وجود ندارد.",
                solution = "برای مدار AC کنار فاز (L) از «نول (N)» استفاده کنید، یا به جای فاز از «مثبت (+24V DC)» بهره ببرید."
            )
        } else if (hasDcPlus && !hasDcMinus && hasAcNeutral && !hasAcPhase) {
            issues += CircuitDiagnosticIssue(
                code = "VOLTAGE_MISMATCH_DC_AC",
                title = "ناسازگاری منبع تغذیه 24V DC و نول AC",
                cause = "از منبع مثبت 24 ولت DC همراه با نول AC استفاده شده و منفی 0V DC در مدار نیست.",
                solution = "در مدارهای DC به جای نول (N) از قطعه «منفی (0V DC)» برای سیم برگشت استفاده کنید."
            )
        }

        // ۴. نبود هیچ‌گونه مصرف‌کننده
        if (loads.isEmpty()) {
            issues += CircuitDiagnosticIssue(
                code = "MISSING_LOAD",
                title = "هیچ مصرف‌کننده یا عملگری در مدار نیست",
                cause = "در مدار فقط تغذیه یا کلید/شستی وجود دارد و هیچ بوبین کنتاکتور، تایمر، چراغ سیگنال یا موتوری قرار نگرفته است.",
                solution = "حداقل یک عملگر مثل «بوبین کنتاکتور (KM)»، «چراغ سیگنال» یا «الکتروموتور» به مدار اضافه کرده و بین خروجی فرمان و نول ببندید."
            )
        }

        // ۵. بررسی ترمینال‌های بدون سیم هر قطعه
        val wiredTerminals = mutableMapOf<String, MutableSet<String>>()
        for (wire in wires) {
            wiredTerminals.getOrPut(wire.fromComponentId) { mutableSetOf() }.add(wire.fromTerminalId)
            wiredTerminals.getOrPut(wire.toComponentId) { mutableSetOf() }.add(wire.toTerminalId)
        }

        for (comp in components) {
            if (comp.type == ComponentType.EARTH) continue
            val connected = wiredTerminals[comp.id].orEmpty()
            // بار تحریک‌شده با خروجی PLC: فرمان آن از PLC می‌آید و ترمینال بدون سیم ناقص حساب نمی‌شود
            if (isPlcDriven(comp)) continue
            val missingLabels = findMissingTerminalNames(comp, connected)
            if (missingLabels.isNotEmpty()) {
                val missingText = PersianUtils.toPersianDigits(missingLabels.joinToString("، "))
                issues += CircuitDiagnosticIssue(
                    code = "UNWIRED_TERMINAL",
                    title = "سیم‌بندی ناقص قطعه «${comp.label}»",
                    cause = if (connected.isEmpty()) {
                        "هیچ سیمی به ترمینال‌های قطعه «${comp.label}» متصل نشده است."
                    } else {
                        "ترمینال ($missingText) در قطعه «${comp.label}» رها شده و به مدار متصل نیست."
                    },
                    solution = "ترمینال ($missingText) قطعه «${comp.label}» را با سیم به قطعه قبلی/بعدی یا خط تغذیه (فاز/نول) متصل کنید تا مسیر جریان بسته شود.",
                    relatedComponentIds = listOf(comp.id)
                )
            }
        }

        // ۶. بررسی تگ بوبین/تایمر روی تیغه‌های کمکی و قدرت
        val coilTags = components
            .filter { it.type == ComponentType.CONTACTOR_COIL }
            .mapNotNull { it.tagBinding.takeIf(String::isNotBlank) }
            .toSet()
        val timerTags = components
            .filter {
                it.type == ComponentType.TIMER_ON_DELAY_COIL ||
                    it.type == ComponentType.TIMER_OFF_DELAY_COIL
            }
            .mapNotNull { it.tagBinding.takeIf(String::isNotBlank) }
            .toSet()

        for (comp in components) {
            when (comp.type) {
                ComponentType.CONTACTOR_NO_AUX,
                ComponentType.CONTACTOR_NC_AUX,
                ComponentType.MAIN_POWER_CONTACTS_3P -> {
                    if (comp.tagBinding.isBlank()) {
                        issues += CircuitDiagnosticIssue(
                            code = "MISSING_COIL_TAG",
                            title = "نبود تگ بوبین روی «${comp.label}»",
                            cause = "برای تیغه «${comp.label}» هیچ تگ بوبینی تعریف نشده است؛ بنابراین با فعال شدن کنتاکتور عمل نمی‌کند.",
                            solution = "قطعه «${comp.label}» را انتخاب کرده و از بخش «تگ و زمان»، تگ بوبین هدف (مثلاً KM1) را وارد کنید.",
                            relatedComponentIds = listOf(comp.id)
                        )
                    } else if (comp.tagBinding !in coilTags) {
                        issues += CircuitDiagnosticIssue(
                            code = "UNKNOWN_COIL_TAG",
                            title = "عدم تطابق تگ بوبین «${comp.tagBinding}»",
                            cause = "تیغه «${comp.label}» به تگ «${comp.tagBinding}» متصل است، اما هیچ بوبین کنتاکتوری با این تگ در بوم وجود ندارد.",
                            solution = "یک «بوبین کنتاکتور» با تگ دقیق «${comp.tagBinding}» به مدار اضافه کنید یا تگ تیغه را با تگ یکی از بوبین‌های موجود هماهنگ نمایید.",
                            relatedComponentIds = listOf(comp.id)
                        )
                    }
                }
                ComponentType.TIMER_NO_CONTACT,
                ComponentType.TIMER_NC_CONTACT -> {
                    if (comp.tagBinding.isBlank()) {
                        issues += CircuitDiagnosticIssue(
                            code = "MISSING_TIMER_TAG",
                            title = "نبود تگ تایمر روی «${comp.label}»",
                            cause = "برای تیغه تایمر «${comp.label}» تگ تایمر مشخص نشده است و با زمان‌سنجی تایمر تغییر وضعیت نمی‌دهد.",
                            solution = "تیغه تایمر را لمس کرده و در بخش «تگ و زمان»، تگ تایمر مرتبط (مثلاً KT1) را ثبت کنید.",
                            relatedComponentIds = listOf(comp.id)
                        )
                    } else if (comp.tagBinding !in timerTags) {
                        issues += CircuitDiagnosticIssue(
                            code = "UNKNOWN_TIMER_TAG",
                            title = "عدم تطابق تگ تایمر «${comp.tagBinding}»",
                            cause = "تیغه «${comp.label}» به تایمر «${comp.tagBinding}» ارجاع دارد، اما بوبین تایمری با این تگ در مدار نیست.",
                            solution = "یک «تایمر TON یا TOF» با تگ «${comp.tagBinding}» در مدار قرار دهید یا تگ این تیغه را اصلاح کنید.",
                            relatedComponentIds = listOf(comp.id)
                        )
                    }
                }
                else -> {}
            }
        }

        // ۷. بررسی گراف ساختاری (Potential Loop Check) برای کشف اتصال کوتاه بالقوه یا حلقه باز ساختاری
        if (powerSources.isNotEmpty() && loads.isNotEmpty()) {
            val potentialAdjacency = buildPotentialAdjacency(components, wires)
            val potentialPhase = bfsFromPins(
                startPins = powerSources.map { "${it.id}:${it.getTerminals().firstOrNull()?.id ?: "L"}" },
                adjacency = potentialAdjacency
            )
            val potentialNeutral = bfsFromPins(
                startPins = neutralSources.map { "${it.id}:${it.getTerminals().firstOrNull()?.id ?: "N"}" },
                adjacency = potentialAdjacency
            )

            // فعال‌سازی سنسور القایی در گراف ایده‌آل
            var sensorUpdated: Boolean
            val idealSensors = mutableSetOf<String>()
            do {
                sensorUpdated = false
                for (comp in components) {
                    if (comp.type == ComponentType.PROXIMITY_SENSOR && comp.id !in idealSensors) {
                        val vPlus = "${comp.id}:V+"
                        val gnd = "${comp.id}:GND"
                        val out = "${comp.id}:OUT"
                        if (vPlus in potentialPhase && gnd in potentialNeutral) {
                            idealSensors.add(comp.id)
                            potentialAdjacency.computeIfAbsent(vPlus) { mutableListOf() }.add(out)
                            potentialAdjacency.computeIfAbsent(out) { mutableListOf() }.add(vPlus)
                            potentialPhase.addAll(bfsFromPins(listOf(out), potentialAdjacency))
                            sensorUpdated = true
                        }
                    }
                }
            } while (sensorUpdated)

            val hasPotentialShort = !simResult.isShortCircuit && neutralSources.any { n ->
                val pin = "${n.id}:${n.getTerminals().firstOrNull()?.id ?: "N"}"
                pin in potentialPhase
            }
            if (hasPotentialShort) {
                issues += CircuitDiagnosticIssue(
                    code = "POTENTIAL_SHORT_CIRCUIT",
                    title = "خطر اتصال کوتاه با فشردن کلید/شستی",
                    cause = "در مسیر سیم‌بندی، کلید یا شستی‌ای وجود دارد که اگر بسته شود، فاز مستقیماً بدون عبور از مصرف‌کننده به نول متصل می‌شود.",
                    solution = "خروجی کلیدها و تیغه‌ها را به ورودی مصرف‌کننده (مثل A1 بوبین یا X1 چراغ) متصل کنید و از سیم‌بندی مستقیم به خط نول خودداری نمایید."
                )
            }

            if (!simResult.isShortCircuit && !hasPotentialShort) {
                for (load in loads) {
                    checkLoadReachability(load, potentialPhase, potentialNeutral, issues)
                }
            }
        }

        if (issues.isNotEmpty()) {
            return buildErrorReport(issues.distinctBy { it.code to it.relatedComponentIds })
        }

        // اگر هیچ خطایی وجود نداشت: مدار از نظر مهندسی صحیح است!
        return buildValidReport(components, simResult)
    }

    private fun findMissingTerminalNames(
        comp: CircuitComponent,
        connectedIds: Set<String>
    ): List<String> {
        return when (comp.type) {
            ComponentType.MOTOR_3PHASE -> {
                if ("U" !in connectedIds) listOf("U1") else emptyList()
            }
            ComponentType.MAIN_POWER_CONTACTS_3P -> {
                val pairs = listOf("L1" to "T1", "L2" to "T2", "L3" to "T3")
                val anyConnected = pairs.any { (a, b) -> a in connectedIds || b in connectedIds }
                if (!anyConnected) {
                    listOf("L1 (1) و T1 (2)")
                } else {
                    val missing = mutableListOf<String>()
                    val labels = comp.getTerminals().associate { it.id to it.name }
                    pairs.forEach { (a, b) ->
                        val aIn = a in connectedIds
                        val bIn = b in connectedIds
                        if (aIn && !bIn) missing += "$b (${labels[b] ?: b})"
                        if (bIn && !aIn) missing += "$a (${labels[a] ?: a})"
                    }
                    missing
                }
            }
            else -> {
                comp.getTerminals()
                    .filter { it.id !in connectedIds }
                    .map { it.name }
            }
        }
    }

    private fun buildPotentialAdjacency(
        components: List<CircuitComponent>,
        wires: List<WireConnection>
    ): MutableMap<String, MutableList<String>> {
        val adj = mutableMapOf<String, MutableList<String>>()
        fun addEdge(a: String, b: String) {
            adj.computeIfAbsent(a) { mutableListOf() }.add(b)
            adj.computeIfAbsent(b) { mutableListOf() }.add(a)
        }

        for (w in wires) {
            addEdge("${w.fromComponentId}:${w.fromTerminalId}", "${w.toComponentId}:${w.toTerminalId}")
        }

        for (comp in components) {
            when (comp.type) {
                ComponentType.PUSH_BUTTON_NO,
                ComponentType.CONTACTOR_NO_AUX,
                ComponentType.TIMER_NO_CONTACT -> addEdge("${comp.id}:13", "${comp.id}:14")

                ComponentType.PUSH_BUTTON_NC,
                ComponentType.CONTACTOR_NC_AUX,
                ComponentType.TIMER_NC_CONTACT -> addEdge("${comp.id}:21", "${comp.id}:22")

                ComponentType.EMERGENCY_STOP -> addEdge("${comp.id}:1", "${comp.id}:2")

                ComponentType.CIRCUIT_BREAKER_MCB,
                ComponentType.FUSE,
                ComponentType.SELECTOR_SWITCH_2POS,
                ComponentType.LIMIT_SWITCH_NO,
                ComponentType.LIMIT_SWITCH_NC -> addEdge("${comp.id}:IN", "${comp.id}:OUT")

                ComponentType.BIMETAL_OVERLOAD -> addEdge("${comp.id}:95", "${comp.id}:96")

                ComponentType.MAIN_POWER_CONTACTS_3P -> {
                    addEdge("${comp.id}:L1", "${comp.id}:T1")
                    addEdge("${comp.id}:L2", "${comp.id}:T2")
                    addEdge("${comp.id}:L3", "${comp.id}:T3")
                }
                else -> {}
            }
        }
        return adj
    }

    private fun bfsFromPins(
        startPins: List<String>,
        adjacency: Map<String, List<String>>
    ): MutableSet<String> {
        val visited = mutableSetOf<String>()
        val queue: Queue<String> = LinkedList()
        for (pin in startPins) {
            if (visited.add(pin)) queue.add(pin)
        }
        while (queue.isNotEmpty()) {
            val curr = queue.poll() ?: continue
            for (next in adjacency[curr].orEmpty()) {
                if (visited.add(next)) queue.add(next)
            }
        }
        return visited
    }

    private fun checkLoadReachability(
        load: CircuitComponent,
        potentialPhase: Set<String>,
        potentialNeutral: Set<String>,
        issues: MutableList<CircuitDiagnosticIssue>
    ) {
        when (load.type) {
            ComponentType.CONTACTOR_COIL,
            ComponentType.TIMER_ON_DELAY_COIL,
            ComponentType.TIMER_OFF_DELAY_COIL -> {
                val a1 = "${load.id}:A1"
                val a2 = "${load.id}:A2"
                checkTwoPinLoad(load, "A1", "A2", a1, a2, potentialPhase, potentialNeutral, issues)
            }
            ComponentType.PILOT_LAMP_GREEN,
            ComponentType.PILOT_LAMP_RED,
            ComponentType.PILOT_LAMP_YELLOW,
            ComponentType.ALARM_BUZZER -> {
                val x1 = "${load.id}:X1"
                val x2 = "${load.id}:X2"
                checkTwoPinLoad(load, "X1", "X2", x1, x2, potentialPhase, potentialNeutral, issues)
            }
            ComponentType.MOTOR_1PHASE -> {
                val lPin = "${load.id}:L"
                val nPin = "${load.id}:N"
                checkTwoPinLoad(load, "L", "N", lPin, nPin, potentialPhase, potentialNeutral, issues)
            }
            ComponentType.MOTOR_3PHASE -> {
                val uPin = "${load.id}:U"
                if (uPin !in potentialPhase) {
                    issues += CircuitDiagnosticIssue(
                        code = "UNREACHABLE_PHASE",
                        title = "نرسیدن فاز تغذیه به «${load.label}»",
                        cause = "از منبع فاز هیچ مسیر پیوسته‌ای به ترمینال U1 موتور «${load.label}» نمی‌رسد.",
                        solution = "مسیر سیم‌بندی از منبع فاز (L) یا تیغه قدرت کنتاکتور (T1) تا ترمینال U1 موتور را متصل کنید.",
                        relatedComponentIds = listOf(load.id)
                    )
                }
            }
            ComponentType.PROXIMITY_SENSOR -> {
                val vPlus = "${load.id}:V+"
                val gnd = "${load.id}:GND"
                if (vPlus !in potentialPhase) {
                    issues += CircuitDiagnosticIssue(
                        code = "UNREACHABLE_PHASE",
                        title = "نرسیدن تغذیه + به «${load.label}»",
                        cause = "ترمینال V+ سنسور «${load.label}» مسیر پیوسته‌ای به منبع +24V یا فاز ندارد.",
                        solution = "ترمینال + سنسور «${load.label}» را به خط تغذیه مثبت (+24V) وصل کنید.",
                        relatedComponentIds = listOf(load.id)
                    )
                } else if (gnd !in potentialNeutral) {
                    issues += CircuitDiagnosticIssue(
                        code = "UNREACHABLE_NEUTRAL",
                        title = "قطع بودن منفی سنسور «${load.label}»",
                        cause = "ترمینال GND (-) سنسور «${load.label}» به خط 0V یا نول نمی‌رسد.",
                        solution = "ترمینال - سنسور را به منبع 0V DC (یا N) متصل کنید.",
                        relatedComponentIds = listOf(load.id)
                    )
                }
            }
            else -> {}
        }
    }

    private fun checkTwoPinLoad(
        load: CircuitComponent,
        p1Name: String,
        p2Name: String,
        p1Key: String,
        p2Key: String,
        potentialPhase: Set<String>,
        potentialNeutral: Set<String>,
        issues: MutableList<CircuitDiagnosticIssue>
    ) {
        val phaseReaches = p1Key in potentialPhase || p2Key in potentialPhase
        val neutralReaches = p1Key in potentialNeutral || p2Key in potentialNeutral
        val canConductAcross = (p1Key in potentialPhase && p2Key in potentialNeutral) ||
            (p2Key in potentialPhase && p1Key in potentialNeutral)

        if (!phaseReaches) {
            issues += CircuitDiagnosticIssue(
                code = "UNREACHABLE_PHASE",
                title = "نرسیدن تغذیه فاز به «${load.label}»",
                cause = "مسیر سیم‌بندی از منبع تغذیه تا ترمینال $p1Name قطعه «${load.label}» قطع یا گسسته است.",
                solution = "مسیر سیم‌کشی بین منبع فاز/شستی‌های فرمان تا ترمینال $p1Name قطعه «${load.label}» را بررسی و کامل کنید.",
                relatedComponentIds = listOf(load.id)
            )
        } else if (!neutralReaches) {
            issues += CircuitDiagnosticIssue(
                code = "UNREACHABLE_NEUTRAL",
                title = "عدم بازگشت به نول در «${load.label}»",
                cause = "تغذیه فاز به «${load.label}» می‌رسد اما ترمینال برگشت ($p2Name) به خط نول/0V متصل نیست یا هر دو سر به فاز وصل شده‌اند.",
                solution = "ترمینال $p2Name قطعه «${load.label}» را به‌طور کامل به خط نول (N) یا منفی (0V) متصل کنید.",
                relatedComponentIds = listOf(load.id)
            )
        } else if (!canConductAcross) {
            issues += CircuitDiagnosticIssue(
                code = "BROKEN_LOAD_LOOP",
                title = "حلقه بسته نادرست در «${load.label}»",
                cause = "تغذیه فاز و نول به یک سمت قطعه «${load.label}» رسیده‌اند یا بین دو سر $p1Name و $p2Name اختلاف پتانسیل برقرار نمی‌شود.",
                solution = "اطمینان حاصل کنید یک سر ($p1Name) از مسیر فرمان/فاز تغذیه شود و سر دیگر ($p2Name) به نول/0V برگردد.",
                relatedComponentIds = listOf(load.id)
            )
        }
    }

    private fun buildErrorReport(issues: List<CircuitDiagnosticIssue>): CircuitDiagnosticReport {
        val first = issues.first()
        val countSuffix = if (issues.size > 1) {
            " (+${PersianUtils.toPersianDigits(issues.size - 1)} مورد دیگر)"
        } else {
            ""
        }
        return CircuitDiagnosticReport(
            severity = DiagnosticSeverity.ERROR,
            headline = "مدار دارای خطا است: ${first.title}",
            summary = "${first.title}$countSuffix",
            issues = issues,
            isCircuitValid = false
        )
    }

    private fun buildValidReport(
        components: List<CircuitComponent>,
        simResult: CircuitSimulationEngine.SimStepResult
    ): CircuitDiagnosticReport {
        val updated = simResult.updatedComponents
        val energizedLoads = updated.filter { it.isEnergized }
        val activeTimersCounting = updated.filter {
            (it.type == ComponentType.TIMER_ON_DELAY_COIL || it.type == ComponentType.TIMER_OFF_DELAY_COIL) &&
                !it.isEnergized && it.currentTimerProgress > 0f
        }

        if (energizedLoads.isNotEmpty() || activeTimersCounting.isNotEmpty()) {
            val parts = mutableListOf<String>()
            if (simResult.energizedCoilTags.isNotEmpty()) {
                parts += "بوبین‌های فعال: ${simResult.energizedCoilTags.joinToString("، ")}"
            }
            val activeMotors = energizedLoads.filter {
                it.type == ComponentType.MOTOR_3PHASE || it.type == ComponentType.MOTOR_1PHASE
            }
            if (activeMotors.isNotEmpty()) {
                val dir = when (activeMotors.first().motorRotationDirection) {
                    MotorDirection.COUNTER_CLOCKWISE -> "چپگرد"
                    MotorDirection.CLOCKWISE -> "راستگرد"
                    MotorDirection.STOPPED -> "متوقف"
                }
                parts += "موتور در حال چرخش ($dir)"
            }
            val activeLamps = energizedLoads.count {
                it.type == ComponentType.PILOT_LAMP_GREEN ||
                    it.type == ComponentType.PILOT_LAMP_RED ||
                    it.type == ComponentType.PILOT_LAMP_YELLOW
            }
            if (activeLamps > 0) {
                parts += "${PersianUtils.toPersianDigits(activeLamps)} چراغ سیگنال روشن"
            }
            if (activeTimersCounting.isNotEmpty()) {
                parts += "تایمر در حال شمارش تاخیر"
            }

            val detail = if (parts.isNotEmpty()) parts.joinToString(" • ") else "عملگرهای مدار فعال هستند"
            return CircuitDiagnosticReport(
                severity = DiagnosticSeverity.VALID,
                headline = "مدار صحیح است و در حال کارکرد می‌باشد",
                summary = PersianUtils.toPersianDigits(detail),
                issues = emptyList(),
                isCircuitValid = true
            )
        }

        // مدار از نظر سیم‌بندی و ساختار کاملاً سالم است و منتظر فرمان یا وصل حفاظت است
        val standbyHint = when {
            components.any {
                (it.type == ComponentType.CIRCUIT_BREAKER_MCB || it.type == ComponentType.FUSE) && !it.isClosedOrPressed
            } -> "سیم‌بندی کامل و بدون خطا است. کلید مینیاتوری یا فیوز در حالت قطع قرار دارد؛ برای برقراری برق روی آن داخل بوم ضربه بزنید."

            components.any { it.type == ComponentType.EMERGENCY_STOP && it.isClosedOrPressed } ->
                "سیم‌بندی صحیح است. شستی قارچی اضطراری (E-Stop) فعال است؛ برای بازگشت به حالت کار روی آن ضربه بزنید."

            components.any { it.type == ComponentType.BIMETAL_OVERLOAD && it.isClosedOrPressed } ->
                "سیم‌بندی صحیح است. رله بی‌متال در حالت تریپ قرار دارد؛ برای ریست روی آن ضربه بزنید."

            components.any { it.type == ComponentType.PUSH_BUTTON_NC && it.isClosedOrPressed } ->
                "سیم‌بندی صحیح است. شستی استپ (NC) در وضعیت قطع است؛ برای وصل مسیر روی آن ضربه بزنید."

            components.any {
                it.type in setOf(
                    ComponentType.PUSH_BUTTON_NO,
                    ComponentType.SELECTOR_SWITCH_2POS,
                    ComponentType.LIMIT_SWITCH_NO,
                    ComponentType.PROXIMITY_SENSOR
                ) && !it.isClosedOrPressed
            } -> "سیم‌بندی مدار کاملاً صحیح و بدون خطا است. برای شروع کارکرد، روی شستی استارت (NO) یا کلید فرمان داخل بوم ضربه بزنید."

            else -> "مدار از نظر سیم‌بندی و اتصالات کاملاً صحیح و بدون خطا است."
        }

        return CircuitDiagnosticReport(
            severity = DiagnosticSeverity.VALID,
            headline = "مدار صحیح و آماده فرمان است",
            summary = standbyHint,
            issues = emptyList(),
            isCircuitValid = true
        )
    }
}
