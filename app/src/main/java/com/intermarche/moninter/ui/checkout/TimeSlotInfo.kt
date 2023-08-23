package com.intermarche.moninter.ui.checkout

import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot
import com.intermarche.moninter.utils.capitalize
import com.intermarche.moninter.utils.countryLocale
import org.threeten.bp.format.DateTimeFormatter
import java.util.Locale

private fun dateFormatter(at: String) = DateTimeFormatter.ofPattern("EEEE dd/MM '$at' HH:mm")

data class TimeSlotInfo(
    val method: Store.AccessMode,
    val timeSlot: DeliveryMethod.TimeSlot,
    var fees: List<UiFee>,
)

fun TimeSlotInfo.toLabel(locale: Locale = countryLocale, at: String): String {
    return timeSlot.start.format(dateFormatter(at).withLocale(locale)).capitalize()
}

fun TimeSlot.toLabel(locale: Locale = countryLocale, at: String): String {
    return start.format(dateFormatter(at).withLocale(locale)).capitalize()
}

val TimeSlotInfo.startTime
    get() = timeSlot.start

val TimeSlotInfo.endTime
    get() = timeSlot.end
