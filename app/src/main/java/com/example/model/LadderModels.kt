package com.example.model

import kotlinx.serialization.Serializable

@Serializable
enum class LadderElementType(val persianTitle: String, val symbol: String) {
    NO_CONTACT("کنتاکت باز (Normally Open NO)", "-[ ]-"),
    NC_CONTACT("کنتاکت بسته (Normally Closed NC)", "-[/]-"),
    NORMAL_COIL("بوبین خروجی (Output Coil)", "-( )-"),
    SET_COIL("بوبین قفل‌شونده (Set Coil S)", "-(S)-"),
    RESET_COIL("بوبین ریست (Reset Coil R)", "-(R)-"),
    TIMER_TON("تایمر تاخیر در وصل (Timer ON-Delay TON)", "[TON]"),
    TIMER_TOF("تایمر تاخیر در قطع (Timer OFF-Delay TOF)", "[TOF]"),
    COUNTER_CTU("شمارنده صعودی (Up Counter CTU)", "[CTU]"),
    COUNTER_CTD("شمارنده نزولی (Down Counter CTD)", "[CTD]");

    val isContact: Boolean
        get() = this == NO_CONTACT || this == NC_CONTACT

    val hasPreset: Boolean
        get() = this == TIMER_TON || this == TIMER_TOF || this == COUNTER_CTU || this == COUNTER_CTD
}

@Serializable
data class LadderElement(
    val id: String,
    val type: LadderElementType,
    val address: String,
    val comment: String = "",
    val presetValue: Int = 5,
    val currentValue: Int = 0,
    val isActive: Boolean = false
)

@Serializable
data class LadderBranch(
    val id: String,
    val contacts: List<LadderElement>,
    val startIndex: Int = 0,
    val endIndex: Int = -1,
    val isPowerFlowing: Boolean = false
)

@Serializable
data class LadderRung(
    val id: String,
    val rungNumber: Int,
    val comment: String = "",
    val contacts: List<LadderElement>,
    val coils: List<LadderElement>,
    val parallelBranches: List<LadderBranch> = emptyList(),
    val isPowerFlowing: Boolean = false
)

data class PlcMemory(
    val inputs: MutableMap<String, Boolean> = mutableMapOf(),
    val outputs: MutableMap<String, Boolean> = mutableMapOf(),
    val markers: MutableMap<String, Boolean> = mutableMapOf(),
    val timers: MutableMap<String, Int> = mutableMapOf(),
    val counters: MutableMap<String, Int> = mutableMapOf()
) {
    fun copyDeep(): PlcMemory = copy(
        inputs = inputs.toMutableMap(),
        outputs = outputs.toMutableMap(),
        markers = markers.toMutableMap(),
        timers = timers.toMutableMap(),
        counters = counters.toMutableMap()
    )
}
