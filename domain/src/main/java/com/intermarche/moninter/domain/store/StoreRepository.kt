package com.intermarche.moninter.domain.store

import com.intermarche.moninter.domain.store.delivery.NextTimeSlot
import io.reactivex.Single

interface StoreRepository {
    fun searchStores(query: Query): Single<List<Store>>
    data class Query(val latLon: LatLon, val minResult: Int, val zone: LatLonBounds)
    fun getStoreDetails(id: String): Single<Store>
    fun checkPassword(storeId: String, accessCode: String): Single<Boolean>
    fun getNextTimeSlot(storeId: String): Single<NextTimeSlot>
}
