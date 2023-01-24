package com.intermarche.moninter.data.network.checkout.deliveries

import com.intermarche.moninter.data.network.cart.toDomain
import com.intermarche.moninter.data.network.store.delivery.toPaymentType
import com.intermarche.moninter.domain.cart.CatalogType
import com.intermarche.moninter.domain.checkout.CheckoutConflicts
import com.intermarche.moninter.domain.checkout.deliveries.Deliveries
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod

fun CartDeliveryResponseJson.toDomain(): Deliveries {
    return Deliveries(
        amount = amount,
        itemsCount = numberItems,
        valuations = valuations?.toDomain(),
        itmDeliveryMethods = carts?.firstOrNull { it.catalog == CatalogType.PDV }?.toItmDelivery(metaData),
        mkpDeliveryMethods = null, //
        mkpDeliveries = carts?.filter { it.catalog == CatalogType.MKP }?.map { it.toMkpDelivery() },
        defaultPaymentTypes = defaultPayments?.map { it.paymentType.toPaymentType() } ?: emptyList(),
        conflict = metaData?.toCheckoutConflicts()
    )
}

internal fun CartDeliveryResponseJson.MetaDataJson?.toDeliveryMethodError(
    accessMode: Store.AccessMode
): Set<DeliveryMethod.Error> {
    val errors = mutableSetOf<DeliveryMethod.Error>()
    this?.invalid?.volume?.firstOrNull { it.catalog == CatalogType.PDV.name }
        ?.deliveryTypeAuthorizedVolume
        ?.find { it.deliveryType?.toAccessMode() == accessMode }
        ?.authorizedVolume?.let {
            errors.add(DeliveryMethod.Error.VolumeConflict(it))
        }

    this?.invalid?.deliveryMethods
        ?.firstOrNull {
            when (it.deliveryMethod) {
                "DRIVE" -> Store.AccessMode.DRIVE == accessMode
                "DRIVE_24" -> Store.AccessMode.DRIVE24 == accessMode
                "STORE_PICK_UP" -> Store.AccessMode.PICKUP == accessMode
                "HOME_DELIVERY",
                "MKP_DELIVERY" -> Store.AccessMode.SHIPPING == accessMode
                else -> false
            }
        }?.authorizedPaymentTypes?.let {
            errors.add(DeliveryMethod.Error.AuthorizedPaymentTypes(it.map { it.toPaymentType() }))
        }

    return errors
}

fun CartDeliveryResponseJson.MetaDataJson.toCheckoutConflicts() = CheckoutConflicts(
    invalidAdvantagesProducts = invalid?.advantages?.mapNotNull { it.itemId } ?: emptyList(),
    unavailableProducts = invalid?.unavailables?.mapNotNull { it.itemId } ?: emptyList(),
    noStockProducts = invalid?.stocks?.mapNotNull { it.itemId } ?: emptyList(),
    stockChanged = invalid?.partialStocks?.mapNotNull { it.itemId } ?: emptyList(),
    maxVolumeExceeded = invalid?.volume?.firstOrNull { it.catalog == CatalogType.PDV.name }
        ?.deliveryTypeAuthorizedVolume?.firstOrNull()?.authorizedVolume,
    exceededQuantities = emptyList(),
    servicePromoUnavailable = invalid?.services
        ?.firstOrNull { it.service == "PROMO" && it.catalog == "PDV" }?.items ?: emptyList(),
    unsynchronizedItems = unsynchronized?.clientItems?.mapNotNull { it.itemId } ?: emptyList(),
)
