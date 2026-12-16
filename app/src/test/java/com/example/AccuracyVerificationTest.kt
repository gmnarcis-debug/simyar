package com.example

import com.example.model.LadderElement
import com.example.model.LadderElementType
import com.example.model.LadderRung
import com.example.model.PlcMemory
import com.example.simulation.PlcLadderEngine
import com.example.util.ExportUtils
import com.example.util.PersianUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AccuracyVerificationTest {

    @Test
    fun jalaliCalendarMatchesOfficialIranianDatesAndLeapYears() {
        assertEquals(Triple(1405, 9, 23), PersianUtils.gregorianToJalali(2026, 12, 14))
        assertEquals(Triple(1403, 12, 30), PersianUtils.gregorianToJalali(2025, 3, 20))
        assertEquals(Triple(1404, 1, 1), PersianUtils.gregorianToJalali(2025, 3, 21))
        assertEquals(Triple(1403, 1, 1), PersianUtils.gregorianToJalali(2024, 3, 20))

        // Timestamp for 2026-12-14T12:00:00+03:30 (Asia/Tehran)
        val formatted = PersianUtils.toJalaliDate(1797237000000L)
        assertEquals("۲۳ آذر ۱۴۰۵", formatted)
    }

    @Test
    fun plcTonTimerCountsRealTimeMillisecondsAndContactUsesCoilPreset() {
        val engine = PlcLadderEngine()
        var rungs = listOf(
            LadderRung(
                id = "r1",
                rungNumber = 1,
                contacts = listOf(LadderElement("c1", LadderElementType.NO_CONTACT, "I0.0")),
                coils = listOf(LadderElement("t1", LadderElementType.TIMER_TON, "T1", presetValue = 5))
            ),
            LadderRung(
                id = "r2",
                rungNumber = 2,
                contacts = listOf(LadderElement("c2", LadderElementType.NO_CONTACT, "T1", presetValue = 1)),
                coils = listOf(LadderElement("q1", LadderElementType.NORMAL_COIL, "Q0.0"))
            )
        )
        var mem = PlcMemory(inputs = mutableMapOf("I0.0" to true))

        // 99 اسکن ۵۰ میلی‌ثانیه‌ای = ۴.۹۵ ثانیه (هنوز نباید ۵ ثانیه تمام شود)
        repeat(99) {
            val res = engine.executeCycle(rungs, mem, cycleDeltaSeconds = 0.05f)
            rungs = res.first
            mem = res.second
            assertFalse("At ${it + 1} ticks (<5s), Q0.0 must stay OFF", mem.outputs["Q0.0"] == true)
        }

        // اسکن ۱۰۰ام = ۵.۰۰ ثانیه دقیق
        val finalRes = engine.executeCycle(rungs, mem, cycleDeltaSeconds = 0.05f)
        assertTrue("At 5.0s, T1 and Q0.0 must activate", finalRes.second.outputs["Q0.0"] == true)
    }

    @Test
    fun plcTofTimerDoesNotFireBeforeTriggerAndHoldsAfterDrop() {
        val engine = PlcLadderEngine()
        var rungs = listOf(
            LadderRung(
                id = "r1",
                rungNumber = 1,
                contacts = listOf(LadderElement("c1", LadderElementType.NO_CONTACT, "I0.0")),
                coils = listOf(LadderElement("t1", LadderElementType.TIMER_TOF, "T1", presetValue = 2))
            ),
            LadderRung(
                id = "r2",
                rungNumber = 2,
                contacts = listOf(LadderElement("c2", LadderElementType.NO_CONTACT, "T1")),
                coils = listOf(LadderElement("q1", LadderElementType.NORMAL_COIL, "Q0.0"))
            )
        )
        var mem = PlcMemory(inputs = mutableMapOf("I0.0" to false))

        // پیش از اولین تحریک، خروجی TOF نباید خودبه‌خود روشن شود
        val initial = engine.executeCycle(rungs, mem, cycleDeltaSeconds = 0.1f)
        assertFalse("TOF must stay OFF before initial trigger", initial.second.outputs["Q0.0"] == true)

        // تحریک ورودی -> بلافاصله Q0.0 روشن می‌شود
        mem = initial.second.copy(inputs = mutableMapOf("I0.0" to true))
        val triggered = engine.executeCycle(initial.first, mem, cycleDeltaSeconds = 0.1f)
        assertTrue("TOF must turn ON immediately when triggered", triggered.second.outputs["Q0.0"] == true)

        // قطع ورودی -> تا ۱.۹ ثانیه همچنان روشن می‌ماند
        rungs = triggered.first
        mem = triggered.second.copy(inputs = mutableMapOf("I0.0" to false))
        repeat(19) {
            val hold = engine.executeCycle(rungs, mem, cycleDeltaSeconds = 0.1f)
            rungs = hold.first
            mem = hold.second
            assertTrue("TOF must remain ON during off-delay hold", mem.outputs["Q0.0"] == true)
        }

        // در ۲.۰ ثانیه باید خاموش شود
        val expired = engine.executeCycle(rungs, mem, cycleDeltaSeconds = 0.1f)
        assertFalse("TOF must turn OFF after delay expires", expired.second.outputs["Q0.0"] == true)
    }

    @Test
    fun plcMemoryMapsAreClonedForStateFlowImmutability() {
        val engine = PlcLadderEngine()
        val rungs = listOf(
            LadderRung(
                id = "r1",
                rungNumber = 1,
                contacts = listOf(LadderElement("c1", LadderElementType.NO_CONTACT, "I0.0")),
                coils = listOf(LadderElement("q1", LadderElementType.NORMAL_COIL, "Q0.0"))
            )
        )
        val mem1 = PlcMemory(inputs = mutableMapOf("I0.0" to true))
        val (_, mem2) = engine.executeCycle(rungs, mem1, 0.05f)
        assertNotEquals("PlcMemory instance must change when outputs update", mem1, mem2)
        assertFalse(mem1.outputs["Q0.0"] == true)
        assertTrue(mem2.outputs["Q0.0"] == true)
    }

    @Test
    fun exportFileNameSanitizesSlashesColonsAndWhitespace() {
        val sanitized = ExportUtils.sanitizeFileName("آزمایش ۳۱: انتخابگر دستی/اتوماتیک")
        assertFalse(sanitized.contains('/'))
        assertFalse(sanitized.contains(':'))
        assertFalse(sanitized.contains(' '))
        assertEquals("Circuit", ExportUtils.sanitizeFileName("  /:*  "))
    }

    @Test
    fun plcParallelBranchSelfHoldLatchesAndResetsOnStop() {
        val engine = PlcLadderEngine()
        var rungs = com.example.model.DefaultCircuitTemplates.createDefaultLadderProgram()
        var mem = PlcMemory(inputs = mutableMapOf("I0.0" to false, "I0.1" to false))

        // حالت آماده قبل از استارت -> Q0.0 خاموش
        val initRes = engine.executeCycle(rungs, mem, 0.05f)
        rungs = initRes.first
        mem = initRes.second
        assertFalse(mem.outputs["Q0.0"] == true)

        // فشار لحظه‌ای استارت I0.1 -> Q0.0 روشن
        mem = mem.copyDeep().apply { inputs["I0.1"] = true }
        val startRes = engine.executeCycle(rungs, mem, 0.05f)
        rungs = startRes.first
        mem = startRes.second
        assertTrue("Start button must energize Q0.0", mem.outputs["Q0.0"] == true)

        // رها کردن استارت I0.1 -> به کمک شاخه موازی Q0.0 روشن می‌ماند
        mem = mem.copyDeep().apply { inputs["I0.1"] = false }
        repeat(5) {
            val holdRes = engine.executeCycle(rungs, mem, 0.05f)
            rungs = holdRes.first
            mem = holdRes.second
            assertTrue("Self-hold branch must keep Q0.0 latched after I0.1 release", mem.outputs["Q0.0"] == true)
        }

        // فشار شستی استپ I0.0 (تیغه NC باز می‌شود) -> Q0.0 قطع می‌شود
        mem = mem.copyDeep().apply { inputs["I0.0"] = true }
        val stopRes = engine.executeCycle(rungs, mem, 0.05f)
        assertFalse("Stop NC must break latch and turn Q0.0 OFF", stopRes.second.outputs["Q0.0"] == true)
    }

    @Test
    fun plcCounterCtuCountsRisingEdgesAndResetsViaResetCoil() {
        val engine = PlcLadderEngine()
        val counterTpl = com.example.model.DefaultCircuitTemplates.createPlcTemplates()
            .first { it.id == "tpl_counter" }
        var rungs = counterTpl.rungs
        var mem = PlcMemory()

        // نگه داشتن I0.0 در ۱۰ اسکن متوالی باید فقط ۱ بار بشمارد (لبه بالارونده)
        mem = mem.copyDeep().apply { inputs["I0.0"] = true }
        repeat(10) {
            val res = engine.executeCycle(rungs, mem, 0.05f)
            rungs = res.first
            mem = res.second
        }
        assertEquals("Holding input across 10 scans must count only 1 rising edge", 1, mem.counters["C1"])
        assertFalse(mem.outputs["Q0.0"] == true)

        // ۴ پالس مجزا دیگر (جمعاً ۵ پالس) -> شمارنده کامل و Q0.0 روشن می‌شود
        repeat(4) {
            mem = mem.copyDeep().apply { inputs["I0.0"] = false }
            val offRes = engine.executeCycle(rungs, mem, 0.05f)
            rungs = offRes.first
            mem = offRes.second

            mem = mem.copyDeep().apply { inputs["I0.0"] = true }
            val onRes = engine.executeCycle(rungs, mem, 0.05f)
            rungs = onRes.first
            mem = onRes.second
        }
        assertEquals(5, mem.counters["C1"])
        assertTrue("Q0.0 must turn ON once CTU reaches preset 5", mem.outputs["Q0.0"] == true)

        // تحریک ورودی ریست I0.1 -> شمارنده صفر و خروجی خاموش می‌شود
        mem = mem.copyDeep().apply { inputs["I0.0"] = false; inputs["I0.1"] = true }
        val resetRes = engine.executeCycle(rungs, mem, 0.05f)
        assertEquals(0, resetRes.second.counters["C1"])
        assertFalse(resetRes.second.outputs["Q0.0"] == true)
    }

    @Test
    fun plcTemplatesLibraryContainsValidNonEmptyPrograms() {
        val templates = com.example.model.DefaultCircuitTemplates.createPlcTemplates()
        assertTrue(templates.size >= 4)
        templates.forEach { tpl ->
            assertTrue("Template ${tpl.id} must have at least 1 rung", tpl.rungs.isNotEmpty())
        }
    }

    @Test
    fun persianDigitsToggleSwitchesBetweenPersianAndEnglishNumerals() {
        try {
            PersianUtils.usePersianDigitsGlobal = true
            assertEquals("۱۲۳", PersianUtils.toPersianDigits(123))

            PersianUtils.usePersianDigitsGlobal = false
            assertEquals("123", PersianUtils.toPersianDigits(123))
            assertEquals("45", PersianUtils.toPersianDigits("۴۵"))
        } finally {
            PersianUtils.usePersianDigitsGlobal = true
        }
    }
}
