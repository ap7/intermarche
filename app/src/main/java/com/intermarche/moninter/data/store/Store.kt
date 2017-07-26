package com.intermarche.moninter.data.store

import com.intermarche.moninter.network.store.StoreJson
import com.intermarche.moninter.ui.store.StoreLayoutManager.AccessMode
import org.parceler.Parcel
import org.parceler.ParcelConstructor

@Parcel(Parcel.Serialization.BEAN)
data class Store @ParcelConstructor constructor(
        val pos: String,
        val tradeNameId: String,
        val tradeNameLabel: String,
        val modelId: String,
        val modelLabel: String,
        val address: Address,
        val services: List<Service>,
        val eCommerceServices: ECommerceServices,
        val openingDays: List<OpeningDay>) {


    @Parcel(Parcel.Serialization.BEAN)
    data class Address @ParcelConstructor constructor(val address: String,
                                                      val additionalAddress: String? = null,
                                                      val latLon: LatLon,
                                                      val postCode: String,
                                                      val townLabel: String,
                                                      val region: String? = null) {

        override fun toString() = "$address ${additionalAddress ?: ""}\n$postCode  $townLabel"

    }


    @Parcel(Parcel.Serialization.BEAN)
    data class Service @ParcelConstructor constructor(val serviceCode: String,
                                                      val serviceName: String)

    @Parcel(Parcel.Serialization.BEAN)
    data class ECommerceServices @ParcelConstructor constructor(val drive: Boolean,
                                                                val pickup: Boolean,
                                                                val delivery: Boolean,
                                                                val drive24: Boolean) {

        fun toArray(): Array<Pair<AccessMode, String>> {
            val arrayList: MutableList<Pair<AccessMode, String>> = arrayListOf()
            if (drive) arrayList.add(Pair(AccessMode.DRIVE, "Prochain créneau: Lundi 03 Juillet, 9:00"))
            if (pickup) arrayList.add(Pair(AccessMode.DRIVE_PEDESTRIAN, "Prochain créneau: Lundi 03 Juillet, 9:00"))
            if (delivery) arrayList.add(Pair(AccessMode.DELIVERY, "Prochain créneau: Lundi 03 Juillet, 9:00"))
            if (drive24) arrayList.add(Pair(AccessMode.DRIVE24, "Prochain créneau: Lundi 03 Juillet, 9:00"))
            return arrayList.toTypedArray()
        }

        fun hasAtLeastAService() = drive or pickup or delivery or drive24
    }


    @Parcel(Parcel.Serialization.BEAN)
    data class OpeningDay @ParcelConstructor constructor(val day: String,
                                                         val slots: List<TimeSlot>)

    @Parcel(Parcel.Serialization.BEAN)
    data class TimeSlot @ParcelConstructor constructor(val from: String,
                                                       val to: String)
}

fun StoreJson.Address.toAddress(): Store.Address {
    return Store.Address(address = address,
                         additionalAddress = additionalAddress,
                         latLon = LatLon(latitude, longitude),
                         postCode = postCode,
                         townLabel = townLabel,
                         region = region)
}

fun StoreJson.Service.toService(): Store.Service {
    return Store.Service(serviceCode = serviceCode,
                         serviceName = serviceName)
}

fun StoreJson.ECommerceServices.toECommerceServices(): Store.ECommerceServices {
    return Store.ECommerceServices(pickup = pickup,
                                   drive = drive,
                                   delivery = delivery,
                                   drive24 = drive24)
}

fun StoreJson.OpeningDay.toOpeningDay(): Store.OpeningDay {
    return Store.OpeningDay(day = day,
                            slots = slots.map { it.toTimeSlot() })
}

fun StoreJson.TimeSlot.toTimeSlot(): Store.TimeSlot {
    return Store.TimeSlot(from = from,
                          to = to)
}

fun StoreJson.toStore(): Store {
    return Store(pos = pos,
                 tradeNameId = tradeNameId,
                 tradeNameLabel = tradeNameLabel,
                 modelId = modelId,
                 modelLabel = modelLabel,
                 address = address.toAddress(),
                 services = services.map { it.toService() },
                 eCommerceServices = eCommerceServices.toECommerceServices(),
                 openingDays = openingDays.map { it.toOpeningDay() })
}