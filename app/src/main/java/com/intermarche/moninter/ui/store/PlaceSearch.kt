package com.intermarche.moninter.ui.store

import com.google.android.gms.common.api.GoogleApiClient
import com.google.android.gms.location.places.AutocompletePrediction
import com.google.android.gms.location.places.AutocompletePredictionBuffer
import com.google.android.gms.location.places.GeoDataApi
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import io.reactivex.Single

interface PlaceSearch {
    data class AutocompletePrediction(val placeId: String,
                                      val fullText: CharSequence,
                                      val primaryText: CharSequence,
                                      val secondaryText: CharSequence)

    fun autocomplete(query: String, position: LatLon): List<AutocompletePrediction>

    fun autocompleteSingle(query: String, position: LatLon): Single<List<AutocompletePrediction>> {
        return Single.create { emitter ->
            try {
                emitter.onSuccess(autocomplete(query, position))
            } catch (e: Exception) {
                emitter.onError(e)
            }
        }
    }
}

class GooglePlaceSearch(private val geoDataApi: GeoDataApi,
                        private val googleApiClient: GoogleApiClient) : PlaceSearch {

    override fun autocomplete(query: String, position: LatLon): List<PlaceSearch.AutocompletePrediction> {
        return geoDataApi
                .getAutocompletePredictions(googleApiClient,
                                            query,
                                            LatLonBounds.create(position, radiusInMeter = 100).toLatLngBounds(),
                                            null)
                .await()
                .use { buffer -> buffer.filter { it.placeId != null }.map { it.toAutoCompletePrediction() } }
    }
}

private fun <R> AutocompletePredictionBuffer.use(block: (AutocompletePredictionBuffer) -> R): R {
    return let { block(it).apply { release() } }
}

private fun LatLon.toLatLng() = LatLng(latitude, longitude)
private fun LatLonBounds.toLatLngBounds() = LatLngBounds(southWest.toLatLng(), northEast.toLatLng())
private fun AutocompletePrediction.toAutoCompletePrediction() = PlaceSearch.AutocompletePrediction(placeId!!,
                                                                                                   getFullText(null),
                                                                                                   getPrimaryText(null),
                                                                                                   getSecondaryText(null))