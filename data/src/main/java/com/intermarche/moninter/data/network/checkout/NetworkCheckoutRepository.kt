package com.intermarche.moninter.data.network.checkout

import com.intermarche.moninter.domain.checkout.CheckoutMethods
import com.intermarche.moninter.domain.checkout.CheckoutRepository
import io.reactivex.Single

class NetworkCheckoutRepository(private val checkoutApi: CheckoutApi) : CheckoutRepository {

    override fun getDeliveryMethods(storeId: String): Single<CheckoutMethods> {
        return checkoutApi.getDeliveryMethods(storeId).map { response ->
            response.toCheckoutMethods()
        }
    }
}