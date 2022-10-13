package com.intermarche.moninter.ui.checkout.newdelivery.choosedeliverymode

import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.cart.FreeShippingConditionUseCase
import com.intermarche.moninter.domain.checkout.CheckoutAddressesUseCase
import com.intermarche.moninter.domain.checkout.ChooseDeliveryUseCase
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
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
                        storeName = activeAddress.userAddress.asOneLine(),
                        freeLabel = shippingOfferedLabel()
                    )
                }
            }
        }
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

    fun onClickChangeUserAddress() {
        // TODO
    }
}
