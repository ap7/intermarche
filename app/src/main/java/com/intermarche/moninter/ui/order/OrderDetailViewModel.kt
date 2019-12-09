package com.intermarche.moninter.ui.order

import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.domain.order.OrdersPlacedRepository
import com.intermarche.moninter.domain.product.computePrice
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.domain.product.round
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerViewModel
import io.reactivex.Completable
import io.reactivex.Observable


class OrderDetailViewModel(private val userProfile: UserProfile,
                           private val orderPlacedRepository: OrdersPlacedRepository,
                           private val userStoresManager: UserStoresManager,
                           override val shoppingCart: ShoppingCart,
                           userSession: UserSession,
                           tagContext: TagContext) : QuantityPickerViewModel(shoppingCart,
                                                                             userSession = userSession,
                                                                             tagContext = tagContext) {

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

    fun getAvailableProductsNumber(order: OrderPlaced): Observable<Int> {
        val availableItemsCount = order.items.filter {
            it.product?.let { product ->
                product.isAvailable && (product.isAvailableInStore ?: false)
            } ?: false
        }.count()

        return Observable.create {
            it.onNext(availableItemsCount)
        }
    }

    fun getAvailableProductsTotalPrice(order: OrderPlaced): Observable<Double> {
        val totalAvailableProductsPrice = order.items.filter {
            it.product?.let { product ->
                product.isAvailable && (product.isAvailableInStore ?: false)
            } ?: false
        }.map {
            it.product!!.computePrice(it.quantityIncrementCount)
        }.sum()

        return Observable.create {
            it.onNext(totalAvailableProductsPrice.round())
        }
    }

    /**
     * True if Store proposes Ecommerce services else False for "carrelage"
     */
    fun isEcommerceAvailable(): Observable<Boolean> {
        return userStoresManager.observeStoreStatus()
                .map {
                    if (it is StorePresent) {
                        it.store.eCommerceIsAvailable()
                    } else false
                }
                .observeOn(ItmSchedulers.mainThread())
                .subscribeOn(ItmSchedulers.io())
    }

    fun syncCart() {
        return shoppingCart.syncCart()
    }

}
