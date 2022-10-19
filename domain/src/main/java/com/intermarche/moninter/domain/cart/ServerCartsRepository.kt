package com.intermarche.moninter.domain.cart

interface ServerCartsRepository {
    suspend fun getCarts(
        storeId: String,
        rcId: String?,
        anonymousCartId: String?
    ): Result<SynchronizedItems.FilledSynchronizedItems>

    suspend fun synchronizeCarts(
        storeId: String,
        rcId: String?,
        anonymousCartId: String?,
        valuationNeeded: Boolean,
        events: List<CartEvent>,
        cartSnapshot: CartSnapshot?
    ): Result<SynchronizedItems.FilledSynchronizedItems>

    suspend fun merge(
        storeId: String,
        rcId: String,
        anonymousCartId: String,
        keepAuthenticatedCarts: Boolean
    ): Result<SynchronizedItems.FilledSynchronizedItems>

    suspend fun deleteCarts(
        rcId: String,
        sellerId: String? = null
    ): Result<Unit>

    suspend fun deleteAnonymousCarts(
        anonymousCartId: String,
        sellerId: String? = null
    ): Result<Unit>
}
