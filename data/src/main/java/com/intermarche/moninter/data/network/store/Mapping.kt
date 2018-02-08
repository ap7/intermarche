package com.intermarche.moninter.data.network.store

import com.intermarche.moninter.data.network.store.StoreDetailsJson.ScheduleJson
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
import org.threeten.bp.DayOfWeek
import org.threeten.bp.LocalTime
import org.threeten.bp.format.DateTimeFormatter
import java.util.Locale


internal fun StoreJson.AddressJson.toAddress() = Address(address = address.toLowerCase().capitalize(),
                                                         additionalAddress = additionalAddress?.toLowerCase()?.capitalize(),
                                                         latLon = LatLon(latitude, longitude),
                                                         postCode = postCode,
                                                         townLabel = townLabel.toLowerCase().capitalize(),
                                                         region = region?.toLowerCase()?.capitalize())

internal fun ServiceJson.toService() = Service(serviceCode = serviceCode,
                                               serviceName = serviceName)

internal fun OpeningDayJson.toOpeningDay() = OpeningDay(day = day,
                                                        slots = slots.map { it.toTimeSlot() })

internal fun StoreJson.TimeSlotJson.toTimeSlot() = TimeSlot(from = from,
                                                            to = to)

internal fun ContactJson.toContact() = Contact(tel = tel,
                                               mail = mail,
                                               fax = fax,
                                               mobile = mobile)

internal fun StoreJson.toStore(): Store {
    val openingDays = openingDaysToMap()
    return Store(id = pos,
                 tradeNameLabel = tradeNameLabel.firstWord().toLowerCase().capitalize(),
                 modelLabel = modelLabel.firstWord().toLowerCase().capitalize(),
                 address = address.toAddress(),
                 contact = contact?.toContact(),
                 services = services?.map { it.toService() } ?: emptyList(),
                 eCommerceServices = eCommerceServices?.filter { it.toAccessMode() != null }?.map { ECommerceService(it.toAccessMode()!!) } ?: emptyList(),
                 openingDays = openingDays,
                 distance = distance)

}

private fun StoreJson.openingDaysToMap(): LinkedHashMap<String, MutableList<TimeSlot>>? {
    if (openingDays == null || openingDays.isEmpty()) return null
    return openingDays.fold(linkedMapOf()) { acc, openingDay ->
        val openingDayKey = openingDay.day.toLowerCase()
        acc.apply {
            if (acc.containsKey(openingDayKey)) {
                acc[openingDayKey]?.addAll(openingDay.toOpeningDay().slots)
            } else {
                acc.put(openingDayKey, openingDay.toOpeningDay().slots.toMutableList())
            }
        }
    }
}

internal fun String?.toAccessMode(): AccessMode? = when (this) {
    "D" -> AccessMode.DRIVE
    "D24" -> AccessMode.DRIVE24
    "DP" -> AccessMode.PICKUP
    "LAD" -> AccessMode.SHIPPING
    else -> null
}

internal fun String.firstWord() = split(" ")[0]

internal fun StoreDetailsJson.toStore(): Store {
    val openingDays = schedules?.let { schedule ->
        val sourceTimeParser = DateTimeFormatter.ofPattern("HH'h'mm", Locale.FRANCE)
        val destTimeParser = DateTimeFormatter.ofPattern("HH':'mm", Locale.FRANCE)
        arrayOf("lundi", "mardi", "mercredi", "jeudi", "vendredi", "samedi", "dimanche")
                .zip(DayOfWeek.values().map { it.name.toLowerCase() })
                .map { (dayFrench, dayEnglish) ->
                    dayEnglish to schedule[dayFrench].toTimeSlots(sourceTimeParser, destTimeParser)
                }
                .filter { (_, timeSlots) -> timeSlots.isNotEmpty() }
                .fold(LinkedHashMap<String, MutableList<TimeSlot>>()) { openingDays, (day, timeSlots) ->
                    openingDays.apply { put(day, timeSlots) }
                }
    }

    return Store(
            id = id,
            tradeNameLabel = enseigne,
            modelLabel = vocation.toLowerCase().capitalize(),
            address = Address(address1, address2, LatLon(lat, long), zipCode, city, region),
            services = emptyList(),
            contact = Contact(tel = tel, mail = email, fax = fax, mobile = null),
            eCommerceServices = emptyList(),
            openingDays = openingDays,
            distance = null)
}

private fun ScheduleJson?.toTimeSlots(sourceTimeParser: DateTimeFormatter, destTimeParser: DateTimeFormatter): MutableList<TimeSlot> {
    return this?.let {
        try {
            when {
                morningStart.isEmpty() && afternoonStart.isEmpty() -> mutableListOf()
                morningEnd.isEmpty() -> {
                    mutableListOf(TimeSlot(from = destTimeParser.format(LocalTime.parse(morningStart, sourceTimeParser)),
                                           to = destTimeParser.format(LocalTime.parse(afternoonEnd, sourceTimeParser))))
                }
                afternoonEnd.isEmpty() -> {
                    mutableListOf(TimeSlot(from = destTimeParser.format(LocalTime.parse(morningStart, sourceTimeParser)),
                                           to = destTimeParser.format(LocalTime.parse(morningEnd, sourceTimeParser))))
                }
                else -> {
                    mutableListOf(TimeSlot(from = destTimeParser.format(LocalTime.parse(morningStart, sourceTimeParser)),
                                           to = destTimeParser.format(LocalTime.parse(morningEnd, sourceTimeParser))),
                                  TimeSlot(from = destTimeParser.format(LocalTime.parse(afternoonStart, sourceTimeParser)),
                                           to = destTimeParser.format(LocalTime.parse(afternoonEnd, sourceTimeParser))))
                }
            }
        } catch (e: Exception) {
            mutableListOf<TimeSlot>()
        }
    } ?: mutableListOf()
}