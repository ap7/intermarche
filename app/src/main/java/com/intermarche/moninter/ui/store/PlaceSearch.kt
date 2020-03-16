package com.intermarche.moninter.ui.store

import android.location.Address
import android.location.Geocoder
import android.util.Log
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.tasks.Task
import com.google.android.libraries.places.api.model.AutocompleteSessionToken
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.api.model.RectangularBounds
import com.google.android.libraries.places.api.model.TypeFilter.ADDRESS
import com.google.android.libraries.places.api.net.FetchPlaceRequest
import com.google.android.libraries.places.api.net.FetchPlaceResponse
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsRequest
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsResponse
import com.google.android.libraries.places.api.net.PlacesClient
import com.google.maps.android.SphericalUtil
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.LatLonBounds
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import io.reactivex.Maybe
import io.reactivex.Observable
import io.reactivex.Single
import timber.log.Timber
import java.io.IOException
import java.util.Arrays


interface PlaceSearch {

    data class AutocompletePrediction(val placeId: String,
                                      val fullText: CharSequence,
                                      val primaryText: CharSequence,
                                      val secondaryText: CharSequence)

    data class Address(val name: String,
                       val latLon: LatLon?)


    fun autocomplete(query: String, bounds: LatLonBounds, country: String? = "FR", withAddressFilter: Boolean = true): Task<FindAutocompletePredictionsResponse>
    fun geocode(locationName: String, bounds: LatLonBounds): PlaceSearch.Address?
    fun getPlaceAddressById(id: String): Task<FetchPlaceResponse>
    fun getCityZipCodeByLatLng(latLong: LatLon): Pair<String, String>?
    fun getCityBounds(city: String): LatLonBounds?
    fun autocompleteSingle(query: String, bounds: LatLonBounds, country: String? = "FR", withAddressFilter: Boolean = true): Observable<List<PlaceSearch.AutocompletePrediction>> {
        return Observable.create { emitter ->
            try {
                autocomplete(query, bounds, country, withAddressFilter).addOnSuccessListener {
                    emitter.onNext(it.autocompletePredictions.map { it.toAutoCompletePrediction() })
                }.addOnFailureListener {
                    emitter.onNext(emptyList())
                    Timber.e(it)
                    CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.autocomplete()")
                }
            } catch (e: Exception) {
                emitter.onError(e)
            }
        }
    }

    fun com.google.android.libraries.places.api.model.AutocompletePrediction.toAutoCompletePrediction() = PlaceSearch.AutocompletePrediction(placeId,
                                                                                                                                             getFullText(null),
                                                                                                                                             getPrimaryText(null),
                                                                                                                                             getSecondaryText(null))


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
                getPlaceAddressById(id).addOnSuccessListener {
                    val place = it.place
                    emitter.onSuccess(PlaceSearch.Address(place.name?.let {
                        "${place.name}, ${place.address}"
                    } ?: "${place.address}", place.latLng?.toLatLon()))
                }.addOnFailureListener {
                    emitter.onError(it)
                }
            } catch (e: Exception) {
                emitter.onError(e)
            }
        }
    }

    fun getZipCodeAndCityFromLatlon(latLon: LatLon): Single<Pair<String, String>> {
        return Single.just(getCityZipCodeByLatLng(latLon))

    }

    fun getFullAddress(latLon: LatLon?): Observable<android.location.Address?>
}

class GooglePlaceSearch(private val token: AutocompleteSessionToken = AutocompleteSessionToken.newInstance(),
                        private val geocoder: Geocoder,
                        private val client: PlacesClient) : PlaceSearch {

    override fun getFullAddress(latLon: LatLon?): Observable<Address?> =
            Observable.fromCallable {
                geocoder.getFromLocation(latLon?.latitude ?: 0.0, latLon?.longitude
                        ?: 0.0, 1).first()
            }


    override fun geocode(locationName: String, bounds: LatLonBounds): PlaceSearch.Address? {
        return geocoder
                .getFromLocationName(locationName, 1, bounds.southWest.latitude, bounds.southWest.longitude,
                                     bounds.northEast.latitude, bounds.northEast.longitude)
                .firstOrNull()?.toAddress()

    }

    override fun autocomplete(query: String, bounds: LatLonBounds, country: String?, withAddressFilter: Boolean): Task<FindAutocompletePredictionsResponse> {
        val request = FindAutocompletePredictionsRequest.builder()
                .setLocationBias(RectangularBounds.newInstance(bounds.toLatLngBounds()))
                .setCountry(country)
                .setTypeFilter(if (withAddressFilter) ADDRESS else null)
                .setSessionToken(token)
                .setQuery(query)
                .build()

        return client.findAutocompletePredictions(request)
    }

    override fun getPlaceAddressById(id: String): Task<FetchPlaceResponse> {
        val placeFields = Arrays.asList(Place.Field.ADDRESS, Place.Field.LAT_LNG)
        val request = FetchPlaceRequest.builder(id, placeFields)
                .build()
        return client.fetchPlace(request)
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

    private fun Address.toAddress(): PlaceSearch.Address {
        val address = (0..maxAddressLineIndex).fold(arrayListOf<String>()) { sb, index ->
            sb.apply { getAddressLine(index)?.let { if (it.isNotEmpty()) add(it) } }
        }.joinToString(", ")
        return PlaceSearch.Address(address, LatLon(latitude, longitude))
    }
}
