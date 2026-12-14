package com.example.model

object DefaultCircuitTemplates {
    fun createDirectOnlineStarter(): CircuitProject {
        // مدار راه‌اندازی مستقیم الکتروموتور با خودنگهدار
        val comps = listOf(
            CircuitComponent("l1", ComponentType.AC_PHASE, "فاز تغذیه L1 (230V)", 120f, 60f),
            CircuitComponent("f1", ComponentType.CIRCUIT_BREAKER_MCB, "فیوز خط F1 (MCB)", 120f, 160f, isClosedOrPressed = true),
            CircuitComponent("e1", ComponentType.EMERGENCY_STOP, "شستی اضطراری (E-Stop)", 120f, 260f),
            CircuitComponent("ol1", ComponentType.BIMETAL_OVERLOAD, "تیغه بیمتال (95-96)", 120f, 360f),
            CircuitComponent("sb1", ComponentType.PUSH_BUTTON_NC, "شستی استپ SB1 (NC)", 120f, 460f),
            CircuitComponent("sb2", ComponentType.PUSH_BUTTON_NO, "شستی استارت SB2 (NO)", 120f, 560f),
            CircuitComponent("km1_aux", ComponentType.CONTACTOR_NO_AUX, "خودنگهدار KM1 (13-14)", 260f, 560f, tagBinding = "KM1"),
            CircuitComponent("km1_coil", ComponentType.CONTACTOR_COIL, "بوبین KM1 (A1-A2)", 120f, 690f, tagBinding = "KM1"),
            CircuitComponent("hl1", ComponentType.PILOT_LAMP_GREEN, "چراغ کارکرد (HL1)", 260f, 690f),
            CircuitComponent("n1", ComponentType.AC_NEUTRAL, "نول شبکه N", 120f, 810f)
        )

        val wires = listOf(
            WireConnection("w1", "l1", "L", "f1", "IN"),
            WireConnection("w2", "f1", "OUT", "e1", "1"),
            WireConnection("w3", "e1", "2", "ol1", "95"),
            WireConnection("w4", "ol1", "96", "sb1", "21"),
            WireConnection("w5", "sb1", "22", "sb2", "13"),
            WireConnection("w6", "sb1", "22", "km1_aux", "13"),
            WireConnection("w7", "km1_aux", "14", "km1_coil", "A1"),
            WireConnection("w8", "sb2", "14", "km1_coil", "A1"),
            WireConnection("w9", "km1_coil", "A1", "hl1", "X1"),
            WireConnection("w10", "km1_coil", "A2", "n1", "N"),
            WireConnection("w11", "hl1", "X2", "n1", "N")
        )

        return CircuitProject(
            id = "template_dol_starter",
            title = "راه‌اندازی مستقیم موتور (DOL) - مدار فرمان",
            description = "مدار استاندارد بین‌المللی با خودنگهدار کنتاکتور، شستی استپ/استارت، حفاظت بیمتال و شستی قارچی اضطراری",
            components = comps,
            wires = wires
        )
    }

    fun createStarDeltaStarter(): CircuitProject {
        val comps = listOf(
            CircuitComponent("l1", ComponentType.AC_PHASE, "فاز فرمان L1", 120f, 60f),
            CircuitComponent("f1", ComponentType.CIRCUIT_BREAKER_MCB, "کلید F1 (MCB)", 120f, 150f, isClosedOrPressed = true),
            CircuitComponent("sb1", ComponentType.PUSH_BUTTON_NC, "شستی استپ (Stop NC)", 120f, 250f),
            CircuitComponent("sb2", ComponentType.PUSH_BUTTON_NO, "شستی استارت (Start NO)", 120f, 350f),
            CircuitComponent("km_main", ComponentType.CONTACTOR_COIL, "کنتاکتور اصلی K1 (Main)", 60f, 500f, tagBinding = "K1"),
            CircuitComponent("kt1", ComponentType.TIMER_ON_DELAY_COIL, "تایمر KT1 (TON)", 180f, 500f, tagBinding = "KT1", delaySeconds = 4f),
            CircuitComponent("km_star", ComponentType.CONTACTOR_COIL, "کنتاکتور ستاره K2 (Star)", 300f, 500f, tagBinding = "K2"),
            CircuitComponent("n1", ComponentType.AC_NEUTRAL, "نول N", 180f, 620f)
        )

        val wires = listOf(
            WireConnection("w1", "l1", "L", "f1", "IN"),
            WireConnection("w2", "f1", "OUT", "sb1", "21"),
            WireConnection("w3", "sb1", "22", "sb2", "13"),
            WireConnection("w4", "sb2", "14", "km_main", "A1"),
            WireConnection("w5", "sb2", "14", "kt1", "A1"),
            WireConnection("w6", "sb2", "14", "km_star", "A1"),
            WireConnection("w7", "km_main", "A2", "n1", "N"),
            WireConnection("w8", "kt1", "A2", "n1", "N"),
            WireConnection("w9", "km_star", "A2", "n1", "N")
        )

        return CircuitProject(
            id = "template_star_delta",
            title = "مدار راه‌اندازی ستاره-مثلث (Star-Delta) با تایمر تاخیر (TON)",
            description = "کاهش جریان هجومی راه‌اندازی با سوئیچ زمانی از حالت ستاره به مثلث توسط تایمر",
            components = comps,
            wires = wires
        )
    }

