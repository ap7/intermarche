package com.intermarche.moninter.data.network.store

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class StoreJson(
    @SerializedName("entityCode") val pos: String,
    @SerializedName("storeCode", alternate = ["codePdv"]) val storeCode: String,
    @SerializedName("tradeNameLabel") val tradeNameLabel: String,
    @SerializedName("modelLabel") val modelLabel: String?,
    @SerializedName("contacts") val contacts: List<ContactJson>?,
    @SerializedName("distance") val distance: Int?,
    @SerializedName("addresses") val addresses: List<AddressJson>,
    @SerializedName("geoIdentity") val geoIdentity: GeoIdentityJson?,
    @SerializedName("ecommerce") val eCommerce: ECommerceJson?,
    @SerializedName("calendar") val calendar: CalendarJson?,
    @SerializedName("carrelage") val isPhysical: Boolean?,
    @SerializedName("deliversCoordinates") val deliversCoordinates: Boolean?,
    @SerializedName("paymentModes") val paymentModes: List<StoreServiceJson>?,
    @SerializedName("gasStation") val gasStationInfo: GasStationInfoJson?,
    @SerializedName("groupedServices") val groupedServices: List<ServiceGroupJson>?,
    @SerializedName("onlineServices") val onlineServices: List<StoreServiceJson>? = null,
) {

    @Keep
    data class AddressJson(
        @SerializedName("address") val address: String,
        @SerializedName("additionalAddress") val additionalAddress: String?,
        @SerializedName("longitude") val longitude: Double,
        @SerializedName("latitude") val latitude: Double,
        @SerializedName("postCode") val postCode: String?,
        @SerializedName("typeAddress") val typeAddress: Int?,
        @SerializedName("townLabel") val townLabel: String,
    )

    @Keep
    data class ServiceJson(
        @SerializedName("code") val serviceCode: String,
        @SerializedName("libelle") val serviceName: String,
    )

    @Keep
    data class ContactJson(
        @SerializedName("idContactCode") val codeId: String,
        @SerializedName("contactCode") val code: String,
        @SerializedName("contactValue") val value: String,
    )

    @Keep
    data class GeoIdentityJson(
        @SerializedName("regionLabel") val region: String,
        @SerializedName("departmentCode") val departmentCode: String,
        @SerializedName("departmentLabel") val department: String,
        @SerializedName("countryCode") val countryCode: String,
    )

    @Keep
    data class ECommerceJson(
        @SerializedName("drive") val drive: Boolean,
        @SerializedName("typeLivraisonOuvert") val deliveryModes: List<String>,
        @SerializedName("estPrive") val isPrivate: Boolean?,
        @SerializedName("services") val services: List<ServiceJson>,
        @SerializedName("estSatellite") val isSatellite: Boolean?,
        @SerializedName("configuration") val configurationStoreJson: ConfigurationStoreJson? = null,
    )

    @Keep
    data class CalendarJson(
        @SerializedName("openingHours") val openings: List<OpeningJson>?,
        @SerializedName("exceptionDates") val exceptionalDates: List<ExceptionalDateJson>?,
    )

    @Keep
    data class OpeningJson(
        @SerializedName("days") val daysRepresentation: String,
        @SerializedName("startHours") val startHour: String?,
        @SerializedName("endHours") val endHour: String?,
    )

    @Keep
    data class StoreNewsJson(
        @SerializedName("beginDate") val beginDate: String?,
        @SerializedName("endDate") var endDate: String?,
        @SerializedName("highestPriority") val highestPriority: Boolean?,
        @SerializedName("isActive") val isActive: Boolean?,
        @SerializedName("news") val news: String?,
        @SerializedName("weighting") val weighting: Int?,
    )

    @Keep
    data class ConfigurationStoreJson(
        @SerializedName("newsMessages") val storeNewsJsons: List<StoreNewsJson> = emptyList(),
    )

    @Keep
    data class ExceptionalDateJson(
        @SerializedName("endDate") val endDateISO8601: String?,
        @SerializedName("endHours") val endHour: String?,
        @SerializedName("exceptionType") val exceptionType: String,
        @SerializedName("startDate") val startDateISO8601: String?,
        @SerializedName("startHours") val startHour: String?,
        @SerializedName("isRecurrent") val isRecurring: Boolean,
    )

    @Keep
    data class GasStationInfoJson(
        @SerializedName("is24") val is24: Boolean,
    )

    @Keep
    data class StoreServiceJson(
        @SerializedName("label") val label: String,
        @SerializedName("description") val description: String?,
        @SerializedName("pictoUrl") val pictoUrl: String,
        @SerializedName("redirectionUrl") val redirectionUrl: String?,
    )

    @Keep
    data class ServiceGroupJson(
        @SerializedName("title") val title: String,
        @SerializedName("services") val serviceList: List<StoreServiceJson>?,
    )
}
