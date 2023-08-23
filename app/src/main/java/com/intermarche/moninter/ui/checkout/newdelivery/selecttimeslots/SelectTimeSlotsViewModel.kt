package com.intermarche.moninter.ui.checkout.newdelivery.selecttimeslots

import androidx.lifecycle.DEFAULT_ARGS_KEY
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.navigation.NavDirections
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.address.UserAddress
import com.intermarche.moninter.domain.checkout.ChooseDeliveryUseCase
import com.intermarche.moninter.domain.checkout.deliveries.Deliveries
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.ui.designsystem.utils.quantityStringRes
import com.intermarche.moninter.ui.designsystem.utils.stringRes
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.capitalize
import com.intermarche.moninter.utils.formatDateTimeWeekDay
import com.intermarche.moninter.utils.formatTime
import com.intermarche.moninter.utils.formatTimeStandalone
import com.intermarche.moninter.utils.formatTodayTomorrowDate
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SelectTimeSlotsViewModel(
    private val accessMode: Store.AccessMode,
    private val chooseDeliveryUseCase: ChooseDeliveryUseCase,
    private val resources: AndroidResources,
) : ViewModel() {

    private val _state = MutableStateFlow(
        TimeSlotsUiState(
            screenTitle = when (accessMode) {
                Store.AccessMode.DRIVE -> R.string.timeslots_drive_screen_title
                Store.AccessMode.DRIVE24 -> R.string.timeslots_drive24_screen_title
                Store.AccessMode.PICKUP -> R.string.timeslots_pickup_screen_title
                Store.AccessMode.SHIPPING -> R.string.timeslots_shipping_screen_title
            },
            title = when (accessMode) {
                Store.AccessMode.DRIVE -> R.string.timeslots_drive_title
                Store.AccessMode.DRIVE24 -> R.string.timeslots_drive24_title
                Store.AccessMode.PICKUP -> R.string.timeslots_pickup_title
                Store.AccessMode.SHIPPING -> R.string.timeslots_shipping_title
            },
            accessMode = accessMode,
            days = buildDaysUiState(),
            shippingAddress = if (accessMode == Store.AccessMode.SHIPPING) {
                chooseDeliveryUseCase.getMethod(accessMode)?.shippingAddress?.asOneLine()
            } else {
                null
            },
        ),
    )
    val state: StateFlow<TimeSlotsUiState> = _state

    sealed class SingleEvent {
        object Back : SingleEvent()
        data class GoTo(val direction: NavDirections) : SingleEvent()
        data class SelectShippingAddress(val shippingAddress: UserAddress?) : SingleEvent()
    }

    private val _singleEvent = MutableSharedFlow<SingleEvent>()
    val singleEvent: SharedFlow<SingleEvent> = _singleEvent

    fun showLegalNoticeDialog() {
        _state.update { _state.value.copy(shouldShowLegalNoticeDialog = true) }
    }

    fun hideLegalNoticeDialog() {
        _state.update { _state.value.copy(shouldShowLegalNoticeDialog = false) }
    }

    fun onClickBack() = viewModelScope.launch {
        _singleEvent.emit(SingleEvent.Back)
    }

    @SuppressWarnings("UnusedPrivateMember")
    fun onClickTimeSlot(timeSlotId: Int) {
        // TO DO US ultérieure.
    }

    fun onClickChangeShippingAddress() = viewModelScope.launch {
        _singleEvent.emit(
            SingleEvent.SelectShippingAddress(
                chooseDeliveryUseCase.getMethod(accessMode)?.shippingAddress,
            ),
        )
    }

    private fun buildDaysUiState(): List<DayUiState> {
        return chooseDeliveryUseCase.getMethod(accessMode)?.days?.map { day ->
            val remainingSlots = day.timeSlots.count { it.available }
            DayUiState(
                label = day.date.formatTodayTomorrowDate(resources).capitalize(),
                remainingSlots = if (remainingSlots <= 2) {
                    quantityStringRes(
                        R.plurals.timeslots_remainings,
                        remainingSlots,
                        remainingSlots,
                    )
                } else {
                    null
                },
                full = remainingSlots == 0,
                timeSlots = day.timeSlots.map(::buildTimeSlotUiState),
            )
        } ?: emptyList()
    }

    private fun buildDriveTimeSlotLabel(timeSlot: Deliveries.TimeSlot): LabelHolder {
        return return stringRes(
            R.string.timeslots_drive_label,
            timeSlot.start.formatTimeStandalone(resources),
            timeSlot.end.formatTimeStandalone(resources),
        )
    }

    private fun buildDrive24TimeSlotLabel(timeSlot: Deliveries.TimeSlot): LabelHolder {
        return if (timeSlot.start.toLocalDate() == timeSlot.end.toLocalDate()) {
            stringRes(
                R.string.timeslots_drive24_same_day,
                timeSlot.start.formatTime(resources),
                timeSlot.end.formatTime(resources),
            )
        } else {
            stringRes(
                R.string.timeslots_drive24_different_days,
                timeSlot.start.formatDateTimeWeekDay(resources),
                timeSlot.end.formatDateTimeWeekDay(resources),
            )
        }
    }

    private fun buildTimeSlotUiState(timeSlot: Deliveries.TimeSlot): TimeSlotUiState {
        var offered = false
        val deliveryCosts = timeSlot.deliveryCosts.firstOrNull()
        val cost = if (deliveryCosts == null || deliveryCosts.totalCost == 0.0) {
            offered = true
            null
        } else if (
            timeSlot.minCosts != null &&
            timeSlot.deliveryCosts.size > 1
        ) {
            stringRes(
                R.string.delivery_shipping_slots_from_price,
                PriceFormatter.format(price = timeSlot.minCosts!!),
            )
        } else {
            LabelHolder.StringData(
                PriceFormatter.format(price = deliveryCosts.totalCost),
            )
        }

        return TimeSlotUiState(
            id = timeSlot.id,
            label = if (accessMode == Store.AccessMode.DRIVE24) {
                buildDrive24TimeSlotLabel(timeSlot)
            } else {
                buildDriveTimeSlotLabel(timeSlot)
            },
            cost = cost,
            offered = offered,
            available = timeSlot.available,
        )
    }
}

@Suppress("TooGenericExceptionCaught", "SwallowedException")
class SelectTimeSlotsViewModelFactory(
    private val chooseDeliveryUseCase: ChooseDeliveryUseCase,
    private val resources: AndroidResources,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>, creationExtras: CreationExtras): T {
        return SelectTimeSlotsViewModel(
            accessMode = try {
                Store.AccessMode.valueOf(
                    SelectTimeSlotsFragmentArgs.fromBundle(creationExtras[DEFAULT_ARGS_KEY]!!)
                        .accessMode,
                )
            } catch (e: Exception) {
                Store.AccessMode.DRIVE
            },
            chooseDeliveryUseCase = chooseDeliveryUseCase,
            resources = resources,
        ) as T
    }
}
