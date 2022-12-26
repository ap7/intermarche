package com.intermarche.moninter.ui.checkout.newdelivery.choosedeliverymode

import com.intermarche.moninter.R
import com.intermarche.moninter.domain.cart.FreeShippingConditionUseCase
import com.intermarche.moninter.domain.checkout.CheckoutAddressesUseCase
import com.intermarche.moninter.domain.checkout.ChooseDeliveryUseCase
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.ui.designsystem.PricingDetailRowUiState
import com.intermarche.moninter.ui.designsystem.PricingDetailRowUiState.Companion.buildOfferableAmount
import com.intermarche.moninter.ui.designsystem.PricingDetailRowUiState.Companion.computeOfferableAmountColor
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.ui.designsystem.utils.stringRes
import com.intermarche.moninter.utils.PriceFormatter
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ShippingModeViewModel(
    deliveryMethod: DeliveryMethod,
    chooseDeliveryUseCase: ChooseDeliveryUseCase,
    private val checkoutAddressesUseCase: CheckoutAddressesUseCase,
    private val freeShippingConditionUseCase: FreeShippingConditionUseCase,
    viewModelScope: CoroutineScope,
    backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : DeliveryModeViewModel(deliveryMethod, chooseDeliveryUseCase) {
    init {
        viewModelScope.launch(backgroundDispatcher) {
            (
                checkoutAddressesUseCase.fetchCandidatesShippingAddresses().getOrNull()
                    as? CheckoutAddressesUseCase.CandidateShippingAddress.ActiveAddress
                )?.let { activeAddress ->
                stateMutable.update {
                    it.copy(
                        deliveryAddress = activeAddress.userAddress.asOneLine(),
                        freeLabel = shippingOfferedLabel()
                    )
                }
            }
        }
    }

    fun onClickChangeUserAddress() {
        // TODO
    }

    override fun buildInfos(): DeliveryModeInfosUiState {
        return ShippingCardInfosUiState(
            minAmount = buildMinAmountLabel(),
            maxVolume = deliveryMethod.maxVolume?.toInt()?.toString(),
            shippingAmounts = listOf(
                PricingDetailRowUiState(
                    label = stringRes(
                        R.string.delivery_card_shipping_pricing_threshold_above,
                        PriceFormatter.format(
                            price = deliveryMethod.bigCartThreshold.toDouble(), round = true
                        )
                    ),
                    amount = computeDeliveryCost(deliveryMethod.bigCartNormalPricing),
                    amountColor = computeOfferableAmountColor(deliveryMethod.bigCartNormalPricing)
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
                    amount = computeDeliveryCost(deliveryMethod.normalCartNormalPricing),
                    amountColor = computeOfferableAmountColor(deliveryMethod.normalCartNormalPricing)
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
                    amount = computeDeliveryCost(deliveryMethod.smallCartNormalPricing),
                    amountColor = computeOfferableAmountColor(deliveryMethod.smallCartNormalPricing)
                )
            )
        )
    }

    private fun computeDeliveryCost(baseShippingCost: Double): LabelHolder {
        val cost = baseShippingCost + deliveryMethod.volumeExtraCostAmount + deliveryMethod.locationExtraCostAmount
        return buildOfferableAmount(cost)
    }

    private suspend fun shippingOfferedLabel(): LabelHolder? {
        val remainingAmount = freeShippingConditionUseCase.getThresholdForFreeShipping(deliveryMethod)
        return when {
            remainingAmount == null -> null
            remainingAmount > 0 -> stringRes(
                R.string.delivery_card_shipping_offered_threshold,
                PriceFormatter.format(price = remainingAmount, round = true)
            )
            remainingAmount <= 0 -> stringRes(R.string.delivery_card_shipping_offered)
            else -> null
        }
    }
}
