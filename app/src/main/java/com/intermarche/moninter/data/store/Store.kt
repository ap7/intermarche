package com.intermarche.moninter.data.store

import com.intermarche.moninter.data.store.Store.Address
import com.intermarche.moninter.data.store.Store.Contact
import com.intermarche.moninter.data.store.Store.ECommerceServices
import com.intermarche.moninter.data.store.Store.OpeningDay
import com.intermarche.moninter.data.store.Store.Service
import com.intermarche.moninter.data.store.Store.TimeSlot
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
        val contact: Contact?,
        val address: Address,
        val services: List<Service>?,
        val eCommerceServices: ECommerceServices?,
        val openingDays: MutableMap<String, List<TimeSlot>>?) {


    @Parcel(Parcel.Serialization.BEAN)
    data class Address @ParcelConstructor constructor(val address: String?,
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

fun StoreJson.Address.toAddress() = Address(address = address,
                                            additionalAddress = additionalAddress,
                                            latLon = LatLon(latitude, longitude),
                                            postCode = postCode,
                                            townLabel = townLabel,
                                            region = region)

fun StoreJson.Service.toService() = Service(serviceCode = serviceCode,
                                            serviceName = serviceName)

fun StoreJson.ECommerceServices.toECommerceServices() = ECommerceServices(pickup = pickup,
                                                                          drive = drive,
                                                                          delivery = delivery,
                                                                          drive24 = drive24)

fun StoreJson.OpeningDay.toOpeningDay() = OpeningDay(day = day,
                                                     slots = slots.map { it.toTimeSlot() })

fun StoreJson.TimeSlot.toTimeSlot() = TimeSlot(from = from,
                                               to = to)

fun StoreJson.Contact.toContact() = Contact(tel = tel,
                                            mail = mail,
                                            fax = fax,
                                            mobile = mobile)

fun StoreJson.openingDaysToMap(): LinkedHashMap<String, MutableList<TimeSlot>>? {
    if (openingDays == null || openingDays.isEmpty())
        return null
    val map: LinkedHashMap<String, MutableList<TimeSlot>> = linkedMapOf()
    openingDays.forEach {
        map.apply {
            if (containsKey(it.day))
                map[it.day]?.addAll(it.toOpeningDay().slots)
            else
                map.put(it.day, it.toOpeningDay().slots.toMutableList())
        }

    }

    return map
}

fun StoreJson.toStore() = Store(pos = pos,
                                tradeNameId = tradeNameId,
                                tradeNameLabel = tradeNameLabel,
                                modelId = modelId,
                                modelLabel = modelLabel,
                                contact = contact?.toContact(),
                                address = address.toAddress(),
                                services = services?.map { it.toService() },
                                eCommerceServices = eCommerceServices?.toECommerceServices(),
                                openingDays = openingDays?.associateBy({ it.toOpeningDay().day }, { it.toOpeningDay().slots })?.toMutableMap())