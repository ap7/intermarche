package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.store.Store
import org.threeten.bp.LocalDate
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter
import java.util.Locale

private var fullDateFormatter = DateTimeFormatter.ofPattern("EEEE dd MMMM yyyy")
private var timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

val DeliveryMethod.firstAvailableSlot: DeliveryMethod.TimeSlot?
    get() = dayWithAvailableSlotsList
            .takeIf { it.isNotEmpty() }?.flatMap { it.timeSlots }?.first { it.status == DeliveryMethod.TimeSlot.Status.AVAILABLE }

val DeliveryMethod.dayWithAvailableSlotsList
    get() = daysList.filter { it.timeSlots.any { it.status == DeliveryMethod.TimeSlot.Status.AVAILABLE } }

val DeliveryMethod.TimeSlot.formattedSlot
    get() = "${start.format(timeFormatter)} - ${end.format(timeFormatter)}"

val DeliveryMethod.Day.availableSlots: List<DeliveryMethod.TimeSlot>
    get() = timeSlots.filter { it -> it.status == DeliveryMethod.TimeSlot.Status.AVAILABLE }

fun DeliveryMethod.firstSlotFormattedDay(locale: Locale = Locale.getDefault()): String? {
    return firstAvailableSlot?.start?.formatDay(locale)
}

fun DeliveryMethod.Day.format(locale: Locale = Locale.getDefault()): String {
    return date.formatDay(locale)
}

fun ZonedDateTime.formatDay(locale: Locale = Locale.getDefault()): String = toLocalDate().formatDay(locale)

fun LocalDate.formatDay(locale: Locale = Locale.getDefault()): String = format(fullDateFormatter.withLocale(locale))

fun DeliveryMethod.getFees(timeSlot: DeliveryMethod.TimeSlot): List<Fee> = mutableListOf<Fee>().apply {
    this += Fee(accessMode.toFeeType(), Amount(timeSlot.fees, timeSlot.freeShipping))
    volumeFees.let { if (it > 0.0) this += Fee(Fee.Type.VOLUME, Amount(it)) }
    locationFees.let { if (it > 0.0) this += Fee(Fee.Type.LOCATION, Amount(it)) }
}.toList()

fun Store.AccessMode.toFeeType() = if (this == Store.AccessMode.SHIPPING) Fee.Type.DELIVERY else Fee.Type.PREPARATION
