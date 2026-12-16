package com.example

import com.example.model.AcademyLesson
import com.example.model.AcademyLessonsData
import com.example.model.ComponentType
import com.example.model.PlcMemory
import com.example.simulation.CircuitSimulationEngine
import com.example.simulation.PlcLadderEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** شبیه‌سازی هم‌زمان PLC و مدار برای آزمایش‌های ۱۰۶ تا ۱۱۱ (همان منطق ViewModel). */
class PlcLinkedLessonsTest {

    private class Rig(val lesson: AcademyLesson) {
        val circuit = CircuitSimulationEngine()
        val plc = PlcLadderEngine()
        var comps = lesson.initialProject.components
        var wires = lesson.initialProject.wires
        var rungs = lesson.plcProgram
        var mem = PlcMemory()
        var shortSeen = false
        var interlockSeen = false

        private val nonInput = setOf(
            ComponentType.CONTACTOR_COIL, ComponentType.TIMER_ON_DELAY_COIL, ComponentType.TIMER_OFF_DELAY_COIL,
            ComponentType.PILOT_LAMP_GREEN, ComponentType.PILOT_LAMP_RED, ComponentType.PILOT_LAMP_YELLOW,
            ComponentType.ALARM_BUZZER
        )

        fun set(id: String, v: Boolean) {
            comps = comps.map { if (it.id == id) it.copy(isClosedOrPressed = v) else it }
        }

        fun tick(seconds: Double) {
            repeat(Math.round(seconds / 0.05).toInt()) {
                val res = plc.executeCycle(rungs, mem, cycleDeltaSeconds = 0.05f)
                rungs = res.first
                mem = res.second
                val r = circuit.stepSimulation(comps, wires, 0.05f, mem.outputs)
                comps = r.updatedComponents
                wires = r.updatedWires
                if (r.isShortCircuit) shortSeen = true
                if (r.isInterlockViolation) interlockSeen = true
                val inputs = mem.inputs.toMutableMap()
                var changed = false
                for (c in comps) {
                    if (c.type in nonInput) continue
                    val tag = c.plcTagBinding.trim().uppercase()
                    if (!tag.startsWith("I")) continue
                    if (inputs[tag] != c.isClosedOrPressed) {
                        inputs[tag] = c.isClosedOrPressed
                        changed = true
                    }
                }
                if (changed) mem = mem.copy(inputs = inputs)
            }
        }

        fun pulse(id: String) {
            set(id, true); tick(0.3); set(id, false); tick(0.3)
        }

        fun on(id: String) = comps.first { it.id == id }.isEnergized
    }

    private fun rig(id: Int) = Rig(AcademyLessonsData.lessons.first { it.id == id })

    @Test
    fun plcLinkedLessonsCarryTheirOwnLadderProgramAndAreVipOnly() {
        (106..111).forEach { id ->
            val l = AcademyLessonsData.lessons.first { it.id == id }
            assertTrue("Lesson $id needs a ladder program", l.plcProgram.isNotEmpty())
            assertTrue("Lesson $id must be VIP", l.isVipOnly)
        }
    }

    @Test
    fun lesson106StartLatchesCoilLampAndAuxThenSecondStageAfterFiveSeconds() {
        val r = rig(106)
        r.tick(1.0)
        assertFalse(r.on("km1"))
        r.pulse("sb_start")
        assertTrue(r.on("km1")); assertTrue(r.on("hl_run")); assertTrue(r.on("hl_aux")); assertFalse(r.on("ka1"))
        r.tick(5.5)
        assertTrue(r.on("ka1"))
        r.pulse("sb_stop"); r.tick(0.5)
        assertFalse(r.on("km1")); assertFalse(r.on("hl_run")); assertFalse(r.on("ka1"))
        assertFalse(r.shortSeen); assertFalse(r.interlockSeen)
    }

    @Test
    fun lesson107FlasherTogglesOnlyWhileEnabled() {
        val r = rig(107)
        r.tick(2.0)
        assertFalse(r.on("hl_flash"))
        r.set("sa_en", true)
        var transitions = 0
        var last = r.on("hl_flash")
        repeat(100) {
            r.tick(0.05)
            val now = r.on("hl_flash")
            if (now != last) { transitions++; last = now }
        }
        assertTrue("expected flashing, got $transitions transitions", transitions >= 4)
        r.set("sa_en", false); r.tick(3.0)
        assertFalse(r.on("hl_flash"))
    }

    @Test
    fun lesson108CounterReachesFiveAndResets() {
        val r = rig(108)
        repeat(4) { r.pulse("sq_part") }
        assertFalse(r.on("hl_full"))
        r.pulse("sq_part")
        assertTrue(r.on("hl_full"))
        r.pulse("sb_rst")
        assertFalse(r.on("hl_full"))
    }

    @Test
    fun lesson109PlcDrivesCircuitTimerWithThreeSecondDelay() {
        val r = rig(109)
        r.set("sa_en", true); r.tick(2.0)
        assertFalse(r.on("hl_done"))
        r.tick(1.5)
        assertTrue(r.on("hl_done"))
        r.set("sa_en", false); r.tick(0.5)
        assertFalse(r.on("hl_done")); assertFalse(r.on("kt1"))
    }

    @Test
    fun lesson110ForwardReverseInterlockHolds() {
        val r = rig(110)
        r.pulse("sb_fwd")
        assertTrue(r.on("km1")); assertTrue(r.on("hl_fwd")); assertFalse(r.on("km2"))
        r.pulse("sb_rev")
        assertTrue(r.on("km1")); assertFalse(r.on("km2"))
        r.pulse("sb_stop")
        assertFalse(r.on("km1"))
        r.pulse("sb_rev")
        assertTrue(r.on("km2")); assertTrue(r.on("hl_rev")); assertFalse(r.on("km1"))
        assertFalse(r.interlockSeen); assertFalse(r.shortSeen)
    }

    @Test
    fun lesson111AuxContactFeedbackReachesPlcInput() {
        val r = rig(111)
        r.tick(0.5)
        assertFalse(r.on("hl_ok"))
        r.pulse("sb_start")
        assertTrue(r.on("km1"))
        assertEquals(true, r.mem.inputs["I0.2"])
        assertTrue(r.on("hl_ok"))
        r.pulse("sb_stop"); r.tick(0.5)
        assertFalse(r.on("km1")); assertFalse(r.on("hl_ok"))
        assertTrue(r.mem.inputs["I0.2"] != true)
    }
}
