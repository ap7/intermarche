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
import com.intermarche.moninter.domain.store.fullStoreName
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.utils.TimeFormatter
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import org.threeten.bp.DayOfWeek
import org.threeten.bp.Instant
import org.threeten.bp.LocalTime
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter
import org.threeten.bp.format.TextStyle
import java.util.*


val Store.postCodeCity
    get() = postCodeCity(address.postCode, address.townLabel)

fun postCodeCity(postCode: String?, townLabel: String?) = postCode?.let { "$it $townLabel" }
        ?: townLabel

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

private fun Store.nextOpenTimeSlot(currentTime: ZonedDateTime): Pair<TimeSlot?, String> {
    // returns opening hour for the current day if it's currently BEFORE opening (same day) -> CASE 1
    // returns "tomorrow" + opening hour for tomorrow if the current hour is AFTER closing -> CASE 2
    // returns "day name" + opening hour if the store does not open on the day + 1 -> CASE 3
    // TODO take into account exceptional dates

    //check if it's an opening day.
    val openingDayToday = openingDays.firstOrNull { it.day == currentTime.dayOfWeek }
    val timeSlotToday = openingDayToday?.slots?.filter { it.from.isAfter(currentTime.toLocalTime()) }?.minBy { it.from.toSecondOfDay() }

    if (openingDayToday != null && timeSlotToday != null) {
        // CASE 1 -> before opening
        return Pair(timeSlotToday, "")
    } else {
        var nextDayOfWeek = currentTime.dayOfWeek.plus(1)
        var nextSlotWording: String

        var nextOpenDayOfWeek: DayOfWeek? = null
        var nextOpeningDay: Store.OpeningDay? = null
        while (nextOpenDayOfWeek == null) {
            nextOpeningDay = openingDays.firstOrNull { it.day == nextDayOfWeek }
            nextOpenDayOfWeek = nextOpeningDay?.day
            nextDayOfWeek = nextDayOfWeek.plus(1)
        }

        if (currentTime.dayOfWeek.plus(1) == nextOpenDayOfWeek && nextOpeningDay != null) {
            // CASE 2 -> next opening is tomorrow
            nextSlotWording = "demain"
        } else {
            // CASE 3 -> next opening is after tomorrow, so we get the display name for the day of the week
            nextSlotWording = nextOpenDayOfWeek?.getDisplayName(TextStyle.FULL_STANDALONE, Locale.FRANCE).toLowerCase()
        }

        val nextTimeSlot = nextOpeningDay?.slots?.minBy { it.from.toSecondOfDay() }

        if (nextTimeSlot != null) {
            return Pair(nextTimeSlot, nextSlotWording)
        }
    }

    return Pair(null, "")

}

fun timeSlotCloseDate(timeSlot: TimeSlot): ZonedDateTime {
    return ZonedDateTime.now().withHour(timeSlot.to.hour).withMinute(timeSlot.to.minute)
}

fun timeSlotOpenDate(timeSlot: TimeSlot): ZonedDateTime {
    return ZonedDateTime.now().withHour(timeSlot.from.hour).withMinute(timeSlot.from.minute)
}

fun Store.computeOpenTillMessage(context: Context, now: Long, withFont: Boolean = false): String? {

    val state = computeState(now)

    return when (state.first) {
        StoreState.OPEN -> context.getString(if (withFont) R.string.store_locator_cell_open_till_msg_with_font else R.string.store_locator_cell_open_till_msg, TimeFormatter.format(timeSlotCloseDate(state.second)))
        StoreState.CLOSED_WILL_OPEN_SAME_DAY -> context.getString(if (withFont) R.string.store_locator_cell_closed_will_open_same_day_msg_with_font else R.string.store_locator_cell_closed_will_open_same_day_msg, TimeFormatter.format(timeSlotOpenDate(state.second)))
        StoreState.CLOSED_WILL_OPEN_NEXT_DAYS -> context.getString(if (withFont) R.string.store_locator_cell_closed_will_open_next_days_msg_with_font else R.string.store_locator_cell_closed_will_open_next_days_msg, state.third, TimeFormatter.format(timeSlotOpenDate(state.second)))
    }
}

fun Store.computeState(now: Long): Triple<StoreState, TimeSlot, String> {
    val currentTime = ZonedDateTime.ofInstant(Instant.ofEpochMilli(now), ZONE_ID_PARIS)
    openTimeSlot(currentTime)?.let {
        return Triple(StoreState.OPEN, it, "")
    } ?: nextOpenTimeSlot(currentTime).let { pair ->
        val slotWording = pair.second
        pair.first?.let {
            if (slotWording == "") return Triple(StoreState.CLOSED_WILL_OPEN_SAME_DAY, it, slotWording)
            else return Triple(StoreState.CLOSED_WILL_OPEN_NEXT_DAYS, it, slotWording)
        }
    }
    ?: return Triple(StoreState.CLOSED_WILL_OPEN_NEXT_DAYS, TimeSlot(LocalTime.MIDNIGHT, LocalTime.MIDNIGHT), "")
}

enum class StoreState {
    OPEN, CLOSED_WILL_OPEN_SAME_DAY, CLOSED_WILL_OPEN_NEXT_DAYS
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

fun Store.OpeningDay.getLabel() = this.day.getDisplayName(TextStyle.FULL_STANDALONE, Locale.FRANCE).capitalize()
fun Store.DateSlot.getLabelFrom() = "${this.from.dayOfWeek.getDisplayName(TextStyle.FULL_STANDALONE, Locale.FRANCE).capitalize()} ${this.from.dayOfMonth} ${this.from.month.getDisplayName(TextStyle.SHORT_STANDALONE, Locale.FRANCE)}"
fun Store.DateSlot.getLabelTo() = "${this.to.dayOfWeek.getDisplayName(TextStyle.FULL_STANDALONE, Locale.FRANCE).capitalize()} ${this.to.dayOfMonth} ${this.to.month.getDisplayName(TextStyle.SHORT_STANDALONE, Locale.FRANCE)}"
