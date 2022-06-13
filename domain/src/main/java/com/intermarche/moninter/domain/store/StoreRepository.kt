package com.intermarche.moninter.domain.store

import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import com.intermarche.moninter.domain.store.delivery.NextTimeSlot
import io.reactivex.Single

interface StoreRepository {

    fun searchStores(query: Query): Single<List<Store>>
    fun getStoreDetails(id: String, forceLoad: Boolean = false): Single<Store>
    fun checkPassword(storeId: String, accessCode: String): Single<Boolean>
    suspend fun getNextTimeSlot(
        storeId: String,
        forceLoad: Boolean = false
    ): Result<List<NextTimeSlot>>

    fun storeTimeSlots(storeId: String): Single<DeliveryMethods>
    fun getStoresIdDelivered(city: String, zipCode: String): Single<List<String>>
    fun getStoresHistoryForUser(): Single<List<Store>>

    data class Query(
        val latLon: LatLon? = null,
        val minResult: Int? = null,
        val zone: LatLonBounds? = null,
        val radius: Int? = null
    )
}
