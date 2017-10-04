package com.intermarche.moninter.utils

import org.threeten.bp.LocalDate
import org.threeten.bp.ZoneId

fun LocalDate.atLocalTimeZoneStartOfDayMillis(): Long {
    return this.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
}