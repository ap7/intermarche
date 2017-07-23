package com.intermarche.moninter.data.store

import android.content.Context
import com.google.gson.Gson
import com.intermarche.moninter.R
import com.intermarche.moninter.data.store.Store.Address
import com.intermarche.moninter.data.store.Store.OpeningHour
import com.intermarche.moninter.network.store.StoreApi
import io.reactivex.Single
import java.io.InputStreamReader
import java.util.Random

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
                            modelId = "",
                            modelLabel = "",
                            tradeNameLabel = it.nos,
                            tel = it.tel,
                            tradeNameId = "",
                            eCommerceServices = Store.ECommerceServices(drive = isDriveAvailable,
                                                                        delivery = random.nextBoolean(),
                                                                        drive24 = random.nextBoolean(),
                                                                        pickup = !isDriveAvailable),
                            openingHours = listOf(OpeningHour("Lundi", "09:00", "20:00"),
                                                  OpeningHour("Mardi", "09:00", "20:00"),
                                                  OpeningHour("Mercredi", "09:00", "20:00"),
                                                  OpeningHour("Jeudi", "09:00", "20:00"),
                                                  OpeningHour("Vendredi", "09:00", "20:00"),
                                                  OpeningHour("Samedi", "09:00", "20:00"),
                                                  OpeningHour("Dimanche", "09:00", "20:00")                                               ),
                            services = listOf()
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
