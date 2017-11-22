package com.intermarche.moninter.domain.store

import io.reactivex.Single

interface StoreRepository {
    fun searchStores(query: Query): Single<List<Store>>
    data class Query(val latLon: LatLon, val minResult: Int, val zone: LatLonBounds)
    fun storeDetails(id: String): Single<Store>
}
