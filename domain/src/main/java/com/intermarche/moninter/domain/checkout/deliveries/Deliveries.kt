package com.intermarche.moninter.domain.checkout.deliveries

import android.os.Parcelable
import androidx.annotation.Keep
import com.intermarche.moninter.domain.CommonConflictFoundException
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.checkout.CheckoutConflicts
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import kotlinx.parcelize.Parcelize
import org.threeten.bp.LocalDate
import org.threeten.bp.ZonedDateTime

@Keep
@Parcelize
data class Deliveries(
    val amount: Double,
    val itemsCount: Int,
    val valuations: SynchronizedItems.Valorization?,
    val itmDeliveryMethods: DeliveryMethods? = null,
    val mkpDeliveryMethods: Map<SynchronizedItems.CartSeller, List<SynchronizedItems.Delivery.Package>>? = null,
    val mkpDeliveries: List<MkpDelivery>?,
    val defaultPaymentTypes: List<DeliveryMethod.PaymentOption.Type>? = null,
    val conflict: CheckoutConflicts?
) : Parcelable {
    val isNonBlockingConflict: Boolean get() = conflict?.isCommonError == true &&
        (itmDeliveryMethods != null || mkpDeliveryMethods?.keys?.isNotEmpty() == true)

    @Keep
    @Parcelize
    data class MkpDelivery(
        val cart: SynchronizedItems.Cart,
        val packages: List<SynchronizedItems.Delivery.Package>
    ) : Parcelable

    @Keep
    @Parcelize
    data class Day(val date: LocalDate, val timeSlots: List<TimeSlot>) : Parcelable

    @Keep
    @Parcelize
    data class TimeSlot(
        val start: ZonedDateTime,
        val end: ZonedDateTime,
        val id: Int,
        val minCosts: Double?,
        val deliveryCosts: List<DeliveryCosts>,
        val available: Boolean
    ) : Parcelable

    @Keep
    @Parcelize
    data class DeliveryCosts(
        val cost: Double,
        val volumeCost: Double?,
        val housingCost: Double?,
        val totalCost: Double
    ) : Parcelable
}

class DeliveriesConflictFoundException(
    val deliveries: Deliveries,
    errorBody: String?,
    throwable: Throwable,
    message: String = ""
) : CommonConflictFoundException(errorBody, throwable, message)
