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
import org.threeten.bp.Clock
import org.threeten.bp.DayOfWeek
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.TextStyle.FULL_STANDALONE
import java.util.Locale

/**
 * ViewModel for a store opening
 */
class StoreOpeningViewModel(private val store: Store,
                            private val clock: Clock = Clock.system(ZONE_ID_PARIS)) {

    fun getCurrentOpenings(context: Context) = store.computeOpenTillMessage(context, System.currentTimeMillis(), true)?.run { toHtmlSpanned() }

    val isShown = store.openingDays.isNotEmpty()

    val regularOpeningSlots = store.openingDays.map { StoreOpeningDayViewModel(it, ZonedDateTime.now(clock).dayOfWeek) }

    val exceptionalOpenings = store.exceptionalDates?.filter { it.type == EXCEPTIONAL_OPENING }?.map { StoreExceptionalOpeningViewModel(it) }

    val exceptionalClosings = store.exceptionalDates?.filter { it.type == EXCEPTIONAL_CLOSING }?.map { StoreExceptionalClosingViewModel(it) }

    val nextExceptionalOpening = if (exceptionalOpenings?.size == 0) null else exceptionalOpenings?.subList(0, 1)

    val nextExceptionalClosing = if (exceptionalClosings?.size == 0) null else exceptionalClosings?.subList(0, 1)
}

/* *********************************************
 * Opening Day
 * *********************************************/

/**
 * Representation of an opening day
 */
class StoreOpeningDayViewModel(day: OpeningDay, currentDayOfWeek: DayOfWeek) {
    val openingDay = day.getLabel()
    val slots = day.slots
            .sortedBy { it.from }
            .joinToString(
                    separator = ", ",
                    transform = { "${it.from.uiFormat()} - ${it.to.uiFormat()}" }
            )
    val isToday: Boolean = currentDayOfWeek == day.day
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


