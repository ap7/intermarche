package com.intermarche.moninter.data.store

import com.intermarche.moninter.network.store.StoreLightJson
import org.parceler.Parcel
import org.parceler.ParcelConstructor

@Parcel(Parcel.Serialization.BEAN)
data class StoreLight @ParcelConstructor constructor(
        val pos: String,
        val tradeNameId: String,
        val tradeNameLabel: String,
        val modelId: String,
        val modelLabel: String,
        val address: Store.Address,
        val tel: String,
        val services: List<Store.Service>,
        val eCommerceServices: Store.ECommerceServices,
        val openingDays: List<Store.OpeningDay>,
        val openTill: String?)

fun StoreLightJson.toStoreLight(): StoreLight {
    return StoreLight(pos = pos,
                      tradeNameId = tradeNameId,
                      tradeNameLabel = tradeNameLabel,
                      modelId = modelId,
                      modelLabel = modelLabel,
                      address = address.toAddress(),
                      tel = tel,
                      services = services.map { it.toService() },
                      eCommerceServices = eCommerceServices.toECommerceServices(),
                      openingDays = openingHourses.map { it.toOpeningDay() },
                      openTill = null)
}
