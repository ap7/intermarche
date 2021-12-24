package com.intermarche.moninter.data.network.checkout.newcheckout

import com.google.gson.Gson
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.cart.CartSnapshot
import com.intermarche.moninter.domain.checkout.CheckoutData
import com.intermarche.moninter.domain.checkout.newcheckout.CustomerInfo
import com.intermarche.moninter.domain.checkout.newcheckout.OrderRepository
import com.intermarche.moninter.domain.checkout.newcheckout.OrderResponse
import io.reactivex.Single

class OrderRepositoryImpl(
    private val checkoutTunnelApi: CheckoutTunnelApi,
    private val gson: Gson,
    private val countries: List<Country>
) : OrderRepository {

    override fun placeOrder(
        customerInfo: CustomerInfo,
        checkoutData: CheckoutData,
        cartSnapshot: CartSnapshot,
        isFallback: Boolean
    ): Single<OrderResponse> {
        return checkoutTunnelApi.placeOrder(
            customerInfo.customerId,
            cartSnapshot.toJson(customerInfo.storeId, gson, customerInfo, checkoutData),
            isFallback
        ).map { orderJson ->
            orderJson.toOrderResponse(countries)
        }
    }
}
