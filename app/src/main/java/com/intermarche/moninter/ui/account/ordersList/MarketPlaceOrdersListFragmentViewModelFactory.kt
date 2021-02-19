package com.intermarche.moninter.ui.account.ordersList

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.Factory
import com.intermarche.moninter.domain.account.OrderPlacedPageUseCase

class MarketPlaceOrdersListFragmentViewModelFactory (private val orderPlacedPageUseCase: OrderPlacedPageUseCase): Factory {
    override fun <T : ViewModel?> create(modelClass: Class<T>): T {
        return MarketPlaceOrdersListFragmentViewModel(orderPlacedPageUseCase) as T
    }

}