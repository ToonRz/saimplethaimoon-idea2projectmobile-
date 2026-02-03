package com.example.simplethaimoon.converter

import com.example.simplethaimoon.data.*
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * ตัวแปลงวันที่สากลเป็นวันจันทรคติไทย
 */
class ThaiCalendarConverter {

    /**
     * แปลงวันที่สากลเป็นวันจันทรคติไทย
     */
    fun convert(gregorianDate: LocalDate): LunarDate {
        // หา พ.ศ. จันทรคติ (ปีใหม่ไทยเริ่ม ขึ้น 1 ค่ำ เดือน 5)
        val lunarYearBE = findLunarYear(gregorianDate)
        val yearConfig = ThaiCalendarData.yearConfigs[lunarYearBE]
            ?: throw IllegalArgumentException("ไม่มีข้อมูลปี พ.ศ. $lunarYearBE")

        // หาวันเริ่มต้นปีจันทรคติ
        val yearStartDate = LocalDate.parse(yearConfig.newYearDate)

        // นับจำนวนวันจากวันเริ่มต้นปี
        val daysDiff = ChronoUnit.DAYS.between(yearStartDate, gregorianDate).toInt()

        // คำนวณเดือนและวัน
        val (month, dayInMonth, isSecondMonth8) = calculateMonthAndDay(
            daysDiff,
            yearConfig.yearType
        )

        // คำนวณข้างขึ้น/ข้างแรม
        val isWaxing = dayInMonth <= 15
        val day = if (isWaxing) dayInMonth else dayInMonth - 15

        // คำนวณวันพระ (ขึ้น 8 ค่ำ, ขึ้น 15 ค่ำ, แรม 8 ค่ำ, แรม 14/15 ค่ำ)
        val isBuddhistHolyDay = checkBuddhistHolyDay(day, isWaxing, month, yearConfig.yearType)

        // คำนวณปีนักษัตรและจุลศักราช
        val julianYear = lunarYearBE - 1181  // จุลศักราช = พ.ศ. - 1181
        val zodiacYear = (lunarYearBE - 4) % 12  // ปีนักษัตร
        val sakYear = julianYear % 10  // ศก

        // วันในสัปดาห์
        val dayOfWeek = gregorianDate.dayOfWeek.value  // 1 = Monday

        // สร้างหมายเหตุ
        val note = buildNote(yearConfig.yearType, month, isSecondMonth8)

        // เดือนที่จะแสดง (88 = เดือน 8 หนสอง)
        val displayMonth = if (isSecondMonth8) 88 else month

        return LunarDate(
            day = day,
            isWaxing = isWaxing,
            month = displayMonth,
            yearBE = lunarYearBE,
            yearType = yearConfig.yearType,
            zodiacYear = zodiacYear,
            julianYear = julianYear,
            sakYear = sakYear,
            isBuddhistHolyDay = isBuddhistHolyDay,
            dayOfWeek = dayOfWeek,
            note = note
        )
    }

    /**
     * หาปีจันทรคติ พ.ศ.
     */
    private fun findLunarYear(date: LocalDate): Int {
        val gregorianYear = date.year
        val possibleYearBE = gregorianYear + 543

        // ตรวจสอบว่าวันที่นี้อยู่ในปีจันทรคติไหน
        val currentYearConfig = ThaiCalendarData.yearConfigs[possibleYearBE]
        val prevYearConfig = ThaiCalendarData.yearConfigs[possibleYearBE - 1]

        return when {
            currentYearConfig != null &&
                    date >= LocalDate.parse(currentYearConfig.newYearDate) -> possibleYearBE
            prevYearConfig != null -> possibleYearBE - 1
            else -> possibleYearBE
        }
    }

    /**
     * คำนวณเดือนและวันในเดือน
     * @return Triple(เดือน, วันในเดือน 1-30, เป็นเดือน8หนสองไหม)
     */
    private fun calculateMonthAndDay(
        totalDays: Int,
        yearType: YearType
    ): Triple<Int, Int, Boolean> {
        var remainingDays = totalDays
        var month = 5  // เริ่มจากเดือน 5 (ปีใหม่)
        var isSecondMonth8 = false

        // สร้าง list ลำดับเดือนในปี
        val monthSequence = buildMonthSequence(yearType)

        for (monthInfo in monthSequence) {
            val daysInMonth = monthInfo.second

            if (remainingDays < daysInMonth) {
                month = monthInfo.first
                isSecondMonth8 = monthInfo.third
                break
            }

            remainingDays -= daysInMonth
            month = monthInfo.first
            isSecondMonth8 = monthInfo.third
        }

        // วันที่ 1 ค่ำ = remainingDays 0
        val dayInMonth = remainingDays + 1

        return Triple(month, dayInMonth, isSecondMonth8)
    }

