package com.intermarche.moninter.core

import android.content.Context
import android.graphics.Typeface
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.StyleSpan
import androidx.annotation.DrawableRes
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.TimeSlot
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.utils.TimeFormatter
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import com.intermarche.moninter.utils.toEpochMilli
import org.threeten.bp.Instant
import org.threeten.bp.LocalTime
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter


val Store.postCodeCity
    get() = postCodeCity(address.postCode, address.townLabel)

fun postCodeCity(postCode: String?, townLabel: String?) = postCode?.let { "$it $townLabel" } ?: townLabel

val Store.longAddress
    get() = address.additionalAddress?.let { "${address.address} $it" } ?: address.address

val Store.fullAddress
    get() = fullAddress(longAddress, postCodeCity)

fun fullAddress(longAddress: String?, postCodeCity: String?): String? {
    return longAddress?.let { address ->
        postCodeCity?.let { postCode ->
            "$address, $postCode"
        } ?: address
    } ?: postCodeCity
}

val Store.fullStoreName
    get() = fullStoreName(modelLabel, address.townLabel)

fun fullStoreName(modelLabel: String?, town: String?) = "${modelLabel ?: ""} ${town ?: ""}"

private val outTimePattern = DateTimeFormatter.ofPattern("HH:mm")

fun getTimeSlotsMsg(slots: List<TimeSlot>): String {
    return (0 until slots.size).fold(arrayListOf<String>()) { sb, index ->
        sb.apply {
            slots[index].let {
                val from = it.from.format(outTimePattern)
                val to = it.to.format(outTimePattern)
                add("$from - $to")
            }
        }
    }.joinToString(" / ")
}

val Store.decorateStoreNameWithBold: Spannable
    get() = SpannableStringBuilder(fullStoreName)
            .apply { setSpan(StyleSpan(Typeface.BOLD), 0, modelLabel.length, Spannable.SPAN_INCLUSIVE_EXCLUSIVE) }

private fun Store.openTimeSlot(currentTime: ZonedDateTime): TimeSlot? {

    //check if it's an opening day.
    val openingDay = openingDays.firstOrNull { it.day == currentTime.dayOfWeek } ?: return null
    //check latest closing time.
    return openingDay.slots.find { it.from.isBefore(currentTime.toLocalTime()) && it.to.isAfter(currentTime.toLocalTime()) }
}

private fun Store.nextOpenTimeSlot(currentTime: ZonedDateTime): TimeSlot? {

    //check if it's an opening day.
    val openingDay = openingDays.firstOrNull { it.day == currentTime.dayOfWeek } ?: return null

    return openingDay.slots.filter { it.from.isAfter(currentTime.toLocalTime()) }.minBy { it.from.toSecondOfDay() }

}

fun timeSlotCloseDate(timeSlot: TimeSlot) : ZonedDateTime{
    return ZonedDateTime.now().withHour(timeSlot.to.hour).withMinute(timeSlot.to.minute)
}

fun timeSlotOpenDate(timeSlot: TimeSlot) : ZonedDateTime{
    return ZonedDateTime.now().withHour(timeSlot.from.hour).withMinute(timeSlot.from.minute)
}

fun Store.computeOpenTillMessage(context: Context, now: Long, withFont: Boolean = false): String? {

    val state = computeState(now)

    return when (state.first) {
        StoreState.OPEN -> context.getString(if (withFont) R.string.store_locator_cell_open_till_msg_with_font else R.string.store_locator_cell_open_till_msg, TimeFormatter.format(timeSlotCloseDate(state.second)))
        StoreState.WILL_OPEN -> context.getString(if (withFont) R.string.store_locator_cell_closed_will_open_msg_with_font else R.string.store_locator_cell_closed_will_open_msg, TimeFormatter.format(timeSlotOpenDate(state.second)))
        StoreState.CLOSED -> context.getString(if (withFont) R.string.store_locator_cell_closed_msg_with_font else R.string.store_locator_cell_closed_msg)
    }
}

fun Store.computeState(now: Long): Pair<StoreState, TimeSlot> {
    val currentTime = ZonedDateTime.ofInstant(Instant.ofEpochMilli(now), ZONE_ID_PARIS)
    openTimeSlot(currentTime)?.let {
        return Pair(StoreState.OPEN, it)
    } ?: nextOpenTimeSlot(currentTime)?.let {
        return Pair(StoreState.WILL_OPEN, it)
    }
    ?: return Pair(StoreState.CLOSED, TimeSlot(LocalTime.MIDNIGHT, LocalTime.MIDNIGHT))
}

enum class StoreState{
    OPEN, WILL_OPEN, CLOSED
}

fun Store.AccessMode.toLabel(androidResources: AndroidResources): String = when (this) {
    Store.AccessMode.DRIVE -> androidResources.getString(R.string.delivery_access_mode_drive)
    Store.AccessMode.DRIVE24 -> androidResources.getString(R.string.delivery_access_mode_drive24)
    Store.AccessMode.PICKUP -> androidResources.getString(R.string.delivery_access_mode_pickup)
    Store.AccessMode.SHIPPING -> androidResources.getString(R.string.delivery_access_mode_shipping)
}

@DrawableRes
fun Store.AccessMode.toImageRes(): Int = when (this) {
    Store.AccessMode.DRIVE -> R.drawable.ic_drive
    Store.AccessMode.DRIVE24 -> R.drawable.ic_drive_24
    Store.AccessMode.PICKUP -> R.drawable.ic_pickup
    Store.AccessMode.SHIPPING -> R.drawable.ic_shipping
}
