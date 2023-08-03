package com.intermarche.moninter.core

import android.content.Context
import android.graphics.Typeface
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.StyleSpan
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication.Companion.resources
import com.intermarche.moninter.domain.cart.ShippingTypeEnum
import com.intermarche.moninter.domain.cart.ShippingTypeEnum.ETG
import com.intermarche.moninter.domain.cart.ShippingTypeEnum.EXP
import com.intermarche.moninter.domain.cart.ShippingTypeEnum.PDOM
import com.intermarche.moninter.domain.cart.ShippingTypeEnum.RETPDV
import com.intermarche.moninter.domain.cart.ShippingTypeEnum.STD
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.TimeSlot
import com.intermarche.moninter.domain.store.fullStoreName
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.utils.TimeFormatter
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import com.intermarche.moninter.utils.capitalize
import com.intermarche.moninter.utils.countryLocale
import com.intermarche.moninter.utils.getLabel
import com.intermarche.moninter.utils.now
import com.intermarche.moninter.utils.toEpochMilli
import com.intermarche.moninter.utils.uiFormat
import javax.annotation.concurrent.Immutable
import kotlin.math.abs
import org.threeten.bp.DayOfWeek
import org.threeten.bp.Instant
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalDateTime
import org.threeten.bp.LocalTime
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter
import org.threeten.bp.format.TextStyle
import org.threeten.bp.temporal.ChronoUnit.DAYS
import org.threeten.bp.temporal.WeekFields

private const val TIME_VALUE_BEFORE_WARNING = 30L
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
        .apply {
            setSpan(
                StyleSpan(Typeface.BOLD),
                0,
                modelLabel.length,
                Spannable.SPAN_INCLUSIVE_EXCLUSIVE
            )
        }

