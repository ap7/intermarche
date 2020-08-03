package com.intermarche.moninter.domain.store.delivery

import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.Day
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.ServiceProvider
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot.Status.AVAILABLE
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot.Status.HOLIDAY
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot.Status.UNAVAILABLE
import com.intermarche.moninter.domain.store.delivery.Fee.Type.DELIVERY
import com.intermarche.moninter.domain.store.delivery.Fee.Type.LOCATION
import com.intermarche.moninter.domain.store.delivery.Fee.Type.PREPARATION
import com.intermarche.moninter.domain.store.delivery.Fee.Type.VOLUME
import org.threeten.bp.LocalDate
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter
import java.util.Locale

private var fullDateFormatter = DateTimeFormatter.ofPattern("EEEE dd MMMM yyyy")
private var simpleDateFormatter = DateTimeFormatter.ofPattern("dd MMMM yyyy")
private var timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

val DeliveryMethod.firstAvailableSlot: TimeSlot?
    get() = dayWithAvailableSlotsList
            .takeIf { it.isNotEmpty() }?.flatMap { it.timeSlots }?.first { it.status == AVAILABLE }

val DeliveryMethod.dayWithAvailableSlotsList
    get() = daysList.filter { it.timeSlots.any { it.status == AVAILABLE } }

val DeliveryMethods.isSingleMode: Boolean
    get() = deliveryMethods.size == 1

fun DeliveryMethods.toSortedList() = mutableListOf<DeliveryMethod>().apply {
    deliveryMethods.apply {
        get(AccessMode.DRIVE)?.let { add(it) }
        get(AccessMode.PICKUP)?.let { add(it) }
        get(AccessMode.DRIVE24)?.let { add(it) }
        get(AccessMode.SHIPPING)?.let { add(it) }
    }
}.toList()

/**
 * Returns the position associated with the [accessMode]
 * or -1 if [accessMode] not present
 */
fun DeliveryMethods.getAccessModePosition(accessMode: AccessMode): Int {
    return toSortedList().map { it.accessMode }.indexOf(accessMode)
}

val TimeSlot.formattedSlot
    get() = "${start.format(timeFormatter)} - ${end.format(timeFormatter)}"

val Day.availableSlots: List<TimeSlot>
    get() = timeSlots.filter { slot -> slot.status == AVAILABLE }

val Day.unavailableSlots: List<TimeSlot>
    get() = timeSlots.filter { slot -> slot.status in listOf(UNAVAILABLE, HOLIDAY) }

fun DeliveryMethod.firstSlotFormattedDay(locale: Locale = Locale.getDefault()): String? {
    return firstAvailableSlot?.start?.formatDay(locale)
}

fun Day.format(locale: Locale = Locale.getDefault()): String {
    return date.formatDay(locale)
}

fun ZonedDateTime.formatDay(locale: Locale = Locale.getDefault()): String = toLocalDate().formatDay(locale)

fun LocalDate.formatDay(locale: Locale = Locale.getDefault()): String = format(fullDateFormatter.withLocale(locale))
fun LocalDate.formatToSimpleDate(locale: Locale = Locale.getDefault()): String = format(simpleDateFormatter.withLocale(locale))

fun DeliveryMethod.getFees(timeSlot: TimeSlot, serviceProvider: ServiceProvider): List<Fee> = mutableListOf<Fee>().apply {
    if (serviceProvider.deliveryCost.cost > 0) {
        this += Fee(accessMode.toFeeType(), Amount(serviceProvider.deliveryCost.cost))
    } else {
        if (timeSlot.fees > 0.0 || timeSlot.freeShipping) this += Fee(accessMode.toFeeType(), Amount(timeSlot.fees, timeSlot.freeShipping))
    }

    if (serviceProvider.deliveryCost.volumeFees > 0) {
        this += Fee(VOLUME, Amount(serviceProvider.deliveryCost.volumeFees))
    } else {
        volumeFees.let { if (it > 0.0) this += Fee(VOLUME, Amount(it)) }
    }

    if (serviceProvider.deliveryCost.locationFees > 0) {
        this += Fee(LOCATION, Amount(serviceProvider.deliveryCost.locationFees))
    } else {
        locationFees.let { if (it > 0.0) this += Fee(LOCATION, Amount(it)) }
    }


}.toList()

fun Store.AccessMode.toFeeType() = if (this == Store.AccessMode.SHIPPING) DELIVERY else PREPARATION
