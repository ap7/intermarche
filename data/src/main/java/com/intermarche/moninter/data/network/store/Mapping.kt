package com.intermarche.moninter.data.network.store

import android.support.annotation.VisibleForTesting
import com.intermarche.moninter.data.network.store.StoreJson.CalendarJson
import com.intermarche.moninter.data.network.store.StoreJson.ContactJson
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


val storeSourceTimeParser: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.FRANCE)

internal fun StoreJson.toStore(): Store {
    val openingDays = this.calendar?.toOpeningDays().orEmpty()
    return Store(id = pos,
                 tradeNameLabel = tradeNameLabel.firstWord().toLowerCase().capitalize(),
                 modelLabel = modelLabel.firstWord().toLowerCase().capitalize(),
                 address = this.extractAddress(),
                 contact = contacts?.toContact(),
                 services = eCommerce?.services?.map { it.toService() } ?: emptyList(),
                 eCommerceServices = this.eCommerce?.deliveryModes?.toEcommerceServices().orEmpty(),
                 openingDays = openingDays,
                 distance = distance,
                 isPrivate = eCommerce?.isPrivate ?: false)

}

private fun ServiceJson.toService(): Service = Service(serviceCode, serviceName)

private fun List<ContactJson>.toContact(): Contact {
    val mail = firstOrNull { it.code == "mail" }?.value
    val tel = firstOrNull { it.code == "telephone" }?.value
    val fax = firstOrNull { it.code == "fax" }?.value
    val www = firstOrNull { it.code == "site" }?.value

    return Contact(tel, mail, fax, www)
}

private fun StoreJson.extractAddress(): Address {
    val mainAddress = addresses.firstOrNull()
    return Address(address = mainAddress?.address?.toLowerCase()?.capitalize() ?: "",
                   additionalAddress = mainAddress?.additionalAddress?.toLowerCase()?.capitalize(),
                   latLon = LatLon(mainAddress?.latitude ?: .0, mainAddress?.longitude ?: .0),
                   postCode = mainAddress?.postCode ?: "",
                   region = geoIdentity?.region ?: "",
                   townLabel = mainAddress?.townLabel?.toLowerCase()?.capitalize() ?: "")
}

private fun CalendarJson.toOpeningDays(): List<OpeningDay> = openings?.flatMap { storeOpening ->
    val timeSlot = TimeSlot(from = LocalTime.parse(storeOpening.startHour, storeSourceTimeParser),
                            to = LocalTime.parse(storeOpening.endHour, storeSourceTimeParser))
    storeOpening.daysRepresentation.mapIndexedNotNull { dayOfWeek, isValid ->
        if (isValid == '1') {
            Pair<DayOfWeek, TimeSlot>(DayOfWeek.of(dayOfWeek + 1), timeSlot)
        } else {
            null
        }
    }
}
        .orEmpty()
        .groupBy(keySelector = { it.first }, valueTransform = { it.second })
        .toSortedMap()
        .map { (dayOfWeek, slots) -> OpeningDay(dayOfWeek, slots) }

internal fun String.firstWord() = split(" ")[0]

@VisibleForTesting internal fun List<String>.toEcommerceServices(): List<ECommerceService> = this.mapNotNull {
    val accessMode = when (it) {
        "DRIVE", "DRIVE_LIGHT", "DRIVE_SOLO" -> AccessMode.DRIVE
        "CONSIGNE" -> AccessMode.DRIVE24
        "DRIVE_PIETON" -> AccessMode.PICKUP
        "A_DOMICILE" -> AccessMode.SHIPPING
        else -> {
            Timber.w("Unknown access mode '$it' could not be mapped.")
            null
        }
    }
    accessMode?.let { ECommerceService(it) }
}