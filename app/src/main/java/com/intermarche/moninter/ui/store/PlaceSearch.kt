package com.intermarche.moninter.ui.store

import android.location.Address
import android.location.Geocoder
import android.util.Log
import com.google.android.gms.common.api.GoogleApiClient
import com.google.android.gms.location.places.AutocompleteFilter
import com.google.android.gms.location.places.AutocompletePrediction
import com.google.android.gms.location.places.AutocompletePredictionBuffer
import com.google.android.gms.location.places.GeoDataApi
import com.google.android.gms.location.places.Place
import com.google.android.gms.location.places.PlaceBuffer
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.LatLonBounds
import io.reactivex.Maybe
import io.reactivex.Observable
import io.reactivex.Single
import timber.log.Timber
import java.io.IOException
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.SphericalUtil
import com.google.android.gms.maps.model.LatLng


interface PlaceSearch {

    data class AutocompletePrediction(val placeId: String,
                                      val fullText: CharSequence,
                                      val primaryText: CharSequence,
                                      val secondaryText: CharSequence)

    data class Address(val name: String,
                       val latLon: LatLon)


    fun autocomplete(query: String, bounds: LatLonBounds, filter: AutocompleteFilter? = null): List<AutocompletePrediction>
    fun geocode(locationName: String, bounds: LatLonBounds): PlaceSearch.Address?
    fun getPlaceAddressById(id: String): PlaceSearch.Address
    fun getPlaceById(id: String): Place?
    fun getCityZipCodeByLatLng(latLong: LatLon): Pair<String, String>?
    fun getCityBounds(city: String): LatLonBounds?
    fun autocompleteSingle(query: String, bounds: LatLonBounds, filter: AutocompleteFilter? = null): Single<List<AutocompletePrediction>> {
        return Single.create { emitter ->
            try {
                emitter.onSuccess(autocomplete(query, bounds, filter))
            } catch (e: Throwable) {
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
                emitter.onSuccess(getPlaceAddressById(id))
            } catch (e: Exception) {
                emitter.onError(e)
            }
        }
    }

    fun getZipCodeAndCityFromLatlon(latLon: LatLon): Single<Pair<String, String>> {
        return Single.just(getCityZipCodeByLatLng(latLon))

    }

    fun getFullAddress(latLon: LatLon): Observable<android.location.Address?>
}

class GooglePlaceSearch(private val geoDataApi: GeoDataApi,
                        private val googleApiClient: GoogleApiClient,
                        private val geocoder: Geocoder) : PlaceSearch {

    override fun getFullAddress(latLon: LatLon): Observable<Address?> =
            Observable.fromCallable {
                geocoder.getFromLocation(latLon.latitude, latLon.longitude, 1).first()
            }

    override fun getPlaceById(id: String): Place? {
        return geoDataApi
                .getPlaceById(googleApiClient, id)
                .await()
                .use {
                    it[0]
                }

    }


    override fun geocode(locationName: String, bounds: LatLonBounds): PlaceSearch.Address? {
        return geocoder
                .getFromLocationName(locationName, 1, bounds.southWest.latitude, bounds.southWest.longitude,
                                     bounds.northEast.latitude, bounds.northEast.longitude)
                .firstOrNull()?.toAddress()

    }

    override fun autocomplete(query: String, bounds: LatLonBounds, filter: AutocompleteFilter?): List<PlaceSearch.AutocompletePrediction> {
        return geoDataApi
                .getAutocompletePredictions(googleApiClient, query, bounds.toLatLngBounds(), filter)
                .await()
                .use { buffer -> buffer.filter { it.placeId != null }.map { it.toAutoCompletePrediction() } }
    }

    override fun getPlaceAddressById(id: String): PlaceSearch.Address {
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

    fun toBounds(center: LatLng?, radiusInMeters: Double): LatLonBounds? {
        return if (center == null) {
            null
        } else {
            val distanceFromCenterToCorner = radiusInMeters * Math.sqrt(2.0)
            val southwestCorner = SphericalUtil.computeOffset(center, distanceFromCenterToCorner, 225.0)
            val northeastCorner = SphericalUtil.computeOffset(center, distanceFromCenterToCorner, 45.0)
            LatLngBounds(southwestCorner, northeastCorner).toLatLonBounds()
        }

    }

    override fun getCityBounds(city: String): LatLonBounds? {

        return geocoder.getFromLocationName(city, 1)
                .map {
                    Log.e("bounds", it.toString())
                    toBounds(
                            LatLng(it.latitude, it.longitude), radiusInMeters = 5000.0
                    )
                }.first()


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
}
