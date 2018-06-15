package com.intermarche.moninter.data.network.store

import com.google.gson.annotations.SerializedName

data class GetCitiesShippedByStoreRequestJson(@SerializedName("communes") val cities: List<ShippedCityJson>)

data class ShippedCityJson(@SerializedName("codePostal") val zipCode: String,
                           @SerializedName("commune") val city: String)