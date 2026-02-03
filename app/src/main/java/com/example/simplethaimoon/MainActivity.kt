package com.example.simplethaimoon

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Calendar
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var selectedDate: LocalDate

    // Views
    private lateinit var tvGregorianDate: TextView
    private lateinit var tvDayOfWeek: TextView
    private lateinit var tvLunarPhase: TextView
    private lateinit var tvLunarMonth: TextView
    private lateinit var tvLunarYear: TextView
    private lateinit var tvBuddhistYear: TextView
    private lateinit var tvNote: TextView
    private lateinit var ivMoonPhase: ImageView
    private lateinit var ivLotus: ImageView
    private lateinit var btnSelectDate: Button
    private lateinit var btnToday: Button
    private lateinit var cardResult: LinearLayout
    private lateinit var layoutHolyDay: LinearLayout

    enum class YearType { NORMAL, ATHIKAMAT, ATHIKAWAN }

    // ข้อมูลจาก myhora.com - วันขึ้น 1 ค่ำ เดือนอ้าย (เดือน 1) ของแต่ละปี
    // เดือนอ้าย = เดือน 1 เป็นเดือนแรกของปีจันทรคติ
    private val lunarMonth1Day1 = mapOf(
        2566 to LocalDate.of(2022, 11, 24),
        2567 to LocalDate.of(2023, 11, 13),
        2568 to LocalDate.of(2024, 12, 1),
        2569 to LocalDate.of(2025, 11, 20),
        2570 to LocalDate.of(2026, 11, 10),
        2571 to LocalDate.of(2027, 11, 29),
        2572 to LocalDate.of(2028, 11, 17),
        2573 to LocalDate.of(2029, 11, 6),
    )

    // ประเภทปี - ข้อมูลจาก myhora.com
    private val yearTypes = mapOf(
        2566 to YearType.NORMAL,
        2567 to YearType.ATHIKAWAN,
        2568 to YearType.ATHIKAMAT,
        2569 to YearType.NORMAL,
        2570 to YearType.NORMAL,
        2571 to YearType.ATHIKAMAT,
        2572 to YearType.NORMAL,
        2573 to YearType.ATHIKAWAN,
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        selectedDate = LocalDate.now()

        initViews()
        setupClickListeners()
        updateDisplay()
    }

    private fun initViews() {
        tvGregorianDate = findViewById(R.id.tvGregorianDate)
        tvDayOfWeek = findViewById(R.id.tvDayOfWeek)
        tvLunarPhase = findViewById(R.id.tvLunarPhase)
        tvLunarMonth = findViewById(R.id.tvLunarMonth)
        tvLunarYear = findViewById(R.id.tvLunarYear)
        tvBuddhistYear = findViewById(R.id.tvBuddhistYear)
        tvNote = findViewById(R.id.tvNote)
        ivMoonPhase = findViewById(R.id.ivMoonPhase)
        ivLotus = findViewById(R.id.ivLotus)
        btnSelectDate = findViewById(R.id.btnSelectDate)
        btnToday = findViewById(R.id.btnToday)
        cardResult = findViewById(R.id.cardResult)
        layoutHolyDay = findViewById(R.id.layoutHolyDay)
    }

    private fun setupClickListeners() {
        btnSelectDate.setOnClickListener {
            showDatePicker()
        }

        btnToday.setOnClickListener {
            selectedDate = LocalDate.now()
            updateDisplay()
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        calendar.set(selectedDate.year, selectedDate.monthValue - 1, selectedDate.dayOfMonth)

        val datePicker = DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                selectedDate = LocalDate.of(year, month + 1, dayOfMonth)
                updateDisplay()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        datePicker.show()
    }

    private fun updateDisplay() {
        val formatter = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("th", "TH"))
        tvGregorianDate.text = selectedDate.format(formatter)

        val thaiDayNames = arrayOf(
            "วันจันทร์", "วันอังคาร", "วันพุธ", "วันพฤหัสบดี",
            "วันศุกร์", "วันเสาร์", "วันอาทิตย์"
        )
        tvDayOfWeek.text = thaiDayNames[selectedDate.dayOfWeek.value - 1]

        val lunarData = calculateLunarDate(selectedDate)

        tvLunarPhase.text = lunarData.phase
        tvLunarMonth.text = lunarData.monthName
        tvLunarYear.text = lunarData.zodiacYear
        tvBuddhistYear.text = lunarData.buddhistYear

        updateMoonIcon(lunarData.dayInMonth, lunarData.isWaxing)

        if (lunarData.isHolyDay) {
            layoutHolyDay.visibility = View.VISIBLE
            ivLotus.visibility = View.VISIBLE
        } else {
            layoutHolyDay.visibility = View.GONE
            ivLotus.visibility = View.GONE
        }

        if (lunarData.note.isNotEmpty()) {
            tvNote.visibility = View.VISIBLE
            tvNote.text = lunarData.note
        } else {
            tvNote.visibility = View.GONE
        }
    }

    private fun calculateLunarDate(date: LocalDate): LunarData {
        // หาปี พ.ศ. จันทรคติ และวันเริ่มต้น
        val (lunarYearBE, yearStartDate) = findLunarYear(date)
        val yearType = yearTypes[lunarYearBE] ?: YearType.NORMAL

        // นับจำนวนวันจากวันขึ้น 1 ค่ำ เดือน 1
        val daysSinceYearStart = ChronoUnit.DAYS.between(yearStartDate, date).toInt()

        // คำนวณเดือนและวัน
        val result = calculateMonthAndDay(daysSinceYearStart, yearType)

        // แปลงเป็นเลขไทย
        val thaiDigits = arrayOf('๐', '๑', '๒', '๓', '๔', '๕', '๖', '๗', '๘', '๙')
        fun toThai(num: Int): String = num.toString().map {
            if (it.isDigit()) thaiDigits[it.toString().toInt()] else it
        }.joinToString("")

        val phase = if (result.isWaxing) "ขึ้น" else "แรม"
        val dayThai = toThai(result.dayInMonth)

        // ชื่อเดือนไทย
        val thaiMonthNames = arrayOf(
            "", "อ้าย", "ยี่", "สาม", "สี่", "ห้า", "หก",
            "เจ็ด", "แปด", "เก้า", "สิบ", "สิบเอ็ด", "สิบสอง"
        )

        val monthDisplay = if (result.isSecondMonth8) "๘ หลัง" else toThai(result.month)
        val monthNameDisplay = if (result.isSecondMonth8) {
            "เดือนแปดหลัง"
        } else {
            "เดือน${thaiMonthNames[result.month]}"
        }

        // วันพระ: ขึ้น 8, ขึ้น 15, แรม 8, แรม 14 หรือ 15
        val daysInWaning = getDaysInWaning(result.month, yearType, result.isSecondMonth8)
        val isHolyDay = (result.dayInMonth == 8) ||
                (result.dayInMonth == 15 && result.isWaxing) ||
                (result.dayInMonth == 8 && !result.isWaxing) ||
                (result.dayInMonth == daysInWaning && !result.isWaxing)

        // ปีนักษัตร
        val zodiacNames = arrayOf(
            "ชวด", "ฉลู", "ขาล", "เถาะ", "มะโรง", "มะเส็ง",
            "มะเมีย", "มะแม", "วอก", "ระกา", "จอ", "กุน"
        )
        val zodiacEmojis = arrayOf(
            "🐀", "🐂", "🐅", "🐇", "🐉", "🐍",
            "🐴", "🐐", "🐵", "🐔", "🐕", "🐖"
        )
        val zodiacIndex = (lunarYearBE - 4) % 12

        // จุลศักราช
        val julianYear = lunarYearBE - 1181

        // ศก
        val sakNames = arrayOf(
            "สัมฤทธิศก", "เอกศก", "โทศก", "ตรีศก", "จัตวาศก",
            "เบญจศก", "ฉศก", "สัปตศก", "อัฏฐศก", "นพศก"
        )
        val sakIndex = julianYear % 10

        // หมายเหตุ
        val note = when (yearType) {
            YearType.ATHIKAMAT -> "🔄 ปีนี้มีเดือน ๘ สองหน (อธิกมาส)"
            YearType.ATHIKAWAN -> "📅 ปีนี้เดือน ๗ มี ๓๐ วัน (อธิกวาร)"
            else -> ""
        }

        return LunarData(
            phase = "$phase $dayThai ค่ำ เดือน $monthDisplay",
            monthName = monthNameDisplay,
            zodiacYear = "${zodiacEmojis[zodiacIndex]} ปี${zodiacNames[zodiacIndex]} ${sakNames[sakIndex]} จุลศักราช ${toThai(julianYear)}",
            buddhistYear = "พุทธศักราช ${toThai(lunarYearBE)}",
            isHolyDay = isHolyDay,
            dayInMonth = result.dayInMonth,
            isWaxing = result.isWaxing,
            note = note
        )
    }

    private fun findLunarYear(date: LocalDate): Pair<Int, LocalDate> {
        // ปีจันทรคติเริ่มประมาณเดือน พ.ย.-ธ.ค. ของปีก่อน
        val gregorianYear = date.year

        // ลองหาในปี พ.ศ. ที่เป็นไปได้
        for (yearBE in (gregorianYear + 544) downTo (gregorianYear + 542)) {
            val yearStart = lunarMonth1Day1[yearBE]
            if (yearStart != null && date >= yearStart) {
                // ตรวจสอบว่าไม่เกินปีถัดไป
                val nextYearStart = lunarMonth1Day1[yearBE + 1]
                if (nextYearStart == null || date < nextYearStart) {
                    return Pair(yearBE, yearStart)
                }
            }
        }

        // Fallback
        val fallbackYear = gregorianYear + 543
        val fallbackStart = lunarMonth1Day1[fallbackYear] ?: LocalDate.of(gregorianYear - 1, 11, 15)
        return Pair(fallbackYear, fallbackStart)
    }

    private fun getDaysInMonth(month: Int, yearType: YearType, isSecondMonth8: Boolean): Int {
        return when {
            // เดือน 8 หลัง ในปีอธิกมาส = 30 วัน
            isSecondMonth8 -> 30
            // เดือน 7 ในปีอธิกวาร = 30 วัน
            month == 7 && yearType == YearType.ATHIKAWAN -> 30
            // เดือน 8 หน้า ในปีอธิกมาส = 30 วัน
            month == 8 && yearType == YearType.ATHIKAMAT -> 30
            // เดือนคู่ = 30 วัน, เดือนคี่ = 29 วัน
            month % 2 == 0 -> 30
            else -> 29
        }
    }

    private fun getDaysInWaning(month: Int, yearType: YearType, isSecondMonth8: Boolean): Int {
        val totalDays = getDaysInMonth(month, yearType, isSecondMonth8)
        return totalDays - 15  // ข้างแรม = จำนวนวันทั้งหมด - 15 (ข้างขึ้น)
    }

    private fun calculateMonthAndDay(daysSinceYearStart: Int, yearType: YearType): LunarMonthDay {
        var remainingDays = daysSinceYearStart

        if (remainingDays < 0) {
            // กรณีวันที่ก่อนวันเริ่มต้นปี (ไม่ควรเกิดขึ้น)
            return LunarMonthDay(1, 1, true, false)
        }

        // ลำดับเดือนในปีจันทรคติ: 1, 2, 3, 4, 5, 6, 7, 8, (8หลัง), 9, 10, 11, 12
        val months = mutableListOf<Triple<Int, Int, Boolean>>() // (เดือน, จำนวนวัน, เป็นเดือน8หลังไหม)

        for (m in 1..12) {
            when {
                m == 8 && yearType == YearType.ATHIKAMAT -> {
                    months.add(Triple(8, 30, false))  // เดือน 8 หน้า
                    months.add(Triple(8, 30, true))   // เดือน 8 หลัง
                }
                m == 7 && yearType == YearType.ATHIKAWAN -> {
                    months.add(Triple(7, 30, false))  // เดือน 7 มี 30 วัน
                }
                else -> {
                    val days = if (m % 2 == 0) 30 else 29
                    months.add(Triple(m, days, false))
                }
            }
        }

        // วนหาเดือนและวัน
        for ((month, daysInMonth, isSecond8) in months) {
            if (remainingDays < daysInMonth) {
                // พบเดือนแล้ว
                val dayInMonthRaw = remainingDays + 1  // วันที่ 1-30 ในเดือน
                val isWaxing = dayInMonthRaw <= 15
                val dayInMonth = if (isWaxing) dayInMonthRaw else dayInMonthRaw - 15

                return LunarMonthDay(month, dayInMonth, isWaxing, isSecond8)
            }
            remainingDays -= daysInMonth
        }

        // ถ้าเกินปี (ไม่ควรเกิดขึ้น)
        return LunarMonthDay(12, 15, false, false)
    }

    private fun updateMoonIcon(day: Int, isWaxing: Boolean) {
        val moonDrawable = when {
            day == 15 && isWaxing -> R.drawable.moon_full
            day >= 14 && !isWaxing -> R.drawable.moon_new
            isWaxing -> R.drawable.moon_waxing
            else -> R.drawable.moon_waning
        }
        ivMoonPhase.setImageResource(moonDrawable)
    }

    data class LunarData(
        val phase: String,
        val monthName: String,
        val zodiacYear: String,
        val buddhistYear: String,
        val isHolyDay: Boolean,
        val dayInMonth: Int,
        val isWaxing: Boolean,
        val note: String
    )

    data class LunarMonthDay(
        val month: Int,
        val dayInMonth: Int,
        val isWaxing: Boolean,
        val isSecondMonth8: Boolean
    )
}