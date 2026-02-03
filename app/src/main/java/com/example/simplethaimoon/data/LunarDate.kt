package com.example.simplethaimoon.data

/**
 * ข้อมูลวันจันทรคติไทย
 */
data class LunarDate(
    val day: Int,              // วันที่ (1-15)
    val isWaxing: Boolean,     // true = ข้างขึ้น, false = ข้างแรม
    val month: Int,            // เดือนไทย (1-12, 88 = เดือน 8 หนสอง)
    val yearBE: Int,           // พ.ศ.
    val yearType: YearType,    // ประเภทปี
    val zodiacYear: Int,       // ปีนักษัตร (0-11)
    val julianYear: Int,       // จุลศักราช
    val sakYear: Int,          // ศก (0-9)
    val isBuddhistHolyDay: Boolean, // วันพระ
    val dayOfWeek: Int,        // วันในสัปดาห์ (1=จันทร์, 7=อาทิตย์)
    val note: String = ""      // หมายเหตุ
)