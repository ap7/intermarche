package com.intermarche.moninter.ui.checkout.newdelivery.choosedeliverymode

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.cart.FreeShippingConditionUseCase
import com.intermarche.moninter.domain.checkout.CheckoutAddressesUseCase
import com.intermarche.moninter.domain.checkout.ChooseDeliveryUseCase
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ui.checkout.newdelivery.DeliveryActivity
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class ChooseDeliveryModeViewModel(
    private val chooseDeliveryUseCase: ChooseDeliveryUseCase,
    private val checkoutAddressesUseCase: CheckoutAddressesUseCase,
    private val freeShippingConditionUseCase: FreeShippingConditionUseCase,
) : ViewModel() {

    sealed class SingleEvent {
        data class BackToCart(
            val error: DeliveryActivity.DeliveryError? = null,
            val reloadDeliveries: Boolean = false
        ) : SingleEvent()
        data class SelectShippingAddress(val shippingAddress: UserAddress? = null) : SingleEvent()
    }

    private val _singleEvent = MutableSharedFlow<SingleEvent>()

    // Move to "State" if retryStepOne
    val deliveryModes = chooseDeliveryUseCase.sortedDeliveryMethods.map {
        when (it.accessMode) {
            Store.AccessMode.SHIPPING ->
                ShippingModeViewModel(
                    deliveryMethod = it,
                    chooseDeliveryUseCase = chooseDeliveryUseCase,
                    checkoutAddressesUseCase = checkoutAddressesUseCase,
                    freeShippingConditionUseCase = freeShippingConditionUseCase,
                    viewModelScope = viewModelScope
                )
            else -> DeliveryModeViewModel(it, chooseDeliveryUseCase, viewModelScope)
        }
    }

    val singleEvent: SharedFlow<SingleEvent> = _singleEvent

    init {
        deliveryModes.forEach {
            it.singleEvent.map { event -> _singleEvent.emit(event) }.launchIn(viewModelScope)
        }
    }

    fun onClickBack() = viewModelScope.launch {
        _singleEvent.emit(SingleEvent.BackToCart())
    }
}

class ChooseDeliveryModeViewModelFactory(
    private val chooseDeliveryUseCase: ChooseDeliveryUseCase,
    private val checkoutAddressesUseCase: CheckoutAddressesUseCase,
    private val freeShippingConditionUseCase: FreeShippingConditionUseCase,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ChooseDeliveryModeViewModel(
            chooseDeliveryUseCase,
            checkoutAddressesUseCase,
            freeShippingConditionUseCase
        ) as T
    }
}
