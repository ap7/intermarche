package com.intermarche.moninter.data.network.checkout

import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.checkout.OrderData
import com.intermarche.moninter.domain.checkout.OrderValidationRepository
import io.reactivex.Single

class OrderValidationRepositoryImpl(
    private val checkoutTunnelApi: CheckoutTunnelApi,
    private val countries: List<Account.Country>
) : OrderValidationRepository {

    override fun validateOrder(token: String, rcId: String, isRetry: Boolean): Single<OrderData> {
        return checkoutTunnelApi.validateOrder(rcId, OrderValidationRequestBody(token), isRetry)
            .map { it.toOrderRecap(countries) }
    }
}
