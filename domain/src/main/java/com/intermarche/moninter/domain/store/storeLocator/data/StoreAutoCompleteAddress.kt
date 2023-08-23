package com.intermarche.moninter.domain.store.storeLocator.data

import android.os.Parcelable
import androidx.annotation.Keep
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.storeLocator.PlaceSearch
import kotlinx.android.parcel.Parcelize

@Keep
@Parcelize
data class StoreAutoCompleteAddress(
    val name: String = "",
    val shortName: String = name,
    val zipCode: String? = null,
    val city: String? = null,
    val latLon: LatLon? = null,
    val identifier: String? = name,
    val locality: String? = null,
    val type: StoreAutoCompleteAddressType? = null,
    val streetNumber: String? = null,
) : Parcelable

@Keep
enum class StoreAutoCompleteAddressType {
    MUNICIPALITY, STREET
}

fun PlaceSearch.Address.toStoreAutoCompleteAddress() = StoreAutoCompleteAddress(
    name = name,
    shortName = shortName,
    zipCode = zipCode,
    city = city,
    latLon = latLon,
)
