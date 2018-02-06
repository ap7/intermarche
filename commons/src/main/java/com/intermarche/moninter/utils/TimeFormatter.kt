package com.intermarche.moninter.utils

import org.threeten.bp.ZoneId
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter
import java.util.Locale

object TimeFormatter {
    private const val TIME_PATTERN = "HH'h'mm"

    private var currentLocale: Locale = Locale.getDefault()
    private var formatter = DateTimeFormatter.ofPattern(TIME_PATTERN, currentLocale)


    fun format(dateTime: ZonedDateTime, locale: Locale, targetZoneId: ZoneId = ZoneId.systemDefault()): String {
        return synchronized(this) {
            checkLocale(locale)
            dateTime.withZoneSameInstant(targetZoneId).format(formatter)
        }
    }

    private fun checkLocale(locale: Locale) {
        if (locale != currentLocale) {
            currentLocale = locale
            formatter = formatter.withLocale(locale)
        }
    }
}