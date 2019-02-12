package com.intermarche.moninter.ui.store

import android.location.Address
import android.location.Geocoder
import com.google.android.gms.common.api.GoogleApiClient
import com.google.android.gms.location.places.AutocompletePrediction
import com.google.android.gms.location.places.AutocompletePredictionBuffer
import com.google.android.gms.location.places.GeoDataApi
import com.google.android.gms.location.places.PlaceBuffer
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.LatLonBounds
import io.reactivex.Maybe
import io.reactivex.Single
import timber.log.Timber
import java.io.IOException

interface PlaceSearch {

    data class AutocompletePrediction(val placeId: String,
                                      val fullText: CharSequence,
                                      val primaryText: CharSequence,
                                      val secondaryText: CharSequence)

    data class Address(val name: String,
                       val latLon: LatLon)


    fun autocomplete(query: String, bounds: LatLonBounds): List<AutocompletePrediction>
    fun geocode(locationName: String, bounds: LatLonBounds): PlaceSearch.Address?
    fun getPlaceById(id: String): PlaceSearch.Address
    fun getCityZipCodeByLatLng(latLong: LatLon): Pair<String, String>?

    fun autocompleteSingle(query: String, bounds: LatLonBounds): Single<List<AutocompletePrediction>> {
        return Single.create { emitter ->
            try {
                emitter.onSuccess(autocomplete(query, bounds))
            } catch (e: Exception) {
                emitter.onError(e)
            }
        }
    }

    fun geocodeSingle(locationName: String, bounds: LatLonBounds): Maybe<Address> {
        return Maybe.create { emitter ->
            try {
                geocode(locationName, bounds)?.let { emitter.onSuccess(it) } ?: emitter.onComplete()
            } catch (e: Exception) {
                emitter.onError(e)
            }
        }
    }

    fun getPlaceByIdSingle(id: String): Single<Address> {
        return Single.create { emitter ->
            try {
                emitter.onSuccess(getPlaceById(id))
            } catch (e: Exception) {
                emitter.onError(e)
            }
        }
    }

    fun getZipCodeAndCityFromLatlon(latLon: LatLon): Single<Pair<String, String>> {
        return Single.just(getCityZipCodeByLatLng(latLon))

    }
}

class GooglePlaceSearch(private val geoDataApi: GeoDataApi,
                        private val googleApiClient: GoogleApiClient,
                        private val geocoder: Geocoder) : PlaceSearch {


    override fun geocode(locationName: String, bounds: LatLonBounds): PlaceSearch.Address? {
        return geocoder
                .getFromLocationName(locationName, 1, bounds.southWest.latitude, bounds.southWest.longitude,
                                     bounds.northEast.latitude, bounds.northEast.longitude)
                .firstOrNull()?.toAddress()

    }

    override fun autocomplete(query: String, bounds: LatLonBounds): List<PlaceSearch.AutocompletePrediction> {
        return geoDataApi
                .getAutocompletePredictions(googleApiClient, query, bounds.toLatLngBounds(), null)
                .await()
                .use { buffer -> buffer.filter { it.placeId != null }.map { it.toAutoCompletePrediction() } }
    }

    override fun getPlaceById(id: String): PlaceSearch.Address {
        return geoDataApi
                .getPlaceById(googleApiClient, id)
                .await()
                .use { buffer ->
                    buffer[0].let {
                        PlaceSearch.Address("${it.name}, ${it.address}", it.latLng.toLatLon())
                    }
                }
    }

    override fun getCityZipCodeByLatLng(latLong: LatLon): Pair<String, String> {
        return try {
            val address = geocoder.getFromLocation(latLong.latitude, latLong.longitude, 1).firstOrNull()
            if (address != null) {
                address.locality.orEmpty() to address.postalCode.orEmpty()
            } else {
                "" to ""
            }
        } catch (e: IOException) {
            Timber.e(e)
            "" to ""
        }
    }
}


private fun <R> AutocompletePredictionBuffer.use(block: (AutocompletePredictionBuffer) -> R): R {
    return let { block(it).apply { release() } }
}

private fun AutocompletePrediction.toAutoCompletePrediction() = PlaceSearch.AutocompletePrediction(placeId!!,
                                                                                                   getFullText(null),
                                                                                                   getPrimaryText(null),
                                                                                                   getSecondaryText(null))

private fun <R> PlaceBuffer.use(block: (PlaceBuffer) -> R): R {
    return let { block(it).apply { release() } }
}

private fun Address.toAddress(): PlaceSearch.Address {
    val address = (0..maxAddressLineIndex).fold(arrayListOf<String>()) { sb, index ->
        sb.apply { getAddressLine(index)?.let { if (it.isNotEmpty()) add(it) } }
    }.joinToString(", ")
    return PlaceSearch.Address(address, LatLon(latitude, longitude))
}
