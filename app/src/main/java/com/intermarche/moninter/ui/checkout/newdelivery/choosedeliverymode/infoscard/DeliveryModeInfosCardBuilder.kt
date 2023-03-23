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
    private val chooseDeliveryUseCase: ChooseDeliveryUseCase,
    private val firstDeliveryOfferedThreshold: Double? = null
) {
    fun buildInfos(): DeliveryModeInfosUiState {
        val (deliveryCosts, deliveryCostSubtitle) = buildDeliveryCost()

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
            hasDeliveryPricingHelp = deliveryMethod.accessMode != Store.AccessMode.SHIPPING,
            deliveryCostsConditions = deliveryCosts.any { it.priceConditions }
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

    private fun buildDeliveryCost(): Pair<List<PricingDetailRowUiState>, Int?> {
        return when (deliveryMethod.accessMode) {
            Store.AccessMode.DRIVE, Store.AccessMode.PICKUP ->
                buildOfferedDeliveryCost(false) to null
            else -> {
                val delegate =
                    DeliveryPricingDelegate(deliveryMethod, firstDeliveryOfferedThreshold)

                delegate.buildDeliveryCostPricing()
                delegate.allFreePricing?.let {
                    buildOfferedDeliveryCost(it.hasDeliveryCostsConditions) to null
                } ?: run {
                    buildDeliveryCostPricing(delegate.pricing.reversed())
                }
            }
        }
    }

    private fun buildOfferedDeliveryCost(priceConditions: Boolean = false): List<PricingDetailRowUiState> {
        val labelRes = when (deliveryMethod.accessMode) {
            Store.AccessMode.DRIVE, Store.AccessMode.PICKUP ->
                R.string.delivery_card_drives_pricing
            Store.AccessMode.DRIVE24 -> R.string.delivery_card_drive24_pricing
            Store.AccessMode.SHIPPING -> R.string.delivery_card_shipping_pricing
        }
        return listOf(
            PricingDetailRowUiState(
                label = stringRes(labelRes),
                amount = PricingDetailRowUiState.buildOfferableAmount(0.0),
                amountColor = PricingDetailRowUiState.computeOfferableAmountColor(0.0),
                priceConditions = priceConditions
            )
        )
    }

    private fun buildDeliveryCostPricing(
        pricing: List<DeliveryPricingDelegate.PriceByCartSize>
    ): Pair<List<PricingDetailRowUiState>, Int?> {
        val deliveryCostSubtitle = when (deliveryMethod.accessMode) {
            Store.AccessMode.SHIPPING ->
                R.string.delivery_card_shipping_pricing_subtitle
            else -> // Store.AccessMode.DRIVE24
                R.string.delivery_card_drive24_pricing_subtitle
        }

        return pricing.firstOrNull()?.takeIf {
            pricing.size == 1 && it.lowThreshold == 0.0 && it.highThreshold == Double.MAX_VALUE
        }?.let { onePricing ->
            listOf(
                PricingDetailRowUiState(
                    label = stringRes(deliveryCostSubtitle),
                    amount = PricingDetailRowUiState.buildOfferableAmount(onePricing.price),
                    amountColor = PricingDetailRowUiState.computeOfferableAmountColor(onePricing.price),
                    priceConditions = onePricing.hasDeliveryCostsConditions
                )
            ) to null
        } ?: (
            pricing.map { rowData ->
                PricingDetailRowUiState(
                    label = when {
                        rowData.lowThreshold == 0.0 -> stringRes(
                            R.string.delivery_card_shipping_pricing_threshold_below,
                            PriceFormatter.format(
                                price = rowData.highThreshold, round = true
                            )
                        )
                        rowData.highThreshold == Double.MAX_VALUE ->
                            stringRes(
                                R.string.delivery_card_shipping_pricing_threshold_above,
                                PriceFormatter.format(
                                    price = rowData.lowThreshold, round = true
                                )
                            )
                        else -> stringRes(
                            R.string.delivery_card_shipping_pricing_threshold_segment,
                            PriceFormatter.format(
                                price = rowData.lowThreshold, round = true
                            ),
                            PriceFormatter.format(
                                price = rowData.highThreshold, round = true
                            )
                        )
                    },
                    amount = PricingDetailRowUiState.buildOfferableAmount(rowData.price),
                    amountColor = PricingDetailRowUiState.computeOfferableAmountColor(rowData.price),
                    priceConditions = rowData.hasDeliveryCostsConditions
                )
            } to deliveryCostSubtitle
            )
    }
}
