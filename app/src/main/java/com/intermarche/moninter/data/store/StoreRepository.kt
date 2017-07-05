package com.intermarche.moninter.data.store

import android.content.Context
import android.location.Location
import com.google.gson.Gson
import com.intermarche.moninter.R
import com.intermarche.moninter.data.store.Store.Address
import com.intermarche.moninter.network.store.StoreApi
import io.reactivex.Single
import java.io.InputStreamReader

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

class MockStoreRepository(context: Context) : StoreRepository {

    private val stores = context.resources.openRawResource(R.raw.pdv).use {
        Gson().fromJson(InputStreamReader(it), Array<StoreJson>::class.java)
    }

    override fun searchStores(query: StoreRepository.Query): Single<List<StoreLight>> {
        return Single.create { emitter ->
            try {
                emitter.onSuccess(getStores(query))
            } catch (e: Exception) {
                emitter.onError(e)
            }

        }
    }

    private fun getStores(query: StoreRepository.Query): List<StoreLight> {
        return stores
                .filter { query.zone.contains(LatLon(it.lat, it.lon)) }
                .map {
                    StoreLight(
                            pos = "${it.id}",
                            address = Address(address = it.adr,
                                              latLon = LatLon(it.lat, it.lon),
                                              postCode = it.cp,
                                              townLabel = it.com),
                            modelId = "",
                            modelLabel = "",
                            tradeNameLabel = "Intermarché ${it.nos}",
                            tradeNameId = "",
                            distance = FloatArray(3).apply {
                                Location.distanceBetween(it.lat, it.lon, query.latLon.latitude, query.latLon.longitude, this)
                            }[0].toInt(),
                            eCommerceServices = Store.ECommerceServices(drive = it.dri == 1,
                                                                        delivery = it.liv == 1,
                                                                        drive24 = false,
                                                                        pickup = false),
                            openingHours = listOf(),
                            services = listOf()
                    )
                }
                .sortedBy { it.distance }
    }

    data class StoreJson(val adr: String,
                         val com: String,
                         val cp: String,
                         val lat: Double,
                         val lon: Double,
                         val nom: String,
                         val nos: String,
                         val id: Int,
                         val dri: Int,
                         val liv: Int)
}
