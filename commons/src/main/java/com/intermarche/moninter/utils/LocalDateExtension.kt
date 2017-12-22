package com.intermarche.moninter.utils

import org.threeten.bp.LocalDate
import org.threeten.bp.ZoneId
import org.threeten.bp.ZonedDateTime

fun LocalDate.toEpochMilli(): Long {
    return this.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
}

val ZONE_ID_PARIS: ZoneId = ZoneId.of("Europe/Paris")

fun now(): ZonedDateTime = ZonedDateTime.now()
fun ZonedDateTime.toEpochMilli(): Long = toInstant().toEpochMilli()