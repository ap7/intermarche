package com.intermarche.moninter.ui.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.checkout.RemoveItemsForDeliveryUseCase

class CheckoutFlowViewModel(
    private val removeItemsForDeliveryUseCase: RemoveItemsForDeliveryUseCase,
    private val userProfile: UserProfile,
) : ViewModel() {
    fun didUserSpendAnHourInTunnel(): Boolean {
        val now = System.currentTimeMillis()
        val startTime = userProfile.getTimeStartTunnel()
        val diffInHours = (now - startTime) / (60 * 60 * 1000)
        return diffInHours >= 1
    }

    fun getItmItems(): List<ShoppingCart.Item> {
        return removeItemsForDeliveryUseCase.getItmItems()
    }
}

class CheckoutFlowViewModelFactory(
    private val removeItemsForDeliveryUseCase: RemoveItemsForDeliveryUseCase,
    private val userProfile: UserProfile,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return CheckoutFlowViewModel(removeItemsForDeliveryUseCase, userProfile) as T
    }
}
