package com.intermarche.moninter.data.store

import android.content.Context
import com.google.gson.Gson
import com.intermarche.moninter.R
import com.intermarche.moninter.data.store.Store.Address
import com.intermarche.moninter.data.store.Store.OpeningDay
import com.intermarche.moninter.data.store.Store.Service
import com.intermarche.moninter.data.store.Store.TimeSlot
import com.intermarche.moninter.network.store.StoreApi
import com.intermarche.moninter.ui.store.StoreLayoutManager.Services
import io.reactivex.Single
import java.io.InputStreamReader
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.Random

interface
StoreRepository {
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
                            openingDays = listOf(OpeningDay("Lundi", listOf(TimeSlot("09:00", "13:00"), TimeSlot("14:00", "20:00"))),
                                                 OpeningDay("Mardi", listOf(TimeSlot("09:00", "13:00"), TimeSlot("14:00", "20:00"))),
                                                 OpeningDay("Mercredi", listOf(TimeSlot("09:00", "13:00"), TimeSlot("14:00", "20:00"))),
                                                 OpeningDay("Jeudi", listOf(TimeSlot("09:00", "13:00"), TimeSlot("14:00", "20:00"))),
                                                 OpeningDay("Vendredi", listOf(TimeSlot("09:00", "13:00"), TimeSlot("14:00", "20:00"))),
                                                 OpeningDay("Samedi", listOf(TimeSlot("09:00", "13:00"), TimeSlot("14:00", "20:00"))),
                                                 OpeningDay("Dimanche", listOf(TimeSlot("09:00", "13:00"), TimeSlot("14:00", "20:00")))),
                            services = mutableListOf<Service>().apply {
                                if (random.nextBoolean()) add(Service(Services.FUEL.value, Services.FUEL.label))
                                if (random.nextBoolean()) add(Service(Services.BAKERY.value, Services.BAKERY.label))
                                if (random.nextBoolean()) add(Service(Services.RESTAURANT.value, Services.RESTAURANT.label))
                            },
                            openTill = findOpenTill("20:00")

                    )
                }
    }

    private fun findOpenTill(time: String): String {
        val formatter = SimpleDateFormat("HH:mm", Locale.FRENCH)
        val closingTime = Calendar.getInstance().apply { setTime(formatter.parse(time)) }
        var now: Long = 0
        val cal = Calendar.getInstance().apply {
            now = timeInMillis
            set(Calendar.HOUR_OF_DAY, closingTime.get(Calendar.HOUR_OF_DAY))
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (cal.timeInMillis > now)
            return "Ouvert jusqu'à $time"
        else return "Fermé"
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
