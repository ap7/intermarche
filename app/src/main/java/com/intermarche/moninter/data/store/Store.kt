package com.intermarche.moninter.data.store

import com.intermarche.moninter.network.store.StoreJson
import com.intermarche.moninter.ui.store.StoreServiceFilter.StoreService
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
        val openingHours: List<OpeningHour>) {


    @Parcel(Parcel.Serialization.BEAN)
    data class Address @ParcelConstructor constructor(val address: String,
                                                      val additionalAddress: String? = null,
                                                      val latLon: LatLon,
                                                      val postCode: String,
                                                      val townLabel: String,
                                                      val region: String? = null) {

        override fun toString() = "$address, ${additionalAddress ?: ""}$postCode, $townLabel"

    }


    @Parcel(Parcel.Serialization.BEAN)
    data class Service @ParcelConstructor constructor(val serviceCode: String,
                                                      val serviceName: String)

    @Parcel(Parcel.Serialization.BEAN)
    data class ECommerceServices @ParcelConstructor constructor(val drive: Boolean,
                                                                val pickup: Boolean,
                                                                val delivery: Boolean,
                                                                val drive24: Boolean) {

        fun toArray(): Array<Pair<StoreService, String>> {
            val arrayList: MutableList<Pair<StoreService, String>> = arrayListOf()
            if (drive) arrayList.add(Pair(StoreService.DRIVE, "Prochain créneau: Lundi 03 Juillet, 9:00"))
            if (pickup) arrayList.add(Pair(StoreService.DRIVE_PEDESTRIAN, "Prochain créneau: Lundi 03 Juillet, 9:00"))
            if (delivery) arrayList.add(Pair(StoreService.DELIVERY, "Prochain créneau: Lundi 03 Juillet, 9:00"))
            if (drive24) arrayList.add(Pair(StoreService.DRIVE24, "Prochain créneau: Lundi 03 Juillet, 9:00"))
            return arrayList.toTypedArray()
        }
        fun hasAtLeastAService() = drive or pickup or delivery or drive24
    }


    @Parcel(Parcel.Serialization.BEAN)
    data class OpeningHour @ParcelConstructor constructor(val day: String,
                                                          val from: String,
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

fun StoreJson.OpeningHour.toOpenningHour(): Store.OpeningHour {
    return Store.OpeningHour(day = day,
                             from = from,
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
                 openingHours = openingHours.map { it.toOpenningHour() })
}

