package com.example

import com.example.model.CircuitComponent
import com.example.model.ComponentType
import com.example.model.MotorDirection
import com.example.model.WireConnection
import com.example.simulation.CircuitSimulationEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CircuitSimulationEngineTest {

    private lateinit var engine: CircuitSimulationEngine

    @Before
    fun setUp() {
        engine = CircuitSimulationEngine()
    }

    // مدار بدون المان
    @Test
    fun test01_EmptyCircuit() {
        val result = engine.stepSimulation(emptyList(), emptyList())
        assertTrue("مدار خالی نباید اتصال کوتاه باشد", !result.isShortCircuit)
        assertTrue("مدار خالی نباید بوبین فعال داشته باشد", result.energizedCoilTags.isEmpty())
        assertFalse("نباید اینترلاک رخ دهد", result.isInterlockViolation)
    }

    // دو منبع فاز و نول بدون سیم
    @Test
    fun test02_SourcesWithoutWires() {
        val components = listOf(
            CircuitComponent("l", ComponentType.AC_PHASE, "L", 100f, 100f),
            CircuitComponent("n", ComponentType.AC_NEUTRAL, "N", 100f, 200f)
        )
        val result = engine.stepSimulation(components, emptyList())
        assertFalse("بدون سیم اتصال کوتاه رخ نمی‌دهد", result.isShortCircuit)
        assertEquals("هیچ بوبینی نباید روشن باشد", 0, result.energizedCoilTags.size)
    }

    // اتصال مستقیم فاز به نول (اتصال کوتاه)
    @Test
    fun test03_DirectShortCircuit() {
        val components = listOf(
            CircuitComponent("l", ComponentType.AC_PHASE, "L", 100f, 100f),
            CircuitComponent("n", ComponentType.AC_NEUTRAL, "N", 100f, 200f)
        )
        val wires = listOf(
            WireConnection("w1", "l", "L", "n", "N")
        )
        val result = engine.stepSimulation(components, wires)
        assertTrue("باید اتصال کوتاه مستقیم تشخیص داده شود", result.isShortCircuit)
    }

    // روشن شدن چراغ سیگنال بین فاز و نول
    @Test
    fun test04_PilotLampActivation() {
        val components = listOf(
            CircuitComponent("l", ComponentType.AC_PHASE, "L", 100f, 100f),
            CircuitComponent("hl", ComponentType.PILOT_LAMP_GREEN, "HL1", 100f, 200f),
            CircuitComponent("n", ComponentType.AC_NEUTRAL, "N", 100f, 300f)
        )
        val wires = listOf(
            WireConnection("w1", "l", "L", "hl", "X1"),
            WireConnection("w2", "hl", "X2", "n", "N")
        )
        val result = engine.stepSimulation(components, wires)
        val lamp = result.updatedComponents.find { it.id == "hl" }
        assertNotNull("چراغ باید وجود داشته باشد", lamp)
        assertTrue("چراغ سیگنال باید روشن باشد", lamp!!.isEnergized)
    }

    // شستی استارت NO در حالت باز (بوبین خاموش)
    @Test
    fun test05_StartButtonOpen() {
        val components = listOf(
            CircuitComponent("l", ComponentType.AC_PHASE, "L", 100f, 100f),
            CircuitComponent("sb", ComponentType.PUSH_BUTTON_NO, "SB1", 100f, 200f, isClosedOrPressed = false),
            CircuitComponent("km", ComponentType.CONTACTOR_COIL, "KM1", 100f, 300f, tagBinding = "KM1"),
            CircuitComponent("n", ComponentType.AC_NEUTRAL, "N", 100f, 400f)
        )
        val wires = listOf(
            WireConnection("w1", "l", "L", "sb", "13"),
            WireConnection("w2", "sb", "14", "km", "A1"),
            WireConnection("w3", "km", "A2", "n", "N")
        )
        val result = engine.stepSimulation(components, wires)
        assertFalse("بوبین نباید فعال باشد", result.energizedCoilTags.contains("KM1"))
    }

    // شستی استارت NO در حالت فشرده (بوبین روشن)
    @Test
    fun test06_StartButtonPressed() {
        val components = listOf(
            CircuitComponent("l", ComponentType.AC_PHASE, "L", 100f, 100f),
            CircuitComponent("sb", ComponentType.PUSH_BUTTON_NO, "SB1", 100f, 200f, isClosedOrPressed = true),
            CircuitComponent("km", ComponentType.CONTACTOR_COIL, "KM1", 100f, 300f, tagBinding = "KM1"),
            CircuitComponent("n", ComponentType.AC_NEUTRAL, "N", 100f, 400f)
        )
        val wires = listOf(
            WireConnection("w1", "l", "L", "sb", "13"),
            WireConnection("w2", "sb", "14", "km", "A1"),
            WireConnection("w3", "km", "A2", "n", "N")
        )
        val result = engine.stepSimulation(components, wires)
        assertTrue("بوبین KM1 باید فعال شده باشد", result.energizedCoilTags.contains("KM1"))
    }

    // شستی استپ NC در حالت فشرده (مدار قطع)
    @Test
    fun test07_StopButtonPressedBreaksCircuit() {
        val components = listOf(
            CircuitComponent("l", ComponentType.AC_PHASE, "L", 100f, 100f),
            CircuitComponent("sb_stop", ComponentType.PUSH_BUTTON_NC, "Stop", 100f, 200f, isClosedOrPressed = true), // فشرده = تیغه باز
            CircuitComponent("km", ComponentType.CONTACTOR_COIL, "KM1", 100f, 300f, tagBinding = "KM1"),
            CircuitComponent("n", ComponentType.AC_NEUTRAL, "N", 100f, 400f)
        )
        val wires = listOf(
            WireConnection("w1", "l", "L", "sb_stop", "21"),
            WireConnection("w2", "sb_stop", "22", "km", "A1"),
            WireConnection("w3", "km", "A2", "n", "N")
        )
        val result = engine.stepSimulation(components, wires)
        assertFalse("با فشردن استپ بوبین نباید فعال باشد", result.energizedCoilTags.contains("KM1"))
    }

    // تست خودنگهدار کامل (Self-Hold Latch)
    @Test
    fun test08_FullSelfHoldContactor() {
        val components = listOf(
            CircuitComponent("l", ComponentType.AC_PHASE, "L", 100f, 100f),
            CircuitComponent("sb_start", ComponentType.PUSH_BUTTON_NO, "Start", 100f, 200f, isClosedOrPressed = true),
            CircuitComponent("km_aux", ComponentType.CONTACTOR_NO_AUX, "KM1 Aux", 200f, 200f, tagBinding = "KM1"),
            CircuitComponent("km_coil", ComponentType.CONTACTOR_COIL, "KM1 Coil", 100f, 300f, tagBinding = "KM1"),
            CircuitComponent("n", ComponentType.AC_NEUTRAL, "N", 100f, 400f)
        )
        val wires = listOf(
            WireConnection("w1", "l", "L", "sb_start", "13"),
            WireConnection("w2", "l", "L", "km_aux", "13"),
            WireConnection("w3", "sb_start", "14", "km_coil", "A1"),
            WireConnection("w4", "km_aux", "14", "km_coil", "A1"),
            WireConnection("w5", "km_coil", "A2", "n", "N")
        )
        val step1 = engine.stepSimulation(components, wires)
        assertTrue(step1.energizedCoilTags.contains("KM1"))

        // رها کردن شستی استارت (باید با تیغه کمکی خودنگهدار روشن بماند)
        val step2Comps = step1.updatedComponents.map {
            if (it.id == "sb_start") it.copy(isClosedOrPressed = false) else it
        }
        val step2 = engine.stepSimulation(step2Comps, wires)
        assertTrue("کنتاکتور با خودنگهدار باید روشن بماند", step2.energizedCoilTags.contains("KM1"))
    }

    // تریپ بی‌متال حرارتی (Overload Trip)
    @Test
    fun test09_BimetalOverloadTrip() {
        val components = listOf(
            CircuitComponent("l", ComponentType.AC_PHASE, "L", 100f, 100f),
            CircuitComponent("fr", ComponentType.BIMETAL_OVERLOAD, "FR1", 100f, 200f, isClosedOrPressed = true), // تریپ شده = باز
            CircuitComponent("km", ComponentType.CONTACTOR_COIL, "KM1", 100f, 300f, tagBinding = "KM1"),
            CircuitComponent("n", ComponentType.AC_NEUTRAL, "N", 100f, 400f)
        )
        val wires = listOf(
            WireConnection("w1", "l", "L", "fr", "95"),
            WireConnection("w2", "fr", "96", "km", "A1"),
            WireConnection("w3", "km", "A2", "n", "N")
        )
        val result = engine.stepSimulation(components, wires)
        assertFalse("با تریپ بی‌متال بوبین باید قطع شود", result.energizedCoilTags.contains("KM1"))
    }

    // شستی اضطراری قارچی (E-Stop)
    @Test
    fun test10_EmergencyStopActivation() {
        val components = listOf(
            CircuitComponent("l", ComponentType.AC_PHASE, "L", 100f, 100f),
            CircuitComponent("estop", ComponentType.EMERGENCY_STOP, "E-Stop", 100f, 200f, isClosedOrPressed = true),
            CircuitComponent("km", ComponentType.CONTACTOR_COIL, "KM1", 100f, 300f, tagBinding = "KM1"),
            CircuitComponent("n", ComponentType.AC_NEUTRAL, "N", 100f, 400f)
        )
        val wires = listOf(
            WireConnection("w1", "l", "L", "estop", "1"),
            WireConnection("w2", "estop", "2", "km", "A1"),
            WireConnection("w3", "km", "A2", "n", "N")
        )
        val result = engine.stepSimulation(components, wires)
        assertFalse("با فشردن شستی قارچی بوبین قطع می‌شود", result.energizedCoilTags.contains("KM1"))
    }

    // کلید مینیاتوری MCB در حالت قطع
    @Test
    fun test11_CircuitBreakerOpen() {
        val components = listOf(
            CircuitComponent("l", ComponentType.AC_PHASE, "L", 100f, 100f),
            CircuitComponent("mcb", ComponentType.CIRCUIT_BREAKER_MCB, "QF1", 100f, 200f, isClosedOrPressed = false),
            CircuitComponent("hl", ComponentType.PILOT_LAMP_GREEN, "HL1", 100f, 300f),
            CircuitComponent("n", ComponentType.AC_NEUTRAL, "N", 100f, 400f)
        )
        val wires = listOf(
            WireConnection("w1", "l", "L", "mcb", "IN"),
            WireConnection("w2", "mcb", "OUT", "hl", "X1"),
            WireConnection("w3", "hl", "X2", "n", "N")
        )
        val result = engine.stepSimulation(components, wires)
        val lamp = result.updatedComponents.find { it.id == "hl" }
        assertFalse("چراغ باید خاموش باشد", lamp!!.isEnergized)
    }

    // کلید مینیاتوری MCB در حالت وصل
    @Test
    fun test12_CircuitBreakerClosed() {
        val components = listOf(
            CircuitComponent("l", ComponentType.AC_PHASE, "L", 100f, 100f),
            CircuitComponent("mcb", ComponentType.CIRCUIT_BREAKER_MCB, "QF1", 100f, 200f, isClosedOrPressed = true),
            CircuitComponent("hl", ComponentType.PILOT_LAMP_GREEN, "HL1", 100f, 300f),
            CircuitComponent("n", ComponentType.AC_NEUTRAL, "N", 100f, 400f)
        )
        val wires = listOf(
            WireConnection("w1", "l", "L", "mcb", "IN"),
            WireConnection("w2", "mcb", "OUT", "hl", "X1"),
            WireConnection("w3", "hl", "X2", "n", "N")
        )
        val result = engine.stepSimulation(components, wires)
        val lamp = result.updatedComponents.find { it.id == "hl" }
        assertTrue("چراغ باید روشن باشد", lamp!!.isEnergized)
    }

    // نقض اینترلاک متقابل
    @Test
    fun test13_InterlockViolationDetection() {
        val components = listOf(
            CircuitComponent("l", ComponentType.AC_PHASE, "L", 100f, 100f),
            CircuitComponent("km1", ComponentType.CONTACTOR_COIL, "KM1", 100f, 200f, tagBinding = "KM1"),
            CircuitComponent("km2", ComponentType.CONTACTOR_COIL, "KM2", 200f, 200f, tagBinding = "KM2"),
            CircuitComponent("n", ComponentType.AC_NEUTRAL, "N", 150f, 300f)
        )
        val wires = listOf(
            WireConnection("w1", "l", "L", "km1", "A1"),
            WireConnection("w2", "km1", "A2", "n", "N"),
            WireConnection("w3", "l", "L", "km2", "A1"),
            WireConnection("w4", "km2", "A2", "n", "N")
        )
        val result = engine.stepSimulation(components, wires)
        assertTrue("باید خطای اینترلاک بدهد", result.isInterlockViolation)
    }

    // تایمر تاخیر در وصل (ON-Delay Timer TON)
    @Test
    fun test14_TimerOnDelayAccumulation() {
        val timer = CircuitComponent(
            id = "kt",
            type = ComponentType.TIMER_ON_DELAY_COIL,
            label = "KT1",
            x = 100f,
            y = 200f,
            tagBinding = "KT1",
            delaySeconds = 3f,
            currentTimerProgress = 0f
        )
        val components = listOf(
            CircuitComponent("l", ComponentType.AC_PHASE, "L", 100f, 100f),
            timer,
            CircuitComponent("n", ComponentType.AC_NEUTRAL, "N", 100f, 300f)
        )
        val wires = listOf(
            WireConnection("w1", "l", "L", "kt", "A1"),
            WireConnection("w2", "kt", "A2", "n", "N")
        )

        val step1 = engine.stepSimulation(components, wires, deltaSeconds = 1f)
        val t1 = step1.updatedComponents.find { it.id == "kt" }!!
        assertEquals(1f, t1.currentTimerProgress, 0.01f)
        assertFalse("هنوز ۳ ثانیه نشده پس فعال نیست", t1.isEnergized)

        val step2 = engine.stepSimulation(step1.updatedComponents, wires, deltaSeconds = 2.5f)
        val t2 = step2.updatedComponents.find { it.id == "kt" }!!
        assertTrue("تایمر پس از پایان زمان باید فعال شود", t2.isEnergized)
        assertTrue(step2.energizedCoilTags.contains("KT1"))
    }

    // ریست شدن تایمر تاخیر در وصل با قطع تغذیه
    @Test
    fun test15_TimerOnDelayResetOnDeenergize() {
        val timer = CircuitComponent(
            id = "kt",
            type = ComponentType.TIMER_ON_DELAY_COIL,
            label = "KT1",
            x = 100f,
            y = 200f,
            tagBinding = "KT1",
            delaySeconds = 3f,
            currentTimerProgress = 2f
        )
        val components = listOf(
            CircuitComponent("l", ComponentType.AC_PHASE, "L", 100f, 100f),
            timer,
            CircuitComponent("n", ComponentType.AC_NEUTRAL, "N", 100f, 300f)
        )
        val result = engine.stepSimulation(components, emptyList(), deltaSeconds = 0.1f)
        val t = result.updatedComponents.find { it.id == "kt" }!!
        assertEquals("پیشرفت تایمر باید صفر شود", 0f, t.currentTimerProgress, 0.01f)
    }

    // میکروسوئیچ باز (Limit Switch NO)
    @Test
    fun test16_LimitSwitchNO() {
        val components = listOf(
            CircuitComponent("l", ComponentType.AC_PHASE, "L", 100f, 100f),
            CircuitComponent("sq", ComponentType.LIMIT_SWITCH_NO, "SQ1", 100f, 200f, isClosedOrPressed = true),
            CircuitComponent("hl", ComponentType.PILOT_LAMP_GREEN, "HL1", 100f, 300f),
            CircuitComponent("n", ComponentType.AC_NEUTRAL, "N", 100f, 400f)
        )
        val wires = listOf(
            WireConnection("w1", "l", "L", "sq", "IN"),
            WireConnection("w2", "sq", "OUT", "hl", "X1"),
            WireConnection("w3", "hl", "X2", "n", "N")
        )
        val result = engine.stepSimulation(components, wires)
        val lamp = result.updatedComponents.find { it.id == "hl" }!!
        assertTrue("میکروسوئیچ NO با تحریک باید چراغ را روشن کند", lamp.isEnergized)
    }

    // کلید سلکتوری دوحالته
    @Test
    fun test17_SelectorSwitch2Pos() {
        val components = listOf(
            CircuitComponent("l", ComponentType.AC_PHASE, "L", 100f, 100f),
            CircuitComponent("sa", ComponentType.SELECTOR_SWITCH_2POS, "SA1", 100f, 200f, isClosedOrPressed = true),
            CircuitComponent("km", ComponentType.CONTACTOR_COIL, "KM1", 100f, 300f, tagBinding = "KM1"),
            CircuitComponent("n", ComponentType.AC_NEUTRAL, "N", 100f, 400f)
        )
        val wires = listOf(
            WireConnection("w1", "l", "L", "sa", "IN"),
            WireConnection("w2", "sa", "OUT", "km", "A1"),
            WireConnection("w3", "km", "A2", "n", "N")
        )
        val result = engine.stepSimulation(components, wires)
        assertTrue("سلکتور در حالت وصل باید بوبین را برق‌دار کند", result.energizedCoilTags.contains("KM1"))
    }

    // جهت چرخش موتور راستگرد (CW)
    @Test
    fun test18_MotorClockwiseRotation() {
        val components = listOf(
            CircuitComponent("l", ComponentType.AC_PHASE, "L", 100f, 100f),
            CircuitComponent("m", ComponentType.MOTOR_3PHASE, "M1", 100f, 200f, tagBinding = "KM1")
        )
        val wires = listOf(
            WireConnection("w1", "l", "L", "m", "U")
        )
        val result = engine.stepSimulation(components, wires)
        val motor = result.updatedComponents.find { it.id == "m" }!!
        assertTrue("موتور باید روشن باشد", motor.isEnergized)
        assertEquals("جهت چرخش راستگرد", MotorDirection.CLOCKWISE, motor.motorRotationDirection)
    }

    // جهت چرخش موتور چپگرد (CCW)
    @Test
    fun test19_MotorCounterClockwiseRotation() {
        val components = listOf(
            CircuitComponent("l", ComponentType.AC_PHASE, "L", 100f, 100f),
            CircuitComponent("m", ComponentType.MOTOR_3PHASE, "M1", 100f, 200f, tagBinding = "KM2_REV")
        )
        val wires = listOf(
            WireConnection("w1", "l", "L", "m", "U")
        )
        val result = engine.stepSimulation(components, wires)
        val motor = result.updatedComponents.find { it.id == "m" }!!
        assertTrue(motor.isEnergized)
        assertEquals("موتور با تگ REV باید چپگرد شود", MotorDirection.COUNTER_CLOCKWISE, motor.motorRotationDirection)
    }

    // مدار منبع تغذیه جریان مستقیم DC
    @Test
    fun test20_DCPowerSupplyLoop() {
        val components = listOf(
            CircuitComponent("dc_plus", ComponentType.DC_PLUS, "+24V", 100f, 100f),
            CircuitComponent("hl", ComponentType.PILOT_LAMP_YELLOW, "HL1", 100f, 200f),
            CircuitComponent("dc_minus", ComponentType.DC_MINUS, "0V", 100f, 300f)
        )
        val wires = listOf(
            WireConnection("w1", "dc_plus", "+24V", "hl", "X1"),
            WireConnection("w2", "hl", "X2", "dc_minus", "0V")
        )
        val result = engine.stepSimulation(components, wires)
        val lamp = result.updatedComponents.find { it.id == "hl" }!!
        assertTrue("حلقه تغذیه DC باید لامپ را روشن کند", lamp.isEnergized)
    }

    // مدار باز (Open Circuit)
    @Test
    fun test21_HangingWireOpenCircuit() {
        val components = listOf(
            CircuitComponent("l", ComponentType.AC_PHASE, "L", 100f, 100f),
            CircuitComponent("hl", ComponentType.PILOT_LAMP_RED, "HL1", 100f, 200f)
        )
        val wires = listOf(
            WireConnection("w1", "l", "L", "hl", "X1")
        )
        val result = engine.stepSimulation(components, wires)
        val lamp = result.updatedComponents.find { it.id == "hl" }!!
        assertFalse("لامپ بدون نول روشن نمی‌شود", lamp.isEnergized)
        assertTrue("باید مدار باز اعلام شود", result.isOpenCircuit)
    }

    // تایمر تاخیر در قطع (OFF-Delay Timer TOF)
    @Test
    fun test22_TimerOffDelayHoldsAndReleases() {
        val components = listOf(
            CircuitComponent("l", ComponentType.AC_PHASE, "L", 100f, 100f),
            CircuitComponent("sa", ComponentType.SELECTOR_SWITCH_2POS, "SA1", 100f, 180f, isClosedOrPressed = true),
            CircuitComponent("kt", ComponentType.TIMER_OFF_DELAY_COIL, "KT1", 100f, 260f, tagBinding = "KT1", delaySeconds = 3f),
            CircuitComponent("n", ComponentType.AC_NEUTRAL, "N", 100f, 340f)
        )
        val wires = listOf(
            WireConnection("w1", "l", "L", "sa", "IN"),
            WireConnection("w2", "sa", "OUT", "kt", "A1"),
            WireConnection("w3", "kt", "A2", "n", "N")
        )

        val stepOn = engine.stepSimulation(components, wires, deltaSeconds = 0.5f)
        assertTrue("تایمر TOF هنگام تغذیه بلافاصله فعال می‌شود", stepOn.energizedCoilTags.contains("KT1"))

        val droppedComps = stepOn.updatedComponents.map {
            if (it.id == "sa") it.copy(isClosedOrPressed = false) else it
        }
        val stepHold = engine.stepSimulation(droppedComps, wires, deltaSeconds = 1.5f)
        assertTrue("تایمر TOF باید تا پایان ۳ ثانیه وصل بماند", stepHold.energizedCoilTags.contains("KT1"))

        val stepExpired = engine.stepSimulation(stepHold.updatedComponents, wires, deltaSeconds = 2.0f)
        assertFalse("پس از اتمام تاخیر قطع، تایمر TOF باید خاموش شود", stepExpired.energizedCoilTags.contains("KT1"))
    }

    // سنسور مجاورتی سه‌سیمه PNP
    @Test
    fun test23_ProximitySensor3WirePnpLoop() {
        val components = listOf(
            CircuitComponent("dc_p", ComponentType.DC_PLUS, "+24V", 100f, 50f),
            CircuitComponent("bk1", ComponentType.PROXIMITY_SENSOR, "BK1", 100f, 150f, isClosedOrPressed = false),
            CircuitComponent("km1", ComponentType.CONTACTOR_COIL, "KM1", 250f, 250f, tagBinding = "KM1"),
            CircuitComponent("dc_m", ComponentType.DC_MINUS, "0V", 100f, 350f)
        )
        val wires = listOf(
            WireConnection("w1", "dc_p", "+24V", "bk1", "V+"),
            WireConnection("w2", "bk1", "GND", "dc_m", "0V"),
            WireConnection("w3", "bk1", "OUT", "km1", "A1"),
            WireConnection("w4", "km1", "A2", "dc_m", "0V")
        )

        val idle = engine.stepSimulation(components, wires, 0.1f)
        assertFalse("سنسور بدون تحریک نباید خروجی بدهد", idle.energizedCoilTags.contains("KM1"))

        val triggered = engine.stepSimulation(
            components.map { if (it.id == "bk1") it.copy(isClosedOrPressed = true) else it },
            wires,
            0.1f
        )
        assertTrue("سنسور تحریک‌شده باید بوبین را فعال کند", triggered.energizedCoilTags.contains("KM1"))
    }
}