    /**
     * สร้างลำดับเดือนในปี พร้อมจำนวนวัน
     * @return List of Triple(เดือน, จำนวนวัน, เป็นเดือน8หนสองไหม)
     */
    private fun buildMonthSequence(yearType: YearType): List<Triple<Int, Int, Boolean>> {
        val sequence = mutableListOf<Triple<Int, Int, Boolean>>()

        // เดือน 5 - 12 ของปีแรก, แล้วเดือน 1 - 4 ของปีถัดไป
        val monthOrder = listOf(5, 6, 7, 8, 9, 10, 11, 12, 1, 2, 3, 4)

        for (m in monthOrder) {
            when {
                // เดือน 8 ในปีอธิกมาส - มี 2 หน
                m == 8 && yearType == YearType.ATHIKAMAT -> {
                    sequence.add(Triple(8, 30, false))  // เดือน 8 หนแรก
                    sequence.add(Triple(8, 30, true))   // เดือน 8 หนสอง
                }
                // เดือน 7 ในปีอธิกวาร - มี 30 วัน
                m == 7 && yearType == YearType.ATHIKAWAN -> {
                    sequence.add(Triple(7, 30, false))
                }
                // เดือนปกติ
                else -> {
                    val days = getDaysInMonth(m)
                    sequence.add(Triple(m, days, false))
                }
            }
        }

        return sequence
    }

    /**
     * จำนวนวันในเดือน (ปกติ)
     * เดือนคู่ = 30 วัน, เดือนคี่ = 29 วัน
     */
    private fun getDaysInMonth(month: Int): Int {
        return if (month % 2 == 0) 30 else 29
    }

    /**
     * ตรวจสอบวันพระ
     */
    private fun checkBuddhistHolyDay(
        day: Int,
        isWaxing: Boolean,
        month: Int,
        yearType: YearType
    ): Boolean {
        // วันพระ: ขึ้น 8 ค่ำ, ขึ้น 15 ค่ำ, แรม 8 ค่ำ
        if (day == 8 || (day == 15 && isWaxing)) {
            return true
        }

        // แรม 14 ค่ำ หรือ แรม 15 ค่ำ ขึ้นอยู่กับเดือน
        if (!isWaxing) {
            val totalDaysInMonth = when {
                month == 7 && yearType == YearType.ATHIKAWAN -> 30
                month % 2 == 0 -> 30
                else -> 29
            }
            val waningDays = totalDaysInMonth - 15

            // วันพระแรมสุดท้าย
            if (day == waningDays) {
                return true
            }
        }

        return false
    }

    /**
     * สร้างหมายเหตุ
     */
    private fun buildNote(yearType: YearType, month: Int, isSecondMonth8: Boolean): String {
        val notes = mutableListOf<String>()

        when (yearType) {
            YearType.ATHIKAMAT -> {
                notes.add("🔄 ปีนี้มีเดือน ๘ สองหน (อธิกมาส)")
                if (month == 8) {
                    val whichMonth8 = if (isSecondMonth8) "หนสอง" else "หนแรก"
                    notes.add("📌 ขณะนี้เดือน ๘ $whichMonth8")
                }
            }
            YearType.ATHIKAWAN -> {
                notes.add("📅 ปีนี้เดือน ๗ มี ๓๐ วัน (อธิกวาร)")
            }
            YearType.NORMAL -> {
                // ไม่มีหมายเหตุพิเศษ
            }
        }

        return notes.joinToString("\n")
    }

    /**
     * ตรวจสอบช่วงวันที่ที่รองรับ
     */
    fun isSupported(date: LocalDate): Boolean {
        val year = date.year + 543
        return ThaiCalendarData.yearConfigs.containsKey(year) ||
                ThaiCalendarData.yearConfigs.containsKey(year - 1)
    }

    /**
     * หาช่วงวันที่ที่รองรับ
     */
    fun getSupportedDateRange(): Pair<LocalDate, LocalDate> {
        val minYear = ThaiCalendarData.yearConfigs.keys.minOrNull() ?: 2566
        val maxYear = ThaiCalendarData.yearConfigs.keys.maxOrNull() ?: 2580

        val startConfig = ThaiCalendarData.yearConfigs[minYear]!!
        val endConfig = ThaiCalendarData.yearConfigs[maxYear]!!

        return Pair(
            LocalDate.parse(startConfig.newYearDate),
            LocalDate.parse(endConfig.newYearDate).plusDays(384) // ปีสูงสุด + 1 ปี
        )
    }
}