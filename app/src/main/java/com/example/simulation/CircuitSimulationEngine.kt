package com.example.simulation

import com.example.model.CircuitComponent
import com.example.model.ComponentType
import com.example.model.MotorDirection
import com.example.model.WireConnection
import java.util.LinkedList
import java.util.Queue

/**
 * موتور شبیه‌سازی بلادرنگ مدارات الکتریکی صنعتی
 * - محاسبه هدایت الکتریکی (Continuity) گره‌ها با الگوریتم پیمایش گراف (BFS)
 * - همگام‌سازی تیغه‌های باز و بسته با بوبین‌ها و ورودی‌های PLC
 * - تشخیص اتصال کوتاه (Short Circuit)، تداخل اینترلاک (Interlock Violation) و مدار باز (Open Circuit)
 * - شبیه‌سازی خودنگهدار (Self-Hold Latch) کنتاکتورها
 */
class CircuitSimulationEngine {

    data class SimStepResult(
        val updatedComponents: List<CircuitComponent>,
        val updatedWires: List<WireConnection>,
        val energizedCoilTags: Set<String>,
        val isShortCircuit: Boolean,
        val isInterlockViolation: Boolean,
        val isOpenCircuit: Boolean,
        val logMessage: String,
        val executionTimeMs: Long
    )

