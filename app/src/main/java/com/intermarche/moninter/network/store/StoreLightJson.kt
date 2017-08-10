package com.intermarche.moninter.network.store

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.network.store.StoreJson.Contact

data class StoreLightJson(
        @SerializedName("codePdv") val pos: String,
        @SerializedName("tradeNameLabel") val tradeNameLabel: String,
        @SerializedName("modelLabel") val modelLabel: String,
        @SerializedName("contact") val contact: Contact?,
        @SerializedName("distance") val distance: Int?,
        @SerializedName("address") val address: StoreJson.Address,
        @SerializedName("services") val services: List<StoreJson.Service>?,
        @SerializedName("ECommerceServices") val eCommerceServices: StoreJson.ECommerceServices?,
        @SerializedName("openingHours") val openingDays: List<StoreJson.OpeningDay>?)
