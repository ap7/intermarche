package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.domain.ServiceNotFoundException

interface ServerCartsRepository {
    suspend fun getCarts(
        storeId: String,
        rcId: String?,
        anonymousCartId: String?,
        cartSnapshot: CartSnapshot?,
    ): Result<SynchronizedItems.FilledSynchronizedItems>

    suspend fun synchronizeCarts(
        storeId: String,
        rcId: String?,
        anonymousCartId: String?,
        valuationNeeded: Boolean,
        events: List<CartEvent>,
        cartSnapshot: CartSnapshot?,
    ): Result<SynchronizedItems.FilledSynchronizedItems>

    suspend fun merge(
        storeId: String,
        rcId: String,
        anonymousCartId: String,
        keepAuthenticatedCarts: Boolean,
    ): Result<SynchronizedItems.FilledSynchronizedItems>

    suspend fun deleteCarts(
        rcId: String,
        sellerId: String? = null,
    ): Result<Unit>

    suspend fun deleteAnonymousCarts(
        anonymousCartId: String,
        sellerId: String? = null,
    ): Result<Unit>
}

class UnknownCartIdException(throwable: ServiceNotFoundException) : ServiceNotFoundException(
    errorCode = throwable.errorCode,
    errorBody = throwable.errorBody,
    throwable = throwable.cause ?: throwable,
    message = throwable.message ?: "",
)
