package com.intermarche.moninter.ui.store.details

import android.content.Context
import android.text.Spanned
import com.intermarche.moninter.core.computeOpenTillMessage
import com.intermarche.moninter.core.currentWeekDaysList
import com.intermarche.moninter.core.getExceptionalClosings
import com.intermarche.moninter.core.getExceptionalOpenings
import com.intermarche.moninter.core.getLabel
import com.intermarche.moninter.core.getLabelFrom
import com.intermarche.moninter.core.getNextExceptionalDateLabel
import com.intermarche.moninter.core.hasExceptionalDates
import com.intermarche.moninter.core.nextExceptionalDates
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.ExceptionalDate
import com.intermarche.moninter.domain.store.Store.OpeningDay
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

    private val lineBreak = if (store.hasExceptionalDates()) "<br>" else ""
    fun getCurrentOpenings(context: Context, withFont: Boolean = false, now: Long = System.currentTimeMillis()) = store.computeOpenTillMessage(context, now, withFont)
    fun getCurrentOpeningsWithFont(context: Context): Spanned? {
        val exceptionalLabel = store.getNextExceptionalDateLabel(context)
        var label = getCurrentOpenings(context, true)
        if (!exceptionalLabel.isNullOrBlank()) {
            label += lineBreak + exceptionalLabel
        }
        return label?.toHtmlSpanned()
    }

    val isShown = store.openingDays.isNotEmpty()

    val regularOpeningSlots = store.openingDays.map { StoreOpeningDayViewModel(it, LocalDateTime.now(clock), store.nextExceptionalDates()) }

    val currentWeekHasExceptionalDates = regularOpeningSlots.count { it.getOpeningDayLabel().contains("*") } > 0

    val exceptionalOpeningsViewModel = store.getExceptionalOpenings()?.map { StoreExceptionalDateViewModel(it) }
    val exceptionalClosingsViewModel = store.getExceptionalClosings()?.map { StoreExceptionalDateViewModel(it) }

    private val showClosingFirst: Boolean = store.hasExceptionalDates() && store.nextExceptionalDates()?.first()?.type == ExceptionalDate.ExceptionalDateType.EXCEPTIONAL_CLOSING

    val showClosingBlock: Boolean = exceptionalClosingsViewModel != null && exceptionalClosingsViewModel.isNotEmpty()
    val showUpperOpening: Boolean = exceptionalOpeningsViewModel != null && exceptionalOpeningsViewModel.isNotEmpty() && !showClosingFirst
    val showLowerOpening: Boolean = exceptionalOpeningsViewModel != null && exceptionalOpeningsViewModel.isNotEmpty() && showClosingFirst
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
        val exceptionalDayOfWeekList = exceptionalDates?.currentWeekDaysList()
        exceptionalDayOfWeekList?.let { if (it.contains(day.dayOfWeek)) exceptionalIdentifier = "*" }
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

