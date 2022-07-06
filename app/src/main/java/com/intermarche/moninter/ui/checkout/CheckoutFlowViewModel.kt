package com.intermarche.moninter.ui.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.cart.CartType
import com.intermarche.moninter.domain.cart.ShoppingCart

class CheckoutFlowViewModel(
    private val shoppingCart: ShoppingCart,
    private val userProfile: UserProfile
) : ViewModel() {
    fun didUserSpendAnHourInTunnel(): Boolean {
        val now = System.currentTimeMillis()
        val startTime = userProfile.getTimeStartTunnel()
        val diffInHours = (now - startTime) / (60 * 60 * 1000)
        return diffInHours >= 1
    }

    fun getItmItems(): List<ShoppingCart.Item> {
        return shoppingCart.getItems(CartType.ITM).toList()
    }

    fun getBasketType(): TagManager.BasketType {
        val isItmPresent = shoppingCart.isItmSellerPresent()
        val sellerCount = shoppingCart.getSellerCount()
        return when {
            !isItmPresent -> TagManager.BasketType.MKP
            isItmPresent && sellerCount == 1 -> TagManager.BasketType.ITM
            else -> TagManager.BasketType.MIXTE
        }
    }
}

class CheckoutFlowViewModelFactory(
    private val shoppingCart: ShoppingCart,
    private val userProfile: UserProfile
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return CheckoutFlowViewModel(shoppingCart, userProfile) as T
    }
}
