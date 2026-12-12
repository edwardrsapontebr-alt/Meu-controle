package com.meucontrole.app.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val brLocale = Locale("pt", "BR")
private val currencyFormat: NumberFormat = NumberFormat.getCurrencyInstance(brLocale)

/** Centavos -> "R$ 1.234,56" */
fun formatBrl(cents: Long): String = currencyFormat.format(cents / 100.0)

/** "123,45" digitado -> centavos. Aceita vírgula ou ponto. */
fun parseBrlToCents(text: String): Long? {
    val clean = text.trim().replace("R$", "").replace(" ", "")
        .replace(".", "").replace(",", ".")
    val value = clean.toDoubleOrNull() ?: return null
    if (value < 0) return null
    return (value * 100).toLong()
}

fun formatDate(millis: Long): String =
    SimpleDateFormat("dd/MM/yyyy", brLocale).format(Date(millis))

fun formatMonthYear(year: Int, monthZeroBased: Int): String {
    val cal = Calendar.getInstance().apply { set(Calendar.YEAR, year); set(Calendar.MONTH, monthZeroBased); set(Calendar.DAY_OF_MONTH, 1) }
    return SimpleDateFormat("MMMM yyyy", brLocale).format(cal.time)
        .replaceFirstChar { it.uppercaseChar() }
}

fun startOfMonth(year: Int, monthZeroBased: Int): Long =
    Calendar.getInstance().apply {
        set(Calendar.YEAR, year); set(Calendar.MONTH, monthZeroBased)
        set(Calendar.DAY_OF_MONTH, 1); set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis

fun endOfMonth(year: Int, monthZeroBased: Int): Long {
    val cal = Calendar.getInstance().apply {
        set(Calendar.YEAR, year); set(Calendar.MONTH, monthZeroBased)
        set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
        set(Calendar.HOUR_OF_DAY, 23); set(Calendar.MINUTE, 59)
        set(Calendar.SECOND, 59); set(Calendar.MILLISECOND, 999)
    }
    return cal.timeInMillis
}

fun startOfDay(millis: Long): Long =
    Calendar.getInstance().apply {
        timeInMillis = millis
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis
