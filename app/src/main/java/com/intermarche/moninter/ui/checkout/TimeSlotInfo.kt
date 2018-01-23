package com.intermarche.moninter.ui.checkout

import com.intermarche.moninter.domain.checkout.DeliveryMethod
import com.intermarche.moninter.domain.store.Store
import org.threeten.bp.format.DateTimeFormatter
import java.util.Locale

private var dateFormatter = DateTimeFormatter.ofPattern("EEEE dd/MM")

data class TimeSlotInfo(val method: Store.AccessMode, val timeSlot: DeliveryMethod.TimeSlot, val fees: List<UiFee>)

fun TimeSlotInfo.toLabel(locale: Locale = Locale.getDefault()): String {
    return "${timeSlot.date.format(dateFormatter.withLocale(locale)).capitalize()} à ${timeSlot.start}"
}