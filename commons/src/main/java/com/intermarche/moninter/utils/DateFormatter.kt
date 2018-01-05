package com.intermarche.moninter.utils

import org.threeten.bp.LocalDate
import org.threeten.bp.Month
import org.threeten.bp.ZoneId
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter
import java.util.Locale

object DateFormatter {

    private const val DATE_PATTERN = "dd/MM/yyyy"

    private val formatter = DateTimeFormatter.ofPattern(DATE_PATTERN)

    fun format(year: Int, month: Month, dayOfMonth: Int, locale: Locale): String {
        return format(LocalDate.of(year, month, dayOfMonth))
    }

    fun format(date: LocalDate): String {
        return synchronized(this) {
            date.format(formatter)
        }
    }

    fun format(dateTime: ZonedDateTime): String {
        return synchronized(this) {
            dateTime.withZoneSameInstant(ZoneId.systemDefault()).format(formatter)
        }
    }

    fun parse(date: String): LocalDate {
        return synchronized(this) {
            LocalDate.parse(date, formatter)
        }
    }

}