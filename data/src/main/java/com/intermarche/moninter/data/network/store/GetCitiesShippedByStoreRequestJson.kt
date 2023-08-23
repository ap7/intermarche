package com.intermarche.moninter.data.network.store

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.store.City

@Keep
data class GetCitiesShippedByStoreRequestJson(
    @SerializedName("communes") val cities: List<ShippedCityJson>,
)

@Keep
data class ShippedCityJson(
    @SerializedName("codePostal") val zipCode: String,
    @SerializedName("commune") val city: String,
)

fun ShippedCityJson.toDomain() = City(
    city = city,
    postalCode = zipCode,
)
