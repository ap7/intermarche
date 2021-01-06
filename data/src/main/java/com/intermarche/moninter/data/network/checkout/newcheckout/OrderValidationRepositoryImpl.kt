package com.intermarche.moninter.data.network.checkout.newcheckout

import com.intermarche.moninter.domain.checkout.newcheckout.OrderValidationRepository
import com.intermarche.moninter.domain.checkout.newcheckout.OrderValidationResponse
import io.reactivex.Single

class OrderValidationRepositoryImpl(private val checkoutTunnelApi: CheckoutTunnelApi) : OrderValidationRepository {

    override fun validateOrder(token: String, rcId: String): Single<OrderValidationResponse> {
        return checkoutTunnelApi.validateOrder(rcId, OrderValidationRequestBody(token))
    }

}