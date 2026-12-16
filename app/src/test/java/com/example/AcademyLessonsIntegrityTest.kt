package com.example

import com.example.model.AcademyChapters
import com.example.model.AcademyLessonsData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AcademyLessonsIntegrityTest {

    @Test
    fun academyHasAtLeast100SequentialUniqueLessons() {
        val lessons = AcademyLessonsData.lessons
        assertTrue("Expected at least 100 lessons, got ${lessons.size}", lessons.size >= 100)
        assertEquals("Expected 111 lessons", 111, lessons.size)

        val expectedIds = (1..lessons.size).toList()
        assertEquals("Lesson IDs must be strictly sequential 1..${lessons.size}", expectedIds, lessons.map { it.id })
    }

    @Test
    fun firstFiveLessonsAreFreeAndAllChaptersArePopulated() {
        val lessons = AcademyLessonsData.lessons
        lessons.take(5).forEach { lesson ->
            assertFalse("Lesson ${lesson.id} must be free", lesson.isVipOnly)
        }

        val validCategories = AcademyChapters.all.map { it.title }.toSet()
        val countsByChapter = lessons.groupingBy { it.category }.eachCount()
        AcademyChapters.all.forEach { chapter ->
            val count = countsByChapter[chapter.title] ?: 0
            assertTrue("Chapter '${chapter.title}' must have lessons", count > 0)
        }
        lessons.forEach { lesson ->
            assertTrue("Lesson ${lesson.id} has unknown category '${lesson.category}'", lesson.category in validCategories)
        }
    }

    @Test
    fun everyLessonHasValidNonEmptyCircuitAndValidWireTerminals() {
        val validLevels = setOf("مقدماتی", "متوسط", "پیشرفته", "فوق‌پیشرفته")

        AcademyLessonsData.lessons.forEach { lesson ->
            assertTrue("Lesson ${lesson.id} title blank", lesson.title.isNotBlank())
            assertTrue("Lesson ${lesson.id} description blank", lesson.description.isNotBlank())
            assertTrue("Lesson ${lesson.id} objective blank", lesson.objectiveText.isNotBlank())
            assertTrue("Lesson ${lesson.id} validationHint blank", lesson.validationHint.isNotBlank())
            assertTrue("Lesson ${lesson.id} invalid level '${lesson.level}'", lesson.level in validLevels)

            val project = lesson.initialProject
            assertTrue("Lesson ${lesson.id} must have components", project.components.isNotEmpty())
            assertTrue("Lesson ${lesson.id} must have wires", project.wires.isNotEmpty())

            val compIds = project.components.map { it.id }
            assertEquals("Lesson ${lesson.id} has duplicate component IDs", compIds.size, compIds.toSet().size)

            val compMap = project.components.associateBy { it.id }
            project.wires.forEach { wire ->
                val fromComp = compMap[wire.fromComponentId]
                assertNotNull(
                    "Lesson ${lesson.id} wire ${wire.id}: missing fromComponent '${wire.fromComponentId}'",
                    fromComp
                )
                val toComp = compMap[wire.toComponentId]
                assertNotNull(
                    "Lesson ${lesson.id} wire ${wire.id}: missing toComponent '${wire.toComponentId}'",
                    toComp
                )

                val fromTerminals = fromComp!!.getTerminals().map { it.id }.toSet()
                assertTrue(
                    "Lesson ${lesson.id} wire ${wire.id}: invalid fromTerminal '${wire.fromTerminalId}' on ${fromComp.type} (valid: $fromTerminals)",
                    wire.fromTerminalId in fromTerminals
                )

                val toTerminals = toComp!!.getTerminals().map { it.id }.toSet()
                assertTrue(
                    "Lesson ${lesson.id} wire ${wire.id}: invalid toTerminal '${wire.toTerminalId}' on ${toComp.type} (valid: $toTerminals)",
                    wire.toTerminalId in toTerminals
                )
            }
        }
    }

    @Test
    fun industrialComponentLibraryCoversAllComponentTypes() {
        val libraryTypes = com.example.model.IndustrialComponentLibrary.items.map { it.type }.toSet()
        val allTypes = com.example.model.ComponentType.entries.toSet()
        assertEquals(
            "IndustrialComponentLibrary must cover every ComponentType (missing: ${allTypes - libraryTypes})",
            allTypes,
            libraryTypes
        )
    }

    @Test
    fun all105LessonsSimulateCleanlyWithoutShortCircuitOrFalseInterlock() {
        val engine = com.example.simulation.CircuitSimulationEngine()
        AcademyLessonsData.lessons.forEach { lesson ->
            var comps = lesson.initialProject.components
            val wires = lesson.initialProject.wires
            repeat(12) {
                val step = engine.stepSimulation(comps, wires, deltaSeconds = 0.5f)
                assertFalse(
                    "Lesson ${lesson.id} (${lesson.title}) unexpectedly short-circuited",
                    step.isShortCircuit
                )
                assertFalse(
                    "Lesson ${lesson.id} (${lesson.title}) had false interlock violation (active: ${step.energizedCoilTags})",
                    step.isInterlockViolation
                )
                comps = step.updatedComponents
            }
        }
    }

    @Test
    fun lesson24ColdTestKeepsMotorStoppedUntilPowerMcbClosed() {
        val engine = com.example.simulation.CircuitSimulationEngine()
        val lesson24 = AcademyLessonsData.lessons.first { it.id == 24 }
        var comps = lesson24.initialProject.components.map {
            if (it.id == "sa1") it.copy(isClosedOrPressed = true) else it
        }
        val wires = lesson24.initialProject.wires
        repeat(3) {
            comps = engine.stepSimulation(comps, wires, 0.1f).updatedComponents
        }
        assertTrue(comps.first { it.id == "km1" }.isEnergized)
        assertEquals(
            com.example.model.MotorDirection.STOPPED,
            comps.first { it.id == "m1" }.motorRotationDirection
        )

        val powerOnComps = comps.map { if (it.id == "qf_pwr") it.copy(isClosedOrPressed = true) else it }
        val afterPowerOn = engine.stepSimulation(powerOnComps, wires, 0.1f).updatedComponents
        assertEquals(
            com.example.model.MotorDirection.CLOCKWISE,
            afterPowerOn.first { it.id == "m1" }.motorRotationDirection
        )
    }

    @Test
    fun lesson58ReversingCircuitStartsStoppedAndSpinsCwAndCcw() {
        val engine = com.example.simulation.CircuitSimulationEngine()
        val lesson58 = AcademyLessonsData.lessons.first { it.id == 58 }
        val wires = lesson58.initialProject.wires

        val idle = engine.stepSimulation(lesson58.initialProject.components, wires, 0.1f).updatedComponents
        assertEquals(com.example.model.MotorDirection.STOPPED, idle.first { it.id == "m1" }.motorRotationDirection)

        var cwComps = lesson58.initialProject.components.map {
            if (it.id == "sb_cw") it.copy(isClosedOrPressed = true) else it
        }
        repeat(2) { cwComps = engine.stepSimulation(cwComps, wires, 0.1f).updatedComponents }
        assertEquals(com.example.model.MotorDirection.CLOCKWISE, cwComps.first { it.id == "m1" }.motorRotationDirection)

        // توقف و سپس استارت چپگرد
        val stopped = engine.stepSimulation(
            cwComps.map { if (it.id == "sb0") it.copy(isClosedOrPressed = true) else if (it.id == "sb_cw") it.copy(isClosedOrPressed = false) else it },
            wires,
            0.1f
        ).updatedComponents
        var ccwComps = stopped.map {
            if (it.id == "sb0") it.copy(isClosedOrPressed = false) else if (it.id == "sb_ccw") it.copy(isClosedOrPressed = true) else it
        }
        repeat(2) { ccwComps = engine.stepSimulation(ccwComps, wires, 0.1f).updatedComponents }
        assertEquals(com.example.model.MotorDirection.COUNTER_CLOCKWISE, ccwComps.first { it.id == "m1" }.motorRotationDirection)
    }

    @Test
    fun lesson105SimultaneousCascadeWorksAfterStartPressed() {
        val engine = com.example.simulation.CircuitSimulationEngine()
        val lesson105 = AcademyLessonsData.lessons.first { it.id == 105 }
        val wires = lesson105.initialProject.wires
        var comps = lesson105.initialProject.components.map {
            if (it.id == "sb2") it.copy(isClosedOrPressed = true) else it
        }
        // لحظه اول: K1 روشن، سپس رها کردن استارت با خودنگهدار
        val s1 = engine.stepSimulation(comps, wires, 0.5f)
        assertTrue(s1.energizedCoilTags.contains("K1"))
        assertFalse(s1.isInterlockViolation)

        comps = s1.updatedComponents.map { if (it.id == "sb2") it.copy(isClosedOrPressed = false) else it }
        repeat(7) {
            val step = engine.stepSimulation(comps, wires, 0.5f)
            assertFalse(step.isInterlockViolation)
            comps = step.updatedComponents
        }
        assertTrue(comps.first { it.id == "km1" }.isEnergized)
        assertTrue(comps.first { it.id == "km2" }.isEnergized)
    }
}

