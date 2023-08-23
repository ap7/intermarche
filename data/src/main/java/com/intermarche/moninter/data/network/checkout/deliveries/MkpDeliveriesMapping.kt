package com.intermarche.moninter.data.network.checkout.deliveries

import com.intermarche.moninter.data.network.cart.shippingTypeToEnum
import com.intermarche.moninter.data.network.cart.toDomain
import com.intermarche.moninter.data.network.cart.toItem
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.checkout.deliveries.Deliveries

fun CartDeliveryResponseJson.CartResponseJson.toMkpDelivery(): Deliveries.MkpDelivery {
    return Deliveries.MkpDelivery(
        cart = toMkpCart(),
        packages = delivery?.packages?.map { it.toDomain() } ?: emptyList(),
    )
}

private fun CartDeliveryResponseJson.PackageJson.toDomain() = SynchronizedItems.Delivery.Package(
    leadTimeToShip = leadTimeToShip,
    allowedShippingTypes = allowedShippingTypes?.map {
        SynchronizedItems.Delivery.Package.ShippingType(
            type = shippingTypeToEnum(it.id),
            name = it.name,
            price = it.price,
            totalDeliveryTime = it.totalDeliveryTime,
        )
    },
    items = items?.mapNotNull { it.toPackageItem() } ?: emptyList(),
)

private fun CartDeliveryResponseJson.ItemJson.toPackageItem(): SynchronizedItems.Delivery.Package.PackageItem? {
    return kotlin.runCatching {
        SynchronizedItems.Delivery.Package.PackageItem(
            id = id!!,
            catalog = catalog,
            unitPrice = price?.toString(),
            amount = amount,
            quantity = quantity!!,
        )
    }.getOrNull()
}

private fun CartDeliveryResponseJson.CartResponseJson.toMkpCart(): SynchronizedItems.Cart {
    val seller = SynchronizedItems.CartSeller(
        id = seller.id,
        name = seller.name,
        amount = amount,
    )

    return SynchronizedItems.Cart(
        cartId = null,
        lotProductsList = null, // null for MKPCart
        animations = null, // null for MKPCart
        valorization = valuations?.toDomain(),
        items = products.map { it.toItem(seller) },
        acceptsSubstitution = acceptsSubstitution,
        cartType = SynchronizedItems.CartType.MKP,
        amount = amount,
        numberItems = numberItems,
        seller = seller,
        volume = volume,
    )
}
