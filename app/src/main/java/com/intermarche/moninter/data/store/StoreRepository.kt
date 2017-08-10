package com.intermarche.moninter.data.store

import android.content.Context
import com.google.gson.Gson
import com.intermarche.moninter.R
import com.intermarche.moninter.data.store.Store.Address
import com.intermarche.moninter.data.store.Store.Service
import com.intermarche.moninter.network.store.StoreApi
import com.intermarche.moninter.ui.store.StoreLayoutManager.Services
import io.reactivex.Single
import java.io.InputStreamReader
import java.util.Random

interface
StoreRepository {
    fun searchStores(query: Query): Single<List<StoreLight>>
    data class Query(val latLon: LatLon, val minResult: Int, val zone: LatLonBounds)
}

class NetworkStoreRepository(private val storeApi: StoreApi) : StoreRepository {
    override fun searchStores(query: StoreRepository.Query): Single<List<StoreLight>> {
        return storeApi.search(query.zone.northEast.latitude,
                               query.zone.southWest.longitude,
                               query.zone.southWest.latitude,
                               query.zone.northEast.longitude,
                               query.minResult,
                               query.latLon.latitude,
                               query.latLon.longitude).map { response ->
            response.results.map { it.toStoreLight() }
        }
    }
}

class MockStoreRepository(context: Context) : StoreRepository {

    private val random = Random()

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
                    val isDriveAvailable = random.nextBoolean()
                    StoreLight(
                            pos = "${it.id}",
                            address = Address(address = it.adr,
                                              latLon = LatLon(it.lat, it.lon),
                                              postCode = it.cp,
                                              townLabel = it.com),
                            modelLabel = "",
                            tradeNameLabel = it.nos,
                            contact = null,
                            distance = null,
                            eCommerceServices = Store.ECommerceServices(drive = isDriveAvailable,
                                                                        delivery = random.nextBoolean(),
                                                                        drive24 = random.nextBoolean(),
                                                                        pickup = !isDriveAvailable),
                            openingDays = linkedMapOf(),
                            services = mutableListOf<Service>().apply {
                                if (random.nextBoolean()) add(Service(Services.FUEL.value, Services.FUEL.label))
                                if (random.nextBoolean()) add(Service(Services.BAKERY.value, Services.BAKERY.label))
                                if (random.nextBoolean()) add(Service(Services.RESTAURANT.value, Services.RESTAURANT.label))
                            },
                            openTill = null

                    )
                }
    }

    data class StoreJson(val adr: String,
                         val com: String,
                         val cp: String,
                         val lat: Double,
                         val lon: Double,
                         val nom: String,
                         val nos: String,
                         val tel: String,
                         val id: Int,
                         val dri: Int,
                         val liv: Int)
}
