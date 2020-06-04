package com.intermarche.moninter.ui.store

import android.content.Context
import com.intermarche.moninter.core.*
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.ExceptionalDate
import com.intermarche.moninter.domain.store.Store.OpeningDay
import com.intermarche.moninter.domain.featureflipping.LocalFeatureFlipping.isExceptionalDatesEnabled
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import com.intermarche.moninter.utils.android.toHtmlSpanned
import com.intermarche.moninter.utils.uiFormat
import org.threeten.bp.Clock
import org.threeten.bp.LocalDateTime

/**
 * ViewModel for a store opening
 */
class StoreOpeningViewModel(private val store: Store,
                            private val clock: Clock = Clock.system(ZONE_ID_PARIS)) {

    private val lineBreak = if(store.hasExceptionalDates()) "<br>" else ""
    fun getCurrentOpenings(context: Context, withFont: Boolean = false, now: Long = System.currentTimeMillis()) = store.computeOpenTillMessage(context, now, withFont)
    fun getCurrentOpeningsWithFont(context: Context) = (getCurrentOpenings(context, true) + lineBreak + store.getNextExceptionalDateLabel(context)).run { toHtmlSpanned() }

    val isShown = store.openingDays.isNotEmpty()

    val regularOpeningSlots = store.openingDays.map { StoreOpeningDayViewModel(it, LocalDateTime.now(clock), store.nextExceptionalDates()) }

    val currentWeekHasExceptionalDates = isExceptionalDatesEnabled() && regularOpeningSlots.count { it.getOpeningDayLabel().contains("*") } > 0

    val exceptionalOpeningsViewModel = store.getExceptionalOpenings()?.map { StoreExceptionalDateViewModel(it) }
    val exceptionalClosingsViewModel = store.getExceptionalClosings()?.map { StoreExceptionalDateViewModel(it) }

    private val showClosingFirst: Boolean = store.hasExceptionalDates() && store.nextExceptionalDates()?.first()?.type == ExceptionalDate.ExceptionalDateType.EXCEPTIONAL_CLOSING

    val showClosingBlock: Boolean = isExceptionalDatesEnabled() && exceptionalClosingsViewModel != null && exceptionalClosingsViewModel.isNotEmpty()
    val showUpperOpening: Boolean = isExceptionalDatesEnabled() && exceptionalOpeningsViewModel != null && exceptionalOpeningsViewModel.isNotEmpty() && !showClosingFirst
    val showLowerOpening: Boolean = isExceptionalDatesEnabled() && exceptionalOpeningsViewModel != null && exceptionalOpeningsViewModel.isNotEmpty() && showClosingFirst
}

/* *********************************************
 * Opening Day
 * *********************************************/

/**
 * Representation of an opening day
 */
class StoreOpeningDayViewModel(private val day: OpeningDay, val now: LocalDateTime, private val exceptionalDates: List<ExceptionalDate>?) {

    val slots = day.slots
            .sortedBy { it.from }
            .joinToString(
                    separator = ", ",
                    transform = { "${it.from.uiFormat()} - ${it.to.uiFormat()}" }
            )
    val textStyleResource: String = if (now.dayOfWeek == day.dayOfWeek) "AppTheme.TextAppearance.OpeningDay.Bold" else "AppTheme.TextAppearance.OpeningDay"

    fun getOpeningDayLabel(): String {
        val openingDay = day.getLabel()
        var exceptionalIdentifier = ""

        if (isExceptionalDatesEnabled()) {
            val exceptionalDayOfWeekList = exceptionalDates?.currentWeekDaysList()
            exceptionalDayOfWeekList?.let { if (it.contains(day.dayOfWeek)) exceptionalIdentifier = "*" }
        }

        return "${openingDay}${exceptionalIdentifier}"
    }
}

class StoreExceptionalDateViewModel(exceptionalDate: ExceptionalDate) {
    val dateLabel = exceptionalDate.date?.let {
        if (it.from == it.to) it.getLabelFrom(true, true)
        else it.getLabel()
    }

    val dateSlot = exceptionalDate.slots
            ?.filterNotNull()
            ?.sortedBy { it.from }
            ?.joinToString(
                    separator = ", ",
                    transform = { "${it.from.uiFormat()} - ${it.to.uiFormat()}" }
            )

    val showDateSlot: Boolean = exceptionalDate.date?.let { it.from == it.to } ?: false
}

