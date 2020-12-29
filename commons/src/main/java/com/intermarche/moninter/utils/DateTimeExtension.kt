package com.intermarche.moninter.utils

import org.threeten.bp.*
import org.threeten.bp.format.DateTimeFormatter
import org.threeten.bp.format.TextStyle
import java.util.*
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeUnit.DAYS
import java.util.concurrent.TimeUnit.HOURS
import java.util.concurrent.TimeUnit.MINUTES
import java.util.concurrent.TimeUnit.SECONDS

fun LocalDate.toEpochMilli(): Long {
    return this.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
}

fun LocalDate.toDate(): Date = this.atStartOfDay(ZONE_ID_PARIS).toDate()

fun ZonedDateTime.toDate(): Date = Date(this.toEpochMilli())

val ZONE_ID_PARIS: ZoneId = ZoneId.of("Europe/Paris")
val defaultZone: ZoneId
    get() = ZoneId.systemDefault()

fun now(): ZonedDateTime = ZonedDateTime.now(ZONE_ID_PARIS)
fun ZonedDateTime.toEpochMilli(): Long = toInstant().toEpochMilli()

fun ZonedDateTime.format(formatter: DateTimeFormatter,
                         zoneId: ZoneId): String = withZoneSameInstant(zoneId).format(formatter)

fun LocalDateTime.format(formatter: DateTimeFormatter,
                         zoneId: ZoneId): String = atZone(zoneId).format(formatter)

fun String.toZonedDateTime(formatter: DateTimeFormatter = DateTimeFormatter.ISO_OFFSET_DATE_TIME): ZonedDateTime {
    return try {
        ZonedDateTime.parse(this, formatter)
    } catch (e: Exception) {
        millisToZonedDateTime()
    }
}

fun Long.toZonedDateTime() = ZonedDateTime.ofInstant(Instant.ofEpochMilli(this), ZONE_ID_PARIS)

fun String.millisToZonedDateTime(): ZonedDateTime = ZonedDateTime.ofInstant(Instant.ofEpochSecond(split(".")[0].toLong()), ZONE_ID_PARIS)
fun String.toLocalDate(formatter: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE): LocalDate = LocalDate.parse(this, formatter)

private val uiFormatter = DateTimeFormatter.ofPattern("HH:mm")
fun LocalTime.uiFormat(): String = this.format(uiFormatter)
fun ZonedDateTime.toCalendar(): Calendar {
    val calendar = Calendar.getInstance()
    calendar.set(this.year, this.monthValue - 1, this.dayOfMonth,
                 this.hour, this.minute, this.second)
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
    val remainingMinutes = TimeUnit.MILLISECONDS.toMinutes(this) - HOURS.toMinutes(remainingHour) - DAYS.toMinutes(remainingDays)
    mutableMap[MINUTES] = remainingMinutes
    val remainingSeconds = TimeUnit.MILLISECONDS.toSeconds(this) - HOURS.toSeconds(remainingHour) - MINUTES.toSeconds(remainingMinutes) - DAYS.toSeconds(remainingDays)
    mutableMap[SECONDS] = remainingSeconds
    return mutableMap
}

fun DayOfWeek?.getLabel() = this?.getDisplayName(TextStyle.FULL_STANDALONE, Locale.FRANCE)?.toLowerCase() ?: ""

