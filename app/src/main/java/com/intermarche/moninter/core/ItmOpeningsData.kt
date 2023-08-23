package com.intermarche.moninter.core

import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.utils.localZone
import org.threeten.bp.Instant
import org.threeten.bp.LocalDateTime

data class ItmOpeningsData(
    val openingDays: List<Store.OpeningDay>,
    val exceptionalDates: List<Store.ExceptionalDate>?,
    val currentTime: LocalDateTime,
)

fun Store.toOpenings(currentTime: LocalDateTime) =
    ItmOpeningsData(openingDays, exceptionalDates, currentTime)

fun Store.toOpenings(timestamp: Long) =
    ItmOpeningsData(
        openingDays,
        exceptionalDates,
        LocalDateTime.ofInstant(Instant.ofEpochMilli(timestamp), localZone),
    )
