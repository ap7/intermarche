@file:Suppress("TooManyFunctions")

package com.intermarche.moninter.data.network.store

import androidx.annotation.VisibleForTesting
import com.intermarche.moninter.data.network.store.StoreJson.CalendarJson
import com.intermarche.moninter.data.network.store.StoreJson.ContactJson
import com.intermarche.moninter.data.network.store.StoreJson.ServiceJson
import com.intermarche.moninter.data.network.store.StoreJson.StoreNewsJson
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.Store.Address
import com.intermarche.moninter.domain.store.Store.Contact
import com.intermarche.moninter.domain.store.Store.DateSlot
import com.intermarche.moninter.domain.store.Store.ECommerceService
import com.intermarche.moninter.domain.store.Store.ExceptionalDate
import com.intermarche.moninter.domain.store.Store.ExceptionalDate.ExceptionalDateType
import com.intermarche.moninter.domain.store.Store.GeoIdentity
import com.intermarche.moninter.domain.store.Store.OpeningDay
import com.intermarche.moninter.domain.store.Store.Service
import com.intermarche.moninter.domain.store.Store.TimeSlot
import com.intermarche.moninter.domain.store.StoreAutocomplete
import com.intermarche.moninter.domain.store.StoreNews
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import com.intermarche.moninter.utils.capitalize
import com.intermarche.moninter.utils.toZonedDateTime
import org.threeten.bp.DayOfWeek
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalTime
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter
import timber.log.Timber

internal fun StoreJson.toStore(): Store {
    val openingDays = this.calendar?.toOpeningDays().orEmpty()
    val exceptionalDates = this.calendar?.toExceptionalDates().orEmpty()
    return Store(
        id = pos,
        storeCode = storeCode,
        tradeNameLabel = tradeNameLabel.firstWord().lowercase().capitalize(),
        modelLabel = mapModelLabel(eCommerce?.isSatellite, modelLabel),
        address = this.extractAddress(),
        contact = contacts?.toContact(),
        services = eCommerce?.services?.map { it.toService() } ?: emptyList(),
        eCommerceServices = this.eCommerce?.deliveryModes?.toEcommerceServices().orEmpty(),
        openingDays = openingDays,
        distance = distance,
        isPrivate = eCommerce?.isPrivate ?: false,
        isEcommerceOnly = isPhysical?.not() ?: false,
        isPhysical = isPhysical ?: false,
        geoIdentity = geoIdentity?.let {
            GeoIdentity(
                region = it.region,
                countryCode = it.countryCode,
                department = it.department,
                departmentCode = it.departmentCode,
            )
        },
        exceptionalDates = exceptionalDates,
        storeNewsList = mapStoreNews(eCommerce?.configurationStoreJson?.storeNewsJsons),
        isSatellite = eCommerce?.isSatellite ?: false,
        deliversCoordinates = deliversCoordinates ?: true,
        paymentModesPictoUrls = paymentModes?.map { it.pictoUrl }?.takeIf { it.isNotEmpty() },
        gasStation = gasStationInfo?.let {
            Store.GasStation(it.is24)
        },
        storeGroupedServices = groupedServices?.map { serviceJson ->
            Store.ServiceGroup(
                title = serviceJson.title,
                serviceList = serviceJson.serviceList?.map { service ->
                    service.toDomain()
                } ?: emptyList(),
            )
        }?.filter { it.serviceList.isNotEmpty() }?.takeIf { it.isNotEmpty() },
        storeOnlineServices = onlineServices?.map { service ->
            service.toDomain()
        } ?: emptyList(),
    )
}

private fun mapModelLabel(isSatellite: Boolean?, modelLabel: String?) = if (isSatellite == true) {
    modelLabel?.lowercase()?.capitalize() ?: ""
} else {
    modelLabel?.firstWord()?.lowercase()?.capitalize() ?: ""
}

fun StoreAutocompleteJson.toStoreAutocomplete(): StoreAutocomplete {
    return StoreAutocomplete(
        storeId = storeId,
        modelLabel = modelLabel,
        tradeNameLabel = tradeNameLabel,
        address = address.toAddressAutocomplete(),
    )
}

fun StoreAutocompleteJson.AddressAutocompleteJson.toAddressAutocomplete(): StoreAutocomplete.AddressAutocomplete {
    return StoreAutocomplete.AddressAutocomplete(
        catchmentArea = catchmentArea,
        address = address,
        additionalAddress = additionalAddress,
        postCode = postCode,
        longitude = longitude,
        latitude = latitude,
        townLabel = townLabel,
        typeAddress = typeAddress,
        source = source,
        score = score,
        sourceGPS = sourceGPS,
    )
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
    val mainAddress = addresses.filter { it.typeAddress == 1 }.firstOrNull()
    return Address(
        address = mainAddress?.address ?: "",
        additionalAddress = mainAddress?.additionalAddress,
        latLon = LatLon(mainAddress?.latitude ?: .0, mainAddress?.longitude ?: .0),
        postCode = mainAddress?.postCode ?: "",
        region = geoIdentity?.region ?: "",
        townLabel = mainAddress?.townLabel ?: "",
    )
}