    fun createDefaultLadderProgram(): List<LadderRung> {
        return listOf(
            LadderRung(
                id = "rung_1",
                rungNumber = 1,
                comment = "راه‌اندازی مستقیم موتور با خودنگهدار واقعی (استپ I0.0 + استارت I0.1 || قفل Q0.0)",
                contacts = listOf(
                    LadderElement("c1", LadderElementType.NC_CONTACT, "I0.0", comment = "استپ NC"),
                    LadderElement("c2", LadderElementType.NO_CONTACT, "I0.1", comment = "استارت NO")
                ),
                parallelBranches = listOf(
                    LadderBranch(
                        id = "b_latch_1",
                        contacts = listOf(
                            LadderElement("c_latch", LadderElementType.NO_CONTACT, "Q0.0", comment = "خودنگهدار")
                        ),
                        startIndex = 1,
                        endIndex = 1
                    )
                ),
                coils = listOf(
                    LadderElement("q1", LadderElementType.NORMAL_COIL, "Q0.0", comment = "موتور M1")
                )
            ),
            LadderRung(
                id = "rung_2",
                rungNumber = 2,
                comment = "چراغ سیگنال کارکرد و تایمر تاخیر ۵ ثانیه‌ای موتور",
                contacts = listOf(
                    LadderElement("c3", LadderElementType.NO_CONTACT, "Q0.0", comment = "وضعیت موتور")
                ),
                coils = listOf(
                    LadderElement("q2", LadderElementType.NORMAL_COIL, "Q0.1", comment = "چراغ کار H1"),
                    LadderElement("t1", LadderElementType.TIMER_TON, "T1", comment = "تایمر TON", presetValue = 5)
                )
            ),
            LadderRung(
                id = "rung_3",
                rungNumber = 3,
                comment = "فعال‌سازی خروجی مرحله دوم پس از پایان تایمر T1",
                contacts = listOf(
                    LadderElement("c4", LadderElementType.NO_CONTACT, "T1", comment = "پایان زمان T1")
                ),
                coils = listOf(
                    LadderElement("q3", LadderElementType.NORMAL_COIL, "Q0.2", comment = "خروجی مرحله ۲")
                )
            )
        )
    }

    data class PlcTemplate(
        val id: String,
        val title: String,
        val subtitle: String,
        val rungs: List<LadderRung>
    )

