package com.intermarche.moninter.utils

import org.threeten.bp.Instant
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalDateTime
import org.threeten.bp.LocalTime
import org.threeten.bp.ZoneId
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter
import java.util.Date

fun LocalDate.toEpochMilli(): Long {
    return this.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
}

fun LocalDate.toDate() : Date = this.atStartOfDay(ZONE_ID_PARIS).toDate()

fun ZonedDateTime.toDate() : Date = Date(this.toEpochMilli())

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
