package com.intermarche.moninter.utils

import org.threeten.bp.LocalDate
import org.threeten.bp.Month
import org.threeten.bp.ZoneId
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter
import java.util.Locale

object TimeFormatter {
    private const val DATE_PATTERN = "HH'h'mm"

    private var currentLocale: Locale = Locale.getDefault()
    private var formatter = DateTimeFormatter.ofPattern(DATE_PATTERN, currentLocale)


    fun format(dateTime: ZonedDateTime, locale: Locale): String {
        return synchronized(this) {
            checkLocale(locale)
            dateTime.withZoneSameInstant(ZoneId.systemDefault()).format(formatter)
        }
    }

    private fun checkLocale(locale: Locale) {
        if (locale != currentLocale) {
            currentLocale = locale
            formatter = formatter.withLocale(locale)
        }
    }
}