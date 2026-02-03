package com.example.simplethaimoon.data

import java.time.LocalDate

/**
 * ฐานข้อมูลปฏิทินจันทรคติไทย
 * ข้อมูลจาก: สำนักงานพระพุทธศาสนาแห่งชาติ และปฏิทินธนาคาร
 */
object ThaiCalendarData {

    /**
     * ข้อมูลประเภทปีและวันปีใหม่จันทรคติ (ขึ้น 1 ค่ำ เดือน 5)
     * ปี พ.ศ. 2560-2580
     */
    val yearConfigs = mapOf(
        // พ.ศ. to Pair(YearType, วันขึ้น 1 ค่ำ เดือน 5 ในปีนั้น)
        2560 to ThaiYearConfig(2560, YearType.ATHIKAWAN, "2017-03-28"),
        2561 to ThaiYearConfig(2561, YearType.NORMAL, "2018-03-17"),
        2562 to ThaiYearConfig(2562, YearType.ATHIKAMAT, "2019-04-05"),
        2563 to ThaiYearConfig(2563, YearType.NORMAL, "2020-03-24"),
        2564 to ThaiYearConfig(2564, YearType.ATHIKAWAN, "2021-04-12"),
        2565 to ThaiYearConfig(2565, YearType.ATHIKAMAT, "2022-04-01"),
        2566 to ThaiYearConfig(2566, YearType.NORMAL, "2023-03-22"),
        2567 to ThaiYearConfig(2567, YearType.ATHIKAWAN, "2024-04-09"),
        2568 to ThaiYearConfig(2568, YearType.ATHIKAMAT, "2025-03-29"),
        2569 to ThaiYearConfig(2569, YearType.NORMAL, "2026-03-19"),
        2570 to ThaiYearConfig(2570, YearType.NORMAL, "2027-04-06"),
        2571 to ThaiYearConfig(2571, YearType.ATHIKAMAT, "2028-03-25"),
        2572 to ThaiYearConfig(2572, YearType.NORMAL, "2029-03-14"),
        2573 to ThaiYearConfig(2573, YearType.ATHIKAWAN, "2030-04-02"),
        2574 to ThaiYearConfig(2574, YearType.ATHIKAMAT, "2031-03-22"),
        2575 to ThaiYearConfig(2575, YearType.NORMAL, "2032-03-10"),
        2576 to ThaiYearConfig(2576, YearType.NORMAL, "2033-03-29"),
        2577 to ThaiYearConfig(2577, YearType.ATHIKAMAT, "2034-03-18"),
        2578 to ThaiYearConfig(2578, YearType.NORMAL, "2035-03-08"),
        2579 to ThaiYearConfig(2579, YearType.ATHIKAWAN, "2036-03-26"),
        2580 to ThaiYearConfig(2580, YearType.ATHIKAMAT, "2037-03-15")
    )

    /**
     * จุดอ้างอิงหลัก: วันขึ้น 1 ค่ำ เดือน 5 พ.ศ. 2566
     * วันที่ 22 มีนาคม 2566 = 22 March 2023
     */
    val anchorDate: LocalDate = LocalDate.of(2023, 3, 22)
    val anchorYearBE: Int = 2566
    val anchorMonth: Int = 5  // เดือน 5
    val anchorDay: Int = 1    // ขึ้น 1 ค่ำ

    /**
     * ชื่อเดือนไทย
     */
    val thaiMonthNames = arrayOf(
        "", // index 0 ไม่ใช้
        "อ้าย", "ยี่", "สาม", "สี่", "ห้า", "หก",
        "เจ็ด", "แปด", "เก้า", "สิบ", "สิบเอ็ด", "สิบสอง"
    )

    /**
     * ชื่อวันในสัปดาห์
     */
    val thaiDayNames = arrayOf(
        "วันจันทร์", "วันอังคาร", "วันพุธ", "วันพฤหัสบดี",
        "วันศุกร์", "วันเสาร์", "วันอาทิตย์"
    )

    /**
     * ปีนักษัตร (12 ปี)
     */
    val zodiacNames = arrayOf(
        "ชวด", "ฉลู", "ขาล", "เถาะ", "มะโรง", "มะเส็ง",
        "มะเมีย", "มะแม", "วอก", "ระกา", "จอ", "กุน"
    )

    /**
     * ศก (10 ศก)
     */
    val sakNames = arrayOf(
        "สัมฤทธิศก", "เอกศก", "โทศก", "ตรีศก", "จัตวาศก",
        "เบญจศก", "ฉศก", "สัปตศก", "อัฏฐศก", "นพศก"
    )

    /**
     * ชื่อราศี (สำหรับแสดงเพิ่มเติม)
     */
    val zodiacAnimalEmojis = arrayOf(
        "🐀", "🐂", "🐅", "🐇", "🐉", "🐍",
        "🐴", "🐐", "🐵", "🐔", "🐕", "🐖"
    )
}