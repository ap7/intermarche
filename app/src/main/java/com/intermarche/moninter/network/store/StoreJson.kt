package com.intermarche.moninter.network.store

import com.google.gson.annotations.SerializedName

data class StoreJson(
        @SerializedName("codePdv") val pos: String,
        @SerializedName("tradeNameLabel") val tradeNameLabel: String,
        @SerializedName("modelLabel") val modelLabel: String,
        @SerializedName("contact") val contact: Contact?,
        @SerializedName("distance") val distance: Int?,
        @SerializedName("address") val address: Address,
        @SerializedName("services") val services: List<Service>?,
        @SerializedName("serviceEcom") val eCommerceServices: List<String>?,
        @SerializedName("openingHours") val openingDays: List<OpeningDay>?) {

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

    data class OpeningDay(@SerializedName("day") val day: String,
                          @SerializedName("creneaux") val slots: MutableList<TimeSlot>)

    data class TimeSlot(@SerializedName("from") val from: String,
                        @SerializedName("to") val to: String)

    data class Contact(@SerializedName("telephone") val tel: String?,
                       @SerializedName("mail") val mail: String?,
                       @SerializedName("fax") val fax: String?,
                       @SerializedName("mobile") val mobile: String?)
}
