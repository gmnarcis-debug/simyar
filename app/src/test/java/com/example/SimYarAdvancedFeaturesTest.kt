package com.example

import com.example.model.CircuitComponent
import com.example.model.ComponentType
import com.example.model.LadderElement
import com.example.model.LadderElementType
import com.example.model.LadderRung
import com.example.model.MotorDirection
import com.example.model.PlcMemory
import com.example.model.WireConnection
import com.example.simulation.CircuitSimulationEngine
import com.example.simulation.PlcLadderEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * تست‌های پیشرفته سناریویی ستاره-مثلث، چپگرد-راستگرد، بی‌متال و حافظه Set و Reset در PLC
 */
class SimYarAdvancedFeaturesTest {

    private lateinit var circuitEngine: CircuitSimulationEngine
    private lateinit var plcEngine: PlcLadderEngine

    @Before
    fun setUp() {
        circuitEngine = CircuitSimulationEngine()
        plcEngine = PlcLadderEngine()
    }

    // راه‌اندازی ستاره-مثلث: در ابتدا کنتاکتور اصلی (KM1) و ستاره (KM2) وصل هستند
    @Test
    fun test01_StarDelta_InitialStateInStarMode() {
        val components = listOf(
            CircuitComponent("l", ComponentType.AC_PHASE, "L", 100f, 100f),
            CircuitComponent("sb_start", ComponentType.PUSH_BUTTON_NO, "Start", 100f, 200f, isClosedOrPressed = true),
            CircuitComponent("km1", ComponentType.CONTACTOR_COIL, "KM1", 100f, 300f, tagBinding = "KM1"),
            CircuitComponent("km2", ComponentType.CONTACTOR_COIL, "KM2_STAR", 250f, 300f, tagBinding = "KM2"),
            CircuitComponent("km3", ComponentType.CONTACTOR_COIL, "KM3_DELTA", 400f, 300f, tagBinding = "KM3", interlockTag = "KM2"),
            CircuitComponent("kt1", ComponentType.TIMER_ON_DELAY_COIL, "KT1", 100f, 400f, tagBinding = "KT1", delaySeconds = 2f),
            CircuitComponent("n", ComponentType.AC_NEUTRAL, "N", 100f, 500f)
        )
        val wires = listOf(
            WireConnection("w1", "l", "L", "sb_start", "13"),
            WireConnection("w2", "sb_start", "14", "km1", "A1"),
            WireConnection("w3", "sb_start", "14", "km2", "A1"),
            WireConnection("w4", "sb_start", "14", "kt1", "A1"),
            WireConnection("w5", "km1", "A2", "n", "N"),
            WireConnection("w6", "km2", "A2", "n", "N"),
            WireConnection("w7", "kt1", "A2", "n", "N")
        )

        val result = circuitEngine.stepSimulation(components, wires, deltaSeconds = 0.1f)
        assertTrue("کنتاکتور اصلی KM1 باید برق‌دار شود", result.energizedCoilTags.contains("KM1"))
        assertTrue("کنتاکتور ستاره KM2 باید برق‌دار شود", result.energizedCoilTags.contains("KM2"))
        assertFalse("کنتاکتور مثلث KM3 در ابتدا نباید فعال باشد", result.energizedCoilTags.contains("KM3"))
    }

