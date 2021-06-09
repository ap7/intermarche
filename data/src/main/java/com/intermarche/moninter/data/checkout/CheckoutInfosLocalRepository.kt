package com.intermarche.moninter.data.checkout

import com.google.gson.Gson
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.checkout.CheckoutData
import com.intermarche.moninter.domain.checkout.CheckoutInfosRepository
import com.intermarche.moninter.domain.checkout.GetDeliveriesUseCase
import com.intermarche.moninter.domain.checkout.ShoppingCartSummary
import com.intermarche.moninter.domain.checkout.newcheckout.OrderData
import io.reactivex.Observable
import io.reactivex.subjects.BehaviorSubject

class CheckoutInfosLocalRepository(private val deliveries: GetDeliveriesUseCase.Deliveries, private val shoppingCartSummary: ShoppingCartSummary, private val onlinePreferences: OnlinePreferences
) : CheckoutInfosRepository {
    private val data = BehaviorSubject.createDefault(CheckoutData(deliveries, shoppingCartSummary))

    override val checkoutDataObservable: Observable<CheckoutData> = data
    override val checkoutData: CheckoutData get() = data.value

    override fun updateData(data: CheckoutData) {
        this.data.onNext(data)
    }

    override fun setOrderRecap(orderData: OrderData?, orderId: String?) {
        checkoutData.orderRecap = orderData
        checkoutData.orderId = orderId
        updateData(checkoutData)
    }

    override fun storeData() {
        //remove benefits for gson
        checkoutData.cartItems?.let { list ->
            val items = mutableListOf<Item>()
            list.forEach {
                it.product.marketPlace?.offers?.map {
                    it.copy(benefits = emptyList())
                }
                val marketPlaceFormated = it.product.marketPlace?.copy(benefits = emptyList(),
                                                                       offers = it.product.marketPlace?.offers?.map { similarOffer ->
                                                                           similarOffer.copy(benefits = emptyList())
                                                                       })
                items.add(it.copy(product = it.product.copy(benefits = emptyList(), marketPlace = marketPlaceFormated)))
            }
            checkoutData.cartItems = items
        }
        onlinePreferences.saveCheckoutData(checkoutData)
    }

    override fun clearStoredData() {
        onlinePreferences.clearCheckoutData()
    }

    override fun reset() {
        data.onNext(CheckoutData(data.value.deliveries, data.value.shoppingCartSummary))
    }
}
