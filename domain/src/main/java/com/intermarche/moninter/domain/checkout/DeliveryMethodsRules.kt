package com.intermarche.moninter.domain.checkout

import org.threeten.bp.LocalDate
import org.threeten.bp.format.DateTimeFormatter
import java.util.Locale

private var fullDateFormatter = DateTimeFormatter.ofPattern("EEEE dd MMMM yyyy")

val DeliveryMethod.firstAvailableSlot: DeliveryMethod.TimeSlot?
    get() = dayWithAvailableSlotsList
            .takeIf { it.isNotEmpty() }?.flatMap { it.timeSlots }?.first { it.status == DeliveryMethod.TimeSlotStatus.AVAILABLE }

val DeliveryMethod.dayWithAvailableSlotsList
    get() = daysList.filter { it.timeSlots.any { it.status == DeliveryMethod.TimeSlotStatus.AVAILABLE } }

val DeliveryMethod.TimeSlot.formattedSlot
    get() = "$start - $end"

val DeliveryMethod.Day.availableSlots: List<DeliveryMethod.TimeSlot>
    get() = timeSlots.filter { it -> it.status == DeliveryMethod.TimeSlotStatus.AVAILABLE }

fun DeliveryMethod.firstSlotFormattedDay(locale: Locale = Locale.getDefault()): String? {
    return firstAvailableSlot?.date?.formatDay(locale)
}

fun DeliveryMethod.Day.format(locale: Locale = Locale.getDefault()): String {
    return date.formatDay(locale)
}

fun LocalDate.formatDay(locale: Locale = Locale.getDefault()): String = format(fullDateFormatter.withLocale(locale))