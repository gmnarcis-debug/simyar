package com.example

import com.example.model.AcademyLessonsData
import com.example.model.CircuitComponent
import com.example.model.ComponentType
import com.example.model.DefaultCircuitTemplates
import com.example.model.WireConnection
import com.example.simulation.CircuitDiagnosticAnalyzer
import com.example.simulation.CircuitSimulationEngine
import com.example.simulation.DiagnosticSeverity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CircuitDiagnosticAnalyzerTest {

    private val engine = CircuitSimulationEngine()
    private val analyzer = CircuitDiagnosticAnalyzer()

    @Test
    fun emptyCanvasProducesClearCauseAndSolution() {
        val sim = engine.stepSimulation(emptyList(), emptyList())
        val report = analyzer.analyze(emptyList(), emptyList(), sim)

        assertFalse(report.isCircuitValid)
        assertEquals(DiagnosticSeverity.ERROR, report.severity)
        assertTrue(report.issues.any { it.code == "EMPTY_CIRCUIT" })
        assertTrue(report.issues.first().cause.isNotBlank())
        assertTrue(report.issues.first().solution.isNotBlank())
    }

    @Test
    fun componentsWithoutWiresProducesNoWiresError() {
        val comps = listOf(
            CircuitComponent("l1", ComponentType.AC_PHASE, "فاز L", 100f, 100f),
            CircuitComponent("n1", ComponentType.AC_NEUTRAL, "نول N", 100f, 200f)
        )
        val sim = engine.stepSimulation(comps, emptyList())
        val report = analyzer.analyze(comps, emptyList(), sim)

        assertFalse(report.isCircuitValid)
        assertTrue(report.issues.any { it.code == "NO_WIRES" })
    }

    @Test
    fun directShortCircuitReportsExactCauseAndFix() {
        val comps = listOf(
            CircuitComponent("l1", ComponentType.AC_PHASE, "فاز L", 100f, 100f),
            CircuitComponent("n1", ComponentType.AC_NEUTRAL, "نول N", 100f, 200f)
        )
        val wires = listOf(WireConnection("w1", "l1", "L", "n1", "N"))
        val sim = engine.stepSimulation(comps, wires)
        val report = analyzer.analyze(comps, wires, sim)

        assertFalse(report.isCircuitValid)
        val issue = report.issues.first { it.code == "SHORT_CIRCUIT" }
        assertTrue(issue.cause.contains("مصرف‌کننده"))
        assertTrue(issue.solution.contains("سری"))
    }

    @Test
    fun potentialShortCircuitBehindOpenPushButtonIsDetectedBeforePress() {
        val comps = listOf(
            CircuitComponent("l1", ComponentType.AC_PHASE, "فاز L", 100f, 100f),
            CircuitComponent("sb1", ComponentType.PUSH_BUTTON_NO, "استارت SB1", 100f, 200f),
            CircuitComponent("hl1", ComponentType.PILOT_LAMP_GREEN, "HL1", 250f, 200f),
            CircuitComponent("n1", ComponentType.AC_NEUTRAL, "نول N", 100f, 300f)
        )
        // شستی استارت به اشتباه مستقیم بین فاز و نول بسته شده
        val wires = listOf(
            WireConnection("w1", "l1", "L", "sb1", "13"),
            WireConnection("w2", "sb1", "14", "n1", "N"),
            WireConnection("w3", "l1", "L", "hl1", "X1"),
            WireConnection("w4", "hl1", "X2", "n1", "N")
        )
        val sim = engine.stepSimulation(comps, wires)
        val report = analyzer.analyze(comps, wires, sim)

        assertFalse(report.isCircuitValid)
        assertTrue(report.issues.any { it.code == "POTENTIAL_SHORT_CIRCUIT" })
    }

    @Test
    fun interlockViolationReportsBothCoilsAndSolution() {
        val comps = listOf(
            CircuitComponent("l1", ComponentType.AC_PHASE, "L", 100f, 100f),
            CircuitComponent("km1", ComponentType.CONTACTOR_COIL, "KM1", 100f, 200f, tagBinding = "KM1"),
            CircuitComponent("km2", ComponentType.CONTACTOR_COIL, "KM2", 200f, 200f, tagBinding = "KM2"),
            CircuitComponent("n1", ComponentType.AC_NEUTRAL, "N", 150f, 300f)
        )
        val wires = listOf(
            WireConnection("w1", "l1", "L", "km1", "A1"),
            WireConnection("w2", "km1", "A2", "n1", "N"),
            WireConnection("w3", "l1", "L", "km2", "A1"),
            WireConnection("w4", "km2", "A2", "n1", "N")
        )
        val sim = engine.stepSimulation(comps, wires)
        val report = analyzer.analyze(comps, wires, sim)

        assertFalse(report.isCircuitValid)
        val issue = report.issues.first { it.code == "INTERLOCK_VIOLATION" }
        assertTrue(issue.cause.contains("KM1"))
        assertTrue(issue.cause.contains("KM2"))
        assertTrue(issue.solution.contains("NC"))
    }

    @Test
    fun unwiredTerminalAndMissingNeutralAreDiagnosedAccurately() {
        val comps = listOf(
            CircuitComponent("l1", ComponentType.AC_PHASE, "فاز L", 100f, 100f),
            CircuitComponent("hl1", ComponentType.PILOT_LAMP_RED, "چراغ هشدار", 100f, 200f)
        )
        val wires = listOf(WireConnection("w1", "l1", "L", "hl1", "X1"))
        val sim = engine.stepSimulation(comps, wires)
        val report = analyzer.analyze(comps, wires, sim)

        assertFalse(report.isCircuitValid)
        assertTrue(report.issues.any { it.code == "MISSING_NEUTRAL" })
        assertTrue(report.issues.any { it.code == "UNWIRED_TERMINAL" && it.cause.contains("چراغ هشدار") })
    }

    @Test
    fun bothTerminalsWiredToPhaseFlagsMissingNeutralReturn() {
        val comps = listOf(
            CircuitComponent("l1", ComponentType.AC_PHASE, "فاز L", 100f, 100f),
            CircuitComponent("km1", ComponentType.CONTACTOR_COIL, "بوبین KM1", 100f, 200f, tagBinding = "KM1"),
            CircuitComponent("n1", ComponentType.AC_NEUTRAL, "نول N", 250f, 300f),
            CircuitComponent("hl1", ComponentType.PILOT_LAMP_GREEN, "HL1", 250f, 200f)
        )
        val wires = listOf(
            WireConnection("w1", "l1", "L", "km1", "A1"),
            WireConnection("w2", "l1", "L", "km1", "A2"),
            WireConnection("w3", "l1", "L", "hl1", "X1"),
            WireConnection("w4", "hl1", "X2", "n1", "N")
        )
        val sim = engine.stepSimulation(comps, wires)
        val report = analyzer.analyze(comps, wires, sim)

        assertFalse(report.isCircuitValid)
        assertTrue(report.issues.any { it.code == "UNREACHABLE_NEUTRAL" && it.title.contains("بوبین KM1") })
    }

    @Test
    fun orphanAuxContactTagBindingIsDetected() {
        val comps = listOf(
            CircuitComponent("l1", ComponentType.AC_PHASE, "L", 100f, 100f),
            CircuitComponent("aux", ComponentType.CONTACTOR_NO_AUX, "تیغه KM2", 100f, 200f, tagBinding = "KM2"),
            CircuitComponent("km1", ComponentType.CONTACTOR_COIL, "بوبین KM1", 100f, 300f, tagBinding = "KM1"),
            CircuitComponent("n1", ComponentType.AC_NEUTRAL, "N", 100f, 400f)
        )
        val wires = listOf(
            WireConnection("w1", "l1", "L", "aux", "13"),
            WireConnection("w2", "aux", "14", "km1", "A1"),
            WireConnection("w3", "km1", "A2", "n1", "N")
        )
        val sim = engine.stepSimulation(comps, wires)
        val report = analyzer.analyze(comps, wires, sim)

        assertFalse(report.isCircuitValid)
        assertTrue(report.issues.any { it.code == "UNKNOWN_COIL_TAG" })
    }

    @Test
    fun validTemplatesAndCompleteAcademyLessonsReportValid() {
        val dol = DefaultCircuitTemplates.createDirectOnlineStarter()
        val dolSim = engine.stepSimulation(dol.components, dol.wires)
        val dolReport = analyzer.analyze(dol.components, dol.wires, dolSim)
        assertTrue("DOL standby should be valid: ${dolReport.issues}", dolReport.isCircuitValid)
        assertEquals(DiagnosticSeverity.VALID, dolReport.severity)

        val starDelta = DefaultCircuitTemplates.createStarDeltaStarter()
        val sdSim = engine.stepSimulation(starDelta.components, starDelta.wires)
        val sdReport = analyzer.analyze(starDelta.components, starDelta.wires, sdSim)
        assertTrue("Star-Delta standby should be valid: ${sdReport.issues}", sdReport.isCircuitValid)

        // درس ۱ عمداً ناتمام است تا هنرجو سیم‌بندی کند
        val lesson1 = AcademyLessonsData.lessons.first { it.id == 1 }
        val l1Sim = engine.stepSimulation(lesson1.initialProject.components, lesson1.initialProject.wires)
        val l1Report = analyzer.analyze(lesson1.initialProject.components, lesson1.initialProject.wires, l1Sim)
        assertFalse("Lesson 1 starter is intentionally incomplete", l1Report.isCircuitValid)

        // درس‌های کامل مانند ۳، ۵، ۲۴، ۵۵، ۵۸، ۱۰۲ باید کاملاً صحیح تشخیص داده شوند
        listOf(3, 5, 24, 55, 58, 102).forEach { id ->
            val lesson = AcademyLessonsData.lessons.first { it.id == id }
            val sim = engine.stepSimulation(lesson.initialProject.components, lesson.initialProject.wires)
            val rep = analyzer.analyze(lesson.initialProject.components, lesson.initialProject.wires, sim)
            assertTrue("Lesson $id should be diagnosed valid, got: ${rep.issues}", rep.isCircuitValid)
        }
    }
}
