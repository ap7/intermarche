package com.intermarche.moninter.ui.checkout.newdelivery.choosedeliverymode.infoscard

import com.intermarche.moninter.R
import com.intermarche.moninter.domain.checkout.ChooseDeliveryUseCase
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.ui.checkout.newdelivery.choosedeliverymode.DeliveryModeInfosUiState
import com.intermarche.moninter.ui.checkout.toLabel
import com.intermarche.moninter.ui.designsystem.PricingDetailRowUiState
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.ui.designsystem.utils.stringRes
import com.intermarche.moninter.ui.store.details.StoreOpeningDayViewModel
import com.intermarche.moninter.utils.PriceFormatter
import org.threeten.bp.LocalDateTime

class DeliveryModeInfosCardBuilder(
    private val deliveryMethod: DeliveryMethod,
    private val chooseDeliveryUseCase: ChooseDeliveryUseCase
) {

    fun buildInfos(): DeliveryModeInfosUiState {
        val deliveryCosts = buildDeliveryCost()
        val deliveryCostSubtitle = when {
            deliveryCosts.size > 1 && deliveryMethod.accessMode == Store.AccessMode.SHIPPING ->
                R.string.delivery_card_shipping_pricing_subtitle
            deliveryCosts.size > 1 && deliveryMethod.accessMode == Store.AccessMode.DRIVE24 ->
                R.string.delivery_card_drive24_pricing_subtitle
            else -> null
        }
        return DeliveryModeInfosUiState(
            timetableLabelRes = if (deliveryMethod.accessMode == Store.AccessMode.DRIVE24) {
                R.string.delivery_card_drive24_schedule
            } else null,
            storeTimetable = if (deliveryMethod.accessMode == Store.AccessMode.DRIVE ||
                deliveryMethod.accessMode == Store.AccessMode.PICKUP
            )
                buildStoreTimeTable() else null,
            conditions = buildConditions(),
            paymentModes = buildPaymentModes(),
            deliveryCostSubtitle = deliveryCostSubtitle,
            deliveryCost = deliveryCosts,
            hasDeliveryPricingHelp = deliveryMethod.accessMode != Store.AccessMode.SHIPPING
        )
    }

    private fun buildConditions(): List<LabelHolder> {
        val conditions = mutableListOf<LabelHolder>()
        conditions.add(
            if (deliveryMethod.minAmount == 0.0)
                stringRes(R.string.delivery_card_infos_conditions_no_min_amount)
            else
                stringRes(
                    R.string.delivery_card_infos_conditions_min_amount,
                    PriceFormatter.format(price = deliveryMethod.minAmount, round = true)
                )
        )
        deliveryMethod.maxVolume?.let {
            conditions.add(
                stringRes(
                    R.string.delivery_card_shipping_conditions_max_volume,
                    it.toInt().toString()
                )
            )
        }
        return conditions
    }

    private fun buildStoreTimeTable(): List<Pair<String, String>>? {
        return chooseDeliveryUseCase.getStoreOpeningDays()?.map { openingDay ->
            StoreOpeningDayViewModel(openingDay, LocalDateTime.now(), null).let {
                it.getOpeningDayLabel() to it.slots
            }
        }
    }

    private fun buildPaymentModes(): List<LabelHolder> {
        val paymentModes = mutableListOf<LabelHolder>()

        deliveryMethod.paymentsList.find { it.type == DeliveryMethod.PaymentOption.Type.ONLINE }?.let {
            paymentModes.add(stringRes(R.string.delivery_card_infos_payment_modes_online))
        }

        deliveryMethod.paymentsList.filter { it.type != DeliveryMethod.PaymentOption.Type.ONLINE }
            .forEach { paymentOption ->
                val methods = paymentOption.methods.joinToString(", ") { it.toLabel() }
                val labelRes = when (paymentOption.type) {
                    DeliveryMethod.PaymentOption.Type.TERMINAL ->
                        R.string.delivery_card_infos_payment_modes_terminal
                    DeliveryMethod.PaymentOption.Type.PICKUP ->
                        R.string.delivery_card_infos_payment_modes_pickup
                    DeliveryMethod.PaymentOption.Type.DELIVERY ->
                        R.string.delivery_card_infos_payment_modes_delivery
                    else -> R.string.delivery_card_infos_payment_modes_online
                }
                paymentModes.add(stringRes(labelRes, methods))
            }

        return paymentModes
    }

    private fun buildDeliveryCost(): List<PricingDetailRowUiState> {
        val extraCosts = deliveryMethod.volumeFees + deliveryMethod.locationFees
        return if (extraCosts == 0.0 && isDeliveryCostOffered()) {
            listOf(buildOfferedDeliveryCost())
        } else {
            buildDeliveryCostPricing(extraCosts)
        }
    }

    private fun isDeliveryCostOffered(): Boolean {
        return listOf(
            deliveryMethod.smallCartNormalPricing,
            deliveryMethod.smallCartIncreasedPricing,
            deliveryMethod.smallCartPromoPricing,
            deliveryMethod.normalCartNormalPricing,
            deliveryMethod.normalCartIncreasedPricing,
            deliveryMethod.normalCartPromoPricing,
            deliveryMethod.bigCartNormalPricing,
            deliveryMethod.bigCartIncreasedPricing,
            deliveryMethod.bigCartPromoPricing,
        ).all { it == 0.0 }
    }

    private fun buildOfferedDeliveryCost(): PricingDetailRowUiState {
        val labelRes = when (deliveryMethod.accessMode) {
            Store.AccessMode.DRIVE, Store.AccessMode.PICKUP ->
                R.string.delivery_card_drives_pricing
            Store.AccessMode.DRIVE24 -> R.string.delivery_card_drive24_pricing
            Store.AccessMode.SHIPPING -> R.string.delivery_card_shipping_pricing
        }
        return PricingDetailRowUiState(
            label = stringRes(labelRes),
            amount = PricingDetailRowUiState.buildOfferableAmount(0.0),
            amountColor = PricingDetailRowUiState.computeOfferableAmountColor(0.0)
        )
    }

    private fun buildDeliveryCostPricing(extraCosts: Double): List<PricingDetailRowUiState> {
        val bigCartCost = deliveryMethod.bigCartNormalPricing + extraCosts
        val normalCartCost = deliveryMethod.normalCartNormalPricing + extraCosts
        val smallCartCost = deliveryMethod.smallCartNormalPricing + extraCosts

        return listOf(
            PricingDetailRowUiState(
                label = stringRes(
                    R.string.delivery_card_shipping_pricing_threshold_above,
                    PriceFormatter.format(
                        price = deliveryMethod.bigCartThreshold.toDouble(), round = true
                    )
                ),
                amount = PricingDetailRowUiState.buildOfferableAmount(bigCartCost),
                amountColor = PricingDetailRowUiState.computeOfferableAmountColor(bigCartCost)
            ),
            PricingDetailRowUiState(
                label = stringRes(
                    R.string.delivery_card_shipping_pricing_threshold_segment,
                    PriceFormatter.format(
                        price = deliveryMethod.smallCartThreshold.toDouble(), round = true
                    ),
                    PriceFormatter.format(
                        price = deliveryMethod.bigCartThreshold.toDouble(), round = true
                    )
                ),
                amount = PricingDetailRowUiState.buildOfferableAmount(normalCartCost),
                amountColor = PricingDetailRowUiState.computeOfferableAmountColor(normalCartCost)
            ),
            PricingDetailRowUiState(
                label = stringRes(
                    R.string.delivery_card_shipping_pricing_threshold_segment,
                    PriceFormatter.format(
                        price = deliveryMethod.minAmount, round = true
                    ),
                    PriceFormatter.format(
                        price = deliveryMethod.smallCartThreshold.toDouble(), round = true
                    )
                ),
                amount = PricingDetailRowUiState.buildOfferableAmount(smallCartCost),
                amountColor = PricingDetailRowUiState.computeOfferableAmountColor(smallCartCost)
            )
        )
    }
}
