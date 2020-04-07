package com.intermarche.moninter.ui.store

import android.content.Context
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.OpeningDay
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import com.intermarche.moninter.utils.uiFormat
import org.threeten.bp.Clock
import org.threeten.bp.DayOfWeek
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.TextStyle.FULL_STANDALONE
import java.util.Locale

/**
 * ViewModel for a store opening
 */
class StoreOpeningViewModel(private val openings: List<OpeningDay>,
                            private val clock: Clock = Clock.system(ZONE_ID_PARIS)) {

    fun getCurrentOpenings(context: Context) = openings.getOpeningHoursText(context, ZonedDateTime.now(clock))

    val isShown = openings.isNotEmpty()

    val slots = openings.map { StoreOpeningDayViewModel(it, ZonedDateTime.now(clock).dayOfWeek) }
}

/* *********************************************
 * Extensions
 * *********************************************/

/**
 * Get the latest timeslot, which will be the latest time when the store closes at the provided date.
 */
fun List<OpeningDay>?.getLatestTimeSlot(today: DayOfWeek): Store.TimeSlot? =
        this
                ?.firstOrNull { it.day == today }
                ?.slots
                ?.maxBy { it.from }

fun List<OpeningDay>.getOpeningHoursText(context: Context, dateTimeInParis: ZonedDateTime): String {
    val latestTimeSlotThisDay = getLatestTimeSlot(DayOfWeek.from(dateTimeInParis))

    return latestTimeSlotThisDay.run {
        if (this == null
                || ((!isCrossingMidnight && dateTimeInParis.toLocalTime() > to))) {
            context.getString(R.string.store_locator_cell_closed_msg)
        } else {
            context.getString(R.string.store_locator_cell_open_till_msg, to.uiFormat())
        }
    }
}

private val Store.TimeSlot.isCrossingMidnight: Boolean
    get() = to < from


/* *********************************************
 * Opening Day
 * *********************************************/

/**
 * Representation of an opening day
 */
class StoreOpeningDayViewModel(day: OpeningDay, currentDayOfWeek: DayOfWeek) {
    val openingDay: String = day.day.getDisplayName(FULL_STANDALONE, Locale.FRANCE).capitalize()
    val slots = day.slots
            .sortedBy { it.from }
            .joinToString(
                    separator = ", ",
                    transform = { "${it.from.uiFormat()} - ${it.to.uiFormat()}" }
            )
    val isToday: Boolean = currentDayOfWeek == day.day
}
