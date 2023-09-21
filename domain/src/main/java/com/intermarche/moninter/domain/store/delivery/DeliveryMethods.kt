package com.intermarche.moninter.domain.store.delivery

import android.os.Parcelable
import androidx.annotation.Keep
import com.intermarche.moninter.domain.account.address.AddressAutoComplete
import com.intermarche.moninter.domain.account.address.UserAddress
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.cart.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.domain.checkout.CheckoutConflicts
import com.intermarche.moninter.domain.checkout.deliveries.Deliveries
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode
import kotlinx.parcelize.Parcelize
import org.threeten.bp.LocalDate
import org.threeten.bp.ZonedDateTime

@Parcelize
@Keep
data class DeliveryMethods(
    val isLoyaltyActive: Boolean = false,
    val isDiscountActive: Boolean = false,
    val deliveryMethods: Map<AccessMode, DeliveryMethod> = mapOf(),
    val shoppingCart: FilledSynchronizedItems? = null,
    val cart: SynchronizedItems.Cart,
    val conflict: CheckoutConflicts? = null,
) : Parcelable

@Parcelize
@Keep
data class DeliveryMethod(
    val accessMode: AccessMode,
    val deliveryType: DeliveryType,
    val serviceStatus: ServiceStatus?,
    val volumeFees: Double,
    val locationFees: Double,
    val minAmount: Double,
    val maxVolume: Double?,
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
    val floorType: Int,
    val hasVolumeExtraCost: Boolean,
    val volumeExtraCostAmount: Double,
    val volumeExtraCost: Int,
    @Deprecated("Replaced by propertie 'days' with FF new_timeslots")
    val daysList: List<Day>,
    val days: List<Deliveries.Day>,
    val paymentsList: List<PaymentOption>,
    val exceptionalPayments: List<PaymentOption>? = null,
    val hasMobileParking: Boolean,
    val isMovingForThePlanet: Boolean,
    val serviceProvidersMetaData: List<ServiceProviderMetaData>? = null,
    val pickupAddress: Store.Address?,
    val shippingAddress: UserAddress?,
    val error: Error? = null,
) : Parcelable {
    fun availableTimeslots(): List<TimeSlot> {
        return daysList.flatMap { it.timeSlots }
            .filter { it.status == TimeSlot.Status.AVAILABLE }
    }

    fun availableTimeslotsCount(): Int {
        return days.flatMap { it.timeSlots }.count { it.available }
    }

    fun firstAvailableTimeSlot(): Deliveries.TimeSlot? {
        return days.flatMap { it.timeSlots }.firstOrNull { it.available }
    }

    fun lastAvailableTimeSlot(): Deliveries.TimeSlot? {
        return days.flatMap { it.timeSlots }.lastOrNull { it.available }
    }

    @Keep
    enum class ServiceStatus { ACTIVE, TEMPORARILY_UNAVAILABLE, IS_NOT_SERVED }

    @Keep
    @Parcelize
    data class PaymentOption(
        val type: Type,
        val methods: List<Method>,
        val isExceptional: Boolean = false,
        val acceptedPaymentCards: List<PaymentCard>? = null,
    ) : Parcelable {
        @Keep
        enum class Type { TERMINAL, ONLINE, PICKUP, DELIVERY, PAYPAL }

        @Keep
        enum class Method { CARD, CHECK, PAYPAL }

        @Keep
        enum class PaymentCard { CB, VISA, MASTERCARD, AMEX, ELECTRON }
    }

    @Keep
    @Parcelize
    data class Day(val date: LocalDate, val timeSlots: List<TimeSlot>) : Parcelable {

        fun getClosedRayons(): List<RayonTimeSlot> {
            return timeSlots.flatMap {
                it.rayonTimeSlots ?: emptyList()
            }.filter {
                it.open == false
            }.distinctBy {
                it.id
            }
        }
    }

    @Keep
    @Parcelize
    data class TimeSlot(
        val start: ZonedDateTime,
        val end: ZonedDateTime,
        val id: Int,
        val fees: Double,
        val minFees: Double? = null,
        val serviceProviders: List<ServiceProvider> = emptyList(),
        val type: PeriodType,
        val status: Status,
        val rayonTimeSlots: List<RayonTimeSlot> = emptyList(),
        val freeShipping: Boolean,
    ) : Parcelable {
        @Keep
        enum class PeriodType { NORMAL, INCREASED, PROMO }

        @Keep
        enum class Status { AVAILABLE, UNAVAILABLE, FULL, HOLIDAY }
    }

    @Keep
    @Parcelize
    data class ServiceProvider(
        val id: String,
        val minFees: Double?,
        val privateData: String?,
        val deliveryCost: DeliveryCost,
    ) : Parcelable

    @Keep
    @Parcelize
    data class ServiceProviderMetaData(
        val idServiceProvider: String,
        val image: String?,
        val label: String?,
        val description: String?,
        val partnerType: PartnerType?,
    ) : Parcelable

    @Keep
    @Parcelize
    data class RayonTimeSlot(
        val id: Int,
        val labelRayon: String?,
        val productsIds: List<String>?,
        val open: Boolean?,
    ) : Parcelable

    @Keep
    @Parcelize
    data class DeliveryCost(
        val locationFees: Double,
        val volumeFees: Double,
        val totalCost: Double,
        val cost: Double,
    ) : Parcelable

    @Keep
    sealed class Error : Parcelable {
        @Keep
        @Parcelize
        data class MinimumOrderAmount(val minimumOrderAmount: Double, val amount: Double) : Error()

        @Keep
        @Parcelize
        object Unavailable : Error()

        @Keep
        @Parcelize
        object Full : Error()

        @Keep
        @Parcelize
        data class VolumeConflict(val authorizedVolume: Int) : Error()

        @Keep
        @Parcelize
        data class AuthorizedPaymentTypes(val authorizedPaymentTypes: List<PaymentOption.Type>) :
            Error()

        @Keep
        @Parcelize
        object NoShippingAddress : Error()

        @Keep
        @Parcelize
        object ShippingAddressNotServed : Error()

        @Keep
        @Parcelize
        data class AddressNeedsRectification(val suggestions: List<AddressAutoComplete>) : Error()

        @Keep
        @Parcelize
        data class CumbersomeProducts(val items: List<ShoppingCart.Item>) : Error()
    }
}

@Parcelize
@Keep
data class NextTimeSlot(
    val timeSlot: DeliveryMethod.TimeSlot,
    val accessMode: AccessMode,
    val firstOrderFreeDelivery: Boolean = false,
    val freeDeliveryThresholdAmount: Double? = null,
    val existExtraCost: Boolean = true,
    val existIncreasedPricing: Boolean = true,
) : Parcelable

@Keep
data class Fee(val type: Type, val amount: Amount) {
    @Keep
    enum class Type { PREPARATION, DELIVERY, VOLUME, LOCATION }
}

@Keep
data class Amount(val value: Double, val isFree: Boolean = false)

@Keep
enum class PartnerType {
    INTERNE, COLLABORATIF, PROFESSIONNEL
}

@Keep
enum class DeliveryType {
    DOMICILE, DRIVEPIETON, DRIVE, DRIVELIGHT, DRIVESOLO, DRIVE24;

    fun toAccessMode(): AccessMode = when (this) {
        DRIVE, DRIVESOLO, DRIVELIGHT -> AccessMode.DRIVE
        DRIVE24 -> AccessMode.DRIVE24
        DRIVEPIETON -> AccessMode.PICKUP
        DOMICILE -> AccessMode.SHIPPING
    }
}
