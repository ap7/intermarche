package com.intermarche.moninter.data.store

import com.intermarche.moninter.network.store.StoreJson
import org.parceler.Parcel
import org.parceler.ParcelConstructor

@Parcel(Parcel.Serialization.BEAN)
data class Store @ParcelConstructor constructor(
        val pos: String,
        val tradeNameId: String,
        val tradeNameLabel: String,
        val modelId: String,
        val modelLabel: String,
        val distance: Int,
        val address: Address,
        val services: List<Service>,
        val eCommerceServices: ECommerceServices,
        val openingHours: List<OpeningHour>) {


    @Parcel(Parcel.Serialization.BEAN)
    data class Address @ParcelConstructor constructor(val address: String,
                                                      val additionalAddress: String?= null,
                                                      val latLon: LatLon,
                                                      val postCode: String,
                                                      val townLabel: String,
                                                      val region: String? = null)

    @Parcel(Parcel.Serialization.BEAN)
    data class Service @ParcelConstructor constructor(val serviceCode: String,
                                                      val serviceName: String,
                                                      val serviceLabel: String)

    @Parcel(Parcel.Serialization.BEAN)
    data class ECommerceServices @ParcelConstructor constructor(val drive: Boolean,
                                                                val pickup: Boolean,
                                                                val delivery: Boolean,
                                                                val drive24: Boolean)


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
                         serviceName = serviceName,
                         serviceLabel = serviceLabel)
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
                 distance = distance,
                 address = address.toAddress(),
                 services = services.map { it.toService() },
                 eCommerceServices = eCommerceServices.toECommerceServices(),
                 openingHours = openingHours.map { it.toOpenningHour() })
}

