package com.intermarche.moninter.utils

import org.threeten.bp.LocalDate
import org.threeten.bp.Month
import org.threeten.bp.ZoneId
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter
import java.util.Locale

object DateFormatter {

    private const val DATE_PATTERN = "dd/MM/yyyy"
    private const val DATE_DAY_PATTERN = "E dd MMMM yyyy"
    private const val DATE_SLOT_TAG_PATTERN = "yyyyMMdd_HH:mm:ss"
    private val formatter = DateTimeFormatter.ofPattern(DATE_PATTERN)
    private val formatterDayName = DateTimeFormatter.ofPattern(DATE_DAY_PATTERN)
    private val slotTagFormatter = DateTimeFormatter.ofPattern(DATE_SLOT_TAG_PATTERN)

    fun format(year: Int, month: Month, dayOfMonth: Int, locale: Locale): String {
        return format(LocalDate.of(year, month, dayOfMonth))
    }

    fun format(date: LocalDate, showDayName: Boolean = false): String {
        return if (showDayName) date.format(formatterDayName) else date.format(formatter)
    }

    fun format(dateTime: ZonedDateTime): String {
        return dateTime.withZoneSameInstant(ZoneId.systemDefault()).format(formatter)
    }

    fun formatSlotTag(dateTime: ZonedDateTime): String {
        return dateTime.withZoneSameInstant(ZoneId.systemDefault()).format(slotTagFormatter)
    }

    fun parse(date: String): LocalDate {
        return LocalDate.parse(date, formatter)
    }

}