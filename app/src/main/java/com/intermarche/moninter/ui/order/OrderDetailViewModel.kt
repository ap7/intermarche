package com.intermarche.moninter.ui.order

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.order.OrdersPlacedRepository
import io.reactivex.Completable


class OrderDetailViewModel(private val userProfile: UserProfile,
                           private val orderPlacedRepository: OrdersPlacedRepository) {

    private var fullScreenWasShown = false

    fun cancelOrder(orderNumber: String): Completable {
       return orderPlacedRepository.cancelOrder(accountId = userProfile.getAuthProfile()!!.accountId,
                                          orderNumber = orderNumber)
    }

    fun shouldShowFullScreenBarcodeOnCreate(isLandscape: Boolean): Boolean = when {
        !isLandscape -> false
        fullScreenWasShown -> false
        else -> true
    }.also { fullScreenWasShown = it }

}