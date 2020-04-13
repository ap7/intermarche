package com.intermarche.moninter.ui.store

import android.content.Context
import com.intermarche.moninter.core.computeOpenTillMessage
import com.intermarche.moninter.core.getLabel
import com.intermarche.moninter.core.getLabelFrom
import com.intermarche.moninter.core.getLabelTo
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.OpeningDay
import com.intermarche.moninter.domain.store.Store.ExceptionalDate
import com.intermarche.moninter.domain.store.Store.ExceptionalDate.ExceptionalDateType.EXCEPTIONAL_OPENING
import com.intermarche.moninter.domain.store.Store.ExceptionalDate.ExceptionalDateType.EXCEPTIONAL_CLOSING
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import com.intermarche.moninter.utils.android.toHtmlSpanned
import com.intermarche.moninter.utils.uiFormat
import org.threeten.bp.*

/**
 * ViewModel for a store opening
 */
class StoreOpeningViewModel(private val store: Store,
                            private val clock: Clock = Clock.system(ZONE_ID_PARIS)) {

    fun getCurrentOpenings(context: Context) = store.computeOpenTillMessage(context, System.currentTimeMillis(), true)?.run { toHtmlSpanned() }

    val isShown = store.openingDays.isNotEmpty()

    val exceptionalOpenings = store.exceptionalDates?.filter { it.type == EXCEPTIONAL_OPENING }
    val exceptionalClosings = store.exceptionalDates?.filter { it.type == EXCEPTIONAL_CLOSING }

    val nextExceptionalOpening = if (exceptionalOpenings?.size == 0) null else exceptionalOpenings?.subList(0, 1)
    val nextExceptionalClosing = if (exceptionalClosings?.size == 0) null else exceptionalClosings?.subList(0, 1)

    val regularOpeningSlots = store.openingDays.map { StoreOpeningDayViewModel(it, LocalDateTime.now(clock), nextExceptionalOpening, nextExceptionalClosing) }

    val exceptionalOpeningsViewModel = exceptionalOpenings?.map { StoreExceptionalOpeningViewModel(it) }
    val exceptionalClosingsViewModel = exceptionalClosings?.map { StoreExceptionalClosingViewModel(it) }

    val nextExceptionalOpeningViewModel = if (exceptionalOpeningsViewModel?.size == 0) null else exceptionalOpeningsViewModel?.subList(0, 1)
    val nextExceptionalClosingViewModel = if (exceptionalClosingsViewModel?.size == 0) null else exceptionalClosingsViewModel?.subList(0, 1)
}

/* *********************************************
 * Opening Day
 * *********************************************/

/**
 * Representation of an opening day
 */
class StoreOpeningDayViewModel(val day: OpeningDay, val now: LocalDateTime, val exceptionalOpening: List<ExceptionalDate>?, val exceptionalClosing: List<ExceptionalDate>?) {

    val slots = day.slots
            .sortedBy { it.from }
            .joinToString(
                    separator = ", ",
                    transform = { "${it.from.uiFormat()} - ${it.to.uiFormat()}" }
            )
    val isToday: Boolean = now.dayOfWeek == day.day

    fun getOpeningDayLabel() : String {
        val openingDay = day.getLabel()
        var exceptionalIdentifier = ""

        var exceptionalDayOfWeekList = mutableListOf<DayOfWeek>()

        exceptionalOpening?.firstOrNull()?.let {
            var d = it.date?.from
            while(!exceptionalDayOfWeekList.contains(it.date?.to?.dayOfWeek)) {
                d?.let {localDate ->
                    val diffDays = localDate.compareTo(now.toLocalDate())
                    if (diffDays in 0..6) // only consider from now to now + 6 days
                        exceptionalDayOfWeekList.add(localDate.dayOfWeek)
                }
                d = d?.plusDays(1)
            }
        }

        exceptionalClosing?.firstOrNull()?.let {
            var d = it.date?.from
            while(!exceptionalDayOfWeekList.contains(it.date?.to?.dayOfWeek)) {
                d?.let {localDate ->
                    val diffDays = localDate.compareTo(now.toLocalDate())
                    if (diffDays in 0..6) // only consider from now to now + 6 days
                        exceptionalDayOfWeekList.add(localDate.dayOfWeek)
                }
                d = d?.plusDays(1)
            }
        }

        if (exceptionalDayOfWeekList.contains(day.day)) exceptionalIdentifier = "*"

        return "${openingDay}${exceptionalIdentifier}"
    }
}

class StoreExceptionalOpeningViewModel(exceptionalDate: ExceptionalDate) {
    val dateLabel = exceptionalDate.date?.let {
        it.getLabelFrom()
    }
    val dateSlot = exceptionalDate.slots
            ?.sortedBy { it?.from }
            ?.joinToString(
                    separator = ", ",
                    transform = { "${it?.from?.uiFormat()} - ${it?.to?.uiFormat()}" }
            )
}

class StoreExceptionalClosingViewModel(exceptionalDate: ExceptionalDate) {
    val dateLabel = exceptionalDate.date?.let {
        if (it.from == it.to) it.getLabelFrom()
        else { "Du ${it.getLabelFrom().toLowerCase()} jusqu'au ${it.getLabelTo().toLowerCase()}" }
    }

    val dateSlot = exceptionalDate.slots
            ?.filterNotNull()
            ?.sortedBy { it.from }
            ?.joinToString(
                    separator = ", ",
                    transform = { "${it.from.uiFormat()} - ${it.to.uiFormat()}" }
            )
}


