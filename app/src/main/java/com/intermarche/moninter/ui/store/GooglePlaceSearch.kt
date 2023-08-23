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
import com.intermarche.moninter.domain.store.storeLocator.PlaceSearch
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import io.reactivex.Observable
import kotlinx.coroutines.tasks.await
import timber.log.Timber
import java.io.IOException
import java.util.Locale
import com.google.android.libraries.places.api.model.AutocompletePrediction as GoogleApiModelAutocompletePrediction

class GooglePlaceSearch(
    private val token: AutocompleteSessionToken = AutocompleteSessionToken.newInstance(),
    private val geocoder: Geocoder,
    private val client: PlacesClient,
) : PlaceSearch {

    override fun geocode(locationName: String, bounds: LatLonBounds): PlaceSearch.Address? {
        return geocoder
            .getFromLocationName(
                locationName,
                1,
                bounds.southWest.latitude,
                bounds.southWest.longitude,
                bounds.northEast.latitude,
                bounds.northEast.longitude,
            )
            ?.firstOrNull()?.toAddress()
    }

    private fun autocompleteTask(
        query: String,
        bounds: LatLonBounds,
        country: String?,
        filter: TypeFilter?,
    ): Task<FindAutocompletePredictionsResponse> {
        val request = FindAutocompletePredictionsRequest.builder()
            .setLocationBias(RectangularBounds.newInstance(bounds.toLatLngBounds()))
            .setCountry(country)
            .setTypeFilter(filter)
            .setSessionToken(token)
            .setQuery(query)
            .build()
        return client.findAutocompletePredictions(request)
    }

    override fun decodeAddressByText(text: String): PlaceSearch.Address? {
        return geocoder.getFromLocationName(text, 1)?.firstOrNull()?.toAddress()
    }

    override fun reverseAddressForLocation(latLong: LatLon): PlaceSearch.Address? {
        return geocoder.getFromLocation(
            latLong.latitude,
            latLong.longitude,
            1,
        )?.firstOrNull()?.toAddress()
    }

    override fun getCityZipCodeByLatLng(latLong: LatLon): Pair<String, String> {
        return try {
            val address = reverseAddressForLocation(latLong)
            if (address != null) {
                address.city
                address.city.orEmpty() to address.zipCode.orEmpty()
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
            val southwestCorner =
                SphericalUtil.computeOffset(center, distanceFromCenterToCorner, 225.0)
            val northeastCorner =
                SphericalUtil.computeOffset(center, distanceFromCenterToCorner, 45.0)
            LatLngBounds(southwestCorner, northeastCorner).toLatLonBounds()
        }
    }

    override fun getCityBounds(city: String): LatLonBounds? {
        return geocoder.getFromLocationName(city, 1)
            ?.map {
                Log.e("bounds", it.toString())
                toBounds(
                    LatLng(it.latitude, it.longitude),
                    radiusInMeters = 5000.0,
                )
            }?.first()
    }

    override fun autocompleteSingle(
        query: String,
        bounds: LatLonBounds,
        country: String?,
        filter: PlaceSearch.TypeFilter?,
    ): Observable<List<PlaceSearch.AutocompletePrediction>> {
        return Observable.create { emitter ->
            runCatching {
                autocompleteTask(
                    query,
                    bounds,
                    country,
                    filter?.toGooglePlaceFilter(),
                ).addOnSuccessListener { it ->
                    emitter.onNext(it.autocompletePredictions.map { it.toAutoCompletePrediction() })
                }.addOnFailureListener {
                    emitter.onNext(emptyList())
                    Timber.e(it)
                    CrashlyticsExceptionReporter.reportNotFatalException(
                        it,
                        "${this::class.java.simpleName}.autocomplete()",
                    )
                }
            }.onFailure { emitter.onError(it) }
        }
    }

    override suspend fun autocomplete(
        query: String,
        bounds: LatLonBounds,
        country: String?,
        filter: PlaceSearch.TypeFilter?,
    ): List<PlaceSearch.AutocompletePrediction> {
        val task = autocompleteTask(
            query,
            bounds,
            country,
            filter?.toGooglePlaceFilter(),
        ).await()
        return task.autocompletePredictions.map { it.toAutoCompletePrediction() }
    }

    private fun GoogleApiModelAutocompletePrediction.toAutoCompletePrediction() =
        PlaceSearch.AutocompletePrediction(
            placeId,
            getFullText(null),
            getPrimaryText(null),
            getSecondaryText(null),
        )

    private fun PlaceSearch.TypeFilter.toGooglePlaceFilter(): TypeFilter =
        when (this) {
            PlaceSearch.TypeFilter.ADDRESS -> TypeFilter.ADDRESS
            PlaceSearch.TypeFilter.CITIES -> TypeFilter.CITIES
            PlaceSearch.TypeFilter.ESTABLISHMENT -> TypeFilter.ESTABLISHMENT
            PlaceSearch.TypeFilter.GEOCODE -> TypeFilter.GEOCODE
            PlaceSearch.TypeFilter.REGIONS -> TypeFilter.REGIONS
        }

    private fun Address.toAddress(): PlaceSearch.Address {
        val address = (0..maxAddressLineIndex).fold(arrayListOf<String>()) { sb, index ->
            sb.apply { getAddressLine(index)?.let { if (it.isNotEmpty()) add(it) } }
        }.joinToString(", ")
        return PlaceSearch.Address(
            name = address,
            shortName = getAddressLine(0).orEmpty(),
            zipCode = this.postalCode,
            city = this.locality,
            LatLon(latitude, longitude),
            countryCode = kotlin.runCatching {
                Locale("", this.countryCode).isO3Country
            }.getOrNull(),
        )
    }
}
