package com.intermarche.moninter.domain.store.storeLocator

import android.os.Parcelable
import androidx.annotation.Keep
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.LatLonBounds
import io.reactivex.Maybe
import io.reactivex.Observable
import io.reactivex.Single
import kotlinx.parcelize.Parcelize

interface PlaceSearch {

    @Parcelize
    @Keep
    enum class TypeFilter : Parcelable {
        ADDRESS,
        CITIES,
        ESTABLISHMENT,
        GEOCODE,
        REGIONS,
    }

    @Keep
    data class AutocompletePrediction(
        val placeId: String,
        val fullText: CharSequence,
        val primaryText: CharSequence,
        val secondaryText: CharSequence,
    )

    @Keep
    data class Address(
        val name: String,
        val shortName: String,
        val zipCode: String? = null,
        val city: String? = null,
        val latLon: LatLon?,
        val countryCode: String? = null,
    ) {
        fun hasValidZipCodeAndCity(): Boolean = !(zipCode.isNullOrBlank() || city.isNullOrBlank())
    }

    fun geocode(locationName: String, bounds: LatLonBounds): Address?
    fun decodeAddressByText(text: String): Address?
    fun reverseAddressForLocation(latLong: LatLon): Address?
    fun getCityZipCodeByLatLng(latLong: LatLon): Pair<String, String>?
    fun getCityBounds(city: String): LatLonBounds?
    fun autocompleteSingle(
        query: String,
        bounds: LatLonBounds,
        country: String?,
        filter: TypeFilter? = null,
    ): Observable<List<AutocompletePrediction>>

    suspend fun autocomplete(
        query: String,
        bounds: LatLonBounds,
        country: String?,
        filter: TypeFilter? = null,
    ): List<AutocompletePrediction>

    fun getPlaceByTextMaybe(text: String): Maybe<Address> = Maybe.fromCallable {
        decodeAddressByText(text)
    }

    fun getZipCodeAndCityFromLatlon(latLon: LatLon): Single<Pair<String, String>> {
        return Single.just(getCityZipCodeByLatLng(latLon))
    }
}
