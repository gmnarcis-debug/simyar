package com.example.simulation

import com.example.model.LadderBranch
import com.example.model.LadderElement
import com.example.model.LadderElementType
import com.example.model.LadderRung
import com.example.model.PlcMemory
import kotlin.math.roundToInt

class PlcLadderEngine {

    private val timerAccumMs = mutableMapOf<String, Int>()
    private val timerOutputActive = mutableMapOf<String, Boolean>()
    private val previousCoilInput = mutableMapOf<String, Boolean>()

    fun resetState() {
        timerAccumMs.clear()
        timerOutputActive.clear()
        previousCoilInput.clear()
    }

    fun resetAddress(address: String) {
        val normalized = address.trim().uppercase()
        timerAccumMs.remove(normalized)
        timerOutputActive.remove(normalized)
    }

    fun executeCycle(
        rungs: List<LadderRung>,
        memory: PlcMemory,
        cycleDeltaSeconds: Float = 0.1f
    ): Pair<List<LadderRung>, PlcMemory> {
        val nextMemory = memory.copyDeep()
        val deltaMs = (cycleDeltaSeconds * 1000f).roundToInt().coerceAtLeast(0)
        val allCoils = rungs.flatMap { it.coils }
        val coilPresets = allCoils.associate { it.address to it.presetValue }
        val tofAddresses = allCoils
            .filter { it.type == LadderElementType.TIMER_TOF }
            .map { it.address }
            .toSet()

        val updatedRungs = mutableListOf<LadderRung>()

        for (rung in rungs) {
            fun evalContact(contact: LadderElement): Pair<LadderElement, Boolean> {
                val signal = when {
                    contact.address.startsWith("I") -> nextMemory.inputs[contact.address] ?: false
                    contact.address.startsWith("Q") -> nextMemory.outputs[contact.address] ?: false
                    contact.address.startsWith("M") -> nextMemory.markers[contact.address] ?: false
                    contact.address.startsWith("T") -> {
                        if (contact.address in tofAddresses) {
                            timerOutputActive[contact.address] ?: false
                        } else if (contact.address in timerOutputActive) {
                            timerOutputActive[contact.address] == true
                        } else {
                            val currentT = nextMemory.timers[contact.address] ?: 0
                            val preset = coilPresets[contact.address] ?: contact.presetValue
                            currentT >= preset
                        }
                    }
                    contact.address.startsWith("C") -> {
                        val currentC = nextMemory.counters[contact.address] ?: 0
                        val preset = coilPresets[contact.address] ?: contact.presetValue
                        currentC >= preset
                    }
                    else -> false
                }
                val pass = when (contact.type) {
                    LadderElementType.NO_CONTACT -> signal
                    LadderElementType.NC_CONTACT -> !signal
                    else -> true
                }
                return contact.copy(isActive = signal) to pass
            }

            // ارزیابی خط اصلی کنتاکت‌ها
            val mainResults = rung.contacts.map { evalContact(it) }
            val evaluatedContacts = mainResults.map { it.first }
            val mainPasses = mainResults.map { it.second }

            // ارزیابی شاخه‌های موازی (OR)
            val evaluatedBranches = mutableListOf<LadderBranch>()
            val branchSpans = mutableListOf<Triple<Int, Int, Boolean>>()
            for (branch in rung.parallelBranches) {
                val bResults = branch.contacts.map { evalContact(it) }
                val bContacts = bResults.map { it.first }
                val bPass = bResults.isNotEmpty() && bResults.all { it.second }
                val sIdx = if (evaluatedContacts.isEmpty()) 0 else branch.startIndex.coerceIn(0, evaluatedContacts.lastIndex)
                val eIdx = if (evaluatedContacts.isEmpty()) 0 else {
                    val rawEnd = if (branch.endIndex < 0) evaluatedContacts.lastIndex else branch.endIndex
                    rawEnd.coerceIn(sIdx, evaluatedContacts.lastIndex)
                }
                evaluatedBranches.add(branch.copy(contacts = bContacts, startIndex = sIdx, endIndex = eIdx, isPowerFlowing = bPass))
                branchSpans.add(Triple(sIdx, eIdx, bPass))
            }

            // محاسبه جریان قدرت نهایی رانگ با پشتیبانی از شاخه‌های سری + موازی (OR)
            val rungCondition: Boolean = when {
                evaluatedContacts.isEmpty() && evaluatedBranches.isEmpty() -> true
                evaluatedContacts.isEmpty() -> evaluatedBranches.any { it.isPowerFlowing }
                evaluatedBranches.isEmpty() -> mainPasses.all { it }
                else -> {
                    var idx = 0
                    var allBlocksPass = true
                    while (idx < mainPasses.size && allBlocksPass) {
                        val covering = branchSpans.filter { it.first == idx }
                        if (covering.isNotEmpty()) {
                            val blockEnd = covering.maxOf { it.second }.coerceIn(idx, mainPasses.lastIndex)
                            val mainSegmentPass = (idx..blockEnd).all { mainPasses[it] }
                            val anyBranchPass = covering.any { it.third }
                            if (!mainSegmentPass && !anyBranchPass) {
                                allBlocksPass = false
                            }
                            idx = blockEnd + 1
                        } else {
                            if (!mainPasses[idx]) {
                                allBlocksPass = false
                            }
                            idx++
                        }
                    }
                    allBlocksPass
                }
            }

            // ارزیابی بوبین‌ها، تایمرها و شمارنده‌ها
            val evaluatedCoils = rung.coils.map { coil ->
                val coilKey = "${rung.id}:${coil.id}"
                when (coil.type) {
                    LadderElementType.NORMAL_COIL -> {
                        writeAddress(nextMemory, coil.address, rungCondition)
                        coil.copy(isActive = rungCondition)
                    }
                    LadderElementType.SET_COIL -> {
                        if (rungCondition) {
                            if (coil.address.startsWith("C")) {
                                nextMemory.counters[coil.address] = coil.presetValue
                            } else {
                                writeAddress(nextMemory, coil.address, true)
                            }
                        }
                        coil.copy(isActive = nextMemory.readAddress(coil.address))
                    }
                    LadderElementType.RESET_COIL -> {
                        if (rungCondition) {
                            when {
                                coil.address.startsWith("C") -> nextMemory.counters[coil.address] = 0
                                coil.address.startsWith("T") -> {
                                    nextMemory.timers[coil.address] = 0
                                    timerAccumMs[coil.address] = 0
                                    timerOutputActive[coil.address] = false
                                }
                                else -> writeAddress(nextMemory, coil.address, false)
                            }
                        }
                        coil.copy(isActive = rungCondition)
                    }
                    LadderElementType.TIMER_TON -> {
                        val presetMs = coil.presetValue.coerceAtLeast(0) * 1000
                        val baseMs = timerAccumMs[coil.address] ?: ((nextMemory.timers[coil.address] ?: 0) * 1000)
                        val nextMs: Int
                        val timerDone: Boolean
                        if (rungCondition) {
                            nextMs = (baseMs + deltaMs).coerceAtMost(presetMs)
                            timerDone = nextMs >= presetMs
                        } else {
                            nextMs = 0
                            timerDone = false
                        }
                        val nextSec = nextMs / 1000
                        timerAccumMs[coil.address] = nextMs
                        nextMemory.timers[coil.address] = nextSec
                        timerOutputActive[coil.address] = timerDone
                        coil.copy(currentValue = nextSec, isActive = timerDone)
                    }
                    LadderElementType.TIMER_TOF -> {
                        val presetMs = coil.presetValue.coerceAtLeast(0) * 1000
                        val baseMs = timerAccumMs[coil.address] ?: ((nextMemory.timers[coil.address] ?: 0) * 1000)
                        val wasActive = (timerOutputActive[coil.address] == true) || coil.isActive
                        val nextMs: Int
                        val isOutputActive: Boolean
                        if (rungCondition) {
                            nextMs = 0
                            isOutputActive = true
                        } else if (wasActive) {
                            nextMs = (baseMs + deltaMs).coerceAtMost(presetMs)
                            isOutputActive = nextMs < presetMs
                        } else {
                            nextMs = 0
                            isOutputActive = false
                        }
                        val nextSec = nextMs / 1000
                        timerAccumMs[coil.address] = nextMs
                        nextMemory.timers[coil.address] = nextSec
                        timerOutputActive[coil.address] = isOutputActive
                        coil.copy(currentValue = nextSec, isActive = isOutputActive)
                    }
                    LadderElementType.COUNTER_CTU -> {
                        val prevIn = previousCoilInput[coilKey] ?: false
                        val risingEdge = rungCondition && !prevIn
                        previousCoilInput[coilKey] = rungCondition

                        val currentCount = nextMemory.counters[coil.address] ?: 0
                        var nextCount = currentCount
                        if (risingEdge) {
                            nextCount = currentCount + 1
                            nextMemory.counters[coil.address] = nextCount
                        }
                        val counterDone = nextCount >= coil.presetValue
                        coil.copy(currentValue = nextCount, isActive = counterDone)
                    }
                    LadderElementType.COUNTER_CTD -> {
                        val prevIn = previousCoilInput[coilKey] ?: false
                        val risingEdge = rungCondition && !prevIn
                        previousCoilInput[coilKey] = rungCondition

                        val currentCount = nextMemory.counters[coil.address] ?: coil.presetValue
                        var nextCount = currentCount
                        if (risingEdge && currentCount > 0) {
                            nextCount = currentCount - 1
                            nextMemory.counters[coil.address] = nextCount
                        }
                        val counterDone = nextCount <= 0
                        coil.copy(currentValue = nextCount, isActive = counterDone)
                    }
                    else -> coil
                }
            }

            updatedRungs.add(
                rung.copy(
                    contacts = evaluatedContacts,
                    coils = evaluatedCoils,
                    parallelBranches = evaluatedBranches,
                    isPowerFlowing = rungCondition
                )
            )
        }

        return Pair(updatedRungs, nextMemory)
    }

    private fun writeAddress(memory: PlcMemory, address: String, value: Boolean) {
        when {
            address.startsWith("Q") -> memory.outputs[address] = value
            address.startsWith("M") -> memory.markers[address] = value
            address.startsWith("I") -> memory.inputs[address] = value
        }
    }

    private fun PlcMemory.readAddress(address: String): Boolean {
        return when {
            address.startsWith("Q") -> outputs[address] ?: false
            address.startsWith("M") -> markers[address] ?: false
            address.startsWith("I") -> inputs[address] ?: false
            else -> false
        }
    }
}
