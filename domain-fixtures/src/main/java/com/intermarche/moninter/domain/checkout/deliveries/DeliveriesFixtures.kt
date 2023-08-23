package com.intermarche.moninter.domain.checkout.deliveries

import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.cart.itmCartFixture
import com.intermarche.moninter.domain.checkout.CheckoutConflicts
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.domain.store.delivery.DeliveryMethods
import org.threeten.bp.ZoneId
import org.threeten.bp.ZonedDateTime

val deliveriesFixtures = Deliveries(
    amount = 50.0,
    itemsCount = 0,
    valuations = null,
    itmDeliveryMethods = DeliveryMethods(
        deliveryMethods = mapOf(Store.AccessMode.DRIVE to deliveryMethodFixture),
        cart = itmCartFixture,
    ),
    mkpDeliveries = null,
    conflict = null,
    synchronizeDateTime = ZonedDateTime.now(ZoneId.of("Europe/Paris")),
)

fun Deliveries.setDeliveryMethodFixture(deliveryMethod: DeliveryMethod): Deliveries {
    return itmDeliveryMethods?.deliveryMethods?.toMutableMap()?.let { deliveryMethods ->
        deliveryMethods[deliveryMethod.accessMode] = deliveryMethod

        copy(itmDeliveryMethods = itmDeliveryMethods?.copy(deliveryMethods = deliveryMethods))
    } ?: this
}

fun Deliveries.setItmAmountFixture(amount: Double): Deliveries {
    return itmDeliveryMethods?.cart?.let { cart ->
        copy(
            itmDeliveryMethods = itmDeliveryMethods?.copy(
                cart = cart.copy(amount = amount),
            ),
        )
    } ?: this
}

fun Deliveries.setItmCartFixture(cart: SynchronizedItems.Cart): Deliveries {
    return itmDeliveryMethods?.let { itmDeliveryMethods ->
        copy(itmDeliveryMethods = itmDeliveryMethods.copy(cart = cart))
    } ?: this
}

fun Deliveries.setConflictFixture(conflict: CheckoutConflicts): Deliveries {
    return copy(conflict = conflict)
}
