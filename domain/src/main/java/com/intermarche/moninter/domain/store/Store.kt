package com.intermarche.moninter.domain.store

import com.intermarche.moninter.domain.store.Store.TimeSlot
import org.parceler.Parcel
import org.parceler.ParcelConstructor
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Parcel(Parcel.Serialization.BEAN)
data class Store @ParcelConstructor constructor(
        val id: String,
        val tradeNameLabel: String,
        val modelLabel: String,
        val contact: Contact?,
        val address: Address,
        val services: List<Service>?,
        val eCommerceServices: List<ECommerceService>?,
        val openingDays: LinkedHashMap<String, MutableList<TimeSlot>>?,
        val distance: Int?,
        val openTill: Long?) {

    fun getOpeningHoursMsg(now: Long, closedMsg: String, openTillMsg: String): String {
        var msg = closedMsg
        openTill?.let {
            val cal = Calendar.getInstance().apply {
                timeInMillis = now
            }
            val formatter = SimpleDateFormat("HH:mm", Locale.FRENCH)
            if (cal.timeInMillis < it) msg = "$openTillMsg ${formatter.format(Date(it))}"
        }
        return msg
    }

    fun getTimeSlotsMsg(slots: List<TimeSlot>): String {
        return (0 until slots.size).fold(arrayListOf<String>()) { sb, index ->
            sb.apply {
                slots[index].let {
                    if (it.from.isNotEmpty()
                            && it.to.isNotEmpty()) add("${it.from} - ${it.to}")
                }
            }
        }.joinToString(" / ")
    }

    enum class AccessMode(val value: String, val label: String) {
        DRIVE("D", "Drive Auto"),
        DRIVE24("D24", "Drive 24"),
        DRIVE_PEDESTRIAN("DP", "Retrait"),
        DELIVERY("LAD", "Livraison");

        companion object {
            private val map = AccessMode.values().associateBy(AccessMode::value)
            fun fromValue(type: String) = map[type]
        }

        override fun toString() = label
    }

    enum class Services(val value: String, val label: String) {
        FUEL("FUE", "Carburant"),
        RESTAURANT("RES", "Restaurant"),
        BAKERY("BAK", "Boulangerie");

        override fun toString() = label
    }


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
    data class ECommerceService @ParcelConstructor constructor(val accessMode: AccessMode, val nextSlot: String? = null)

    @Parcel(Parcel.Serialization.BEAN)
    data class OpeningDay @ParcelConstructor constructor(val day: String,
                                                         val slots: List<TimeSlot>)

    @Parcel(Parcel.Serialization.BEAN)
    data class TimeSlot @ParcelConstructor constructor(val from: String,
                                                       val to: String)
}


