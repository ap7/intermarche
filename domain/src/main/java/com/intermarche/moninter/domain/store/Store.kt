package com.intermarche.moninter.domain.store

import android.os.Parcelable
import androidx.annotation.Keep
import com.intermarche.moninter.utils.nullIfEmpty
import kotlinx.parcelize.Parcelize
import org.threeten.bp.DayOfWeek
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalTime
import org.threeten.bp.ZonedDateTime

@Parcelize
@Keep
data class Store(
    val id: String,
    val storeCode: String?,
    val tradeNameLabel: String,
    val modelLabel: String,
    val contact: Contact?,
    val address: Address,
    val services: List<Service>,
    val eCommerceServices: List<ECommerceService>,
    val openingDays: List<OpeningDay>,
    val exceptionalDates: List<ExceptionalDate>?,
    val distance: Int?,
    val isPrivate: Boolean = false,
    val isEcommerceOnly: Boolean = false,
    val isPhysical: Boolean = false,
    val geoIdentity: GeoIdentity? = null,
    var storeNewsList: List<StoreNews>? = emptyList(),
    val isSatellite: Boolean = false,
    val deliversCoordinates: Boolean = false,
    val paymentModesPictoUrls: List<String>? = emptyList(),
    val gasStation: GasStation? = null,
    val storeGroupedServices: List<ServiceGroup>? = emptyList(),
    val storeOnlineServices: List<StoreService>? = emptyList(),
) : Parcelable {
    @Parcelize
    @Keep
    enum class AccessMode(val value: String) : Parcelable {
        DRIVE("DRIVE"),
        DRIVE24("CONSIGNE"),
        PICKUP("DRIVE_PIETON"),
        SHIPPING("A_DOMICILE"),
    }

    @Parcelize
    @Keep
    data class GasStation(
        val isGasStation24: Boolean,
    ) : Parcelable

    @Parcelize
    @Keep
    data class ServiceGroup(
        val title: String,
        val serviceList: List<StoreService>,
    ) : Parcelable

    @Parcelize
    @Keep
    data class StoreService(
        val label: String,
        val description: String?,
        val pictoUrl: String,
        val redirectionUrl: String?,
    ) : Parcelable

    @Parcelize
    @Keep
    data class Address(
        val additionalAddress: String? = null,
        val address: String? = "",
        val latLon: LatLon,
        val postCode: String?,
        val townLabel: String? = "",
        val region: String? = null,
    ) : Parcelable {

        override fun toString() = "$address ${additionalAddress ?: ""}\n" +
            "${postCode ?: ""}  ${townLabel ?: ""}"

        fun toMultilineFormat() = "$address" +
            (additionalAddress?.trim().nullIfEmpty()?.let { "\n$it" } ?: "") +
            "\n${postCode ?: ""}  ${townLabel ?: ""}"

        fun asOneLine() =
            "$address ${additionalAddress ?: ""} ${postCode ?: ""} ${townLabel ?: ""}"
    }

    @Parcelize
    @Keep
    data class Contact(
        val tel: String?,
        val mail: String?,
        val fax: String?,
        val web: String?,
    ) : Parcelable

    @Parcelize
    @Keep
    data class Service(
        val serviceCode: String,
        val serviceName: String,
    ) : Parcelable

    @Parcelize
    @Keep
    data class ECommerceService(val accessMode: AccessMode, val nextSlot: String? = null) :
        Parcelable

    @Parcelize
    @Keep
    data class OpeningDay(
        val dayOfWeek: DayOfWeek?,
        val slots: List<TimeSlot>,
    ) : Parcelable

    @Parcelize
    @Keep
    data class ExceptionalDate(
        val type: ExceptionalDateType?,
        val date: DateSlot?,
        val slots: List<TimeSlot?>?,
        val isRecurring: Boolean,
    ) : Parcelable {

        @Parcelize
        @Keep
        enum class ExceptionalDateType(val value: String) : Parcelable {
            EXCEPTIONAL_OPENING("exceptional_opening"),
            EXCEPTIONAL_CLOSING("exceptional_closing"),
            ;

            companion object {
                private val map =
                    ExceptionalDateType.values().associateBy(ExceptionalDateType::value)

                fun fromValue(type: String) = map[type]
            }
        }
    }

    @Parcelize
    @Keep
    data class TimeSlot(
        val from: LocalTime,
        val to: LocalTime,
    ) : Parcelable

    @Parcelize
    @Keep
    data class DateSlot(
        val from: LocalDate,
        val to: LocalDate,
    ) : Parcelable

    @Parcelize
    @Keep
    data class GeoIdentity(
        val region: String,
        val departmentCode: String,
        val department: String,
        val countryCode: String,
    ) : Parcelable

    fun getStoreNews(): String? {
        return storeNewsList?.filter {
            it.beginDate.isBefore(ZonedDateTime.now()) && it.endDate.isAfter(
                ZonedDateTime.now(),
            ) && it.isActive
        }?.run {
            (
                this.firstOrNull { it.highestPriority }
                    ?: this.firstOrNull()
                )?.message
        }
    }
}

@Parcelize
@Keep
data class StoreNews(
    val beginDate: ZonedDateTime,
    val endDate: ZonedDateTime,
    val isActive: Boolean,
    val message: String,
    val highestPriority: Boolean,
) : Parcelable

@Keep
data class City(
    val city: String,
    val postalCode: String,
)

@Keep
data class CityEligibility(
    val id: Int,
    val isEligible: Boolean,
)

class StoreNotSelectedException : Exception()

fun Store.formatPdvAddress() = address.address + " " + address.postCode + " " + address.townLabel

fun Store.containsGasStationServices() = gasStation != null

fun Store.hasGasStation24() = gasStation?.isGasStation24 == true
