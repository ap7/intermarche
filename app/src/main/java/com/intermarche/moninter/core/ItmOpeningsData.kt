package com.intermarche.moninter.core

import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.utils.localZone
import org.threeten.bp.LocalDateTime
import org.threeten.bp.ZonedDateTime

data class ItmOpeningsData(
    val openingDays: List<Store.OpeningDay>,
    val exceptionalDates: List<Store.ExceptionalDate>?,
    val currentTime: LocalDateTime,
)

fun Store.toOpenings(currentTime: LocalDateTime) =
    ItmOpeningsData(openingDays, exceptionalDates, currentTime)

fun Store.toOpenings(now: ZonedDateTime = ZonedDateTime.now(localZone)) =
    ItmOpeningsData(
        openingDays,
        exceptionalDates,
        LocalDateTime.from(now),
    )
