package com.intermarche.moninter.ui.checkout.newdelivery.choosedeliverymode

import androidx.compose.ui.text.font.FontWeight
import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication.Companion.getStringI18N
import com.intermarche.moninter.domain.UnexpectedException
import com.intermarche.moninter.domain.checkout.ChooseDeliveryUseCase
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.ui.checkout.newdelivery.DeliveryActivity
import com.intermarche.moninter.ui.checkout.newdelivery.choosedeliverymode.infoscard.DeliveryModeInfosCardBuilder
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.ui.designsystem.utils.htmlRes
import com.intermarche.moninter.ui.designsystem.utils.quantityStringRes
import com.intermarche.moninter.ui.designsystem.utils.stringRes
import com.intermarche.moninter.utils.PriceFormatter
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.threeten.bp.LocalDate
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter
import timber.log.Timber

open class DeliveryModeViewModel(
    protected val deliveryMethod: DeliveryMethod,
    private val chooseDeliveryUseCase: ChooseDeliveryUseCase,
    protected val viewModelScope: CoroutineScope,
    backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    protected val singleEventMutable = MutableSharedFlow<ChooseDeliveryModeViewModel.SingleEvent>()
    val singleEvent: SharedFlow<ChooseDeliveryModeViewModel.SingleEvent> = singleEventMutable

    protected val stateMutable = MutableStateFlow(
        DeliveryModeUiState(
            accessMode = deliveryMethod.accessMode,
            iconRes = when (deliveryMethod.accessMode) {
                Store.AccessMode.DRIVE -> R.drawable.ic_drive
                Store.AccessMode.PICKUP -> R.drawable.ic_drive_pieton
                Store.AccessMode.DRIVE24 -> R.drawable.ic_drive_24
                Store.AccessMode.SHIPPING -> R.drawable.ic_mode_de_livraison
            },
            titleRes = when (deliveryMethod.accessMode) {
                Store.AccessMode.DRIVE -> R.string.delivery_card_title_drive
                Store.AccessMode.PICKUP -> R.string.delivery_card_title_pickup
                Store.AccessMode.DRIVE24 -> R.string.delivery_card_title_drive24
                Store.AccessMode.SHIPPING -> R.string.delivery_card_title_shipping
            },
            freeLabel = null,
            deliveryAddress = deliveryMethod.pickupAddress?.toString(),

            timeslotsCountLabel = deliveryMethod.availableTimeslots().size.let {
                quantityStringRes(R.plurals.delivery_card_timeslots_availables, it, it)
            },
            timeslotsStartLabel = buildTimeslotsDateTimeLabel(
                deliveryMethod.availableTimeslots().firstOrNull()?.start,
                R.string.delivery_card_timeslots_start
            ),
            timeslotsEndLabel = buildTimeslotsDateTimeLabel(
                deliveryMethod.availableTimeslots().lastOrNull()?.start,
                R.string.delivery_card_timeslots_end
            ),
            infos = DeliveryModeInfosUiState.empty,
            error = buildError()
        )
    )
    val state = stateMutable.asStateFlow()

    init {
        viewModelScope.launch(backgroundDispatcher) {
            stateMutable.update {
                it.copy(
                    infos = DeliveryModeInfosCardBuilder(
                        deliveryMethod, chooseDeliveryUseCase
                    ).buildInfos()
                )
            }
        }
    }

    open fun onClickSelect() = viewModelScope.launch {
        val error = deliveryMethod.error
        when (error) {
            null -> {} // TO DO: next US continue to  timeslots
            is DeliveryMethod.Error.MinimumOrderAmount,
            is DeliveryMethod.Error.VolumeConflict ->
                singleEventMutable.emit(
                    ChooseDeliveryModeViewModel.SingleEvent.BackToCart(
                        DeliveryActivity.DeliveryError(error = error, accessMode = deliveryMethod.accessMode)
                    )
                )
            else ->
                Timber.w(
                    UnexpectedException("onClickSelect for ${error::class.java.canonicalName}")
                )
        }
    }

    private fun buildTimeslotsDateTimeLabel(
        dateTime: ZonedDateTime?,
        labelRes: Int
    ): LabelHolder {
        return dateTime?.let {
            stringRes(
                labelRes,
                it.toLocalDate().formatForTimeSlotCard(),
                it.formatTimeForTimeSlotCard()
            )
        } ?: LabelHolder.StringData("")
    }

    private fun LocalDate.formatForTimeSlotCard(): String {
        val today = LocalDate.now().toEpochDay()

        return when (toEpochDay()) {
            today -> getStringI18N(R.string.delivery_card_timeslots_date_today)
            today + 1 -> getStringI18N(R.string.delivery_card_timeslots_date_tomorrow)
            else -> format(
                DateTimeFormatter.ofPattern(
                    getStringI18N(R.string.delivery_card_timeslots_date_formatter)
                )
            )
        }
    }

    private fun ZonedDateTime.formatTimeForTimeSlotCard(): String {
        return format(DateTimeFormatter.ofPattern(getStringI18N(R.string.delivery_card_timeslots_time_formatter)))
    }

    protected open fun buildError(): DeliveryModeErrorUiState? {
        val error = deliveryMethod.error
        return when (error) {
            null -> null
            is DeliveryMethod.Error.MinimumOrderAmount -> buildMinimumErrorOrderAmount(error)
            DeliveryMethod.Error.Full -> DeliveryModeErrorUiState(
                title = stringRes(R.string.delivery_card_error_full_title),
                message = stringRes(R.string.delivery_card_error_full_message),
            )
            is DeliveryMethod.Error.AuthorizedPaymentTypes -> DeliveryModeErrorUiState(
                title = stringRes(R.string.delivery_card_error_invalid_title),
                message = stringRes(R.string.delivery_card_error_invalid_message)
            )
            is DeliveryMethod.Error.VolumeConflict -> buildMaxVolumeError(error)

            else -> // DeliveryMethod.Error.Unavailable or unhandled errors
                DeliveryModeErrorUiState(
                    title = stringRes(R.string.delivery_card_error_unavailable_title),
                    message = stringRes(R.string.delivery_card_error_unavailable_message)
                )
        }
    }

    private fun buildMinimumErrorOrderAmount(error: DeliveryMethod.Error.MinimumOrderAmount): DeliveryModeErrorUiState {
        val remainingAmount = error.minimumOrderAmount - error.amount
        return DeliveryModeErrorUiState(
            title = stringRes(
                R.string.delivery_card_error_minimum_amount_title,
                PriceFormatter.format(price = error.minimumOrderAmount, round = true),
            ),
            message = htmlRes(
                when (deliveryMethod.accessMode) {
                    Store.AccessMode.DRIVE -> R.string.delivery_card_drive_error_minimum_amount_message
                    Store.AccessMode.PICKUP -> R.string.delivery_card_pickup_error_minimum_amount_message
                    Store.AccessMode.SHIPPING -> R.string.delivery_card_shipping_error_minimum_amount_message
                    Store.AccessMode.DRIVE24 -> R.string.delivery_card_drive24_error_minimum_amount_message
                },
                PriceFormatter.format(price = remainingAmount),
                boldFontWeight = FontWeight.SemiBold
            ),
            cta = R.string.delivery_card_error_cta_continue_shopping,
            isBlocking = false,
        )
    }

    private fun buildMaxVolumeError(
        error: DeliveryMethod.Error.VolumeConflict
    ): DeliveryModeErrorUiState {
        val authorizedVolume = error.authorizedVolume.toString()
        return DeliveryModeErrorUiState(
            title = stringRes(R.string.delivery_card_error_max_volume_title, authorizedVolume),
            message = stringRes(
                if (deliveryMethod.accessMode == Store.AccessMode.DRIVE24)
                    R.string.delivery_card_drive24_error_max_volume_message
                else R.string.delivery_card_shipping_error_max_volume_message,
                authorizedVolume
            ),
            cta = R.string.payment_max_volume_cta,
            isBlocking = false,
        )
    }
}
