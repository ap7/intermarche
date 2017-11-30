package com.intermarche.moninter.data.network.store

import com.intermarche.moninter.data.network.store.StoreJson.ContactJson
import com.intermarche.moninter.data.network.store.StoreJson.OpeningDayJson
import com.intermarche.moninter.data.network.store.StoreJson.ServiceJson
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.Store.Address
import com.intermarche.moninter.domain.store.Store.Contact
import com.intermarche.moninter.domain.store.Store.ECommerceService
import com.intermarche.moninter.domain.store.Store.OpeningDay
import com.intermarche.moninter.domain.store.Store.Service
import com.intermarche.moninter.domain.store.Store.TimeSlot
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale


fun StoreJson.AddressJson.toAddress() = Address(address = address?.toLowerCase()?.capitalize(),
                                                additionalAddress = additionalAddress?.toLowerCase()?.capitalize(),
                                                latLon = LatLon(latitude, longitude),
                                                postCode = postCode,
                                                townLabel = townLabel.toLowerCase().capitalize(),
                                                region = region?.toLowerCase()?.capitalize())

fun ServiceJson.toService() = Service(serviceCode = serviceCode,
                                      serviceName = serviceName)

fun OpeningDayJson.toOpeningDay() = OpeningDay(day = day,
                                               slots = slots.map { it.toTimeSlot() })

fun StoreJson.TimeSlotJson.toTimeSlot() = TimeSlot(from = from,
                                                   to = to)

fun ContactJson.toContact() = Contact(tel = tel,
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

fun StoreDetailsJson.toStore() = Store(
            id = id,
            tradeNameLabel = enseigne,
            modelLabel = vocation.toLowerCase().capitalize(),
            address = Address(address1, address2, LatLon(lat, long), zipCode, city, region),
            services = null,
            contact = Contact(tel = tel, mail = email, fax = fax, mobile = null),
            eCommerceServices = null,
            openingDays = null,
            distance = null,
            openTill = null
    )
