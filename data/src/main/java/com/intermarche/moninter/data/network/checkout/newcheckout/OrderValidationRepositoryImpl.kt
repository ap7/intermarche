package com.intermarche.moninter.data.network.checkout.newcheckout

import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.checkout.newcheckout.OrderData
import com.intermarche.moninter.domain.checkout.newcheckout.OrderValidationRepository
import io.reactivex.Single

class OrderValidationRepositoryImpl(
        private val checkoutTunnelApi: CheckoutTunnelApi,
        private val countries: List<Account.Country>) : OrderValidationRepository {

    override fun validateOrder(token: String, rcId: String): Single<OrderData> {
        return checkoutTunnelApi.validateOrder(rcId, OrderValidationRequestBody(token))
                .map { it.toOrderRecap(countries) }
    }
}