    // راه‌اندازی ستاره-مثلث: پایان زمان تایمر و بسته شدن تیغه باز تایمر برای کنتاکتور مثلث
    @Test
    fun test02_StarDelta_TimerCountsAndSwitchesToDeltaMode() {
        val timerCoil = CircuitComponent("kt1", ComponentType.TIMER_ON_DELAY_COIL, "KT1", 100f, 300f, tagBinding = "KT1", delaySeconds = 1f, isEnergized = true)
        val timerNO = CircuitComponent("kt_no", ComponentType.TIMER_NO_CONTACT, "KT1_NO", 100f, 200f, tagBinding = "KT1")
        val km3Coil = CircuitComponent("km3", ComponentType.CONTACTOR_COIL, "KM3", 100f, 400f, tagBinding = "KM3")
        val l = CircuitComponent("l", ComponentType.AC_PHASE, "L", 100f, 100f)
        val n = CircuitComponent("n", ComponentType.AC_NEUTRAL, "N", 100f, 500f)

        val comps = listOf(l, timerCoil, timerNO, km3Coil, n)
        val wires = listOf(
            WireConnection("w1", "l", "L", "kt1", "A1"),
            WireConnection("w2", "kt1", "A2", "n", "N"),
            WireConnection("w3", "l", "L", "kt_no", "13"),
            WireConnection("w4", "kt_no", "14", "km3", "A1"),
            WireConnection("w5", "km3", "A2", "n", "N")
        )

        var currentComps = comps
        var currentWires = wires
        for (i in 1..12) {
            val step = circuitEngine.stepSimulation(currentComps, currentWires, deltaSeconds = 0.1f)
            currentComps = step.updatedComponents
            currentWires = step.updatedWires
        }

        val updatedKm3 = currentComps.find { it.id == "km3" }
        assertNotNull("کنتاکتور مثلث باید موجود باشد", updatedKm3)
        assertTrue("کنتاکتور مثلث KM3 پس از پایان زمان باید وصل شود", updatedKm3!!.isEnergized)
    }

    // ستاره-مثلث: اینترلاک دوطرفه مانع از وصل همزمان ستاره و مثلث می‌شود
    @Test
    fun test03_StarDelta_MutualInterlockPreventsSimultaneousStarAndDelta() {
        val l = CircuitComponent("l", ComponentType.AC_PHASE, "L", 100f, 100f)
        val km2 = CircuitComponent("km2", ComponentType.CONTACTOR_COIL, "KM2_STAR", 100f, 250f, tagBinding = "KM2", interlockTag = "KM3")
        val km3 = CircuitComponent("km3", ComponentType.CONTACTOR_COIL, "KM3_DELTA", 300f, 250f, tagBinding = "KM3", interlockTag = "KM2")
        val n = CircuitComponent("n", ComponentType.AC_NEUTRAL, "N", 100f, 400f)

        val wires = listOf(
            WireConnection("w1", "l", "L", "km2", "A1"),
            WireConnection("w2", "km2", "A2", "n", "N"),
            WireConnection("w3", "l", "L", "km3", "A1"),
            WireConnection("w4", "km3", "A2", "n", "N")
        )

        val result = circuitEngine.stepSimulation(listOf(l, km2, km3, n), wires, deltaSeconds = 0.1f)
        assertTrue("باید خطای اینترلاک ثبت شود", result.isInterlockViolation)
    }

    // چپگرد-راستگرد: فعال شدن راستگرد با KM1 و دوران ساعتگرد موتور
    @Test
    fun test04_ForwardReverse_ForwardEngagementEnergizesKm1() {
        val l = CircuitComponent("l", ComponentType.AC_PHASE, "L", 100f, 100f)
        val startFwd = CircuitComponent("sb_fwd", ComponentType.PUSH_BUTTON_NO, "StartFwd", 100f, 200f, isClosedOrPressed = true)
        val km1Coil = CircuitComponent("km1", ComponentType.CONTACTOR_COIL, "KM1", 100f, 320f, tagBinding = "KM1", interlockTag = "KM2")
        val motor = CircuitComponent("m1", ComponentType.MOTOR_3PHASE, "M1", 100f, 450f, tagBinding = "KM1")
        val n = CircuitComponent("n", ComponentType.AC_NEUTRAL, "N", 100f, 600f)

        val wires = listOf(
            WireConnection("w1", "l", "L", "sb_fwd", "13"),
            WireConnection("w2", "sb_fwd", "14", "km1", "A1"),
            WireConnection("w3", "km1", "A2", "n", "N"),
            WireConnection("w4", "km1", "A1", "m1", "U"),
            WireConnection("w5", "m1", "W", "n", "N")
        )

        val result = circuitEngine.stepSimulation(listOf(l, startFwd, km1Coil, motor, n), wires, deltaSeconds = 0.1f)
        assertTrue("کنتاکتور راستگرد KM1 باید برق‌دار شود", result.energizedCoilTags.contains("KM1"))
        val updatedMotor = result.updatedComponents.find { it.id == "m1" }
        assertEquals("جهت چرخش راستگرد (CLOCKWISE)", MotorDirection.CLOCKWISE, updatedMotor?.motorRotationDirection)
    }

