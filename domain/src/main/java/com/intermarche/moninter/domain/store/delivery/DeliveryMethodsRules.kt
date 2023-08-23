package com.intermarche.moninter.domain.store.delivery

import android.annotation.SuppressLint
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.Day
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot.Status.AVAILABLE
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot.Status.HOLIDAY
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot.Status.UNAVAILABLE
import com.intermarche.moninter.utils.countryLocale
import org.threeten.bp.LocalDate
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private var fullDateFormatter = DateTimeFormatter.ofPattern("EEEE dd MMMM yyyy")
private var simpleDateFormatter = DateTimeFormatter.ofPattern("dd MMMM yyyy")

@SuppressLint("ConstantLocale")
val fullDatePackgesFormatter = SimpleDateFormat("EEEE dd MMMM", countryLocale)

@SuppressLint("ConstantLocale")
val datePackgesFormatter = SimpleDateFormat("dd MMMM", countryLocale)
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

fun DeliveryMethod.firstSlotFormattedDay(locale: Locale = countryLocale): String? {
    return firstAvailableSlot?.start?.formatDay(locale)
}

fun Day.format(locale: Locale = countryLocale): String {
    return date.formatDay(locale)
}

fun ZonedDateTime.formatDay(locale: Locale = countryLocale): String =
    toLocalDate().formatDay(locale)

fun LocalDate.formatDay(locale: Locale = countryLocale): String =
    format(fullDateFormatter.withLocale(locale))

fun LocalDate.formatToSimpleDate(locale: Locale = countryLocale): String =
    format(simpleDateFormatter.withLocale(locale))

fun formatDeliveryDatePackages(
    leadTimeToShip: Int?,
    fullDate: Boolean,
    date: Calendar? = null,
    days: String,
): String? {
    return leadTimeToShip?.let {
        val baseDate: Calendar = date ?: Calendar.getInstance()
        baseDate.add(Calendar.DATE, it)
        (if (fullDate) fullDatePackgesFormatter else datePackgesFormatter).format(baseDate.time)
            ?: "$leadTimeToShip jour(s)"
    }
}