    fun stepSimulation(
        components: List<CircuitComponent>,
        wires: List<WireConnection>,
        deltaSeconds: Float = 0.05f,
        plcOutputs: Map<String, Boolean> = emptyMap()
    ): SimStepResult {
        // خروجی PLC (Q0.0 ...) که به تگ PLC یک بوبین/چراغ/بوق وصل شده، آن بار را مستقیماً تحریک می‌کند
        fun plcDriven(comp: CircuitComponent): Boolean {
            val tag = comp.plcTagBinding.trim().uppercase()
            return tag.startsWith("Q") && plcOutputs[tag] == true
        }

        val startTime = System.currentTimeMillis()

        // استخراج منابع تغذیه فاز متناوب و مثبت DC
        val powerSources = components.filter {
            it.type == ComponentType.AC_PHASE || it.type == ComponentType.DC_PLUS
        }
        val neutralSources = components.filter {
            it.type == ComponentType.AC_NEUTRAL || it.type == ComponentType.DC_MINUS
        }

        // ساخت گراف مجاورت ترمینال‌ها
        val adjacency = mutableMapOf<String, MutableList<String>>()
        fun addEdge(node1: String, node2: String) {
            adjacency.computeIfAbsent(node1) { mutableListOf() }.add(node2)
            adjacency.computeIfAbsent(node2) { mutableListOf() }.add(node1)
        }

        for (wire in wires) {
            val fromKey = "${wire.fromComponentId}:${wire.fromTerminalId}"
            val toKey = "${wire.toComponentId}:${wire.toTerminalId}"
            addEdge(fromKey, toKey)
        }

        // هدایت داخلی تجهیزات بر اساس وضعیت مکانیکی
        for (comp in components) {
            when (comp.type) {
                ComponentType.PUSH_BUTTON_NO -> {
                    if (comp.isClosedOrPressed) addEdge("${comp.id}:13", "${comp.id}:14")
                }
                ComponentType.PUSH_BUTTON_NC -> {
                    if (!comp.isClosedOrPressed) addEdge("${comp.id}:21", "${comp.id}:22")
                }
                ComponentType.EMERGENCY_STOP -> {
                    if (!comp.isClosedOrPressed) addEdge("${comp.id}:1", "${comp.id}:2")
                }
                ComponentType.CIRCUIT_BREAKER_MCB, ComponentType.FUSE, ComponentType.SELECTOR_SWITCH_2POS -> {
                    if (comp.isClosedOrPressed) addEdge("${comp.id}:IN", "${comp.id}:OUT")
                }
                ComponentType.BIMETAL_OVERLOAD -> {
                    // در شرایط نرمال، تیغه 95-96 بسته است و در زمان تریپ باز می‌شود
                    if (!comp.isClosedOrPressed) addEdge("${comp.id}:95", "${comp.id}:96")
                }
                ComponentType.CONTACTOR_NO_AUX, ComponentType.TIMER_NO_CONTACT -> {
                    if (comp.isClosedOrPressed) addEdge("${comp.id}:13", "${comp.id}:14")
                }
                ComponentType.CONTACTOR_NC_AUX, ComponentType.TIMER_NC_CONTACT -> {
                    if (!comp.isClosedOrPressed) addEdge("${comp.id}:21", "${comp.id}:22")
                }
                ComponentType.LIMIT_SWITCH_NO -> {
                    if (comp.isClosedOrPressed) addEdge("${comp.id}:IN", "${comp.id}:OUT")
                }
                ComponentType.LIMIT_SWITCH_NC -> {
                    if (!comp.isClosedOrPressed) addEdge("${comp.id}:IN", "${comp.id}:OUT")
                }
                ComponentType.MAIN_POWER_CONTACTS_3P -> {
                    if (comp.isClosedOrPressed) {
                        addEdge("${comp.id}:L1", "${comp.id}:T1")
                        addEdge("${comp.id}:L2", "${comp.id}:T2")
                        addEdge("${comp.id}:L3", "${comp.id}:T3")
                    }
                }
                else -> {}
            }
        }

        // انتشار پتانسیل فاز / مثبت در مدار (BFS)
        val energizedNodes = mutableSetOf<String>()
        val queue: Queue<String> = LinkedList()
        for (source in powerSources) {
            val sourcePin = "${source.id}:${source.getTerminals().firstOrNull()?.id ?: "L"}"
            energizedNodes.add(sourcePin)
            queue.add(sourcePin)
        }

        while (queue.isNotEmpty()) {
            val curr = queue.poll() ?: continue
            val neighbors = adjacency[curr] ?: emptyList()
            for (neighbor in neighbors) {
                if (neighbor !in energizedNodes) {
                    energizedNodes.add(neighbor)
                    queue.add(neighbor)
                }
            }
        }

        // انتشار پتانسیل نول / منفی در مدار (BFS)
        val neutralNodes = mutableSetOf<String>()
        val nQueue: Queue<String> = LinkedList()
        for (n in neutralSources) {
            val nPin = "${n.id}:${n.getTerminals().firstOrNull()?.id ?: "N"}"
            neutralNodes.add(nPin)
            nQueue.add(nPin)
        }

        while (nQueue.isNotEmpty()) {
            val curr = nQueue.poll() ?: continue
            val neighbors = adjacency[curr] ?: emptyList()
            for (neighbor in neighbors) {
                if (neighbor !in neutralNodes) {
                    neutralNodes.add(neighbor)
                    nQueue.add(neighbor)
                }
            }
        }

        // فعال‌سازی سنسور القایی ۲۴VDC (در صورت برق‌دار بودن تغذیه V+ و GND و تحریک سنسور، خروجی OUT به V+ وصل می‌شود)
        var sensorEdgeAdded: Boolean
        val activeSensors = mutableSetOf<String>()
        do {
            sensorEdgeAdded = false
            for (comp in components) {
                if (comp.type == ComponentType.PROXIMITY_SENSOR && comp.id !in activeSensors && comp.isClosedOrPressed) {
                    val vPlus = "${comp.id}:V+"
                    val gnd = "${comp.id}:GND"
                    val out = "${comp.id}:OUT"
                    if (vPlus in energizedNodes && gnd in neutralNodes) {
                        activeSensors.add(comp.id)
                        addEdge(vPlus, out)
                        if (out !in energizedNodes) {
                            energizedNodes.add(out)
                            queue.add(out)
                        }
                        while (queue.isNotEmpty()) {
                            val curr = queue.poll() ?: continue
                            val neighbors = adjacency[curr] ?: emptyList()
                            for (neighbor in neighbors) {
                                if (neighbor !in energizedNodes) {
                                    energizedNodes.add(neighbor)
                                    queue.add(neighbor)
                                }
                            }
                        }
                        sensorEdgeAdded = true
                    }
                }
            }
        } while (sensorEdgeAdded)

        // بررسی اتصال کوتاه مستقیم فاز به نول
        var isShortCircuit = false
        for (nSource in neutralSources) {
            val pin = "${nSource.id}:${nSource.getTerminals().firstOrNull()?.id ?: "N"}"
            if (pin in energizedNodes) {
                isShortCircuit = true
                break
            }
        }

        val newlyEnergizedCoils = mutableSetOf<String>()

        // پیش‌محاسبه وضعیت بارها و بوبین‌ها
        val updatedComponents = components.map { comp ->
            when (comp.type) {
                ComponentType.CONTACTOR_COIL -> {
                    val p1 = "${comp.id}:A1"
                    val p2 = "${comp.id}:A2"
                    val active = (p1 in energizedNodes && p2 in neutralNodes) ||
                            (p2 in energizedNodes && p1 in neutralNodes) ||
                            plcDriven(comp)
                    if (active && comp.tagBinding.isNotBlank()) {
                        newlyEnergizedCoils.add(comp.tagBinding)
                    }
                    comp.copy(isEnergized = active)
                }
                ComponentType.TIMER_ON_DELAY_COIL -> {
                    val p1 = "${comp.id}:A1"
                    val p2 = "${comp.id}:A2"
                    val active = (p1 in energizedNodes && p2 in neutralNodes) ||
                            (p2 in energizedNodes && p1 in neutralNodes) ||
                            plcDriven(comp)
                    var newProgress = comp.currentTimerProgress
                    var isTimeout = comp.isEnergized
                    if (active) {
                        newProgress += deltaSeconds
                        if (newProgress >= comp.delaySeconds) {
                            newProgress = comp.delaySeconds
                            isTimeout = true
                            if (comp.tagBinding.isNotBlank()) newlyEnergizedCoils.add(comp.tagBinding)
                        }
                    } else {
                        newProgress = 0f
                        isTimeout = false
                    }
                    comp.copy(isEnergized = isTimeout, currentTimerProgress = newProgress)
                }
                ComponentType.TIMER_OFF_DELAY_COIL -> {
                    val p1 = "${comp.id}:A1"
                    val p2 = "${comp.id}:A2"
                    val active = (p1 in energizedNodes && p2 in neutralNodes) ||
                            (p2 in energizedNodes && p1 in neutralNodes) ||
                            plcDriven(comp)
                    if (active) {
                        if (comp.tagBinding.isNotBlank()) newlyEnergizedCoils.add(comp.tagBinding)
                        comp.copy(isEnergized = true, currentTimerProgress = 0f)
                    } else if (comp.isEnergized) {
                        val nextProgress = comp.currentTimerProgress + deltaSeconds
                        if (nextProgress < comp.delaySeconds) {
                            if (comp.tagBinding.isNotBlank()) newlyEnergizedCoils.add(comp.tagBinding)
                            comp.copy(isEnergized = true, currentTimerProgress = nextProgress)
                        } else {
                            comp.copy(isEnergized = false, currentTimerProgress = 0f)
                        }
                    } else {
                        comp.copy(isEnergized = false, currentTimerProgress = 0f)
                    }
                }
                ComponentType.PROXIMITY_SENSOR -> {
                    val vPlus = "${comp.id}:V+"
                    val gnd = "${comp.id}:GND"
                    val powered = vPlus in energizedNodes && gnd in neutralNodes
                    comp.copy(isEnergized = powered && comp.isClosedOrPressed)
                }
                ComponentType.PILOT_LAMP_GREEN, ComponentType.PILOT_LAMP_RED,
                ComponentType.PILOT_LAMP_YELLOW, ComponentType.ALARM_BUZZER -> {
                    val p1 = "${comp.id}:X1"
                    val p2 = "${comp.id}:X2"
                    val active = (p1 in energizedNodes && p2 in neutralNodes) ||
                            (p2 in energizedNodes && p1 in neutralNodes) ||
                            plcDriven(comp)
                    comp.copy(isEnergized = active)
                }
                ComponentType.MOTOR_3PHASE -> {
                    val p1 = "${comp.id}:U"
                    val isRunning = p1 in energizedNodes
                    // تشخیص جهت چرخش موتور بر اساس کنتاکتور قدرت متصل و تگ چپگرد
                    val feedingMainTags = wires
                        .filter { w ->
                            (w.toComponentId == comp.id && w.toTerminalId == "U") ||
                                (w.fromComponentId == comp.id && w.fromTerminalId == "U")
                        }
                        .mapNotNull { w ->
                            val otherId = if (w.fromComponentId == comp.id) w.toComponentId else w.fromComponentId
                            components.find { it.id == otherId && it.type == ComponentType.MAIN_POWER_CONTACTS_3P }
                        }
                        .filter { it.isClosedOrPressed || it.tagBinding in newlyEnergizedCoils }
                        .map { it.tagBinding }
                    val isReverse = comp.tagBinding.contains("REV") ||
                        comp.tagBinding.contains("KM2") ||
                        feedingMainTags.any { it.contains("REV") || it.contains("KM2") }
                    val dir = if (!isRunning) MotorDirection.STOPPED
                    else if (isReverse) MotorDirection.COUNTER_CLOCKWISE
                    else MotorDirection.CLOCKWISE
                    comp.copy(isEnergized = isRunning, motorRotationDirection = dir)
                }
                ComponentType.MOTOR_1PHASE -> {
                    val p1 = "${comp.id}:L"
                    val isRunning = p1 in energizedNodes
                    comp.copy(
                        isEnergized = isRunning,
                        motorRotationDirection = if (isRunning) MotorDirection.CLOCKWISE else MotorDirection.STOPPED
                    )
                }
                else -> comp
            }
        }

        // بررسی اینترلاک حفاظتی متقابل (Interlock Violation)
        var isInterlockViolation = false
        if ((newlyEnergizedCoils.contains("KM1") && newlyEnergizedCoils.contains("KM2")) ||
            (newlyEnergizedCoils.contains("KM2") && newlyEnergizedCoils.contains("KM3"))) {
            isInterlockViolation = true
        }
        for (comp in updatedComponents) {
            if (comp.isEnergized && comp.interlockTag.isNotBlank() && comp.interlockTag in newlyEnergizedCoils) {
                isInterlockViolation = true
            }
        }

        // اعمال تحریک روی تیغه‌های وابسته به بوبین‌ها
        val finalComponents = updatedComponents.map { comp ->
            when (comp.type) {
                ComponentType.CONTACTOR_NO_AUX, ComponentType.TIMER_NO_CONTACT, ComponentType.MAIN_POWER_CONTACTS_3P -> {
                    val parentActive = comp.tagBinding.isNotBlank() && comp.tagBinding in newlyEnergizedCoils
                    comp.copy(isClosedOrPressed = parentActive)
                }
                ComponentType.CONTACTOR_NC_AUX, ComponentType.TIMER_NC_CONTACT -> {
                    val parentActive = comp.tagBinding.isNotBlank() && comp.tagBinding in newlyEnergizedCoils
                    comp.copy(isClosedOrPressed = parentActive)
                }
                else -> comp
            }
        }

        // مشخص کردن سیم‌های حامل جریان
        val updatedWires = wires.map { wire ->
            val fromPin = "${wire.fromComponentId}:${wire.fromTerminalId}"
            val toPin = "${wire.toComponentId}:${wire.toTerminalId}"
            val energized = fromPin in energizedNodes || toPin in energizedNodes
            wire.copy(isEnergized = energized)
        }

        // بررسی مدار باز
        val hasLoads = components.any { it.type in listOf(ComponentType.CONTACTOR_COIL, ComponentType.PILOT_LAMP_GREEN, ComponentType.PILOT_LAMP_RED, ComponentType.PILOT_LAMP_YELLOW, ComponentType.MOTOR_3PHASE, ComponentType.MOTOR_1PHASE) }
        val allLoadsUnenergized = finalComponents.none { it.isEnergized }
        val isOpenCircuit = wires.isNotEmpty() && hasLoads && allLoadsUnenergized && !isShortCircuit

        val log = when {
            isShortCircuit -> "خطای اتصال کوتاه مستقیم فاز به نول!"
            isInterlockViolation -> "خطای اینترلاک حفاظتی متقابل!"
            newlyEnergizedCoils.isNotEmpty() -> "بوبین‌های فعال: ${newlyEnergizedCoils.joinToString(", ")}"
            isOpenCircuit -> "حلقه مدار باز است."
            else -> "مدار نرمال"
        }

        val executionTime = System.currentTimeMillis() - startTime
        return SimStepResult(
            updatedComponents = finalComponents,
            updatedWires = updatedWires,
            energizedCoilTags = newlyEnergizedCoils,
            isShortCircuit = isShortCircuit,
            isInterlockViolation = isInterlockViolation,
            isOpenCircuit = isOpenCircuit,
            logMessage = log,
            executionTimeMs = executionTime
        )
    }
}
