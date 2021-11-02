package com.intermarche.moninter.domain.store

import android.os.Parcelable
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.StoreStatus
import kotlinx.parcelize.Parcelize
import org.threeten.bp.DayOfWeek
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalTime
import org.threeten.bp.ZonedDateTime

@Parcelize
data class Store(
        val id: String,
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
        val geoIdentity: GeoIdentity? = null,
        var storeNewsList: List<StoreNews>? = emptyList()) : Parcelable {
    @Parcelize
    enum class AccessMode(val value: String) : Parcelable {
        DRIVE("drive"),
        DRIVE24("drive24"),
        PICKUP("pickup"),
        SHIPPING("shipping");

        companion object {
            private val map = AccessMode.values().associateBy(AccessMode::value)
            fun fromValue(type: String) = map[type]
        }
    }

    @Parcelize
    data class Address(val address: String? = "",
                       val additionalAddress: String? = null,
                       val latLon: LatLon,
                       val postCode: String?,
                       val townLabel: String? = "",
                       val region: String? = null) : Parcelable {

        override fun toString() = "$address ${additionalAddress ?: ""}\n${postCode
                ?: ""}  ${townLabel ?: ""}"

    }

    @Parcelize
    data class Contact(val tel: String?,
                       val mail: String?,
                       val fax: String?,
                       val web: String?) : Parcelable

    @Parcelize
    data class Service(val serviceCode: String,
                       val serviceName: String) : Parcelable

    @Parcelize
    data class ECommerceService(val accessMode: AccessMode, val nextSlot: String? = null) : Parcelable

    @Parcelize
    data class OpeningDay(val dayOfWeek: DayOfWeek?,
                          val slots: List<TimeSlot>) : Parcelable

    @Parcelize
    data class ExceptionalDate(val type: ExceptionalDateType?,
                               val date: DateSlot?,
                               val slots: List<TimeSlot?>?,
                               val isRecurring: Boolean) : Parcelable {

        @Parcelize
        enum class ExceptionalDateType(val value: String) : Parcelable {
            EXCEPTIONAL_OPENING("exceptional_opening"),
            EXCEPTIONAL_CLOSING("exceptional_closing");

            companion object {
                private val map = ExceptionalDateType.values().associateBy(ExceptionalDateType::value)
                fun fromValue(type: String) = map[type]
            }
        }
    }

    @Parcelize
    data class TimeSlot(val from: LocalTime,
                        val to: LocalTime) : Parcelable

    @Parcelize
    data class DateSlot(val from: LocalDate,
                        val to: LocalDate) : Parcelable

    @Parcelize
    data class GeoIdentity(val region: String,
                           val departmentCode: String,
                           val department: String,
                           val countryCode: String) : Parcelable

    fun getStoreNews(): String? {
        return storeNewsList?.filter { it.beginDate.isBefore(ZonedDateTime.now()) && it.endDate.isAfter(ZonedDateTime.now()) && it.isActive }?.run {
            (this.firstOrNull { it.highestPriority }
                    ?: this.firstOrNull())?.message
        }
    }

}

@Parcelize
data class StoreNews(val beginDate: ZonedDateTime, val endDate: ZonedDateTime, val isActive: Boolean, val message: String, val highestPriority: Boolean) : Parcelable

class StoreNotSelectedException : Exception()
