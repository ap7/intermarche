package com.intermarche.moninter.core

import com.intermarche.moninter.domain.gasstation.GasStationDetails
import com.intermarche.moninter.domain.store.Store
import org.threeten.bp.LocalDateTime

internal fun GasStationDetails.topOpenings(currentTime: LocalDateTime) =
    ItmOpeningsData(openingDays, exceptionalDates, currentTime)

internal fun Store.DateSlot?.isCurrentDateInSlotDate(date: LocalDateTime): Boolean {
    val dateFrom = this?.from
    val dateTo = this?.to
    return dateFrom != null && dateTo != null && date.toLocalDate() in dateFrom..dateTo
}

internal fun Store.TimeSlot?.isCurrentTimeInSlotTime(date: LocalDateTime) =
    this != null && from.isBefore(date.toLocalTime()) && to.isAfter(date.toLocalTime())

internal fun List<Store.TimeSlot?>?.isCurrentTimeInSlotsTime(date: LocalDateTime) =
    this?.any { it.isCurrentTimeInSlotTime(date) } ?: false

//region Exceptional Date related
internal fun Store.ExceptionalDate.isExceptionnalDateNow(dateTime: LocalDateTime) =
    date.isCurrentDateInSlotDate(dateTime) && slots?.filterNotNull()?.takeIf { it.isNotEmpty() }
        ?.isCurrentTimeInSlotsTime(dateTime) ?: true

internal fun List<Store.ExceptionalDate>?.isExceptionalOpeningNow(date: LocalDateTime) =
    getNextExceptionalOpening(date)?.isExceptionnalDateNow(date) ?: false

internal fun List<Store.ExceptionalDate>?.isExceptionalClosingNow(date: LocalDateTime) =
    getNextExceptionalClosing(date)?.isExceptionnalDateNow(date) ?: false

internal fun List<Store.ExceptionalDate>?.getNextExceptionalOpening(date: LocalDateTime) =
    getExceptionalOpenings(date)?.firstOrNull()

internal fun List<Store.ExceptionalDate>?.getNextExceptionalClosing(date: LocalDateTime) =
    getExceptionalClosings(date)?.firstOrNull()

internal fun List<Store.ExceptionalDate>?.getExceptionalOpenings(date: LocalDateTime) =
    nextExceptionalDates(date)?.filter {
        it.type == Store.ExceptionalDate.ExceptionalDateType.EXCEPTIONAL_OPENING
    }

internal fun List<Store.ExceptionalDate>?.getExceptionalClosings(date: LocalDateTime) =
    nextExceptionalDates(date)?.filter {
        it.type == Store.ExceptionalDate.ExceptionalDateType.EXCEPTIONAL_CLOSING
    }

internal fun List<Store.ExceptionalDate>?.nextExceptionalDates(date: LocalDateTime):
    List<Store.ExceptionalDate>? = this?.filter { exceptionalDate ->
    exceptionalDate.date?.to?.isAfter(date.toLocalDate()) ?: false
}
//endregion
