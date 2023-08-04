package com.intermarche.moninter.ui.store.details

import android.content.Context
import com.intermarche.moninter.R
import com.intermarche.moninter.core.computeOpenTillMessage
import com.intermarche.moninter.core.currentWeekDaysList
import com.intermarche.moninter.core.getExceptionalClosings
import com.intermarche.moninter.core.getExceptionalOpenings
import com.intermarche.moninter.core.getLabel
import com.intermarche.moninter.core.getLabelFrom
import com.intermarche.moninter.core.isCurrentTimeInSlotsTime
import com.intermarche.moninter.core.isExceptionalClosingNow
import com.intermarche.moninter.core.isExceptionalOpeningNow
import com.intermarche.moninter.core.toOpenings
import com.intermarche.moninter.core.topOpenings
import com.intermarche.moninter.domain.gasstation.GasStationDetails
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.containsGasStationServices
import com.intermarche.moninter.domain.store.hasGasStation24
import com.intermarche.moninter.domain.utils.Now
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.utils.getLabel
import com.intermarche.moninter.utils.now
import com.intermarche.moninter.utils.uiFormat
import org.threeten.bp.LocalDateTime

interface StoreDetailUiMapper {
    fun map(store: Store, gasStation: GasStationDetails?, now: Now): StoreDetailUiState
}

class StoreDetailUiMapperImpl(private val context: Context) : StoreDetailUiMapper {
    override fun map(store: Store, gasStation: GasStationDetails?, now: Now) = StoreDetailUiState(
        store = store,
        gasStationDetailsUi = GasStationDetailsUi(
            FeatureFlippingConfig.isGasStationStoreEnabled() &&
                store.containsGasStationServices(),
            store.hasGasStation24(),
            gasStation?.isGasStationOpen(store, now.localDateTime()) ?: false,
            gasStation?.topOpenings(now.localDateTime())?.computeOpenTillMessage(context)
        ),
        storeOpenTillMessageUi = store.toOpenings(now.localDateTime())
            .computeOpenTillMessage(context),
        storeOpeningDatesSheetUi = StoreOpeningDatesSheetUi(
            openingDaysUi = store.openingDays.map {
                OpeningDayUi(
                    it.dayOfWeek.getLabel() + isExceptionOpeningSuffix(it, store),
                    getTimeSlotUiLabel(
                        context,
                        it,
                        store.getExceptionalClosings(),
                        store.getExceptionalOpenings()
                    ),
                    it.dayOfWeek == now().dayOfWeek
                )
            },
            store.getExceptionalOpenings()?.mapNotNull {
                it.date?.let {
                    if (it.from == it.to) {
                        it.getLabelFrom(true, true)
                    } else {
                        it.getLabel()
                    }
                }
            } ?: emptyList(),
            store.getExceptionalClosings()?.mapNotNull {
                it.date?.let {
                    if (it.from == it.to) {
                        it.getLabelFrom(true, true)
                    } else {
                        it.getLabel()
                    }
                }
            } ?: emptyList()
        )
    )

    private fun GasStationDetails.isGasStationOpen(
        store: Store,
        currentTime: LocalDateTime
    ): Boolean {
        val is24 = store.gasStation?.isGasStation24 ?: false
        return when {
            exceptionalDates.isExceptionalClosingNow(currentTime) -> {
                false
            }
            is24 || exceptionalDates.isExceptionalOpeningNow(currentTime) -> {
                true
            }
            else -> {
                openingDays.firstOrNull { it.dayOfWeek == currentTime.dayOfWeek }
                    ?.let { openingDay ->
                        openingDay.slots.isCurrentTimeInSlotsTime(currentTime)
                    } ?: false
            }
        }
    }

    private fun getTimeSlotUiLabel(
        context: Context,
        openingDay: Store.OpeningDay,
        exceptionalClosureDates: List<Store.ExceptionalDate>?,
        exceptionalOpeningDates: List<Store.ExceptionalDate>?
    ): String = exceptionalClosureDates?.currentWeekDaysList()?.firstOrNull {
        it.dayOfWeek == openingDay.dayOfWeek
    }?.let {
        context.getString(R.string.closed)
    } ?: kotlin.run {
        exceptionalOpeningDates?.currentWeekDaysList()?.firstOrNull {
            it.dayOfWeek == openingDay.dayOfWeek
        }?.let {
            it.exceptionalDate.slots.getSlotLabel().takeUnless { it.isNullOrBlank() } ?: ""
        } ?: if (openingDay.slots.isEmpty())
            context.getString(R.string.closed) else openingDay.slots.getSlotLabel() ?: ""
    }

    private fun isExceptionOpeningSuffix(
        openingDay: Store.OpeningDay,
        store: Store
    ): String {
        return store.getExceptionalOpenings()?.currentWeekDaysList()?.firstOrNull {
            it.dayOfWeek == openingDay.dayOfWeek
        }?.let { context.getString(R.string.exceptional_open_suffix) } ?: ""
    }

    private fun List<Store.TimeSlot?>?.getSlotLabel() = this?.sortedBy { it?.from }
        ?.joinToString(
            separator = "   ",
            transform = { "${it?.from?.uiFormat()} - ${it?.to?.uiFormat()}" }
        )
}