    // حرارتی بی‌متال: تریپ رله مدار فرمان را باز می‌کند
    @Test
    fun test08_ThermalOverload_BimetalTripCutsControlCircuit() {
        val l = CircuitComponent("l", ComponentType.AC_PHASE, "L", 100f, 100f)
        val bimetal = CircuitComponent("fr1", ComponentType.BIMETAL_OVERLOAD, "FR1", 100f, 200f, isClosedOrPressed = true) // تریپ شده
        val sbStart = CircuitComponent("sb1", ComponentType.PUSH_BUTTON_NO, "Start", 100f, 300f, isClosedOrPressed = true)
        val km1 = CircuitComponent("km1", ComponentType.CONTACTOR_COIL, "KM1", 100f, 400f, tagBinding = "KM1")
        val n = CircuitComponent("n", ComponentType.AC_NEUTRAL, "N", 100f, 500f)

        val wires = listOf(
            WireConnection("w1", "l", "L", "fr1", "95"),
            WireConnection("w2", "fr1", "96", "sb1", "13"),
            WireConnection("w3", "sb1", "14", "km1", "A1"),
            WireConnection("w4", "km1", "A2", "n", "N")
        )

        val result = circuitEngine.stepSimulation(listOf(l, bimetal, sbStart, km1, n), wires, deltaSeconds = 0.1f)
        assertFalse("با تریپ بی‌متال مدار نباید وصل شود", result.energizedCoilTags.contains("KM1"))
    }

    // تست پایداری حافظه Set و Reset در PLC
    @Test
    fun test10_PlcLadder_SetAndResetCoilMemoryPersistence() {
        val memory = PlcMemory()
        val setRung = LadderRung(
            id = "r1",
            rungNumber = 1,
            contacts = listOf(LadderElement("c1", LadderElementType.NO_CONTACT, "I0.0")),
            coils = listOf(LadderElement("q1", LadderElementType.SET_COIL, "Q0.0"))
        )
        val resetRung = LadderRung(
            id = "r2",
            rungNumber = 2,
            contacts = listOf(LadderElement("c2", LadderElementType.NO_CONTACT, "I0.1")),
            coils = listOf(LadderElement("q2", LadderElementType.RESET_COIL, "Q0.0"))
        )
        val rungs = listOf(setRung, resetRung)

        memory.inputs["I0.0"] = true
        memory.inputs["I0.1"] = false
        val (rungsAfterSet, memAfterSet) = plcEngine.executeCycle(rungs, memory)
        assertTrue("خروجی Q0.0 باید Set شود", memAfterSet.outputs["Q0.0"] == true)

        memAfterSet.inputs["I0.0"] = false
        val (_, memAfterHold) = plcEngine.executeCycle(rungsAfterSet, memAfterSet)
        assertTrue("خروجی Q0.0 باید روشن بماند", memAfterHold.outputs["Q0.0"] == true)

        memAfterHold.inputs["I0.1"] = true
        val (_, memAfterReset) = plcEngine.executeCycle(rungs, memAfterHold)
        assertFalse("خروجی Q0.0 باید ریست و خاموش شود", memAfterReset.outputs["Q0.0"] == true)
    }
}
