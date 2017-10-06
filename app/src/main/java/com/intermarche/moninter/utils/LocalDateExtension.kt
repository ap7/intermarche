package com.intermarche.moninter.utils

import org.threeten.bp.LocalDate
import org.threeten.bp.ZoneId

fun LocalDate.toEpochMilli(): Long {
    return this.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
}