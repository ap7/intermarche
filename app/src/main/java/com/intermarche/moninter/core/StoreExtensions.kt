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
import org.threeten.bp.*
import org.threeten.bp.format.DateTimeFormatter
import org.threeten.bp.format.TextStyle
import timber.log.Timber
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

private fun Store.openTimeSlot(currentTime: LocalDateTime): TimeSlot? {

    //check if it's an opening day.
    val openingDay = openingDays.firstOrNull { it.day == currentTime.dayOfWeek } ?: return null

    //check latest closing time.
    var timeSlotResult = openingDay.slots.find { it.from.isBefore(currentTime.toLocalTime()) && it.to.isAfter(currentTime.toLocalTime()) }
    if (timeSlotResult == null) return null

    // check if it's not a exceptional closing
    val exceptionalClosing = this.getNextExceptionalClosing()?.firstOrNull()
    if (exceptionalClosing != null && exceptionalClosing.date?.from != null && exceptionalClosing.date?.to != null) {
        val dateFrom = exceptionalClosing.date?.from as LocalDate
        val dateTo = exceptionalClosing.date?.to as LocalDate
        if (currentTime.toLocalDate() in dateFrom..dateTo) {
            return null
        }
    }

    return timeSlotResult
}

private fun Store.nextOpenTimeSlot(currentTime: LocalDateTime): Pair<TimeSlot?, String> {
    // returns opening hour for the current day if it's currently BEFORE opening (same day) -> CASE 1
    // returns "tomorrow" + opening hour for tomorrow if the current hour is AFTER closing -> CASE 2
    // returns "day name" + opening hour if the store does not open on the day + 1 -> CASE 3
    // TODO take into account exceptional dates

    var nextTimeSlotResult: TimeSlot? = null
    var wordingResult = ""
    var nextSlotDateTime: LocalDateTime
    var nextOpeningDay: Store.OpeningDay? = null
    var nextOpenDayOfWeek: DayOfWeek? = null

    //check if it's an opening day.
    val openingDayToday = openingDays.firstOrNull { it.day == currentTime.dayOfWeek }
    val timeSlotToday = openingDayToday?.slots?.filter { it.from.isAfter(currentTime.toLocalTime()) }?.minBy { it.from.toSecondOfDay() }

    if (openingDayToday != null && timeSlotToday != null) {
        // CASE 1 -> before opening
        nextTimeSlotResult = timeSlotToday
        nextSlotDateTime = currentTime
    } else {
        var nextDayOfWeek = currentTime.dayOfWeek.plus(1)

        var diffDays = 1L
        while (nextOpenDayOfWeek == null) {
            nextOpeningDay = openingDays.firstOrNull { it.day == nextDayOfWeek }
            nextOpenDayOfWeek = nextOpeningDay?.day
            nextDayOfWeek = nextDayOfWeek.plus(1)
            diffDays++
        }

        if (currentTime.dayOfWeek.plus(1) == nextOpenDayOfWeek && nextOpeningDay != null) {
            // CASE 2 -> next opening is tomorrow
            wordingResult = "demain"
            nextSlotDateTime = currentTime.plusDays(1)
        } else {
            // CASE 3 -> next opening is after tomorrow, so we get the display name for the day of the week
            wordingResult = nextOpenDayOfWeek.getDisplayName(TextStyle.FULL_STANDALONE, Locale.FRANCE).toLowerCase()
            nextSlotDateTime = currentTime.plusDays(diffDays)
        }

        val nextTimeSlot = nextOpeningDay?.slots?.minBy { it.from.toSecondOfDay() }

        if (nextTimeSlot != null) {
            nextTimeSlotResult = nextTimeSlot
        }
    }

    // check if it's not a exceptional closing
    var diffDays = 0
    val exceptionalClosing = this.getNextExceptionalClosing()?.firstOrNull()
    if (exceptionalClosing != null && nextSlotDateTime != null) {
        var closing = exceptionalClosing.date?.from
        closing?.let { it ->
            var closingDate = it
            if (nextSlotDateTime.toLocalDate() == closingDate) {
                nextSlotDateTime = nextSlotDateTime.plusDays(1)
                diffDays++
                nextOpeningDay = openingDays.firstOrNull { it.day == nextSlotDateTime.dayOfWeek }
                while (nextOpeningDay == null) {
                    nextSlotDateTime = nextSlotDateTime.plusDays(1)
                    diffDays++
                    nextOpeningDay = openingDays.firstOrNull { it.day == nextSlotDateTime.dayOfWeek }
                }
            }
            while (closingDate <= exceptionalClosing.date?.to) {
                var valueToAdd = 1L
                if (nextSlotDateTime.toLocalDate() == closingDate) {
                    nextSlotDateTime = nextSlotDateTime.plusDays(1)
                    nextOpeningDay = openingDays.firstOrNull { it.day == nextSlotDateTime.dayOfWeek }
                    diffDays++
                    valueToAdd = 1L
                    while (nextOpeningDay == null) {
                        nextSlotDateTime = nextSlotDateTime.plusDays(1)
                        diffDays++
                        valueToAdd++
                        nextOpeningDay = openingDays.firstOrNull { it.day == nextSlotDateTime.dayOfWeek }
                    }
                }
                closingDate = closingDate.plusDays(valueToAdd)
            }
        }
    }

    // re-calculate return values
    if (diffDays > 0) {
        nextOpenDayOfWeek = nextOpeningDay?.day

        if (currentTime.plusDays(1).toLocalDate() == nextSlotDateTime.toLocalDate()) {
            // CASE 2 -> next opening is tomorrow
            wordingResult = "demain"
        } else {
            // CASE 3 -> next opening is after tomorrow, so we get the display name for the day of the week
            if (nextOpenDayOfWeek != null) {
                wordingResult = nextOpenDayOfWeek.getDisplayName(TextStyle.FULL_STANDALONE, Locale.FRANCE).toLowerCase()
            }
        }

        val nextTimeSlot = nextOpeningDay?.slots?.minBy { it.from.toSecondOfDay() }

        if (nextTimeSlot != null) {
            nextTimeSlotResult = nextTimeSlot
        }
    }

    // check if there's an exceptional opening before nextSlot
    var dateFound = false
    var slots: List<TimeSlot?>? = listOf()
    val exceptionalOpening = this.getNextExceptionalOpening()?.firstOrNull()
    if (exceptionalOpening != null && nextSlotDateTime != null) {
        val dateFrom = exceptionalOpening.date?.from
        val dateTo = exceptionalOpening.date?.to
        if (dateFrom != null && dateTo != null) {
            var opening: LocalDate = dateFrom
            if (opening.isBefore(nextSlotDateTime.toLocalDate())) {
                dateFound = true
                nextSlotDateTime = opening.atTime(exceptionalOpening.slots?.get(0)?.from)
                slots = exceptionalOpening.slots
            }
        }
    }

    if (dateFound) {
        var nextOpeningDay2 = Store.OpeningDay(nextSlotDateTime.dayOfWeek, slots as List<TimeSlot>)
        nextOpenDayOfWeek = nextOpeningDay2.day

        if (currentTime.plusDays(1).toLocalDate() == nextSlotDateTime.toLocalDate()) {
            // CASE 2 -> next opening is tomorrow
            wordingResult = "demain"
        } else {
            // CASE 3 -> next opening is after tomorrow, so we get the display name for the day of the week
            if (nextOpenDayOfWeek != null) {
                wordingResult = nextOpenDayOfWeek.getDisplayName(TextStyle.FULL_STANDALONE, Locale.FRANCE).toLowerCase()
            }
        }

        val nextTimeSlot = nextOpeningDay2.slots.minBy { it.from.toSecondOfDay() }

        if (nextTimeSlot != null) {
            nextTimeSlotResult = nextTimeSlot
        }
    }

    return Pair(nextTimeSlotResult, wordingResult)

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
    val currentTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(now), ZONE_ID_PARIS)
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
fun Store.DateSlot.getLabelFrom(showMonth: Boolean, canShowYear: Boolean) : String {
    var monthLabel = ""
    if (showMonth) monthLabel = this.from.month.getDisplayName(TextStyle.SHORT_STANDALONE, Locale.FRANCE)

    var yearLabel = ""
    if (canShowYear && this.from.year > ZonedDateTime.now().year) yearLabel = this.from.year.toString()

  return "${this.from.dayOfWeek.getDisplayName(TextStyle.FULL_STANDALONE, Locale.FRANCE).capitalize()} ${this.from.dayOfMonth} ${monthLabel} ${yearLabel}"
}
fun Store.DateSlot.getLabelTo(canShowYear: Boolean) : String {
    var yearLabel = ""
    if (canShowYear && this.to.year > ZonedDateTime.now().year) yearLabel = this.to.year.toString()
    return "${this.to.dayOfWeek.getDisplayName(TextStyle.FULL_STANDALONE, Locale.FRANCE).capitalize()} ${this.to.dayOfMonth} ${this.to.month.getDisplayName(TextStyle.SHORT_STANDALONE, Locale.FRANCE)} ${yearLabel}"
}
fun Store.DateSlot.getLabel() : String {
    var showMonthForFromDate = true
    if (this.from.month == this.to.month) showMonthForFromDate = false

    return "Du ${this.getLabelFrom(showMonthForFromDate, false).toLowerCase()} au ${this.getLabelTo(true).toLowerCase()}".replace("\\s+".toRegex(), " ")
}

fun Store.getExceptionalOpenings() = this.exceptionalDates?.filter { it.type == Store.ExceptionalDate.ExceptionalDateType.EXCEPTIONAL_OPENING }
fun Store.getExceptionalClosings() = this.exceptionalDates?.filter { it.type == Store.ExceptionalDate.ExceptionalDateType.EXCEPTIONAL_CLOSING }

fun Store.getNextExceptionalOpening() = if (this.getExceptionalOpenings()?.size == 0) null else this.getExceptionalOpenings()?.subList(0, 1)
fun Store.getNextExceptionalClosing() = if (this.getExceptionalClosings()?.size == 0) null else this.getExceptionalClosings()?.subList(0, 1)

fun Store.hasExceptionalDates() = !this.exceptionalDates.isNullOrEmpty()
