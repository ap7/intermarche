package com.intermarche.moninter.ui.checkout

import com.intermarche.moninter.domain.checkout.DeliveryMethod
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.utils.defaultZone
import com.intermarche.moninter.utils.toEpochMilli
import org.threeten.bp.LocalTime
import org.threeten.bp.ZoneId
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter
import java.util.Locale

private var dateFormatter = DateTimeFormatter.ofPattern("EEEE dd/MM")
private var timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

data class TimeSlotInfo(val method: Store.AccessMode, val timeSlot: DeliveryMethod.TimeSlot, val fees: List<UiFee>)

fun TimeSlotInfo.toLabel(locale: Locale = Locale.getDefault()): String {
    return "${timeSlot.date.format(dateFormatter.withLocale(locale)).capitalize()} à ${timeSlot.start}"
}

fun TimeSlotInfo.toStartEpochMilli(zoneId: ZoneId = defaultZone) = toDateTimeEpochMilli(timeSlot.start, zoneId)
fun TimeSlotInfo.toEndEpochMilli(zoneId: ZoneId = defaultZone) = toDateTimeEpochMilli(timeSlot.end, zoneId)

private fun TimeSlotInfo.toDateTimeEpochMilli(time: String, zoneId: ZoneId) = ZonedDateTime.of(timeSlot.date, LocalTime.parse(time, timeFormatter), zoneId).toEpochMilli()