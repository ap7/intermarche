package com.intermarche.moninter.data.store

import com.intermarche.moninter.network.store.StoreApi
import io.reactivex.Single
import java.util.Random
import java.util.concurrent.ThreadLocalRandom

interface StoreRepository {
    fun searchStores(query: Query): Single<List<StoreLight>>
    data class Query(val latLon: LatLon, val minResult: Int, val zone: LatLonBounds)
}

class NetworkStoreRepository(private val storeApi: StoreApi) : StoreRepository {
    override fun searchStores(query: StoreRepository.Query): Single<List<StoreLight>> {
        return storeApi.search(query.latLon.latitude, query.latLon.longitude, query.minResult, query.zone.toString())
                .map { response -> response.results.map { it.toStoreLight() } }
    }
}

class MockStoreRepository(private val storeApi: StoreApi) : StoreRepository {
    override fun searchStores(query: StoreRepository.Query): Single<List<StoreLight>> {
        return Single.create { emitter ->
            try {
                emitter.onSuccess(getRandomStores(query))
            } catch (e: Exception) {
                emitter.onError(e)
            }

        }
    }

    private fun getRandomStores(query: StoreRepository.Query): MutableList<StoreLight> {
        try {
            Thread.sleep(2000)
        } catch (e: Exception) {
        }
        val random = Random()
        val storesNnb = random.nextInt(20 + 1 + 1) + 1
        val storesList = mutableListOf<StoreLight>()
        for (i in 1..storesNnb) {
            val minLon: Double
            val maxLon: Double
            val minLat: Double
            val maxLat: Double
            if (query.zone.southWest.longitude > query.zone.northEast.longitude) {
                minLon = query.zone.northEast.longitude
                maxLon = query.zone.southWest.longitude
            } else {
                minLon = query.zone.southWest.longitude
                maxLon = query.zone.northEast.longitude
            }
            if (query.zone.southWest.latitude > query.zone.northEast.latitude) {
                minLat = query.zone.northEast.latitude
                maxLat = query.zone.southWest.latitude
            } else {
                minLat = query.zone.southWest.latitude
                maxLat = query.zone.northEast.latitude
            }
            val coordOffsetLong = ThreadLocalRandom.current().nextDouble(minLon, maxLon)
            val coordOffsetLat = ThreadLocalRandom.current().nextDouble(minLat, maxLat)
            storesList.add(StoreLight("$i", "tradeName$i", "tradeNameLabel$i", "", "", 2,
                                      Store.Address("", "", LatLon(coordOffsetLat, coordOffsetLong), "", "", ""),
                                      listOf<Store.Service>(), Store.ECommerceServices(false, false, false, false), listOf<Store.OpeningHour>()))
        }
        return storesList
    }
}