private fun Store.openTimeSlot(currentTime: LocalDateTime): TimeSlot? {
    var timeSlotResult: TimeSlot?

    // check if it's an exceptional opening
    val exceptionalOpening = this.getNextExceptionalOpening()?.firstOrNull()
    if (exceptionalOpening != null && exceptionalOpening.date?.from != null && exceptionalOpening.date?.to != null) {
        val dateFrom = exceptionalOpening.date?.from as LocalDate
        val dateTo = exceptionalOpening.date?.to as LocalDate
        if (currentTime.toLocalDate() in dateFrom..dateTo) {
            timeSlotResult = exceptionalOpening.slots?.find {
                it != null && it.from.isBefore(currentTime.toLocalTime()) && it.to.isAfter(
                    currentTime.toLocalTime()
                )
            }
            if (timeSlotResult != null) return timeSlotResult
        }
    }

    // check if it's an opening day.
    val openingDay = openingDays.firstOrNull { it.dayOfWeek == currentTime.dayOfWeek }
        ?: return null

    // check latest closing time.
    timeSlotResult = openingDay.slots.find {
        it.from.isBefore(currentTime.toLocalTime()) && it.to.isAfter(currentTime.toLocalTime())
    }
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

fun Store.getNextOpeningDayAndDiff(
    currentDate: LocalDate,
    diffDaysArg: Long
): Pair<Store.OpeningDay?, Long> {
    var nextOpeningDay: Store.OpeningDay? = null
    var diffDays = diffDaysArg + 1
    var nextDayOfWeek = currentDate.dayOfWeek.plus(diffDays)

    while (nextOpeningDay?.dayOfWeek == null && diffDays < 100) {
        nextOpeningDay = openingDays.firstOrNull { it.dayOfWeek == nextDayOfWeek }
        diffDays += 1
        nextDayOfWeek = nextDayOfWeek.plus(diffDays)
    }

    return Pair(nextOpeningDay, diffDays - 1)
}

data class Quadruple(
    val localDate: LocalDate,
    val timeSlot: TimeSlot?,
    val wording: String,
    val diffDays: Long
)

fun Store.getNextSlot(currentDate: LocalDate, diffDaysArg: Long): Quadruple {
    val nextSlotDate: LocalDate
    var nextTimeSlotResult: TimeSlot? = null
    var wordingResult = ""

    val (nextOpeningDay, diffDays) = getNextOpeningDayAndDiff(currentDate, diffDaysArg)

    if (currentDate.dayOfWeek.plus(1) == nextOpeningDay?.dayOfWeek) {
        // CASE 2 -> next opening is tomorrow
        wordingResult = resources.getString(R.string.tomorrow).lowercase()
        nextSlotDate = currentDate.plusDays(1)
    } else {
        // CASE 3 -> next opening is after tomorrow, so we get the display name for the day of the week
        if (nextOpeningDay != null) wordingResult = nextOpeningDay.dayOfWeek.getLabel()
        nextSlotDate = currentDate.plusDays(diffDays)
    }

    nextOpeningDay?.slots?.minByOrNull { it.from.toSecondOfDay() }?.let {
        nextTimeSlotResult = it
    }

    return Quadruple(nextSlotDate, nextTimeSlotResult, wordingResult, diffDays)
}

@Suppress("CyclomaticComplexMethod", "NestedBlockDepth")
private fun Store.nextOpenTimeSlot(currentTime: LocalDateTime): Pair<TimeSlot?, String> {
    // returns opening hour for the current day if it's currently BEFORE opening (same day) -> CASE 1
    // returns "tomorrow" + opening hour for tomorrow if the current hour is AFTER closing -> CASE 2
    // returns "day name" + opening hour if the store does not open on the day + 1 -> CASE 3

    var nextSlotDate: LocalDate
    var nextTimeSlotResult: TimeSlot?
    var wordingResult = ""
    var diffDays = 0L

    // check if it's an opening day.
    val openingDayToday = openingDays.firstOrNull { it.dayOfWeek == currentTime.dayOfWeek }
    val timeSlotToday =
        openingDayToday?.slots?.filter { it.from.isAfter(currentTime.toLocalTime()) }
            ?.minByOrNull { it.from.toSecondOfDay() }

    if (openingDayToday != null && timeSlotToday != null) {
        // CASE 1 -> before opening
        nextTimeSlotResult = timeSlotToday
        nextSlotDate = currentTime.toLocalDate()
    } else {
        val quadruple = getNextSlot(currentTime.toLocalDate(), diffDays)
        nextSlotDate = quadruple.localDate
        nextTimeSlotResult = quadruple.timeSlot
        wordingResult = quadruple.wording
        diffDays = quadruple.diffDays
    }

    // check if it's not an exceptional closing
    val closings = this.getExceptionalClosings()
    if (closings != null) {
        for (exceptionalClosing in closings) {
            if (exceptionalClosing.date?.from != null && exceptionalClosing.date?.to != null) {
                val dateFrom = exceptionalClosing.date?.from as LocalDate
                val dateTo = exceptionalClosing.date?.to as LocalDate
                while (nextSlotDate in dateFrom..dateTo) {
                    val quadruple = getNextSlot(currentTime.toLocalDate(), diffDays)
                    nextSlotDate = quadruple.localDate
                    nextTimeSlotResult = quadruple.timeSlot
                    wordingResult = quadruple.wording
                    diffDays = quadruple.diffDays
                }
            }
        }
    }

    // check if there's an exceptional opening before nextSlot
    val exceptionalOpening = this.getNextExceptionalOpening()?.firstOrNull()
    if (exceptionalOpening != null) {
        val dateFrom = exceptionalOpening.date?.from
        val dateTo = exceptionalOpening.date?.to
        if (dateFrom != null && dateTo != null) {
            val opening: LocalDate = dateFrom
            if (opening.isBefore(nextSlotDate)) {
                val nextOpeningDay =
                    Store.OpeningDay(
                        opening.dayOfWeek,
                        exceptionalOpening.slots?.filterNotNull() ?: emptyList()
                    )
                wordingResult = if (currentTime.plusDays(1)
                    .toLocalDate() == opening
                ) resources.getString(R.string.tomorrow)
                    .lowercase() else nextOpeningDay.dayOfWeek.getLabel()
                nextOpeningDay.slots.minByOrNull { it.from.toSecondOfDay() }
                    ?.let { nextTimeSlotResult = it }
            }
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
        StoreState.OPEN -> context.getString(
            if (withFont) R.string.store_locator_cell_open_till_msg_with_font else R.string.store_locator_cell_open_till_msg,
            TimeFormatter.format(timeSlotCloseDate(state.second))
        )
        StoreState.CLOSING_SOON -> context.getString(
            if (withFont) R.string.store_locator_cell_open_till_msg_with_font else R.string.store_locator_cell_open_till_msg,
            TimeFormatter.format(timeSlotCloseDate(state.second))
        )
        StoreState.CLOSED_WILL_OPEN_SAME_DAY -> context.getString(
            if (withFont) R.string.store_locator_cell_closed_will_open_same_day_msg_with_font else R.string.store_locator_cell_closed_will_open_same_day_msg,
            TimeFormatter.format(timeSlotOpenDate(state.second))
        )
        StoreState.CLOSED_WILL_OPEN_NEXT_DAYS -> context.getString(
            if (withFont) R.string.store_locator_cell_closed_will_open_next_days_msg_with_font else R.string.store_locator_cell_closed_will_open_next_days_msg,
            state.third,
            TimeFormatter.format(timeSlotOpenDate(state.second))
        )
        StoreState.UNDEFINED -> context.getString(R.string.home_next_timeslot_error_message)
    }
}

fun Store.computeOpenTillMessage(context: Context): StoreOpenTillMessageUi? {
    val state = computeState(System.currentTimeMillis())

    return when (state.first) {
        StoreState.OPEN -> StoreOpenTillMessageUi(
            StoreOpenTillMessageUi.StoreState.OPEN,
            context.getString(
                R.string.store_locator_list_item_store_opened_until,
                TimeFormatter.format(timeSlotCloseDate(state.second))
            )
        )
        StoreState.CLOSING_SOON -> StoreOpenTillMessageUi(
            StoreOpenTillMessageUi.StoreState.ClOSING_SOON,
            ""
        )
        StoreState.CLOSED_WILL_OPEN_SAME_DAY -> StoreOpenTillMessageUi(
            StoreOpenTillMessageUi.StoreState.ClOSED,
            context.getString(
                R.string.store_locator_list_item_store_state_will_open,
                TimeFormatter.format(timeSlotOpenDate(state.second))
            )
        )
        StoreState.CLOSED_WILL_OPEN_NEXT_DAYS -> StoreOpenTillMessageUi(
            StoreOpenTillMessageUi.StoreState.ClOSED,
            context.getString(
                R.string.store_locator_list_item_store_state_will_open_next_date,
                state.third,
                TimeFormatter.format(
                    timeSlotOpenDate(state.second)
                )
            )
        )
        StoreState.UNDEFINED -> null
    }
}

@Immutable
data class StoreOpenTillMessageUi(
    val state: StoreState,
    val hourMessage: String
) {
    @Immutable
    enum class StoreState(val state: Int, @ColorRes val colorRes: Color) {
        ClOSED(R.string.store_locator_list_item_store_closed, ItmColors.warningColor),
        ClOSING_SOON(R.string.store_locator_list_item_store_closing_soon, ItmColors.warningColor),
        OPEN(R.string.store_locator_list_item_store_opened, ItmColors.positiveColor)
    }
}

fun Store.computeState(now: Long): Triple<StoreState, TimeSlot, String> {
    val currentTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(now), ZONE_ID_PARIS)
    openTimeSlot(currentTime)?.let {
        return Triple(
            if (currentTime.plusMinutes(TIME_VALUE_BEFORE_WARNING).toLocalTime()
                .isAfter(it.to)
            ) StoreState.CLOSING_SOON else StoreState.OPEN,
            it, ""
        )
    } ?: nextOpenTimeSlot(currentTime).let { pair ->
        val slotWording = pair.second
        pair.first?.let {
            return if (slotWording == "") Triple(
                StoreState.CLOSED_WILL_OPEN_SAME_DAY,
                it,
                slotWording
            )
            else Triple(StoreState.CLOSED_WILL_OPEN_NEXT_DAYS, it, slotWording)
        }
    }
        ?: return Triple(StoreState.UNDEFINED, TimeSlot(LocalTime.MIDNIGHT, LocalTime.MIDNIGHT), "")
}

enum class StoreState {
    OPEN, CLOSED_WILL_OPEN_SAME_DAY, CLOSED_WILL_OPEN_NEXT_DAYS, CLOSING_SOON, UNDEFINED
}

fun Store.getNextExceptionalDate(): Store.ExceptionalDate? {
    return this.exceptionalDates?.filter {
        it.date?.from != null
    }?.sortedBy {
        it.date!!.from.toEpochMilli()
    }?.firstOrNull {
        it.date!!.from.isAfter(now().toLocalDate()) && abs(
            DAYS.between(
                it.date?.from,
                now()
            )
        ) in 1..30
    }
}

fun Store.getNextExceptionalDateLabel(context: Context): String {
    return this.getNextExceptionalDate()?.let {
        val dateLabel = (
            if (it.date?.from == it.date?.to) it.date?.getLabelFrom(
                true,
                true,
                forceShowYear = true
            )
            else it.date?.getLabel(forceShowYear = true)
            ).toString()
        var slotLabel = it.slots
            ?.filterNotNull()
            ?.sortedBy { s -> s.from }
            ?.joinToString(
                separator = ", ",
                transform = { s -> "${s.from.uiFormat()} - ${s.to.uiFormat()}" }
            ) ?: ""
        if (slotLabel.isNotBlank()) slotLabel = "<br>$slotLabel"

        if (it.type == Store.ExceptionalDate.ExceptionalDateType.EXCEPTIONAL_OPENING) {
            context.getString(R.string.store_detail_exceptional_opening, dateLabel, slotLabel)
        } else {
            context.getString(R.string.store_detail_exceptional_closing, dateLabel, slotLabel)
        }
    } ?: ""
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
    Store.AccessMode.PICKUP -> R.drawable.ic_drive_pieton
    Store.AccessMode.SHIPPING -> R.drawable.ic_mode_de_livraison
}

fun Store.OpeningDay.getLabel() =
    this.dayOfWeek?.getDisplayName(TextStyle.FULL_STANDALONE, countryLocale)?.capitalize()
        ?: ""

fun Store.DateSlot.getLabelFrom(
    showMonth: Boolean,
    canShowYear: Boolean,
    forceShowYear: Boolean = false
): String {
    var monthLabel = ""
    if (showMonth) monthLabel =
        this.from.month.getDisplayName(TextStyle.SHORT_STANDALONE, countryLocale)

    var yearLabel = ""
    if ((canShowYear && this.from.year > ZonedDateTime.now().year) || forceShowYear) yearLabel =
        this.from.year.toString()

    return "${
    this.from.dayOfWeek.getDisplayName(TextStyle.FULL_STANDALONE, countryLocale).capitalize()
    } ${this.from.dayOfMonth} $monthLabel $yearLabel"
}

