package com.intermarche.moninter.ui.store

import android.content.Context
import com.intermarche.moninter.core.*
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.ExceptionalDate
import com.intermarche.moninter.domain.store.Store.OpeningDay
import com.intermarche.moninter.tools.featureflipping.LocalFeatureFlipping.isExceptionalDatesEnabled
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import com.intermarche.moninter.utils.android.toHtmlSpanned
import com.intermarche.moninter.utils.uiFormat
import org.threeten.bp.Clock
import org.threeten.bp.DayOfWeek
import org.threeten.bp.LocalDateTime
import org.threeten.bp.temporal.WeekFields
import java.util.*

/**
 * ViewModel for a store opening
 */
class StoreOpeningViewModel(private val store: Store,
                            private val clock: Clock = Clock.system(ZONE_ID_PARIS)) {

    fun getCurrentOpenings(context: Context) = store.computeOpenTillMessage(context, System.currentTimeMillis(), true)?.run { toHtmlSpanned() }

    val isShown = store.openingDays.isNotEmpty()

    val regularOpeningSlots = store.openingDays.map { StoreOpeningDayViewModel(it, LocalDateTime.now(clock), store.getExceptionalOpenings(), store.getExceptionalClosings()) }

    val currentWeekHasExceptionalDates = regularOpeningSlots.count { it.getOpeningDayLabel().contains("*") } > 0

    val exceptionalOpeningsViewModel = store.getExceptionalOpenings()?.map { StoreExceptionalDateViewModel(it) }
    val exceptionalClosingsViewModel = store.getExceptionalClosings()?.map { StoreExceptionalDateViewModel(it) }

    val nextExceptionalOpeningViewModel = if (exceptionalOpeningsViewModel?.size == 0) null else exceptionalOpeningsViewModel?.subList(0, 1)
    val nextExceptionalClosingViewModel = if (exceptionalClosingsViewModel?.size == 0) null else exceptionalClosingsViewModel?.subList(0, 1)

    private val showClosingFirst : Boolean = store.hasExceptionalDates() && store.exceptionalDates?.first()?.type == ExceptionalDate.ExceptionalDateType.EXCEPTIONAL_CLOSING

    val showClosingBlock : Boolean = isExceptionalDatesEnabled() && exceptionalClosingsViewModel != null && exceptionalClosingsViewModel.isNotEmpty()
    val showUpperOpening : Boolean = isExceptionalDatesEnabled() && exceptionalOpeningsViewModel != null && exceptionalOpeningsViewModel.isNotEmpty() && !showClosingFirst
    val showLowerOpening : Boolean = isExceptionalDatesEnabled() && exceptionalOpeningsViewModel != null && exceptionalOpeningsViewModel.isNotEmpty() && showClosingFirst
}

/* *********************************************
 * Opening Day
 * *********************************************/

/**
 * Representation of an opening day
 */
class StoreOpeningDayViewModel(val day: OpeningDay, val now: LocalDateTime, val exceptionalOpenings: List<ExceptionalDate>?, val exceptionalClosings: List<ExceptionalDate>?) {

    val slots = day.slots
            .sortedBy { it.from }
            .joinToString(
                    separator = ", ",
                    transform = { "${it.from.uiFormat()} - ${it.to.uiFormat()}" }
            )
    val textStyleResource: String = if (now.dayOfWeek == day.day) "AppTheme.TextAppearance.OpeningDay.Bold" else "AppTheme.TextAppearance.OpeningDay"

    fun getOpeningDayLabel() : String {
        val openingDay = day.getLabel()
        var exceptionalIdentifier = ""

        var exceptionalDayOfWeekList = mutableListOf<DayOfWeek>()

        exceptionalOpenings?.map {
            var d = it.date?.from
            while(d != it.date?.to?.plusDays(1)) {
                d?.let {localDate ->
                    val weekFields = WeekFields.of(Locale.FRANCE)
                    val localDateWeek = localDate.get(weekFields.weekOfWeekBasedYear())
                    val currentWeek = now.toLocalDate().get(weekFields.weekOfWeekBasedYear())
                    if (localDateWeek == currentWeek) exceptionalDayOfWeekList.add(localDate.dayOfWeek)
                }
                d = d?.plusDays(1)
            }
        }

        exceptionalClosings?.map {
            var d = it.date?.from
            while(d != it.date?.to?.plusDays(1)) {
                d?.let {localDate ->
                    val weekFields = WeekFields.of(Locale.FRANCE)
                    val localDateWeek = localDate.get(weekFields.weekOfWeekBasedYear())
                    val currentWeek = now.toLocalDate().get(weekFields.weekOfWeekBasedYear())
                    if (localDateWeek == currentWeek) exceptionalDayOfWeekList.add(localDate.dayOfWeek)
                }
                d = d?.plusDays(1)
            }
        }

        if (exceptionalDayOfWeekList.contains(day.day)) exceptionalIdentifier = "*"

        return "${openingDay}${exceptionalIdentifier}"
    }
}

class StoreExceptionalDateViewModel(exceptionalDate: ExceptionalDate) {
    val dateLabel = exceptionalDate.date?.let {
        if (it.from == it.to) it.getLabelFrom(true, true)
        else { it.getLabel() }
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

