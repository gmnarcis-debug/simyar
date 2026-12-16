package com.example.util

import java.util.Calendar
import java.util.TimeZone

object PersianUtils {
    private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    private val monthNames = arrayOf(
        "فروردین", "اردیبهشت", "خرداد",
        "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر",
        "دی", "بهمن", "اسفند"
    )

    @Volatile
    var usePersianDigitsGlobal: Boolean = true

    fun toPersianDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (usePersianDigitsGlobal) {
                if (ch in '0'..'9') {
                    sb.append(persianDigits[ch - '0'])
                } else {
                    sb.append(ch)
                }
            } else {
                val pIdx = persianDigits.indexOf(ch)
                if (pIdx >= 0) {
                    sb.append(('0' + pIdx))
                } else {
                    sb.append(ch)
                }
            }
        }
        return sb.toString()
    }

    fun toPersianDigits(number: Number): String {
        return toPersianDigits(number.toString())
    }

    fun getPersianDateString(): String {
        return toJalaliDate(System.currentTimeMillis())
    }

    /**
     * تبدیل تایم‌استمپ میلادی به تاریخ شمسی استاندارد ایران (Asia/Tehran)
     */
    fun toJalaliDate(timestamp: Long): String {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Tehran")).apply {
            timeInMillis = timestamp
        }
        val gy = cal.get(Calendar.YEAR)
        val gm = cal.get(Calendar.MONTH) + 1
        val gd = cal.get(Calendar.DAY_OF_MONTH)
        val (year, month, day) = gregorianToJalali(gy, gm, gd)
        val monthName = monthNames.getOrElse(month - 1) { "" }
        return toPersianDigits("$day $monthName $year")
    }

    internal fun gregorianToJalali(gy: Int, gm: Int, gd: Int): Triple<Int, Int, Int> {
        val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val gy2 = if (gm > 2) gy + 1 else gy
        var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) + ((gy2 + 399) / 400) + gd + gdm[gm - 1]
        var jy = -1595 + (33 * (days / 12053))
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jm = if (days < 186) 1 + (days / 31) else 7 + ((days - 186) / 30)
        val jd = 1 + if (days < 186) (days % 31) else ((days - 186) % 30)
        return Triple(jy, jm, jd)
    }
}