private fun StoreJson.StoreServiceJson.toDomain() = Store.StoreService(
    label = label,
    description = description.takeUnless { it.isNullOrBlank() },
    pictoUrl = pictoUrl,
    redirectionUrl = redirectionUrl.takeUnless { it.isNullOrBlank() },
)

internal fun CalendarJson.toOpeningDays(): List<OpeningDay> = openings?.flatMap { storeOpening ->

    storeOpening.daysRepresentation.mapIndexedNotNull { dayOfWeek, isValid ->
        if (isValid == '1') {
            if (!storeOpening.startHour.isNullOrEmpty() && !storeOpening.endHour.isNullOrEmpty()) {
                val timeSlot = TimeSlot(
                    from = storeOpening.startHour.toLocalTime(),
                    to = storeOpening.endHour.toLocalTime(),
                )
                Pair<DayOfWeek, TimeSlot>(DayOfWeek.of(dayOfWeek + 1), timeSlot)
            } else {
                null
            }
        } else {
            Pair<DayOfWeek, TimeSlot?>(DayOfWeek.of(dayOfWeek + 1), null)
        }
    }
}
    .orEmpty()
    .groupBy(keySelector = { it.first }, valueTransform = { it.second })
    .toSortedMap()
    .map { (dayOfWeek, slots) -> OpeningDay(dayOfWeek, slots.mapNotNull { it }) }

internal fun CalendarJson.toExceptionalDates(): List<ExceptionalDate> {
    val mapSlots = mutableMapOf<String, List<TimeSlot?>>()
    val parsedDates = mutableListOf<ExceptionalDate>()

    exceptionalDates
        ?.groupBy { it.startDateISO8601 }
        ?.map {
            var slots = it.value
                .sortedBy { w -> w.startHour }
                .map { v ->
                    if (!v.startHour.isNullOrEmpty() && !v.endHour.isNullOrEmpty()) {
                        TimeSlot(v.startHour.toLocalTime(), v.endHour.toLocalTime())
                    } else {
                        null
                    }
                }.toList()
            mapSlots[it.key.toString()] = slots
        }

    exceptionalDates?.map { dates ->
        var dateSlot: DateSlot? = null
        if (!dates.startDateISO8601.isNullOrEmpty()) {
            val startDateZoned =
                dates.startDateISO8601.toZonedDateTime(exceptionalDateTimeFormatter)
                    .withZoneSameInstant(ZONE_ID_PARIS)
            var endDateZoned = startDateZoned
            if (dates.endDateISO8601 != null) {
                endDateZoned = dates.endDateISO8601.toZonedDateTime(exceptionalDateTimeFormatter)
                    .withZoneSameInstant(ZONE_ID_PARIS)
            }

            dateSlot = DateSlot(
                from = startDateZoned.toLocalDate(),
                to = endDateZoned.toLocalDate(),
            )
        }

        val type = when (dates.exceptionType) {
            "OUVERTURE_EXCEPTIONNELLE" -> ExceptionalDateType.EXCEPTIONAL_OPENING
            "FERMETURE_EXCEPTIONNELLE" -> ExceptionalDateType.EXCEPTIONAL_CLOSING
            else -> {
                Timber.w("Unknown exceptional date '${dates.exceptionType}' could not be mapped.")
                null
            }
        }

        val exDate =
            ExceptionalDate(type, dateSlot, mapSlots[dates.startDateISO8601], dates.isRecurring)

        if (!parsedDates.contains(exDate) &&
            dateSlot != null &&
            (dateSlot.to.isAfter(LocalDate.now()) || dateSlot.to.isEqual(LocalDate.now()))
        ) {
            parsedDates.add(exDate)
        }
    }

    return parsedDates.sortedBy { it.date?.from?.toEpochDay() }
}

internal fun String.firstWord() = split(" ")[0]

@VisibleForTesting
internal fun List<String>.toEcommerceServices(): List<ECommerceService> = this.mapNotNull {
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

/**
 * Quick-made trivial time parser that can manage only "HH*mm"
 */
private fun String.toLocalTime(): LocalTime {
    if (this.length != 5) {
        throw IllegalArgumentException("Unparseable time $this")
    }
    val hour = (this[0] - '0') * 10 + (this[1] - '0')
    val min = (this[3] - '0') * 10 + (this[4] - '0')

    return LocalTime.of(hour, min)
}

fun StoreNewsJson.toStoreNews(): StoreNews? {
    return beginDate?.let {
        val endDateSafe: ZonedDateTime = endDate?.toZonedDateTime(exceptionalDateTimeFormatter)
            ?: kotlin.run {
                val now = ZonedDateTime.now()
                now.plusYears(100)
            }
        if (!news.isNullOrBlank()) {
            StoreNews(
                beginDate = it.toZonedDateTime(exceptionalDateTimeFormatter),
                endDate = endDateSafe,
                isActive = isActive
                    ?: false,
                highestPriority = highestPriority ?: false,
                message = news
                    ?: "",
            )
        } else {
            null
        }
    }
}

fun mapStoreNews(storeNewsJsons: List<StoreNewsJson>?): List<StoreNews> {
    return storeNewsJsons?.mapNotNull { it.toStoreNews() } ?: emptyList()
}

private val exceptionalDateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSZ")
