package com.intermarche.moninter.domain.store

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

val Store.postCodeCity
    get() = "${address.postCode} ${address.townLabel}"

val Store.fullAddress
    get() = address.additionalAddress?.let { "${address.address} $it" } ?: address.address

val Store.fullStoreName
    get() = "$modelLabel $tradeNameLabel ${address.townLabel}"


fun Store.getOpeningHoursMsg(now: Long, closedMsg: String, openTillMsg: String): String {
    var msg = closedMsg
    openTill?.let {
        val cal = Calendar.getInstance().apply {
            timeInMillis = now
        }
        val formatter = SimpleDateFormat("HH:mm", Locale.FRENCH)
        if (cal.timeInMillis < it) msg = "$openTillMsg ${formatter.format(Date(it))}"
    }
    return msg
}

fun Store.getTimeSlotsMsg(slots: List<Store.TimeSlot>): String {
    return (0 until slots.size).fold(arrayListOf<String>()) { sb, index ->
        sb.apply {
            slots[index].let {
                if (it.from.isNotEmpty()
                        && it.to.isNotEmpty()) add("${it.from} - ${it.to}")
            }
        }
    }.joinToString(" / ")
}