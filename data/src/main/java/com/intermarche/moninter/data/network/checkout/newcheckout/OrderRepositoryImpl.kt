package com.intermarche.moninter.data.network.checkout.newcheckout

import com.google.gson.Gson
import com.intermarche.moninter.data.network.checkout.toJson
import com.intermarche.moninter.domain.cart.CartSnapshot
import com.intermarche.moninter.domain.cart.ElementsForSync
import com.intermarche.moninter.domain.checkout.CheckoutData
import com.intermarche.moninter.domain.checkout.newcheckout.CustomerInfo
import com.intermarche.moninter.domain.checkout.newcheckout.OfflineOrderResponse
import com.intermarche.moninter.domain.checkout.newcheckout.OfflineOrderResponse.Order
import com.intermarche.moninter.domain.checkout.newcheckout.OfflineOrderResponse.Seller
import com.intermarche.moninter.domain.checkout.newcheckout.OnlineOrderResponse
import com.intermarche.moninter.domain.checkout.newcheckout.OrderRepository
import com.intermarche.moninter.domain.checkout.newcheckout.OrderResponse
import io.reactivex.Single

class OrderRepositoryImpl(private val checkoutTunnelApi: CheckoutTunnelApi,
                          private val gson: Gson) : OrderRepository {


/*    override fun placeOrderOnline(customerInfo: CustomerInfo, checkoutData: CheckoutData, cartSnapshot: CartSnapshot): Single<OnlineOrderResponse> {
        return checkoutTunnelApi.placeOrder(customerInfo.customerId, cartSnapshot.toJson(customerInfo.storeId, gson, customerInfo, checkoutData)).map {
            OnlineOrderResponse(it.paymentType, it.url)
        }
    }

    override fun placeOrderOffline(customerInfo: CustomerInfo, checkoutData: CheckoutData, cartSnapshot: CartSnapshot): Single<OfflineOrderResponse> {
        return checkoutTunnelApi.placeOrder(customerInfo.customerId, cartSnapshot.toJson(customerInfo.storeId, gson, customerInfo, checkoutData)).map { offlineJson ->
            OfflineOrderResponse(offlineJson.amount, offlineJson.id, offlineJson.orders.map { offlineOrderJson ->
                Order(offlineOrderJson.amount, offlineOrderJson.backOfficeOrderId, offlineOrderJson.catalog, offlineOrderJson.id, offlineOrderJson.seller.let { offlineSellerJson ->
                    Seller(offlineSellerJson.id, offlineSellerJson.name)
                },
                      offlineOrderJson.status)
            }, offlineJson.paymentType, offlineJson.storeId)
        }
    }*/

    override fun placeOrder(customerInfo: CustomerInfo, checkoutData: CheckoutData, cartSnapshot: CartSnapshot): Single<OrderResponse> {
        return checkoutTunnelApi.placeOrder(customerInfo.customerId, cartSnapshot.toJson(customerInfo.storeId, gson, customerInfo, checkoutData)).map { orderJson ->
            OrderResponse(orderJson.amount, orderJson.id, orderJson.orders?.map { offlineOrderJson ->
                Order(offlineOrderJson.amount, offlineOrderJson.backOfficeOrderId, offlineOrderJson.catalog, offlineOrderJson.id, offlineOrderJson.seller.let { offlineSellerJson ->
                    Seller(offlineSellerJson.id, offlineSellerJson.name)
                },
                      offlineOrderJson.status)
            }, orderJson.paymentType, orderJson.storeId, orderJson.url)
        }
    }


}


