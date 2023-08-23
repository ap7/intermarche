package com.intermarche.moninter.ui.store.details

import android.content.Context
import androidx.annotation.WorkerThread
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
import com.intermarche.moninter.domain.gasstation.GasPricesForStation
import com.intermarche.moninter.domain.gasstation.GasStationDetailAddress
import com.intermarche.moninter.domain.gasstation.GasStationDetailService
import com.intermarche.moninter.domain.gasstation.GasStationDetails
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.containsGasStationServices
import com.intermarche.moninter.domain.store.hasGasStation24
import com.intermarche.moninter.domain.utils.Now
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.getLabel
import com.intermarche.moninter.utils.now
import com.intermarche.moninter.utils.toZonedDateTime
import com.intermarche.moninter.utils.uiFormat
import org.threeten.bp.LocalDateTime

interface StoreDetailUiMapper {
    fun map(
        store: Store,
        gasStation: GasStationDetails?,
        gasPrices: GasPricesForStation?,
        now: Now,
    ): StoreDetailUiState
}

class StoreDetailUiMapperImpl(private val context: Context) : StoreDetailUiMapper {
    @WorkerThread
    override fun map(
        store: Store,
        gasStation: GasStationDetails?,
        gasPrice: GasPricesForStation?,
        now: Now,
    ) = StoreDetailUiState(
        store = store,
        gasStation = gasStation,
        gasStationDetailsUi = GasStationDetailsUi(
            hasGasStation = FeatureFlippingConfig.isGasStationStoreEnabled() &&
                store.containsGasStationServices(),
            is24 = store.hasGasStation24(),
            isOpen = gasStation?.isGasStationOpen(store, now.localDateTime()) ?: false,
            address = gasStation?.address?.getReadableAddress(),
            openingMessage = gasStation?.topOpenings(now.localDateTime())
                ?.computeOpenTillMessage(context, now),
            openingDaysUi = gasStation?.openingDays?.map {
                it.convertToOpeningDayUi(store, context)
            } ?: emptyList(),
            exceptionalOpenings = gasStation?.exceptionalDates
                ?.getExceptionalOpenings(now.localDateTime())
                ?.convertToReadableExceptionalDate().orEmpty(),
            exceptionalClosures = gasStation?.exceptionalDates
                ?.getExceptionalClosings(now.localDateTime())
                ?.convertToReadableExceptionalDate().orEmpty(),
            services = gasStation?.services?.mapNotNull { it.toUiState() }.orEmpty(),
            gasPricesForStation = gasPrice?.let {
                GasStationDetailsPricesUi(
                    it.lastPriceUpdate?.let { DateFormatter.format(it.toZonedDateTime()) }
                        .orEmpty(),
                    it.gasPrices?.map {
                        GasStationDetailPricesUi(
                            PriceFormatter.itmPriceFormat(price = it.price, fractionDigits = 3),
                            it.name,
                            it.type.getTypeColor(),
                        )
                    }.orEmpty(),
                )
            },
        ),
        storeOpenTillMessageUi = store.toOpenings(now.localDateTime())
            .computeOpenTillMessage(context, now),
        storeOpeningDatesSheetUi = StoreOpeningDatesSheetUi(
            openingDaysUi = store.openingDays.map {
                it.convertToOpeningDayUi(store, context)
            },
            store.getExceptionalOpenings()?.convertToReadableExceptionalDate().orEmpty(),
            store.getExceptionalClosings()?.convertToReadableExceptionalDate().orEmpty(),
        ),
    )

    private fun GasStationDetailService.toUiState(): Pair<String, String>? {
        val label = label
        val pictoUrl = pictoUrl
        return if (label != null && pictoUrl != null) {
            label to pictoUrl
        } else {
            null
        }
    }

    private fun GasStationDetails.isGasStationOpen(
        store: Store,
        currentTime: LocalDateTime,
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
        exceptionalOpeningDates: List<Store.ExceptionalDate>?,
    ): String = exceptionalClosureDates?.currentWeekDaysList()?.firstOrNull {
        it.dayOfWeek == openingDay.dayOfWeek
    }?.let {
        context.getString(R.string.closed)
    } ?: kotlin.run {
        exceptionalOpeningDates?.currentWeekDaysList()?.firstOrNull {
            it.dayOfWeek == openingDay.dayOfWeek
        }?.let {
            it.exceptionalDate.slots.getSlotLabel().takeUnless { it.isNullOrBlank() }
                ?: ""
        } ?: if (openingDay.slots.isEmpty()) {
            context.getString(R.string.closed)
        } else {
            openingDay.slots.getSlotLabel()
                ?: ""
        }
    }

    private fun List<Store.TimeSlot?>?.getSlotLabel() = this?.sortedBy { it?.from }
        ?.joinToString(
            separator = "   ",
            transform = { "${it?.from?.uiFormat()} - ${it?.to?.uiFormat()}" },
        )

    fun Store.OpeningDay.convertToOpeningDayUi(store: Store, context: Context) =
        OpeningDayUi(
            dayOfWeek.getLabel(),
            getTimeSlotUiLabel(
                context,
                this,
                store.getExceptionalClosings(),
                store.getExceptionalOpenings(),
            ),
            dayOfWeek == now().dayOfWeek,
        )

    private fun List<Store.ExceptionalDate>?.convertToReadableExceptionalDate() =
        this?.mapNotNull { date ->
            date.date?.let {
                if (it.from == it.to) {
                    it.getLabelFrom(true, true)
                } else {
                    it.getLabel()
                }
            }
        } ?: emptyList()

    private fun GasStationDetailAddress?.getReadableAddress() = this?.let {
        it.address + "\n" + it.zipCode + " " + it.city
    } ?: ""
}
