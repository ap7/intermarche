package com.intermarche.moninter.ui.store

import android.location.Address
import android.location.Geocoder
import com.google.android.gms.common.api.GoogleApiClient
import com.google.android.gms.location.places.AutocompletePrediction
import com.google.android.gms.location.places.AutocompletePredictionBuffer
import com.google.android.gms.location.places.GeoDataApi
import com.intermarche.moninter.data.store.LatLon
import com.intermarche.moninter.data.store.LatLonBounds
import io.reactivex.Maybe
import io.reactivex.Single
import java.lang.StringBuilder

interface PlaceSearch {
    data class GeocodeQuery(val locationName: String, val maxResults: Int, val latLonBounds: LatLonBounds)

    data class AutocompletePrediction(val placeId: String,
                                      val fullText: CharSequence,
                                      val primaryText: CharSequence,
                                      val secondaryText: CharSequence)

    data class Address(val featureName: String,
//                       val addressLines: List<String>,
                       val latLon: LatLon)


    fun autocomplete(query: String, bounds: LatLonBounds): List<AutocompletePrediction>
    fun obtainGeocodeFromAddress(address: String, maxResults: Int, bounds: LatLonBounds): List<Address>

    fun autocompleteSingle(query: String, bounds: LatLonBounds): Single<List<AutocompletePrediction>> {
        return Single.create { emitter ->
            try {
                emitter.onSuccess(autocomplete(query, bounds))
            } catch (e: Exception) {
                emitter.onError(e)
            }
        }
    }

    fun obtainGeocodeFromAddressSingle(query: GeocodeQuery): Maybe<Address> {
        return Maybe.create { emitter ->
            try {
                val addresses = obtainGeocodeFromAddress(query.locationName, query.maxResults, query.latLonBounds)
                if(addresses.isEmpty()) emitter.onComplete()
                else emitter.onSuccess(addresses.first())
            } catch (e: Exception) {
                emitter.onError(e)
            }
        }
    }
}

class GooglePlaceSearch(private val geoDataApi: GeoDataApi,
                        private val googleApiClient: GoogleApiClient,
                        private val geocoder: Geocoder) : PlaceSearch {


    override fun obtainGeocodeFromAddress(address: String, maxResults: Int, bounds: LatLonBounds): List<PlaceSearch.Address> {
        return geocoder
                .getFromLocationName(address, maxResults, bounds.southWest.latitude, bounds.southWest.longitude,
                                     bounds.northEast.latitude, bounds.northEast.longitude)
                .map { it.toAddress()}

    }

    override fun autocomplete(query: String, bounds: LatLonBounds): List<PlaceSearch.AutocompletePrediction> {
        return geoDataApi
                .getAutocompletePredictions(googleApiClient, query, bounds.toLatLngBounds(), null)
                .await()
                .use { buffer -> buffer.filter { it.placeId != null }.map { it.toAutoCompletePrediction() } }
    }

}

private fun <R> AutocompletePredictionBuffer.use(block: (AutocompletePredictionBuffer) -> R): R {
    return let { block(it).apply { release() } }
}

private fun AutocompletePrediction.toAutoCompletePrediction() = PlaceSearch.AutocompletePrediction(placeId!!,
                                                                                                   getFullText(null),
                                                                                                   getPrimaryText(null),
                                                                                                   getSecondaryText(null))

private fun Address.toAddress(): PlaceSearch.Address {
    val address = (0..maxAddressLineIndex).fold(arrayListOf<String>()){ sb, index ->
        sb.apply { getAddressLine(index)?.let { if(it.isNotEmpty()) add(it)} }
    }.joinToString(", ")
    return PlaceSearch.Address(address, LatLon(latitude, longitude))
}
