package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.cart.CartSnapshot
import com.intermarche.moninter.domain.cart.SynchronizedItems.FilledSynchronizedItems

interface DeliveriesRepository {
    suspend fun getDeliveries(
        customerId: String,
        storeId: String,
        cartSnapshot: CartSnapshot
    ): Result<FilledSynchronizedItems>
}
