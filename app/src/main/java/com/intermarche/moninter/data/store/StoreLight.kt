package com.intermarche.moninter.data.store

import com.intermarche.moninter.data.store.Store.Contact
import com.intermarche.moninter.data.store.Store.TimeSlot
import com.intermarche.moninter.network.store.StoreJson
import com.intermarche.moninter.network.store.StoreLightJson
import org.parceler.Parcel
import org.parceler.ParcelConstructor
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Parcel(Parcel.Serialization.BEAN)
data class StoreLight @ParcelConstructor constructor(
        val pos: String,
        val tradeNameLabel: String,
        val modelLabel: String,
        val contact: Contact?,
        val address: Store.Address,
        val services: List<Store.Service>?,
        val eCommerceServices: Store.ECommerceServices?,
        val openingDays: LinkedHashMap<String, MutableList<TimeSlot>>?,
        val distance: Int?,
        var openTill: String?) {

    fun calculateOpenTill(): String {
        val c = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("EEEE", Locale.FRENCH)
        val dayOfWeek = dateFormat.format(c.time)
        var time: String? = null
        openingDays?.get(dayOfWeek).apply {
            time = this?.get(this.lastIndex)?.to
        }
        if (time == null) return "Fermé"
        val formatter = SimpleDateFormat("HH:mm", Locale.FRENCH)
        val closingTime = Calendar.getInstance().apply { setTime(formatter.parse(time)) }
        var now: Long = 0
        val cal = Calendar.getInstance().apply {
            now = timeInMillis
            set(Calendar.HOUR_OF_DAY, closingTime.get(Calendar.HOUR_OF_DAY))
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return if (cal.timeInMillis > now) "Ouvert jusqu'à $time" else "Fermé"
    }
}

fun StoreLightJson.toStoreLight(): StoreLight {
    return StoreLight(pos = pos,
                      tradeNameLabel = tradeNameLabel,
                      modelLabel = modelLabel,
                      address = address.toAddress(),
                      contact = contact?.toContact(),
                      services = services?.map { it.toService() },
                      eCommerceServices = eCommerceServices?.toECommerceServices(),
                      openingDays = openingDaysToMap(),
                      distance = distance,
                      openTill = null)
}

fun StoreLightJson.openingDaysToMap(): LinkedHashMap<String, MutableList<TimeSlot>>? {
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