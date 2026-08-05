package com.example.ui

import java.util.Calendar
import java.util.Locale

object ShamsiCalendar {
    val monthNames = listOf(
        "فروردین", "اردیبهشت", "خرداد",
        "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر",
        "دی", "بهمن", "اسفند"
    )

    val dayNames = listOf(
        "شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه"
    )

    fun gregorianToJalali(gy: Int, gm: Int, gd: Int): JalaliDate {
        val gDaysInMonth = intArrayOf(31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
        val jDaysInMonth = intArrayOf(31, 31, 31, 31, 31, 31, 30, 30, 30, 30, 30, 29)

        val gy2 = gy - 1600
        val gm2 = gm - 1
        val gd2 = gd - 1

        var gDayNo = 365 * gy2 + (gy2 + 3) / 4 - (gy2 + 99) / 100 + (gy2 + 399) / 400
        for (i in 0 until gm2) {
            gDayNo += gDaysInMonth[i]
        }
        if (gm2 > 1 && ((gy2 % 4 == 0 && gy2 % 100 != 0) || (gy2 % 400 == 0))) {
            gDayNo++
        }
        gDayNo += gd2

        var jDayNo = gDayNo - 79

        val jNp = jDayNo / 12053
        jDayNo %= 12053

        var jy = 979 + 33 * jNp + 4 * (jDayNo / 1461)
        jDayNo %= 1461

        if (jDayNo >= 366) {
            jy += (jDayNo - 1) / 365
            jDayNo = (jDayNo - 1) % 365
        }

        var jm = 0
        for (i in 0 until 12) {
            val limit = jDaysInMonth[i] + if (i == 11 && isLeapYear(jy)) 1 else 0
            if (jDayNo < limit) {
                jm = i + 1
                break
            }
            jDayNo -= limit
        }
        val jd = jDayNo + 1

        return JalaliDate(jy, jm, jd)
    }

    fun jalaliToGregorian(jy: Int, jm: Int, jd: Int): GregorianDate {
        val gDaysInMonth = intArrayOf(31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
        val jDaysInMonth = intArrayOf(31, 31, 31, 31, 31, 31, 30, 30, 30, 30, 30, 29)

        val jy2 = jy - 979
        val jm2 = jm - 1
        val jd2 = jd - 1

        var jDayNo = 365 * jy2 + (jy2 / 33) * 8 + (jy2 % 33 + 3) / 4
        for (i in 0 until jm2) {
            jDayNo += jDaysInMonth[i]
        }
        jDayNo += jd2

        var gDayNo = jDayNo + 79

        var gy = 1600 + 400 * (gDayNo / 146097)
        gDayNo %= 146097

        var leap = true
        if (gDayNo >= 36525) {
            gDayNo--
            gy += 100 * (gDayNo / 36524)
            gDayNo %= 36524
            if (gDayNo >= 365) {
                gDayNo++
            } else {
                leap = false
            }
        }

        gy += 4 * (gDayNo / 1461)
        gDayNo %= 1461

        if (gDayNo >= 366) {
            gDayNo--
            gy += gDayNo / 365
            gDayNo %= 365
            leap = false
        }

        var gm = 0
        var gd = 0
        gDaysInMonth[1] = if (leap) 29 else 28
        for (i in 0 until 12) {
            if (gDayNo < gDaysInMonth[i]) {
                gm = i + 1
                gd = gDayNo + 1
                break
            }
            gDayNo -= gDaysInMonth[i]
        }

        return GregorianDate(gy, gm, gd)
    }

    fun isLeapYear(jy: Int): Boolean {
        val remainder = (jy - 474) % 2820
        val a = ((remainder + 474) + 38) * 31 % 128
        return a < 31
    }

    fun getDaysInMonth(jy: Int, jm: Int): Int {
        return when (jm) {
            in 1..6 -> 31
            in 7..11 -> 30
            12 -> if (isLeapYear(jy)) 30 else 29
            else -> 30
        }
    }

    fun today(): JalaliDate {
        val cal = Calendar.getInstance()
        return gregorianToJalali(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun getDayOfWeek(jy: Int, jm: Int, jd: Int): Int {
        val gDate = jalaliToGregorian(jy, jm, jd)
        val cal = Calendar.getInstance()
        cal.set(gDate.year, gDate.month - 1, gDate.day)
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        return when (dayOfWeek) {
            Calendar.SATURDAY -> 0
            Calendar.SUNDAY -> 1
            Calendar.MONDAY -> 2
            Calendar.TUESDAY -> 3
            Calendar.WEDNESDAY -> 4
            Calendar.THURSDAY -> 5
            Calendar.FRIDAY -> 6
            else -> 0
        }
    }

    fun parse(dateStr: String): JalaliDate? {
        val cleanStr = dateStr.replace("۰", "0")
            .replace("۱", "1")
            .replace("۲", "2")
            .replace("۳", "3")
            .replace("۴", "4")
            .replace("۵", "5")
            .replace("۶", "6")
            .replace("۷", "7")
            .replace("۸", "8")
            .replace("۹", "9")
        val parts = cleanStr.split("/")
        if (parts.size != 3) return null
        return try {
            val y = parts[0].toInt()
            val m = parts[1].toInt()
            val d = parts[2].toInt()
            if (m in 1..12 && d in 1..getDaysInMonth(y, m)) {
                JalaliDate(y, m, d)
            } else null
        } catch (e: Exception) {
            null
        }
    }

    fun format(date: JalaliDate): String {
        return String.format(Locale.US, "%04d/%02d/%02d", date.year, date.month, date.day)
    }
}

data class JalaliDate(val year: Int, val month: Int, val day: Int) {
    override fun toString(): String = ShamsiCalendar.format(this)
    
    fun toFriendlyString(): String {
        val weekdayName = ShamsiCalendar.dayNames[ShamsiCalendar.getDayOfWeek(year, month, day)]
        val monthName = ShamsiCalendar.monthNames[month - 1]
        return "$weekdayName، ${day.toString().toPersianDigits()} $monthName ${year.toString().toPersianDigits()}"
    }
}

data class GregorianDate(val year: Int, val month: Int, val day: Int)
