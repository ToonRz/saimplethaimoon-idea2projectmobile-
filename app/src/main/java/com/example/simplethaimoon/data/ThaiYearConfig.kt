package com.example.simplethaimoon.data

/**
 * ประเภทของปีจันทรคติไทย
 */
enum class YearType {
    NORMAL,      // ปกติมาส ปกติวาร (354 วัน)
    ATHIKAMAT,   // อธิกมาส - มีเดือน 8 สองหน (384 วัน)
    ATHIKAWAN    // อธิกวาร - เดือน 7 มี 30 วัน (355 วัน)
}

/**
 * Configuration ของแต่ละปี
 */
data class ThaiYearConfig(
    val yearBE: Int,           // พ.ศ.
    val yearType: YearType,    // ประเภทปี
    val newYearDate: String    // วันขึ้น 1 ค่ำ เดือน 5 (ปีใหม่ไทยจันทรคติ) format: "yyyy-MM-dd"
)