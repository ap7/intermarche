package com.intermarche.moninter.data.network.checkout

import com.google.gson.Gson
import com.intermarche.moninter.data.network.cart.toSynchronizedItems
import com.intermarche.moninter.data.network.executeSafeApiCall
import com.intermarche.moninter.domain.cart.CartSnapshot
import com.intermarche.moninter.domain.cart.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.domain.checkout.DeliveriesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DeliveriesRepositoryImpl(
    private val checkoutTunnelApi: CheckoutTunnelApi,
    private val gson: Gson
) : DeliveriesRepository {

    override suspend fun getDeliveries(
        customerId: String,
        storeId: String,
        cartSnapshot: CartSnapshot
    ): Result<FilledSynchronizedItems> = withContext(Dispatchers.IO) {
        executeSafeApiCall {
            checkoutTunnelApi.getDeliveries(
                customerId = customerId,
                request = cartSnapshot.toJson(storeId, gson)
            )
        }.mapCatching { it.toSynchronizedItems() }
    }
}
