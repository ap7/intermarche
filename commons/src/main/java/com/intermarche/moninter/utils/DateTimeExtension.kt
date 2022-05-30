package com.intermarche.moninter.utils

import java.text.DecimalFormat
import java.text.NumberFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeUnit.DAYS
import java.util.concurrent.TimeUnit.HOURS
import java.util.concurrent.TimeUnit.MINUTES
import java.util.concurrent.TimeUnit.SECONDS
import org.threeten.bp.DayOfWeek
import org.threeten.bp.Instant
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalDateTime
import org.threeten.bp.LocalTime
import org.threeten.bp.ZoneId
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter
import org.threeten.bp.format.TextStyle

val countryLocale: Locale = if (BuildConfig.FLAVOR == "pt") Locale("pt", "PT") else Locale.FRANCE

fun LocalDate.toEpochMilli(): Long {
    return this.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
}

fun LocalDate.toDate(zoneId: ZoneId = ZONE_ID_PARIS): Date = this.atStartOfDay(zoneId).toDate()

fun ZonedDateTime.toDate(): Date = Date(this.toEpochMilli())

val ZONE_ID_PARIS: ZoneId = ZoneId.of("Europe/Paris")
val ZONE_ID_UTC: ZoneId = ZoneId.of("UTC")
val defaultZone: ZoneId
    get() = ZoneId.systemDefault()

fun now(): ZonedDateTime = ZonedDateTime.now(ZONE_ID_PARIS)
fun ZonedDateTime.toEpochMilli(): Long = toInstant().toEpochMilli()

fun ZonedDateTime.format(
    formatter: DateTimeFormatter,
    zoneId: ZoneId
): String = withZoneSameInstant(zoneId).format(formatter)

fun LocalDateTime.format(
    formatter: DateTimeFormatter,
    zoneId: ZoneId
): String = atZone(zoneId).format(formatter)

fun String.toZonedDateTime(
    formatter: DateTimeFormatter = DateTimeFormatter.ISO_OFFSET_DATE_TIME
): ZonedDateTime {
    return try {
        ZonedDateTime.parse(this, formatter)
    } catch (e: Exception) {
        millisToZonedDateTime()
    }
}

fun Long.fromTimestampToDayMonthYear(): String {
    return try {
        val f: NumberFormat = DecimalFormat("00")
        val cal = Calendar.getInstance()
        cal.timeInMillis = this * 1000
        "${f.format(cal.get(Calendar.DAY_OF_MONTH))}/${f.format(cal.get(Calendar.MONTH) + 1)}/${
        cal.get(
            Calendar.YEAR
        )
        }"
    } catch (exception: Exception) {
        ""
    }
}

fun Long.toZonedDateTime() = ZonedDateTime.ofInstant(
    Instant.ofEpochMilli(this), ZONE_ID_PARIS
)

fun String.millisToZonedDateTime(): ZonedDateTime =
    ZonedDateTime.ofInstant(Instant.ofEpochSecond(split(".")[0].toLong()), ZONE_ID_PARIS)

fun String.toLocalDate(formatter: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE): LocalDate =
    LocalDate.parse(this, formatter)

fun String.toLocalDateTime(formatter: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME): LocalDateTime =
    LocalDateTime.parse(this, formatter)

private val uiFormatter = DateTimeFormatter.ofPattern("HH:mm")
fun LocalTime.uiFormat(): String = this.format(uiFormatter)
fun ZonedDateTime.toCalendar(): Calendar {
    val calendar = Calendar.getInstance()
    calendar.set(
        this.year, this.monthValue - 1, this.dayOfMonth,
        this.hour, this.minute, this.second
    )
    return calendar
}

fun Long.milliSecondsToTime(daysNeeded: Boolean = false): Map<TimeUnit, Long> {
    val mutableMap = mutableMapOf<TimeUnit, Long>()
    var remainingDays: Long = 0
    if (daysNeeded) {
        remainingDays = TimeUnit.MILLISECONDS.toDays(this)
        mutableMap[DAYS] = remainingDays
    }
    val remainingHour = TimeUnit.MILLISECONDS.toHours(this) - DAYS.toHours(remainingDays)
    mutableMap[HOURS] = remainingHour
    val remainingMinutes = TimeUnit.MILLISECONDS.toMinutes(this) - HOURS.toMinutes(
        remainingHour
    ) - DAYS.toMinutes(remainingDays)
    mutableMap[MINUTES] = remainingMinutes
    val remainingSeconds =
        TimeUnit.MILLISECONDS.toSeconds(this) - HOURS.toSeconds(remainingHour) -
            MINUTES.toSeconds(
                remainingMinutes
            ) - DAYS.toSeconds(remainingDays)
    mutableMap[SECONDS] = remainingSeconds
    return mutableMap
}

fun DayOfWeek?.getLabel() =
    this?.getDisplayName(TextStyle.FULL_STANDALONE, countryLocale)?.lowercase() ?: ""

fun String.parseInstantDate() =
    LocalDateTime.ofInstant(Instant.parse(this), ZONE_ID_PARIS)
