package com.intermarche.moninter.utils

import org.threeten.bp.LocalDate
import org.threeten.bp.format.DateTimeFormatter
import java.util.Locale

object DateFormatter {

    private const val DATE_PATTERN = "dd/MM/yyyy"

    private var currentLocale: Locale = Locale.getDefault()
    private var formatter = DateTimeFormatter.ofPattern(DATE_PATTERN, currentLocale)

    fun format(year: Int, month: Int, dayOfMont: Int, locale: Locale) : String {
        return format(LocalDate.of(year, month + 1, dayOfMont), locale)
    }

    fun format(date: LocalDate, locale: Locale): String {
        return synchronized(this) {
            if (locale != currentLocale) {
                currentLocale = locale
                formatter = formatter.withLocale(locale)
            }
            date.format(formatter)
        }
    }

    fun parse(date: String, locale: Locale): LocalDate {
        return synchronized(this) {
            if (locale != currentLocale) {
                currentLocale = locale
                formatter = formatter.withLocale(locale)
            }
            LocalDate.parse(date, formatter)
        }
    }
}