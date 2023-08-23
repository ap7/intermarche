package com.intermarche.moninter.data.network.cart

import com.google.gson.Gson
import com.intermarche.moninter.data.network.cart.newcart.SynchronizeCartRequestJson
import com.intermarche.moninter.data.network.checkout.toJson
import com.intermarche.moninter.data.network.executeNoBodyApiResponse
import com.intermarche.moninter.data.network.executeSafeApiCall
import com.intermarche.moninter.domain.ServiceNotFoundException
import com.intermarche.moninter.domain.cart.CartEvent
import com.intermarche.moninter.domain.cart.CartSnapshot
import com.intermarche.moninter.domain.cart.ServerCartsRepository
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.cart.UnknownCartIdException
import com.intermarche.moninter.domain.tools.analytics.partner.OriginType
import com.intermarche.moninter.domain.tools.analytics.partner.PartnerTrackingContextCollector
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val ERROR_CODE_UNKNOWN_CART_ID = "UNKNOWN_CART_ID"

class ServerCartsRepositoryImpl(
    private val cartApi: CartApi,
    private val gson: Gson,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val trackingContextCollector: PartnerTrackingContextCollector,
) : ServerCartsRepository {

    override suspend fun getCarts(
        storeId: String,
        rcId: String?,
        anonymousCartId: String?,
        cartSnapshot: CartSnapshot?,
    ): Result<SynchronizedItems.FilledSynchronizedItems> = withContext(backgroundDispatcher) {
        executeSafeApiCall {
            cartApi.synchronizeCarts(
                storeId = storeId,
                actions = emptyList(),
                synchronizeCartRequestJson = SynchronizeCartRequestJson(
                    events = emptyList(),
                    lastSynchronizedCart = cartSnapshot?.toJson(storeId, gson),
                ),
                rcId = rcId,
                anonymousCartId = anonymousCartId,
                isActiveAnonymousPersistence = if (rcId == null) true else null,
            )
        }.mapCatching {
            it.toSynchronizedItems()
        }.recoverCatching { throwable ->
            throw when {
                throwable is ServiceNotFoundException &&
                    throwable.errorCode == ERROR_CODE_UNKNOWN_CART_ID ->
                    UnknownCartIdException(throwable)

                else -> throwable
            }
        }
    }

    override suspend fun synchronizeCarts(
        storeId: String,
        rcId: String?,
        anonymousCartId: String?,
        valuationNeeded: Boolean,
        events: List<CartEvent>,
        cartSnapshot: CartSnapshot?,
    ): Result<SynchronizedItems.FilledSynchronizedItems> = withContext(backgroundDispatcher) {
        if (events.isNotEmpty()) {
            trackingContextCollector.generateTrackingData(originType = OriginType.AddToBasket)
        }
        executeSafeApiCall {
            val minimumEventDate = cartSnapshot?.lastSyncDate?.plusSeconds(1)
            cartApi.synchronizeCarts(
                storeId = storeId,
                actions = if (valuationNeeded) listOf("VALUATION", "ANIMATIONS") else emptyList(),
                synchronizeCartRequestJson = SynchronizeCartRequestJson(
                    events = events.map { it.toJson(minimumEventDate) },
                    lastSynchronizedCart = cartSnapshot?.toJson(storeId, gson),
                ),
                rcId = rcId,
                anonymousCartId = anonymousCartId,
                isActiveAnonymousPersistence = if (rcId == null) true else null,
            )
        }.mapCatching {
            if (events.isNotEmpty()) {
                trackingContextCollector.recycle()
            }
            it.toSynchronizedItems()
        }.recoverCatching { throwable ->
            throw when {
                throwable is ServiceNotFoundException && (
                    throwable.errorCode == ERROR_CODE_UNKNOWN_CART_ID || // Not in the Service v96
                        throwable.errorCode == "NOT_FOUND" // clean this when service updates.
                    ) ->
                    UnknownCartIdException(throwable)

                else -> throwable
            }
        }
    }

    override suspend fun merge(
        storeId: String,
        rcId: String,
        anonymousCartId: String,
        keepAuthenticatedCarts: Boolean,
    ): Result<SynchronizedItems.FilledSynchronizedItems> = withContext(backgroundDispatcher) {
        executeSafeApiCall {
            cartApi.merge(
                storeId = storeId,
                rcId = rcId,
                anonymousCartId = anonymousCartId,
                keepAuthenticatedCarts = keepAuthenticatedCarts,
            )
        }.mapCatching { it.toSynchronizedItems() }
    }

    override suspend fun deleteCarts(
        rcId: String,
        sellerId: String?,
    ): Result<Unit> = withContext(backgroundDispatcher) {
        executeNoBodyApiResponse {
            cartApi.deleteCarts(accountId = rcId, sellerId = sellerId)
        }
    }

    override suspend fun deleteAnonymousCarts(
        anonymousCartId: String,
        sellerId: String?,
    ): Result<Unit> = withContext(backgroundDispatcher) {
        executeNoBodyApiResponse {
            cartApi.deleteAnonymousCarts(
                anonymousCartId = anonymousCartId,
                sellerId = sellerId,
            )
        }
    }
}
