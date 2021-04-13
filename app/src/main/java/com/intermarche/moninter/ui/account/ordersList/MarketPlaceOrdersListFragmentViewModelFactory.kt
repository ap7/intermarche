package com.intermarche.moninter.ui.account.ordersList

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.Factory
import com.intermarche.moninter.domain.account.OrderPlacedPageUseCase
import com.intermarche.moninter.domain.remoteconfig.remoteOrderStatus.GetRemoteOrderStatusConfigUseCase

class MarketPlaceOrdersListFragmentViewModelFactory(private val orderPlacedPageUseCase: OrderPlacedPageUseCase,
                                                    private val remoteOrderStatusConfigUseCase: GetRemoteOrderStatusConfigUseCase) : Factory {
    override fun <T : ViewModel?> create(modelClass: Class<T>): T {
        return MarketPlaceOrdersListFragmentViewModel(orderPlacedPageUseCase, remoteOrderStatusConfigUseCase) as T
    }

}