package com.intermarche.moninter.network.store

import com.google.gson.annotations.SerializedName

data class StoreJson(
        @SerializedName("codePdv") val pos: String,
        @SerializedName("tradeNameId") val tradeNameId: String,
        @SerializedName("tradeNameLabel") val tradeNameLabel: String,
        @SerializedName("modelId") val modelId: String,
        @SerializedName("modelLabel") val modelLabel: String,
        @SerializedName("distance") val distance: Int?,
        @SerializedName("contact") val contact: Contact?,
        @SerializedName("address") val address: Address,
        @SerializedName("services") val services: List<Service>?,
        @SerializedName("ECommerceServices") val eCommerceServices: ECommerceServices?,
        @SerializedName("openingHours") val openingDays: MutableList<OpeningDay>?) {

    data class Address(@SerializedName("address") val address: String?,
                       @SerializedName("additionalAddress") val additionalAddress: String?,
                       @SerializedName("longitude") val longitude: Double,
                       @SerializedName("latitude") val latitude: Double,
                       @SerializedName("postCode") val postCode: String?,
                       @SerializedName("townLabel") val townLabel: String,
                       @SerializedName("region") val region: String?)

    data class Service(@SerializedName("serviceCode") val serviceCode: String,
                       @SerializedName("serviceName") val serviceName: String,
                       @SerializedName("serviceLabel") val serviceLabel: String)

    data class ECommerceServices(@SerializedName("drive") val drive: Boolean,
                                 @SerializedName("pickup") val pickup: Boolean,
                                 @SerializedName("delivery") val delivery: Boolean,
                                 @SerializedName("drive24") val drive24: Boolean)

    data class OpeningDay(@SerializedName("day") val day: String,
                          @SerializedName("creneaux") val slots: MutableList<TimeSlot>)

    data class TimeSlot(@SerializedName("from") val from: String,
                        @SerializedName("to") val to: String)

    data class Contact(@SerializedName("telephone") val tel: String?,
                       @SerializedName("mail") val mail: String?,
                       @SerializedName("fax") val fax: String?,
                       @SerializedName("mobile") val mobile: String?)
}
