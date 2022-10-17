package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.cart.CartSnapshot

interface DeliveriesRepository {
    suspend fun getDeliveries(
        customerId: String,
        storeId: String,
        cartSnapshot: CartSnapshot
    ): Result<GetDeliveriesUseCase.Deliveries>
}