    fun createPlcTemplates(): List<PlcTemplate> = listOf(
        PlcTemplate(
            id = "tpl_dol",
            title = "راه‌اندازی مستقیم با خودنگهدار (DOL)",
            subtitle = "استپ I0.0، استارت I0.1، خودنگهدار Q0.0 و تایمر TON",
            rungs = createDefaultLadderProgram()
        ),
        PlcTemplate(
            id = "tpl_fwd_rev",
            title = "چپگرد و راستگرد موتور با اینترلاک",
            subtitle = "استپ کل I0.0، راستگرد I0.1 (Q0.0)، چپگرد I0.2 (Q0.1)",
            rungs = listOf(
                LadderRung(
                    id = "fr_r1",
                    rungNumber = 1,
                    comment = "راستگرد Q0.0 با اینترلاک NC Q0.1",
                    contacts = listOf(
                        LadderElement("fr_s0", LadderElementType.NC_CONTACT, "I0.0", comment = "استپ"),
                        LadderElement("fr_i1", LadderElementType.NO_CONTACT, "I0.1", comment = "راستگرد"),
                        LadderElement("fr_lk1", LadderElementType.NC_CONTACT, "Q0.1", comment = "اینترلاک")
                    ),
                    parallelBranches = listOf(
                        LadderBranch(
                            id = "fr_b1",
                            contacts = listOf(LadderElement("fr_q0", LadderElementType.NO_CONTACT, "Q0.0", comment = "قفل")),
                            startIndex = 1,
                            endIndex = 1
                        )
                    ),
                    coils = listOf(LadderElement("fr_out1", LadderElementType.NORMAL_COIL, "Q0.0", comment = "راستگرد"))
                ),
                LadderRung(
                    id = "fr_r2",
                    rungNumber = 2,
                    comment = "چپگرد Q0.1 با اینترلاک NC Q0.0",
                    contacts = listOf(
                        LadderElement("fr_s0b", LadderElementType.NC_CONTACT, "I0.0", comment = "استپ"),
                        LadderElement("fr_i2", LadderElementType.NO_CONTACT, "I0.2", comment = "چپگرد"),
                        LadderElement("fr_lk2", LadderElementType.NC_CONTACT, "Q0.0", comment = "اینترلاک")
                    ),
                    parallelBranches = listOf(
                        LadderBranch(
                            id = "fr_b2",
                            contacts = listOf(LadderElement("fr_q1", LadderElementType.NO_CONTACT, "Q0.1", comment = "قفل")),
                            startIndex = 1,
                            endIndex = 1
                        )
                    ),
                    coils = listOf(LadderElement("fr_out2", LadderElementType.NORMAL_COIL, "Q0.1", comment = "چپگرد"))
                )
            )
        ),
        PlcTemplate(
            id = "tpl_counter",
            title = "شمارنده خط بسته‌بندی (CTU + Reset)",
            subtitle = "شمارش ۵ پالس روی I0.0، فرمان بسته کامل Q0.0 و ریست با I0.1",
            rungs = listOf(
                LadderRung(
                    id = "cnt_r1",
                    rungNumber = 1,
                    comment = "شمارش قطعات ورودی سنسور I0.0 تا سقف ۵ عدد",
                    contacts = listOf(
                        LadderElement("cnt_in", LadderElementType.NO_CONTACT, "I0.0", comment = "سنسور قطعه")
                    ),
                    coils = listOf(
                        LadderElement("cnt_c1", LadderElementType.COUNTER_CTU, "C1", comment = "شمارنده C1", presetValue = 5)
                    )
                ),
                LadderRung(
                    id = "cnt_r2",
                    rungNumber = 2,
                    comment = "ریست شمارنده C1 با شستی I0.1",
                    contacts = listOf(
                        LadderElement("cnt_rst", LadderElementType.NO_CONTACT, "I0.1", comment = "ریست")
                    ),
                    coils = listOf(
                        LadderElement("cnt_rc1", LadderElementType.RESET_COIL, "C1", comment = "ریست C1")
                    )
                ),
                LadderRung(
                    id = "cnt_r3",
                    rungNumber = 3,
                    comment = "فعال شدن شیر بسته‌بندی Q0.0 پس از تکمیل شمارش C1",
                    contacts = listOf(
                        LadderElement("cnt_done", LadderElementType.NO_CONTACT, "C1", comment = "پایان شمارش")
                    ),
                    coils = listOf(
                        LadderElement("cnt_q0", LadderElementType.NORMAL_COIL, "Q0.0", comment = "خروجی بسته کامل")
                    )
                )
            )
        ),
        PlcTemplate(
            id = "tpl_blinker",
            title = "فلاشر و چشمک‌زن صنعتی (TON + TOF)",
            subtitle = "تولید پالس نوسان پیوسته روی Q0.0 با کلید فعال‌ساز I0.0",
            rungs = listOf(
                LadderRung(
                    id = "blk_r1",
                    rungNumber = 1,
                    comment = "اسیلاتور روشن ۱ ثانیه / خاموش ۱ ثانیه با تایمر T1 و T2",
                    contacts = listOf(
                        LadderElement("blk_en", LadderElementType.NO_CONTACT, "I0.0", comment = "فعال‌ساز"),
                        LadderElement("blk_t2nc", LadderElementType.NC_CONTACT, "T2", comment = "فیدبک T2")
                    ),
                    coils = listOf(
                        LadderElement("blk_t1", LadderElementType.TIMER_TON, "T1", comment = "زمان روشن", presetValue = 1)
                    )
                ),
                LadderRung(
                    id = "blk_r2",
                    rungNumber = 2,
                    comment = "تاخیر فاز دوم روی T2 و خروجی چراغ چشمک‌زن Q0.0",
                    contacts = listOf(
                        LadderElement("blk_t1no", LadderElementType.NO_CONTACT, "T1", comment = "تحریک T1")
                    ),
                    coils = listOf(
                        LadderElement("blk_t2", LadderElementType.TIMER_TON, "T2", comment = "زمان خاموش", presetValue = 1),
                        LadderElement("blk_q0", LadderElementType.NORMAL_COIL, "Q0.0", comment = "چراغ چشمک‌زن")
                    )
                )
            )
        ),
        PlcTemplate(
            id = "tpl_blank",
            title = "برنامه لدر خالی جدید",
            subtitle = "شروع با یک رانگ آماده برای طراحی اختصاصی",
            rungs = listOf(
                LadderRung(
                    id = "blank_r1",
                    rungNumber = 1,
                    comment = "رانگ ۱",
                    contacts = listOf(
                        LadderElement("b_c1", LadderElementType.NO_CONTACT, "I0.0", comment = "ورودی")
                    ),
                    coils = listOf(
                        LadderElement("b_q1", LadderElementType.NORMAL_COIL, "Q0.0", comment = "خروجی")
                    )
                )
            )
        )
    )
}

