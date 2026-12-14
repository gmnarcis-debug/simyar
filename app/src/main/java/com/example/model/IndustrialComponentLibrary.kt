package com.example.model

object IndustrialComponentLibrary {
    data class LibraryItem(
        val type: ComponentType,
        val displayName: String,
        val category: String,
        val description: String,
        val defaultSpecs: TechnicalSpecs,
        val symbolAscii: String
    )

    val items: List<LibraryItem> = listOf(
        // تغذیه و منابع
        LibraryItem(
            type = ComponentType.AC_PHASE,
            displayName = "فاز تک‌پل (Phase L)",
            category = "تغذیه",
            description = "ورودی فاز تک‌پل متناوب برای تغذیه مدار فرمان",
            defaultSpecs = TechnicalSpecs(
                ratedVoltage = "230 V AC (50 Hz)",
                ratedCurrent = "10 A",
                contactsNO = 0,
                contactsNC = 0,
                standardCode = "IEC 60204-1"
            ),
            symbolAscii = "[L]"
        ),
        LibraryItem(
            type = ComponentType.AC_NEUTRAL,
            displayName = "نول (Neutral N)",
            category = "تغذیه",
            description = "مسیر برگشت جریان متناوب مدار فرمان به منبع تغذیه",
            defaultSpecs = TechnicalSpecs(
                ratedVoltage = "0 V (Neutral)",
                ratedCurrent = "10 A",
                contactsNO = 0,
                contactsNC = 0,
                standardCode = "IEC 60204-1"
            ),
            symbolAscii = "[N]"
        ),
        LibraryItem(
            type = ComponentType.DC_PLUS,
            displayName = "مثبت (+24V DC)",
            category = "تغذیه",
            description = "ولتاژ ایمن حفاظتی (SELV) برای کارت‌های ورودی و خروجی PLC و مدارات کنترل الکترونیکی",
            defaultSpecs = TechnicalSpecs(
                ratedVoltage = "+24 V DC",
                ratedCurrent = "5 A",
                powerRating = "120 W",
                standardCode = "DIN 41772"
            ),
            symbolAscii = "[+24V]"
        ),
        LibraryItem(
            type = ComponentType.DC_MINUS,
            displayName = "منفی (0V DC)",
            category = "تغذیه",
            description = "پتانسیل مرجع و صفر ولت منابع تغذیه سوئیچینگ صنعتی",
            defaultSpecs = TechnicalSpecs(
                ratedVoltage = "0 V DC",
                ratedCurrent = "5 A",
                standardCode = "DIN 41772"
            ),
            symbolAscii = "[0V]"
        ),
        LibraryItem(
            type = ComponentType.EARTH,
            displayName = "ارت حفاظتی (PE)",
            category = "تغذیه",
            description = "اتصال زمین حفاظتی جهت تخلیه جریان نشتی بدنه فلزی تابلو و الکتروموتورها",
            defaultSpecs = TechnicalSpecs(
                ratedVoltage = "0 V (PE)",
                ratedCurrent = "اتصال حفاظتی",
                standardCode = "IEC 60364-5-54"
            ),
            symbolAscii = "_|_"
        ),

        // حفاظت
        LibraryItem(
            type = ComponentType.CIRCUIT_BREAKER_MCB,
            displayName = "کلید مینیاتوری (MCB)",
            category = "حفاظت",
            description = "حفاظت مغناطیسی در برابر اتصال کوتاه و حفاظت حرارتی در برابر اضافه‌بار خط فرمان",
            defaultSpecs = TechnicalSpecs(
                ratedVoltage = "230/400 V AC",
                ratedCurrent = "6 A / تیپ C",
                contactsNO = 1,
                contactsNC = 0,
                standardCode = "IEC 60898-1",
                manufacturerModel = "MCB 1P C6 6kA"
            ),
            symbolAscii = "-/ --"
        ),
        LibraryItem(
            type = ComponentType.FUSE,
            displayName = "فیوز ذوب‌شونده (Fuse)",
            category = "حفاظت",
            description = "قطع فوق سریع اتصال کوتاه‌های سنگین با فیوز فشنگی یا کاردی",
            defaultSpecs = TechnicalSpecs(
                ratedVoltage = "500 V AC",
                ratedCurrent = "4 A gG",
                standardCode = "IEC 60269"
            ),
            symbolAscii = "=[ ]="
        ),
        LibraryItem(
            type = ComponentType.BIMETAL_OVERLOAD,
            displayName = "رله حرارتی بی‌متال (Overload Relay)",
            category = "حفاظت",
            description = "تشخیص جریان غیرمجاز و قطع مدار با کنتاکت کمکی 95-96 (NC) و آلارم با 97-98 (NO)",
            defaultSpecs = TechnicalSpecs(
                ratedVoltage = "690 V AC",
                ratedCurrent = "4 - 6.3 A",
                contactsNO = 1,
                contactsNC = 1,
                standardCode = "IEC 60947-4-1",
                manufacturerModel = "LRD-10 (4-6.3A)"
            ),
            symbolAscii = "-[==]-"
        ),
        LibraryItem(
            type = ComponentType.EMERGENCY_STOP,
            displayName = "شستی قارچی اضطراری (E-Stop)",
            category = "حفاظت",
            description = "قطع فوری و فیزیکی منبع با مکانیزم قفل‌شونده چرخشی و کنتاکت 1-2 (NC)",
            defaultSpecs = TechnicalSpecs(
                ratedVoltage = "240 V AC",
                ratedCurrent = "3 A (AC-15)",
                contactsNO = 0,
                contactsNC = 1,
                standardCode = "ISO 13850 / IEC 60947-5-5",
                manufacturerModel = "Mushroom 40mm Push-Pull"
            ),
            symbolAscii = "-(O)-"
        ),

        // فرمان
        LibraryItem(
            type = ComponentType.PUSH_BUTTON_NO,
            displayName = "شستی استارت (Start Button NO)",
            category = "فرمان",
            description = "شستی لحظه‌ای سبز رنگ با تیغه نرمال باز 13-14 برای شروع کار مدار",
            defaultSpecs = TechnicalSpecs(
                ratedVoltage = "240 V AC",
                ratedCurrent = "6 A (AC-15)",
                contactsNO = 1,
                contactsNC = 0,
                standardCode = "IEC 60947-5-1",
                manufacturerModel = "Flush Green 22mm"
            ),
            symbolAscii = "-|/|-"
        ),
        LibraryItem(
            type = ComponentType.PUSH_BUTTON_NC,
            displayName = "شستی استپ (Stop Button NC)",
            category = "فرمان",
            description = "شستی لحظه‌ای قرمز رنگ با تیغه نرمال بسته 21-22 برای قطع برق بوبین‌ها",
            defaultSpecs = TechnicalSpecs(
                ratedVoltage = "240 V AC",
                ratedCurrent = "6 A (AC-15)",
                contactsNO = 0,
                contactsNC = 1,
                standardCode = "IEC 60947-5-1",
                manufacturerModel = "Flush Red 22mm"
            ),
            symbolAscii = "-|\\|-"
        ),
        LibraryItem(
            type = ComponentType.SELECTOR_SWITCH_2POS,
            displayName = "کلید سلکتوری دوحالته (Selector Switch)",
            category = "فرمان",
            description = "کلید گردان ماندگار برای تغییر وضعیت بین حالت دستی (Manual) و خودکار (Auto)",
            defaultSpecs = TechnicalSpecs(
                ratedVoltage = "240 V AC",
                ratedCurrent = "10 A Ith",
                contactsNO = 1,
                contactsNC = 0,
                standardCode = "IEC 60947-5-1"
            ),
            symbolAscii = "-/ - 2P"
        ),
        LibraryItem(
            type = ComponentType.LIMIT_SWITCH_NO,
            displayName = "میکروسوئیچ نرمال باز (Limit Switch NO)",
            category = "فرمان",
            description = "کلید محدودکننده کورس مکانیکی با تیغه نرمال باز جهت تشخیص رسیدن قطعه یا واگن",
            defaultSpecs = TechnicalSpecs(
                ratedVoltage = "240 V AC / 24 V DC",
                ratedCurrent = "6 A (AC-15)",
                contactsNO = 1,
                contactsNC = 0,
                standardCode = "IEC 60947-5-1",
                manufacturerModel = "XCK-P Limit NO"
            ),
            symbolAscii = "-o/o- NO"
        ),
        LibraryItem(
            type = ComponentType.LIMIT_SWITCH_NC,
            displayName = "میکروسوئیچ نرمال بسته (Limit Switch NC)",
            category = "فرمان",
            description = "کلید محدودکننده کورس با تیغه نرمال بسته جهت قطع ایمن حرکت در انتهای مسیر",
            defaultSpecs = TechnicalSpecs(
                ratedVoltage = "240 V AC / 24 V DC",
                ratedCurrent = "6 A (AC-15)",
                contactsNO = 0,
                contactsNC = 1,
                standardCode = "IEC 60947-5-1",
                manufacturerModel = "XCK-P Limit NC"
            ),
            symbolAscii = "-o\\o- NC"
        ),
        LibraryItem(
            type = ComponentType.PROXIMITY_SENSOR,
            displayName = "سنسور القایی ۲۴VDC (Proximity PNP)",
            category = "فرمان",
            description = "سنسور مجاورتی القایی سه‌سیمه (V+, OUT, GND) جهت تشخیص بدون تماس قطعات فلزی",
            defaultSpecs = TechnicalSpecs(
                ratedVoltage = "10 - 30 V DC",
                ratedCurrent = "200 mA PNP",
                contactsNO = 1,
                contactsNC = 0,
                powerRating = "فاصله تشخیص ۴ mm",
                standardCode = "IEC 60947-5-2",
                manufacturerModel = "M12 Inductive PNP NO"
            ),
            symbolAscii = "[<>] PNP"
        ),

        // عملگرها و تیغه‌ها
        LibraryItem(
            type = ComponentType.CONTACTOR_COIL,
            displayName = "بوبین کنتاکتور (Contactor Coil)",
            category = "عملگر",
            description = "سیم‌پیچ مغناطیسی پایه‌های A1-A2 برای بستن تیغه‌های قدرت و کمکی",
            defaultSpecs = TechnicalSpecs(
                ratedVoltage = "230 V AC 50/60 Hz",
                ratedCurrent = "70 VA جذب / 7 VA نگه‌داری",
                contactsNO = 1,
                contactsNC = 0,
                standardCode = "IEC 60947-4-1",
                manufacturerModel = "LC1D09 Coil 220V"
            ),
            symbolAscii = "[ KM ]"
        ),
        LibraryItem(
            type = ComponentType.CONTACTOR_NO_AUX,
            displayName = "تیغه کمکی باز (Aux Contact NO 13-14)",
            category = "تیغه‌ها",
            description = "کنتاکت فرمان برای خودنگهدار بوبین (Latch) موازی با شستی استارت",
            defaultSpecs = TechnicalSpecs(
                ratedVoltage = "240 V AC",
                ratedCurrent = "10 A Ith",
                contactsNO = 1,
                contactsNC = 0,
                standardCode = "IEC 60947-5-1"
            ),
            symbolAscii = "--| |--"
        ),
        LibraryItem(
            type = ComponentType.CONTACTOR_NC_AUX,
            displayName = "تیغه کمکی بسته (Aux Contact NC 21-22)",
            category = "تیغه‌ها",
            description = "کنتاکت فرمان برای اینترلاک حفاظتی متقابل در مدارهای چپگرد-راستگرد و ستاره-مثلث",
            defaultSpecs = TechnicalSpecs(
                ratedVoltage = "240 V AC",
                ratedCurrent = "10 A Ith",
                contactsNO = 0,
                contactsNC = 1,
                standardCode = "IEC 60947-5-1"
            ),
            symbolAscii = "--|/|--"
        ),
        LibraryItem(
            type = ComponentType.MAIN_POWER_CONTACTS_3P,
            displayName = "تیغه‌های قدرت کنتاکتور (Main Contacts 3P)",
            category = "قدرت",
            description = "سه پل قدرت (L1-T1, L2-T2, L3-T3) وابسته به بوبین کنتاکتور برای تغذیه موتور سه‌فاز",
            defaultSpecs = TechnicalSpecs(
                ratedVoltage = "400/690 V AC",
                ratedCurrent = "9 - 32 A (AC-3)",
                contactsNO = 3,
                contactsNC = 0,
                powerRating = "4 - 15 kW",
                standardCode = "IEC 60947-4-1",
                manufacturerModel = "LC1D Power Poles"
            ),
            symbolAscii = "||| 1-6"
        ),

        // تایمرها
        LibraryItem(
            type = ComponentType.TIMER_ON_DELAY_COIL,
            displayName = "تایمر تاخیر در وصل (Timer ON-Delay TON)",
            category = "عملگر",
            description = "شروع شمارش زمان پس از برق‌دار شدن بوبین و تغییر وضعیت تیغه‌ها پس از پایان زمان تنظیمی",
            defaultSpecs = TechnicalSpecs(
                ratedVoltage = "24-240 V AC/DC",
                ratedCurrent = "5 A (250V)",
                contactsNO = 1,
                contactsNC = 1,
                powerRating = "0.05s - 300h بازه تنظیم",
                standardCode = "IEC 61812-1",
                manufacturerModel = "Modular Timer RE22"
            ),
            symbolAscii = "[ TON ]"
        ),
        LibraryItem(
            type = ComponentType.TIMER_OFF_DELAY_COIL,
            displayName = "تایمر تاخیر در قطع (Timer OFF-Delay TOF)",
            category = "عملگر",
            description = "تیغه‌ها بلافاصله فعال شده و پس از قطع ورودی بوبین، تاخیر در بازگشت دارند",
            defaultSpecs = TechnicalSpecs(
                ratedVoltage = "230 V AC",
                ratedCurrent = "5 A",
                contactsNO = 1,
                contactsNC = 1,
                standardCode = "IEC 61812-1"
            ),
            symbolAscii = "[ TOF ]"
        ),
        LibraryItem(
            type = ComponentType.TIMER_NO_CONTACT,
            displayName = "تیغه تایمر نرمال باز (Timer NO 13-14)",
            category = "تیغه‌ها",
            description = "کنتاکت باز زمان‌سنجی شده متصل به بوبین تایمر هم‌تگ (TON یا TOF)",
            defaultSpecs = TechnicalSpecs(
                ratedVoltage = "240 V AC / 24 V DC",
                ratedCurrent = "5 A (AC-15)",
                contactsNO = 1,
                contactsNC = 0,
                standardCode = "IEC 61812-1"
            ),
            symbolAscii = "-| |- KT"
        ),
        LibraryItem(
            type = ComponentType.TIMER_NC_CONTACT,
            displayName = "تیغه تایمر نرمال بسته (Timer NC 21-22)",
            category = "تیغه‌ها",
            description = "کنتاکت بسته زمان‌سنجی شده جهت قطع تاخیری یا قفل متقابل در پایان زمان تایمر",
            defaultSpecs = TechnicalSpecs(
                ratedVoltage = "240 V AC / 24 V DC",
                ratedCurrent = "5 A (AC-15)",
                contactsNO = 0,
                contactsNC = 1,
                standardCode = "IEC 61812-1"
            ),
            symbolAscii = "-|/|- KT"
        ),

        // سیگنال
        LibraryItem(
            type = ComponentType.PILOT_LAMP_GREEN,
            displayName = "چراغ سیگنال سبز (Pilot Lamp Green)",
            category = "سیگنال",
            description = "نشانگر وضعیت کارکرد نرمال موتور یا روشن بودن خط",
            defaultSpecs = TechnicalSpecs(
                ratedVoltage = "230 V AC",
                ratedCurrent = "20 mA LED",
                powerRating = "0.5 W",
                standardCode = "IEC 60947-5-1"
            ),
            symbolAscii = "( X ) Green"
        ),
        LibraryItem(
            type = ComponentType.PILOT_LAMP_RED,
            displayName = "چراغ سیگنال قرمز (Pilot Lamp Red)",
            category = "سیگنال",
            description = "نشانگر وضعیت توقف یا بروز خطای اضافه‌بار حرارتی",
            defaultSpecs = TechnicalSpecs(
                ratedVoltage = "230 V AC",
                ratedCurrent = "20 mA LED",
                powerRating = "0.5 W",
                standardCode = "IEC 60947-5-1"
            ),
            symbolAscii = "( X ) Red"
        ),
        LibraryItem(
            type = ComponentType.PILOT_LAMP_YELLOW,
            displayName = "چراغ سیگنال زرد (Pilot Lamp Yellow)",
            category = "سیگنال",
            description = "نشانگر وضعیت هشدار، آماده به‌کار یا فعال بودن تغذیه ۲۴V",
            defaultSpecs = TechnicalSpecs(
                ratedVoltage = "24 - 230 V AC/DC",
                ratedCurrent = "20 mA LED",
                powerRating = "0.5 W",
                standardCode = "IEC 60947-5-1"
            ),
            symbolAscii = "( X ) Yellow"
        ),
        LibraryItem(
            type = ComponentType.ALARM_BUZZER,
            displayName = "بوق هشدار صوتی (Alarm Buzzer)",
            category = "سیگنال",
            description = "آژیر صوتی برای جلب توجه اپراتور هنگام تریپ بیمتال یا شرایط خطرناک",
            defaultSpecs = TechnicalSpecs(
                ratedVoltage = "230 V AC",
                ratedCurrent = "30 mA",
                powerRating = "85 dB",
                standardCode = "IEC 60947"
            ),
            symbolAscii = "<| Buzzer"
        ),

        // بارهای الکتروموتوری
        LibraryItem(
            type = ComponentType.MOTOR_3PHASE,
            displayName = "الکتروموتور سه‌فاز (3-Phase Motor)",
            category = "بار قدرت",
            description = "موتور آسنکرون قفس سنجابی با اتصال ترمینال‌های U1, V1, W1 و ارت PE",
            defaultSpecs = TechnicalSpecs(
                ratedVoltage = "400 V AC (سه‌فاز)",
                ratedCurrent = "8.4 A (400V)",
                powerRating = "4 kW (5.5 HP)",
                standardCode = "IEC 60034-1",
                manufacturerModel = "IE3 4kW Motor"
            ),
            symbolAscii = "( M 3~ )"
        ),
        LibraryItem(
            type = ComponentType.MOTOR_1PHASE,
            displayName = "الکتروموتور تک‌فاز (Single Phase Motor)",
            category = "بار قدرت",
            description = "موتور القایی تک‌فاز با خازن راه‌انداز دائم",
            defaultSpecs = TechnicalSpecs(
                ratedVoltage = "230 V AC",
                ratedCurrent = "6.2 A",
                powerRating = "1.1 kW (1.5 HP)",
                standardCode = "IEC 60034-1"
            ),
            symbolAscii = "( M 1~ )"
        )
    )

    fun getByCategory(): Map<String, List<LibraryItem>> {
        return items.groupBy { it.category }
    }
}
