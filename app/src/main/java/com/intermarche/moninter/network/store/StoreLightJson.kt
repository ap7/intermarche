package com.intermarche.moninter.network.store

import com.google.gson.annotations.SerializedName

data class StoreLightJson(
        @SerializedName("pos") val pos: String,
        @SerializedName("tradeNameId") val tradeNameId: String,
        @SerializedName("tradeNameLabel") val tradeNameLabel: String,
        @SerializedName("modelId") val modelId: String,
        @SerializedName("modelLabel") val modelLabel: String,
        @SerializedName("distance") val distance: Int,
        @SerializedName("address") val address: StoreJson.Address,
        @SerializedName("tel") val tel: String,
        @SerializedName("services") val services: List<StoreJson.Service>,
        @SerializedName("ECommerceServices") val eCommerceServices: StoreJson.ECommerceServices,
        @SerializedName("openingDays") val openingHourses: List<StoreJson.OpeningDay>)
