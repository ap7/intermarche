package com.intermarche.moninter.utils

import org.threeten.bp.LocalDate
import org.threeten.bp.Month
import org.threeten.bp.ZoneId
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter
import java.util.Locale

object DateFormatter {

    private const val DATE_PATTERN = "dd/MM/yyyy"

    private var currentLocale: Locale = Locale.getDefault()
    private var formatter = DateTimeFormatter.ofPattern(DATE_PATTERN, currentLocale)

    fun format(year: Int, month: Month, dayOfMonth: Int, locale: Locale): String {
        return format(LocalDate.of(year, month, dayOfMonth), locale)
    }

    fun format(date: LocalDate, locale: Locale): String {
        return synchronized(this) {
            checkLocale(locale)
            date.format(formatter)
        }
    }

    fun format(dateTime: ZonedDateTime, locale: Locale): String {
        return synchronized(this) {
            checkLocale(locale)
            dateTime.withZoneSameInstant(ZoneId.systemDefault()).format(formatter)
        }
    }

    fun parse(date: String, locale: Locale): LocalDate {
        return synchronized(this) {
            checkLocale(locale)
            LocalDate.parse(date, formatter)
        }
    }

    private fun checkLocale(locale: Locale) {
        if (locale != currentLocale) {
            currentLocale = locale
            formatter = formatter.withLocale(locale)
        }
    }
}