fun Store.DateSlot.getLabelTo(canShowYear: Boolean, forceShowYear: Boolean = false): String {
    var yearLabel = ""
    if ((canShowYear && this.to.year > ZonedDateTime.now().year) || forceShowYear) yearLabel =
        this.to.year.toString()
    return "${
    this.to.dayOfWeek.getDisplayName(TextStyle.FULL_STANDALONE, countryLocale).capitalize()
    } ${this.to.dayOfMonth} ${
    this.to.month.getDisplayName(
        TextStyle.SHORT_STANDALONE,
        countryLocale
    )
    } $yearLabel"
}

fun Store.DateSlot.getLabel(forceShowYear: Boolean = false): String {
    var showMonthForFromDate = true
    if (this.from.month == this.to.month) showMonthForFromDate = false

    var fromLabel = resources.getString(R.string.from)
    if (forceShowYear) fromLabel = fromLabel.lowercase()

    return "$fromLabel ${
    this.getLabelFrom(showMonthForFromDate, false).lowercase()
    } ${resources.getString(R.string.to2)} ${
    this.getLabelTo(true, forceShowYear).lowercase()
    }".replace("\\s+".toRegex(), " ")
}

fun Store.getExceptionalOpenings() = this.nextExceptionalDates()
    ?.filter { it.type == Store.ExceptionalDate.ExceptionalDateType.EXCEPTIONAL_OPENING }

