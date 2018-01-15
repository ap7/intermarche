package com.intermarche.moninter.domain.checkout

import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode
import org.parceler.Parcel
import org.parceler.ParcelConstructor
import org.threeten.bp.LocalDate

data class CheckoutMethods(
        val isLoyaltyActive: Boolean,
        val isDiscountActive: Boolean,
        val deliveryMethods: Map<AccessMode, DeliveryMethod>
)

data class DeliveryMethod(
        val accessMode: Store.AccessMode,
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
        val paymentsList: List<PaymentMethod>,
        val hasMobileParking: Boolean) {


    data class PaymentMethod(val paymentMethod: String?,
                             val type: String?,
                             val isBlockingOrderAmount: Boolean,
                             val maxOrderAmount: Double,
                             val isBlockingFirstOrderAmount: Boolean,
                             val maxFirstOrderAmount: Double,
                             val isBlockingAlcoholOrderAmount: Boolean,
                             val maxAlcoholOrderAmount: Double,
                             val paymentCardList: List<String>)

    data class Day(val date: LocalDate, val timeSlots: List<TimeSlot>)

    @Parcel(Parcel.Serialization.BEAN)
    data class TimeSlot @ParcelConstructor constructor(val date: LocalDate,
                                                       val start: String,
                                                       val end: String,
                                                       val id: Int?,
                                                       val fees: Double,
                                                       val type: TimeSlotPeriodType,
                                                       val status: TimeSlotStatus,
                                                       val freeShipping: Boolean)

    enum class TimeSlotStatus(val status: String) {
        AVAILABLE("available"),
        UNAVAILABLE("unavailable"),
        FULL("full"),
        HOLIDAY("holiday");

        companion object {
            private val map = TimeSlotStatus.values().associateBy(TimeSlotStatus::status)
            fun fromString(status: String) = map[status]
        }
    }

    enum class TimeSlotPeriodType(val periodType: String) {
        NORMAL("PeriodeNormale"),
        INCREASED("PeriodeMajoree"),
        PROMO("PeriodePromo");

        companion object {
            private val map = TimeSlotPeriodType.values().associateBy(TimeSlotPeriodType::periodType)
            fun fromString(periodType: String) = map[periodType]
        }
    }
}

data class Fee(val type: Type, val value: Amount) {
    enum class Type { PREPARATION, DELIVERY, VOLUME, LOCATION }
}

data class Amount(val value: Double, val isFree: Boolean = false)
