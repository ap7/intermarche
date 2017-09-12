package com.intermarche.moninter.data.store

import com.intermarche.moninter.data.store.Store.AccessMode
import com.intermarche.moninter.data.store.Store.Address
import com.intermarche.moninter.data.store.Store.Contact
import com.intermarche.moninter.data.store.Store.ECommerceService
import com.intermarche.moninter.data.store.Store.OpeningDay
import com.intermarche.moninter.data.store.Store.Service
import com.intermarche.moninter.data.store.Store.TimeSlot
import com.intermarche.moninter.network.store.StoreJson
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


fun StoreJson.Address.toAddress() = Address(address = address?.toLowerCase()?.capitalize(),
                                            additionalAddress = additionalAddress?.toLowerCase()?.capitalize(),
                                            latLon = LatLon(latitude, longitude),
                                            postCode = postCode,
                                            townLabel = townLabel.toLowerCase().capitalize(),
                                            region = region?.toLowerCase()?.capitalize())

fun StoreJson.Service.toService() = Service(serviceCode = serviceCode,
                                            serviceName = serviceName)

fun StoreJson.OpeningDay.toOpeningDay() = OpeningDay(day = day,
                                                     slots = slots.map { it.toTimeSlot() })

fun StoreJson.TimeSlot.toTimeSlot() = TimeSlot(from = from,
                                               to = to)

fun StoreJson.Contact.toContact() = Contact(tel = tel,
                                            mail = mail,
                                            fax = fax,
                                            mobile = mobile)

fun StoreJson.toStore(now: Long = Calendar.getInstance().timeInMillis): Store {
    val openingDays = openingDaysToMap()
    return Store(id = pos,
                 tradeNameLabel = tradeNameLabel.toLowerCase().capitalize(),
                 modelLabel = modelLabel.toLowerCase().capitalize(),
                 address = address.toAddress(),
                 contact = contact?.toContact(),
                 services = services?.map { it.toService() },
                 eCommerceServices = eCommerceServices?.filter { AccessMode.fromValue(it) != null }?.map { ECommerceService(AccessMode.fromValue(it)!!) },
                 openingDays = openingDays,
                 distance = distance,
                 openTill = computeOpenTill(openingDays, now))

}

private fun StoreJson.openingDaysToMap(): LinkedHashMap<String, MutableList<TimeSlot>>? {
    if (openingDays == null || openingDays.isEmpty())
        return null
    val map: LinkedHashMap<String, MutableList<TimeSlot>> = linkedMapOf()
    openingDays.forEach {
        map.apply {
            if (containsKey(it.day.toLowerCase()))
                map[it.day.toLowerCase()]?.addAll(it.toOpeningDay().slots)
            else
                map.put(it.day.toLowerCase(), it.toOpeningDay().slots.toMutableList())
        }

    }

    return map
}

private fun computeOpenTill(openingDays: LinkedHashMap<String, MutableList<TimeSlot>>?, now: Long): Long? {
    val nowDate = Date(now)
    val locale = Locale.ENGLISH
    val dateFormat = SimpleDateFormat("EEEE", locale)
    val dayOfWeek = dateFormat.format(nowDate)
    var time: String? = null
    openingDays?.get(dayOfWeek.toLowerCase())?.let {
        if (it.isNotEmpty()) time = it[it.lastIndex].to
    }
    if (time == null) return null
    val formatter = SimpleDateFormat("HH:mm", locale)
    val closingTime = Calendar.getInstance().apply { setTime(formatter.parse(time)) }
    val cal = Calendar.getInstance().apply {
        setTime(nowDate)
        set(Calendar.HOUR_OF_DAY, closingTime.get(Calendar.HOUR_OF_DAY))
        set(Calendar.MINUTE, closingTime.get(Calendar.MINUTE))
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    return cal.timeInMillis
}