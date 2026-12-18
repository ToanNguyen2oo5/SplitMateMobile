package com.nhom10.splitmate.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs

/** Định dạng tiền VNĐ theo chuẩn Việt Nam: 4.000.000đ. */
object CurrencyFormatter {
    private val symbols = DecimalFormatSymbols(Locale.forLanguageTag("vi-VN")).apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }

    fun format(amount: Long): String = DecimalFormat("#,###", symbols).format(amount).ifEmpty { "0" } + "đ"

    /** Hiển thị số dư kèm dấu: +1.000đ hoặc -1.000đ. */
    fun formatSigned(amount: Long): String = when {
        amount > 0 -> "+" + format(amount)
        amount < 0 -> "-" + format(abs(amount))
        else -> format(0)
    }

    /** Định dạng số khi người dùng đang nhập (không có ký hiệu đ). */
    fun formatInput(digits: String): String {
        val value = digits.toLongOrNull() ?: return ""
        return DecimalFormat("#,###", symbols).format(value)
    }

    /** Lấy giá trị số từ chuỗi người dùng nhập. */
    fun parse(text: String): Long? = text.filter { it.isDigit() }.takeIf { it.isNotEmpty() }?.toLongOrNull()
}
