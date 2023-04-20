package com.intermarche.moninter.domain.checkout.deliveries

import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.product.ITM_SELLER_NAME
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
        cart = SynchronizedItems.Cart(
            cartId = null,
            lotProductsList = emptyList(),
            animations = emptyList(),
            valorization = null,
            items = emptyList(),
            acceptsSubstitution = true,
            cartType = SynchronizedItems.CartType.PDV,
            amount = 50.0,
            numberItems = 0,
            seller = SynchronizedItems.CartSeller(
                id = ITM_SELLER_ID,
                name = ITM_SELLER_NAME,
                amount = 0.0
            ),
            conflict = null,
            delivery = null,
            volume = 0.0
        ),
    ),
    mkpDeliveries = null,
    conflict = null,
    synchronizeDateTime = ZonedDateTime.now(ZoneId.of("Europe/Paris"))
)

fun Deliveries.setDeliveryMethodFixture(deliveryMethod: DeliveryMethod): Deliveries {
    return itmDeliveryMethods?.deliveryMethods?.toMutableMap()?.let { deliveryMethods ->
        deliveryMethods[deliveryMethod.accessMode] = deliveryMethod

        copy(itmDeliveryMethods = itmDeliveryMethods?.copy(deliveryMethods = deliveryMethods))
    } ?: this
}

fun Deliveries.setItmAmount(amount: Double): Deliveries {
    return itmDeliveryMethods?.cart?.let { cart ->
        copy(
            itmDeliveryMethods = itmDeliveryMethods?.copy(
                cart = cart.copy(amount = amount)
            )
        )
    } ?: this
}
