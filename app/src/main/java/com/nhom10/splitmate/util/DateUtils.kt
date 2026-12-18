package com.nhom10.splitmate.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** Định dạng ngày tháng theo chuẩn dd/MM/yyyy. */
object DateUtils {
    const val DATE_PATTERN = "dd/MM/yyyy"
    private const val MONTH_PATTERN = "MM/yyyy"

    fun formatDate(timestamp: Long): String =
        SimpleDateFormat(DATE_PATTERN, Locale.forLanguageTag("vi-VN")).format(Date(timestamp))

    fun formatMonth(timestamp: Long): String =
        SimpleDateFormat(MONTH_PATTERN, Locale.forLanguageTag("vi-VN")).format(Date(timestamp))

    /** Khóa tháng dạng yyyyMM để nhóm/sắp xếp. */
    fun monthKey(timestamp: Long): Int {
        val c = Calendar.getInstance().apply { timeInMillis = timestamp }
        return c.get(Calendar.YEAR) * 100 + c.get(Calendar.MONTH) + 1
    }

    fun monthKeyLabel(key: Int): String = "%02d/%d".format(key % 100, key / 100)

    fun startOfDay(timestamp: Long): Long = Calendar.getInstance().apply {
        timeInMillis = timestamp
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}
