package com.intermarche.moninter.ui.store

import android.location.Address
import android.location.Geocoder
import android.util.Log
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.tasks.Task
import com.google.android.libraries.places.api.model.AutocompleteSessionToken
import com.google.android.libraries.places.api.model.RectangularBounds
import com.google.android.libraries.places.api.model.TypeFilter
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsRequest
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsResponse
import com.google.android.libraries.places.api.net.PlacesClient
import com.google.maps.android.SphericalUtil
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.LatLonBounds
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import io.reactivex.Maybe
import io.reactivex.Observable
import io.reactivex.Single
import timber.log.Timber
import java.io.IOException


interface PlaceSearch {

    data class AutocompletePrediction(val placeId: String,
                                      val fullText: CharSequence,
                                      val primaryText: CharSequence,
                                      val secondaryText: CharSequence)

    data class Address(val name: String,
                       val zipCode: String? = null,
                       val city: String? = null,
                       val latLon: LatLon?)


    fun autocomplete(query: String, bounds: LatLonBounds, country: String? = "FR", filter: TypeFilter? = null): Task<FindAutocompletePredictionsResponse>
    fun geocode(locationName: String, bounds: LatLonBounds): Address?
    fun decodeAddressByText(text: String): android.location.Address
    fun getCityZipCodeByLatLng(latLong: LatLon): Pair<String, String>?
    fun getCityBounds(city: String): LatLonBounds?
    fun autocompleteSingle(query: String, bounds: LatLonBounds, country: String? = "FR", filter: TypeFilter? = null): Observable<List<AutocompletePrediction>> {
        return Observable.create { emitter ->
            try {
                autocomplete(query, bounds, country, filter).addOnSuccessListener {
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

    fun com.google.android.libraries.places.api.model.AutocompletePrediction.toAutoCompletePrediction() = AutocompletePrediction(placeId,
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

    fun getPlaceByTextSingle(text: String): Single<android.location.Address> {
        return Single.fromCallable {
            return@fromCallable decodeAddressByText(text)
        }
                .subscribeOn(ItmSchedulers.io())
    }

    fun getZipCodeAndCityFromLatlon(latLon: LatLon): Single<Pair<String, String>> {
        return Single.just(getCityZipCodeByLatLng(latLon))

    }
}

class GooglePlaceSearch(private val token: AutocompleteSessionToken = AutocompleteSessionToken.newInstance(),
                        private val geocoder: Geocoder,
                        private val client: PlacesClient) : PlaceSearch {

    override fun geocode(locationName: String, bounds: LatLonBounds): PlaceSearch.Address? {
        return geocoder
                .getFromLocationName(locationName, 1, bounds.southWest.latitude, bounds.southWest.longitude,
                                     bounds.northEast.latitude, bounds.northEast.longitude)
                .firstOrNull()?.toAddress()

    }

    override fun autocomplete(query: String, bounds: LatLonBounds, country: String?, filter: TypeFilter?): Task<FindAutocompletePredictionsResponse> {
        val request = FindAutocompletePredictionsRequest.builder()
                .setLocationBias(RectangularBounds.newInstance(bounds.toLatLngBounds()))
                .setCountry(country)
                .setTypeFilter(filter)
                .setSessionToken(token)
                .setQuery(query)
                .build()

        return client.findAutocompletePredictions(request)
    }

    override fun decodeAddressByText(text: String): Address {
        return geocoder.getFromLocationName(text, 1).first()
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
        return PlaceSearch.Address(address, zipCode = this.postalCode, city = this.locality, LatLon(latitude, longitude))
    }
}
