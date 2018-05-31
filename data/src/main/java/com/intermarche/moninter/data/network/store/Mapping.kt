package com.intermarche.moninter.data.network.store

import com.intermarche.moninter.data.network.store.StoreDetailsJson.ScheduleJson
import com.intermarche.moninter.data.network.store.StoreDetailsJson.StoreDetailsServiceJson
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
import timber.log.Timber
import java.util.Locale


internal fun StoreJson.AddressJson.toAddress() = Address(address = address.toLowerCase().capitalize(),
                                                         additionalAddress = additionalAddress?.toLowerCase()?.capitalize(),
                                                         latLon = LatLon(latitude, longitude),
                                                         postCode = postCode,
                                                         townLabel = townLabel.toLowerCase().capitalize(),
                                                         region = region?.toLowerCase()?.capitalize())

internal fun ServiceJson.toService() = Service(serviceCode = serviceCode,
                                               serviceName = serviceName)

val storeSourceTimeParser: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.FRANCE)

internal fun StoreJson.TimeSlotJson.toTimeSlot() = TimeSlot(from = LocalTime.parse(from, storeSourceTimeParser),
                                                            to = LocalTime.parse(to, storeSourceTimeParser))

internal fun ContactJson.toContact() = Contact(tel = tel,
                                               mail = mail,
                                               fax = fax,
                                               mobile = mobile)

internal fun StoreJson.toStore(): Store {
    val openingDays = openingDays.toModel()
    return Store(id = pos,
                 tradeNameLabel = tradeNameLabel.firstWord().toLowerCase().capitalize(),
                 modelLabel = modelLabel.firstWord().toLowerCase().capitalize(),
                 address = address.toAddress(),
                 contact = contact?.toContact(),
                 services = services?.map { it.toService() } ?: emptyList(),
                 eCommerceServices = eCommerceServices?.filter { it.toAccessMode() != null }?.map { ECommerceService(it.toAccessMode()!!) }
                         ?: emptyList(),
                 openingDays = openingDays,
                 distance = distance,
                 isPrivate = isPrivate ?: false)

}

private fun List<OpeningDayJson>?.toModel(): List<OpeningDay> =
        this
                ?.groupBy { it.day }
                ?.map { (jsonDay, openingDaysJson) ->
                    OpeningDay(jsonDay.toDayOfWeek(), openingDaysJson.flatMap { it.slots }.map { it.toTimeSlot() })
                }.orEmpty()

private fun String.toDayOfWeek(): DayOfWeek = DayOfWeek.valueOf(this.toUpperCase())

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
        arrayOf("lundi", "mardi", "mercredi", "jeudi", "vendredi", "samedi", "dimanche")
                .zip(DayOfWeek.values())
                .map { (dayStr, dayOfWeek) ->
                    OpeningDay(dayOfWeek, schedule[dayStr].toTimeSlots())
                }
    }.orEmpty()

    return Store(
            id = id,
            tradeNameLabel = enseigne.firstWord().toLowerCase().capitalize(),
            modelLabel = vocation.firstWord().toLowerCase().capitalize(),
            address = Address(address1, address2, LatLon(lat, long), zipCode, city, region),
            services = services.toServices(),
            contact = Contact(tel = tel, mail = email, fax = fax, mobile = null),
            eCommerceServices = activeDeliveryMethods.toEcommerceServices(),
            openingDays = openingDays,
            distance = null)
}

private fun List<String>?.toEcommerceServices(): List<ECommerceService> = this?.mapNotNull {
    val accessMode = when (it) {
        "DRIVE" -> AccessMode.DRIVE
        "DRIVE_24" -> AccessMode.DRIVE24
        "DRIVE_PIETON" -> AccessMode.PICKUP
        "A_DOMICILE" -> AccessMode.SHIPPING
        else -> {
            Timber.w("Unknown access mode '$it' could not be mapped.")
            null
        }
    }
    accessMode?.let { ECommerceService(it) }
}.orEmpty()

private fun List<StoreDetailsServiceJson>?.toServices(): List<Service> = this
        ?.map { Service(it.code, it.label ?: "") }
        .orEmpty()

val scheduleSourceTimeParser: DateTimeFormatter = DateTimeFormatter.ofPattern("HH'h'mm", Locale.FRANCE)

private fun ScheduleJson?.toTimeSlots(): List<TimeSlot> {
    return this?.let {
        try {
            when {
                morningStart.isEmpty() && afternoonStart.isEmpty() -> listOf()
                morningEnd.isEmpty() && morningStart.isNotEmpty() -> { //One slot full day
                    listOf(TimeSlot(from = LocalTime.parse(morningStart, scheduleSourceTimeParser),
                                    to = LocalTime.parse(afternoonEnd, scheduleSourceTimeParser)))
                }
                morningEnd.isEmpty() && morningStart.isEmpty() -> { //Afternoon only
                    listOf(TimeSlot(from = LocalTime.parse(afternoonStart, scheduleSourceTimeParser),
                                    to = LocalTime.parse(afternoonEnd, scheduleSourceTimeParser)))
                }
                afternoonEnd.isEmpty() -> { //Morning only
                    listOf(TimeSlot(from = LocalTime.parse(morningStart, scheduleSourceTimeParser),
                                    to = LocalTime.parse(morningEnd, scheduleSourceTimeParser)))
                }
                else -> {
                    listOf(TimeSlot(from = LocalTime.parse(morningStart, scheduleSourceTimeParser),
                                    to = LocalTime.parse(morningEnd, scheduleSourceTimeParser)),
                           TimeSlot(from = LocalTime.parse(afternoonStart, scheduleSourceTimeParser),
                                    to = LocalTime.parse(afternoonEnd, scheduleSourceTimeParser)))
                }
            }
        } catch (e: Exception) {
            Timber.e("Error in parsing schedule time slots : $e")
            listOf<TimeSlot>()
        }
    } ?: listOf()
}
