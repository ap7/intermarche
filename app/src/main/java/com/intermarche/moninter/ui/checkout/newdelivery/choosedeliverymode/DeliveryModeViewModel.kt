package com.intermarche.moninter.ui.checkout.newdelivery.choosedeliverymode

import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication.Companion.getStringI18N
import com.intermarche.moninter.domain.checkout.ChooseDeliveryUseCase
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.ui.checkout.payment.toLabel
import com.intermarche.moninter.ui.designsystem.PricingDetailRowUiState
import com.intermarche.moninter.ui.designsystem.PricingDetailRowUiState.Companion.buildOfferableAmount
import com.intermarche.moninter.ui.designsystem.PricingDetailRowUiState.Companion.computeOfferableAmountColor
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.ui.designsystem.utils.quantityStringRes
import com.intermarche.moninter.ui.designsystem.utils.stringRes
import com.intermarche.moninter.utils.PriceFormatter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.threeten.bp.LocalDate
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter

open class DeliveryModeViewModel(
    protected val deliveryMethod: DeliveryMethod,
    chooseDeliveryUseCase: ChooseDeliveryUseCase,
) {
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
            deliveryAddress = chooseDeliveryUseCase.getStoreAddress(),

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
            infos = buildInfos()
        )
    )
    val state = stateMutable.asStateFlow()

    fun onClickSelect() {
        // TODO
    }

    protected open fun buildInfos(): DeliveryModeInfosUiState {
        return DriveCardInfosUiState(
            minAmount = buildMinAmountLabel(),
            deliveryAmount = PricingDetailRowUiState(
                label = stringRes(
                    if (deliveryMethod.accessMode == Store.AccessMode.DRIVE24)
                        R.string.delivery_card_drive24_pricing
                    else R.string.delivery_card_drives_pricing
                ),
                amount = buildOfferableAmount(deliveryMethod.normalCartNormalPricing),
                amountColor = computeOfferableAmountColor(deliveryMethod.normalCartNormalPricing)
            ),
            paymentModes = buildPaymentModes()
        )
    }

    protected fun buildMinAmountLabel(): LabelHolder {
        return if (deliveryMethod.minAmount == 0.0)
            stringRes(R.string.delivery_card_infos_conditions_no_min_amount)
        else
            stringRes(
                R.string.delivery_card_infos_conditions_min_amount,
                PriceFormatter.format(price = deliveryMethod.minAmount, round = true)
            )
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
            else -> format(DateTimeFormatter.ofPattern(getStringI18N(R.string.delivery_card_timeslots_date_formatter)))
        }
    }

    private fun ZonedDateTime.formatTimeForTimeSlotCard(): String {
        return format(DateTimeFormatter.ofPattern(getStringI18N(R.string.delivery_card_timeslots_time_formatter)))
    }

    private fun buildPaymentModes(): List<LabelHolder> {
        val paymentModes = mutableListOf<LabelHolder>()

        deliveryMethod.paymentsList.find { it.type == DeliveryMethod.PaymentOption.Type.ONLINE }?.let {
            paymentModes.add(
                stringRes(R.string.delivery_card_infos_payment_modes_online)
            )
        }

        deliveryMethod.paymentsList.find { it.type != DeliveryMethod.PaymentOption.Type.ONLINE }?.let {
            paymentModes.add(
                stringRes(
                    R.string.delivery_card_drives_payment_modes_reception,
                    it.methods.joinToString(", ") { it.toLabel() }
                )
            )
        }

        return paymentModes
    }
}
