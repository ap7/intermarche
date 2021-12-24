package com.intermarche.moninter.ui.checkout

import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot
import com.intermarche.moninter.utils.capitalize
import java.util.Locale
import org.threeten.bp.format.DateTimeFormatter

private var dateFormatter = DateTimeFormatter.ofPattern("EEEE dd/MM à HH:mm")

data class TimeSlotInfo(
    val method: Store.AccessMode,
    val timeSlot: DeliveryMethod.TimeSlot,
    var fees: List<UiFee>
)

fun TimeSlotInfo.toLabel(locale: Locale = Locale.getDefault()): String {
    return timeSlot.start.format(dateFormatter.withLocale(locale)).capitalize()
}

fun TimeSlot.toLabel(locale: Locale = Locale.getDefault()): String {
    return start.format(dateFormatter.withLocale(locale)).capitalize()
}

val TimeSlotInfo.startTime
    get() = timeSlot.start

val TimeSlotInfo.endTime
    get() = timeSlot.end
