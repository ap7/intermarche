package com.intermarche.moninter.domain.store.delivery

import com.intermarche.moninter.domain.store.Store.AccessMode
import org.parceler.Parcel
import org.parceler.ParcelConstructor
import org.parceler.ParcelProperty
import org.threeten.bp.LocalDate
import org.threeten.bp.ZonedDateTime

data class DeliveryMethods(
        val isLoyaltyActive: Boolean,
        val isDiscountActive: Boolean,
        val deliveryMethods: Map<AccessMode, DeliveryMethod>
)

@Parcel(Parcel.Serialization.BEAN)
data class DeliveryMethod @ParcelConstructor constructor(
        val accessMode: AccessMode,
        val serviceStatus: String?,
        val volumeFees: Double,
        val locationFees: Double,
        val minAmount: Double,
        val firstDeliveryMsg: String?,
        val smallCartThreshold: Int,
        val bigCartThreshold: Int,
        val smallCartNormalPricing: Double,
        val normalCartNormalPricing: Double,
        val bigCartNormalPricing: Double,
        val smallCartIncreasedPricing: Double,
        val normalCartIncreasedPricing: Double,
        val bigCartIncreasedPricing: Double,
        val smallCartPromoPricing: Double,
        val normalCartPromoPricing: Double,
        val bigCartPromoPricing: Double,
        val hasLocationExtraCost: Boolean,
        val locationExtraCostAmount: Double,
        val floorType: Int?,
        val hasVolumeExtraCost: Boolean,
        val volumeExtraCostAmount: Double,
        val daysList: List<Day>,
        val paymentsList: List<PaymentOption>,
        val hasMobileParking: Boolean) {

    @Parcel(Parcel.Serialization.BEAN)
    data class PaymentOption @ParcelConstructor constructor(val method: Method,
                                                            val type: Type,
                                                            @ParcelProperty("blockingOrderAmount")
                                                            val isBlockingOrderAmount: Boolean,
                                                            val maxOrderAmount: Double,
                                                            @ParcelProperty("blockingFirstOrderAmount")
                                                            val isBlockingFirstOrderAmount: Boolean,
                                                            val maxFirstOrderAmount: Double,
                                                            @ParcelProperty("blockingAlcoholOrderAmount")
                                                            val isBlockingAlcoholOrderAmount: Boolean,
                                                            val maxAlcoholOrderAmount: Double,
                                                            val paymentCardList: List<String>) {
        enum class Type { TERMINAL, ONLINE, PICKUP, DELIVERY }
        enum class Method { CARD, CHECK }
    }

    @Parcel(Parcel.Serialization.BEAN)
    data class Day @ParcelConstructor constructor(val date: LocalDate, val timeSlots: List<TimeSlot>)

    @Parcel(Parcel.Serialization.BEAN)
    data class TimeSlot @ParcelConstructor constructor(val start: ZonedDateTime,
                                                       val end: ZonedDateTime,
                                                       val id: Int,
                                                       val fees: Double,
                                                       val type: PeriodType,
                                                       val status: Status,
                                                       val freeShipping: Boolean) {
        enum class PeriodType { NORMAL, INCREASED, PROMO }
        enum class Status { AVAILABLE, UNAVAILABLE, FULL, HOLIDAY }
    }
}

data class Fee(val type: Type, val amount: Amount) {
    enum class Type { PREPARATION, DELIVERY, VOLUME, LOCATION }
}

data class Amount(val value: Double, val isFree: Boolean = false)