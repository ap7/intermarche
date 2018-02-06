package com.intermarche.moninter.domain.store

import org.parceler.Parcel
import org.parceler.ParcelConstructor
import org.threeten.bp.DayOfWeek
import org.threeten.bp.LocalTime

@Parcel(Parcel.Serialization.BEAN)
data class Store @ParcelConstructor constructor(
        val id: String,
        val tradeNameLabel: String,
        val modelLabel: String,
        val contact: Contact?,
        val address: Address,
        val services: List<Service>?,
        val eCommerceServices: List<ECommerceService>?,
        val openingDays: List<OpeningDay>?,
        val distance: Int?) {

    enum class AccessMode(val value: String) {
        DRIVE("drive"),
        DRIVE24("drive24"),
        PICKUP("pickup"),
        SHIPPING("shipping");

        companion object {
            private val map = AccessMode.values().associateBy(AccessMode::value)
            fun fromValue(type: String) = map[type]
        }
    }

    @Parcel(Parcel.Serialization.BEAN)
    data class Address @ParcelConstructor constructor(val address: String,
                                                      val additionalAddress: String? = null,
                                                      val latLon: LatLon,
                                                      val postCode: String?,
                                                      val townLabel: String,
                                                      val region: String? = null) {

        override fun toString() = "$address ${additionalAddress ?: ""}\n$postCode  $townLabel"

    }

    @Parcel(Parcel.Serialization.BEAN)
    data class Contact @ParcelConstructor constructor(val tel: String?,
                                                      val mail: String?,
                                                      val fax: String?,
                                                      val mobile: String?)

    @Parcel(Parcel.Serialization.BEAN)
    data class Service @ParcelConstructor constructor(val serviceCode: String,
                                                      val serviceName: String)

    @Parcel(Parcel.Serialization.BEAN)
    data class ECommerceService @ParcelConstructor constructor(val accessMode: AccessMode, val nextSlot: String? = null)

    @Parcel(Parcel.Serialization.BEAN)
    data class OpeningDay @ParcelConstructor constructor(val day: DayOfWeek,
                                                         val slots: List<TimeSlot>)

    @Parcel(Parcel.Serialization.BEAN)
    data class TimeSlot @ParcelConstructor constructor(val from: LocalTime,
                                                       val to: LocalTime)
}