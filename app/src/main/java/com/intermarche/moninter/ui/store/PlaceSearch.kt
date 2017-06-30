package com.intermarche.moninter.ui.store

import android.net.Uri
import com.google.android.gms.common.api.GoogleApiClient
import com.google.android.gms.location.places.AutocompletePrediction
import com.google.android.gms.location.places.AutocompletePredictionBuffer
import com.google.android.gms.location.places.GeoDataApi
import com.google.android.gms.location.places.Place
import com.google.android.gms.location.places.PlaceBuffer
import com.intermarche.moninter.data.store.LatLon
import com.intermarche.moninter.data.store.LatLonBounds
import io.reactivex.Single
import java.util.Locale

interface PlaceSearch {
    data class AutocompletePrediction(val placeId: String,
                                      val fullText: CharSequence,
                                      val primaryText: CharSequence,
                                      val secondaryText: CharSequence)

    data class Place(val id: String,
                     val address: CharSequence,
                     val locale: Locale?,
                     val name: CharSequence?,
                     val latLon: LatLon,
                     val websiteUri: Uri?,
                     val phoneNumber: CharSequence?,
                     val rating: Float?,
                     val priceLevel: Int?,
                     val attributions: CharSequence?)


    fun autocomplete(query: String, bounds: LatLonBounds): List<AutocompletePrediction>
    fun obtainGeocode(placeId: String): PlaceSearch.Place

    fun autocompleteSingle(query: String, bounds: LatLonBounds): Single<List<AutocompletePrediction>> {
        return Single.create { emitter ->
            try {
                emitter.onSuccess(autocomplete(query, bounds))
            } catch (e: Exception) {
                emitter.onError(e)
            }
        }
    }

    fun obtainGeocodeSingle(placeId: String): Single<Place> {
        return Single.create { emitter ->
            try {
                emitter.onSuccess(obtainGeocode(placeId))
            } catch (e: Exception) {
                emitter.onError(e)
            }
        }
    }
}

class GooglePlaceSearch(private val geoDataApi: GeoDataApi,
                        private val googleApiClient: GoogleApiClient) : PlaceSearch {

    override fun autocomplete(query: String, bounds: LatLonBounds): List<PlaceSearch.AutocompletePrediction> {
        return geoDataApi
                .getAutocompletePredictions(googleApiClient, query, bounds.toLatLngBounds(), null)
                .await()
                .use { buffer -> buffer.filter { it.placeId != null }.map { it.toAutoCompletePrediction() } }
    }

    override fun obtainGeocode(placeId: String): PlaceSearch.Place {
        return geoDataApi
                .getPlaceById(googleApiClient, placeId)
                .await()
                .use { buffer -> buffer.first().toPlace() }
    }
}

private fun <R> AutocompletePredictionBuffer.use(block: (AutocompletePredictionBuffer) -> R): R {
    return let { block(it).apply { release() } }
}

private fun <R> PlaceBuffer.use(block: (PlaceBuffer) -> R): R {
    return let { block(it).apply { release() } }
}


private fun AutocompletePrediction.toAutoCompletePrediction() = PlaceSearch.AutocompletePrediction(placeId!!,
                                                                                                   getFullText(null),
                                                                                                   getPrimaryText(null),
                                                                                                   getSecondaryText(null))

private fun Place.toPlace() = PlaceSearch.Place(id,
                                                address,
                                                locale,
                                                name,
                                                latLng.toLatLon(),
                                                websiteUri,
                                                phoneNumber,
                                                rating,
                                                priceLevel,
                                                attributions)
