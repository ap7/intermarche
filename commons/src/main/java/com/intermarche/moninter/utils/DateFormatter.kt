package com.intermarche.moninter.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalDateTime
import org.threeten.bp.Month
import org.threeten.bp.ZoneId
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter

object DateFormatter {

    private const val DATE_PATTERN = "dd/MM/yyyy"
    private const val DATE_DAY_PATTERN = "E dd MMMM yyyy"
    private const val DATE_SLOT_TAG_PATTERN = "yyyyMMdd_HH:mm:ss"
    private const val YEAR_MONTH_DAY_PATTERN = "yyyyMMdd"
    private const val DATE_PARCEL_PATTERN = "dd LLL yy"
    private const val DATE_MKP_SELLER_PATTERN = "yyyy-MM-dd'T'HH:mm:ss.SSS"
    private const val DATE_HELENA_PATTERN = "yyyy-MM-dd'T'HH:mm:ss"
    private const val DATE_COMMUNITY_PATTERN = "yyyy-MM-dd"
    private const val DATE_TICKETS_FULL_PATTERN = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'"
    private const val DATE_TICKETS_DAY_PATTERN = "EEEE dd/MM/YYYY"
    private const val DATE_TICKETS_TIME_PATTERN = "HH:mm"
    private const val DATE_TICKETS_MONTH_PATTERN = "MMMM yyyy"
    private const val DATE_MIN_DELIVERY_PATTERN = "EEEE d MMMM"

    val formatter: DateTimeFormatter = DateTimeFormatter.ofPattern(DATE_PATTERN)
    private val formatterDayName = DateTimeFormatter.ofPattern(DATE_DAY_PATTERN)
    private val slotTagFormatter = DateTimeFormatter.ofPattern(DATE_SLOT_TAG_PATTERN)
    private val dateParcel = DateTimeFormatter.ofPattern(DATE_PARCEL_PATTERN)
    private val formatStingToDate = DateTimeFormatter.ofPattern(YEAR_MONTH_DAY_PATTERN)
    private val standardDeliveryDate: DateTimeFormatter =
        DateTimeFormatter.ofPattern(DATE_MIN_DELIVERY_PATTERN, countryLocale)
    val mkpSellerDateFomatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern(DATE_MKP_SELLER_PATTERN)
    val helenaDateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern(DATE_HELENA_PATTERN)
    val communityDateFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern(DATE_COMMUNITY_PATTERN)
    val ticketsFullDateFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern(DATE_TICKETS_FULL_PATTERN)
    val ticketsDateFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern(DATE_TICKETS_DAY_PATTERN)
    val ticketsTimeFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern(DATE_TICKETS_TIME_PATTERN)
    val ticketsMonthFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern(DATE_TICKETS_MONTH_PATTERN)

    fun format(year: Int, month: Month, dayOfMonth: Int): String {
        return format(LocalDate.of(year, month, dayOfMonth))
    }

    fun format(date: LocalDate, showDayName: Boolean = false): String {
        return if (showDayName) date.format(formatterDayName) else date.format(formatter)
    }

    fun format(calendar: Calendar, format: String): String? {
        val dateFormatter = SimpleDateFormat(format, countryLocale)
        return dateFormatter.format(calendar.time)
    }

    fun format(dateTime: ZonedDateTime): String {
        return dateTime.withZoneSameInstant(ZoneId.systemDefault()).format(formatter)
    }

    fun formatSlotTag(dateTime: ZonedDateTime): String {
        return dateTime.withZoneSameInstant(ZoneId.systemDefault()).format(slotTagFormatter)
    }

    fun formatParcelTag(dateTime: ZonedDateTime): String {
        return dateTime.withZoneSameInstant(ZoneId.systemDefault()).format(dateParcel)
    }

    fun parse(date: String, dateTimeFormatter: DateTimeFormatter = formatter): LocalDate {
        return LocalDate.parse(date, dateTimeFormatter)
    }

    fun formatStringToDateOrNull(date: String): LocalDate? {
        return kotlin.runCatching { date.toLocalDate(formatStingToDate) }.getOrNull()
    }

    /**
     * Format standard delivery date
     *
     * @param date
     * @return farmatted date as "mercredi 1 février"
     */
    fun formatStandardDeliveryDate(date: LocalDateTime): String =
        date.format(standardDeliveryDate)
}
