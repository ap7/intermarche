package com.intermarche.moninter.domain.checkout

import org.threeten.bp.format.DateTimeFormatter
import java.util.Locale

private var formatter = DateTimeFormatter.ofPattern("EEEE dd MMMM yyyy")

fun DeliveryMethod.firstSlotFullDateString(locale: Locale = Locale.getDefault()): String? {
    return dayWithAvailableSlotsList.takeIf { it.isNotEmpty() }?.first()?.date?.format(formatter.withLocale(locale))
}

val DeliveryMethod.firstAvailableSlot: DeliveryMethod.TimeSlot?
    get() = dayWithAvailableSlotsList
            .takeIf { it.isNotEmpty() }?.flatMap { it.timeSlots }?.first { it.status == DeliveryMethod.TimeSlotStatus.AVAILABLE }

val DeliveryMethod.dayWithAvailableSlotsList
    get() = daysList.filter { it.timeSlots.any { it.status == DeliveryMethod.TimeSlotStatus.AVAILABLE } }

val DeliveryMethod.TimeSlot.formattedSlot
    get() = "$start - $end"