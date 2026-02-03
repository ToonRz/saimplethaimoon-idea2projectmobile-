package com.example.simplethaimoon.ui

/**
 * ฟังก์ชันแปลงตัวเลขเป็นเลขไทย
 */
object ThaiNumberUtils {

    private val thaiDigits = arrayOf('๐', '๑', '๒', '๓', '๔', '๕', '๖', '๗', '๘', '๙')

    /**
     * แปลงตัวเลขเป็นเลขไทย
     */
    fun toThaiNumber(number: Int): String {
        return number.toString().map { digit ->
            if (digit.isDigit()) {
                thaiDigits[digit.toString().toInt()]
            } else {
                digit
            }
        }.joinToString("")
    }

    /**
     * แปลง LunarDate เป็น String แบบไทย
     */
    fun formatLunarDateLine1(
        day: Int,
        isWaxing: Boolean,
        month: Int
    ): String {
        val phase = if (isWaxing) "ขึ้น" else "แรม"
        val dayThai = toThaiNumber(day)

        val monthName = when (month) {
            88 -> "๘๘" // เดือน 8 หนสอง - แสดงเป็น 88
            else -> toThaiNumber(month)
        }

        return "$phase $dayThai ค่ำ เดือน $monthName"
    }

    /**
     * Format เดือนแบบชื่อไทย
     */
    fun formatMonthName(month: Int, isSecondMonth8: Boolean): String {
        return when {
            month == 88 || (month == 8 && isSecondMonth8) -> "เดือนแปดหลัง"
            month == 8 -> "เดือนแปด"
            else -> "เดือน${com.example.simplethaimoon.data.ThaiCalendarData.thaiMonthNames[month]}"
        }
    }

    /**
     * Format ปีนักษัตรและจุลศักราช
     */
    fun formatYearLine(
        zodiacYear: Int,
        sakYear: Int,
        julianYear: Int
    ): String {
        val zodiacName = com.example.simplethaimoon.data.ThaiCalendarData.zodiacNames[zodiacYear]
        val sakName = com.example.simplethaimoon.data.ThaiCalendarData.sakNames[sakYear]
        val julianThai = toThaiNumber(julianYear)
        val emoji = com.example.simplethaimoon.data.ThaiCalendarData.zodiacAnimalEmojis[zodiacYear]

        return "$emoji ปี$zodiacName $sakName จุลศักราช $julianThai"
    }

    /**
     * Format พ.ศ.
     */
    fun formatBuddhistYear(yearBE: Int): String {
        return "พุทธศักราช ${toThaiNumber(yearBE)}"
    }
}