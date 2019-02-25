package com.intermarche.moninter.ui.order

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.domain.order.OrdersPlacedRepository
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.domain.product.price
import com.intermarche.moninter.domain.product.round
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.ui.cart.ShoppingCartViewModel
import io.reactivex.Completable
import io.reactivex.Observable


class OrderDetailViewModel(private val userProfile: UserProfile,
                           private val orderPlacedRepository: OrdersPlacedRepository,
                           private val userLocalStoreRepository: UserLocalStoreRepository,
                           private val shoppingCartViewModel: ShoppingCartViewModel) {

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
            it.product != null && it.product!!.isAvailable
        }.count()

        return Observable.create {
            it.onNext(availableItemsCount)
        }
    }

    fun getAvailableProductsTotalPrice(order: OrderPlaced): Observable<Double> {
        val totalAvailableProductsPrice = order.items.filter {
            it.product != null && it.product!!.isAvailable
        }.map {
            it.product!!.price * it.quantityIncrementCount
        }.sum()

        return Observable.create {
            it.onNext(totalAvailableProductsPrice.round())
        }
    }

    /**
     * True if Store proposes Ecommerce services else False for "carrelage"
     */
    fun isEcommerceAvailable(): Boolean {
        return userLocalStoreRepository.getLocalStore()?.eCommerceIsAvailable() == true
    }

    fun addProductIntoCart(product: Product, quantity: Int) {
        shoppingCartViewModel.addProductIntoCart(product, quantity)
    }

    fun syncCart(): Completable {
        return shoppingCartViewModel.syncCart()
    }

}