fun Store.getExceptionalClosings() = this.nextExceptionalDates()
    ?.filter { it.type == Store.ExceptionalDate.ExceptionalDateType.EXCEPTIONAL_CLOSING }

fun Store.getNextExceptionalOpening() =
    if (this.getExceptionalOpenings()?.size == 0) null else this.getExceptionalOpenings()
        ?.subList(0, 1)

fun Store.getNextExceptionalClosing() =
    if (this.getExceptionalClosings()?.size == 0) null else this.getExceptionalClosings()
        ?.subList(0, 1)

fun Store.hasExceptionalDates() = !this.nextExceptionalDates().isNullOrEmpty()

fun Store.nextExceptionalDates(): List<Store.ExceptionalDate>? {
    return this.exceptionalDates?.filter {
        if (it.date != null) {
            val dateTo = it.date?.to
            dateTo != null && (dateTo.isAfter(LocalDate.now()) || dateTo.isEqual(LocalDate.now()))
        } else {
            false
        }
    }
}

fun List<Store.ExceptionalDate>.currentWeekDaysList(): MutableList<CurrentWeekExceptionalDate> {
    val exceptionalDayOfWeekList = mutableListOf<CurrentWeekExceptionalDate>()

    this.map {
        var d = it.date?.from
        while (d != it.date?.to?.plusDays(1)) {
            d?.let { localDate ->
                val weekFields = WeekFields.of(countryLocale)
                val localDateWeek = localDate.get(weekFields.weekOfWeekBasedYear())
                val currentWeek = LocalDate.now().get(weekFields.weekOfWeekBasedYear())
                if (localDateWeek == currentWeek) {
                    exceptionalDayOfWeekList.add(
                        CurrentWeekExceptionalDate(it, localDate.dayOfWeek)
                    )
                }
            }
            d = d?.plusDays(1)
        }
    }

    return exceptionalDayOfWeekList
}

@Keep
data class CurrentWeekExceptionalDate(
    val exceptionalDate: Store.ExceptionalDate,
    val dayOfWeek: DayOfWeek
)

fun ShippingTypeEnum.toImageResource(): Int {
    return when (this) {
        RETPDV -> R.drawable.ic_drive
        EXP -> R.drawable.ic_mode_de_livraison
        PDOM -> R.drawable.ic_mode_de_livraison
        ETG -> R.drawable.ic_mode_de_livraison
        STD -> R.drawable.ic_mode_de_livraison
        else -> 0
    }
}
