package com.intermarche.moninter.data.network.checkout

import com.google.gson.Gson
import com.intermarche.moninter.data.network.cart.SynchronizeCartResponseJson.ShoppingCartJson
import com.intermarche.moninter.data.network.cart.toDomain
import com.intermarche.moninter.data.network.cart.toSynchronizedItems
import com.intermarche.moninter.data.network.checkout.deliveries.CartDeliveryResponseJson
import com.intermarche.moninter.data.network.checkout.deliveries.toDomain
import com.intermarche.moninter.data.network.executeSafeApiCall
import com.intermarche.moninter.domain.CommonConflictFoundException
import com.intermarche.moninter.domain.cart.CartSnapshot
import com.intermarche.moninter.domain.cart.getMkpDeliveries
import com.intermarche.moninter.domain.cart.getTimeSlots
import com.intermarche.moninter.domain.checkout.DeliveriesRepository
import com.intermarche.moninter.domain.checkout.deliveries.Deliveries
import com.intermarche.moninter.domain.checkout.deliveries.DeliveriesConflictFoundException
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DeliveriesRepositoryImpl(
    private val checkoutTunnelApi: CheckoutTunnelApi,
    private val gson: Gson,
) : DeliveriesRepository {

    override suspend fun getDeliveries(
        customerId: String,
        storeId: String,
        cartSnapshot: CartSnapshot,
    ): Result<Deliveries> = withContext(Dispatchers.IO) {
        if (FeatureFlippingConfig.isNewTimeslotsEnabled()) {
            newGetDeliveries(customerId, storeId, cartSnapshot)
        } else {
            oldGetDeliveries(customerId, storeId, cartSnapshot)
        }
    }

    private suspend fun newGetDeliveries(
        customerId: String,
        storeId: String,
        cartSnapshot: CartSnapshot,
    ): Result<Deliveries> {
        return executeSafeApiCall {
            checkoutTunnelApi.getDeliveries(
                customerId = customerId,
                request = cartSnapshot.toJson(storeId, gson),
            )
        }.mapCatching { it.toDomain() }
            .recoverCatching { throwable ->
                if (throwable is CommonConflictFoundException) {
                    val deliveries = gson.fromJson(
                        throwable.errorBody,
                        CartDeliveryResponseJson::class.java,
                    ).toDomain()
                    throw DeliveriesConflictFoundException(
                        deliveries = deliveries,
                        errorBody = throwable.errorBody,
                        throwable = throwable.cause ?: throwable,
                        message = throwable.message ?: "",
                    )
                } else {
                    throw throwable
                }
            }
    }

    @Deprecated("To clean when FF new_timeslots will be ON")
    private suspend fun oldGetDeliveries(
        customerId: String,
        storeId: String,
        cartSnapshot: CartSnapshot,
    ): Result<Deliveries> {
        return executeSafeApiCall {
            checkoutTunnelApi.getDeliveriesLegacy(
                customerId = customerId,
                request = cartSnapshot.toJson(storeId, gson),
            )
        }.mapCatching { it.toDeliveries() }
            .recoverCatching { throwable ->
                throw if (throwable is CommonConflictFoundException) {
                    DeliveriesConflictFoundException(
                        deliveries = gson.fromJson(
                            throwable.errorBody,
                            ShoppingCartJson::class.java,
                        ).toDeliveries(),
                        errorBody = throwable.errorBody,
                        throwable = throwable.cause ?: throwable,
                        message = throwable.message ?: "",
                    )
                } else {
                    throwable
                }
            }
    }

    private fun ShoppingCartJson.toDeliveries(): Deliveries {
        return with(toSynchronizedItems()) {
            Deliveries(
                amount = amount,
                itemsCount = carts?.sumOf { it.numberItems } ?: 0,
                valuations = valorization?.toDomain(),
                itmDeliveryMethods = getTimeSlots(),
                mkpDeliveries = getMkpDeliveries(),
                defaultPaymentTypes = defaultPayments,
                conflict = conflict,
                synchronizeDateTime = lastSynchronizedDateTime,
            )
        }
    }
}
