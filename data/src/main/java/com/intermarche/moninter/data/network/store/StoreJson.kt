package com.intermarche.moninter.data.network.store

import com.google.gson.annotations.SerializedName

data class StoreJson(
        @SerializedName("codePdv") val pos: String,
        @SerializedName("tradeNameLabel") val tradeNameLabel: String,
        @SerializedName("modelLabel") val modelLabel: String,
        @SerializedName("contact") val contact: ContactJson?,
        @SerializedName("distance") val distance: Int?,
        @SerializedName("address") val address: AddressJson,
        @SerializedName("services") val services: List<ServiceJson>?,
        @SerializedName("serviceEcom") val eCommerceServices: List<String>?,
        @SerializedName("openingHours") val openingDays: List<OpeningDayJson>?,
        @SerializedName("estPrive") val isPrivate: Boolean?) {

    data class AddressJson(@SerializedName("address") val address: String,
                           @SerializedName("additionalAddress") val additionalAddress: String?,
                           @SerializedName("longitude") val longitude: Double,
                           @SerializedName("latitude") val latitude: Double,
                           @SerializedName("postCode") val postCode: String?,
                           @SerializedName("townLabel") val townLabel: String,
                           @SerializedName("region") val region: String?)

    data class ServiceJson(@SerializedName("serviceCode") val serviceCode: String,
                           @SerializedName("serviceName") val serviceName: String)

    data class OpeningDayJson(@SerializedName("day") val day: String,
                              @SerializedName("creneaux") val slots: MutableList<TimeSlotJson>)

    data class TimeSlotJson(@SerializedName("from") val from: String,
                            @SerializedName("to") val to: String)

    data class ContactJson(@SerializedName("telephone") val tel: String?,
                           @SerializedName("mail") val mail: String?,
                           @SerializedName("fax") val fax: String?,
                           @SerializedName("mobile") val mobile: String?)
}
