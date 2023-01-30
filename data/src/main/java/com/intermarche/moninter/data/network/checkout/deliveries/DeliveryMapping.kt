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
        itmDeliveryMethods = carts?.firstOrNull { it.catalog == CatalogType.PDV }?.toItmDelivery(metaData, amount),
        mkpDeliveryMethods = null, // TO DO : before removing tech_ of newtimeslot FF,
        // fill it to use the old packages choice screens.
        mkpDeliveries = carts?.filter { it.catalog == CatalogType.MKP }?.map { it.toMkpDelivery() },
        defaultPaymentTypes = defaultPayments?.map { it.paymentType.toPaymentType() } ?: emptyList(),
        conflict = metaData?.toCheckoutConflicts()
    )
}

fun CartDeliveryResponseJson.MetaDataJson?.toDeliveryMethodError(
    json: CartDeliveryResponseJson.DeliveryMethodsJson.CommonDeliveryMethodV2Json,
    amount: Double
): DeliveryMethod.Error? {
    return buildMinimumOrderAmountError(json, amount)
        ?: buildVolumeError(this, json)
        ?: buildAuthorizedPaymentTypeError(this, json)
}

private fun buildMinimumOrderAmountError(
    deliveryMethodJson: CartDeliveryResponseJson.DeliveryMethodsJson.CommonDeliveryMethodV2Json,
    amount: Double
): DeliveryMethod.Error? {
    return deliveryMethodJson.minimumOrderAmount?.takeIf { it > amount }?.let {
        DeliveryMethod.Error.MinimumOrderAmount(minimumOrderAmount = it, amount = amount)
    }
}

private fun buildVolumeError(
    metdataDataJson: CartDeliveryResponseJson.MetaDataJson?,
    deliveryMethodjson: CartDeliveryResponseJson.DeliveryMethodsJson.CommonDeliveryMethodV2Json
): DeliveryMethod.Error? {
    return metdataDataJson?.invalid?.volume?.firstOrNull { it.catalog == CatalogType.PDV.name }
        ?.deliveryTypeAuthorizedVolume
        ?.find { it.deliveryType == deliveryMethodjson.deliveryType }
        ?.authorizedVolume?.let {
            DeliveryMethod.Error.VolumeConflict(it)
        }
}

private fun buildAuthorizedPaymentTypeError(
    metdataDataJson: CartDeliveryResponseJson.MetaDataJson?,
    deliveryMethodjson: CartDeliveryResponseJson.DeliveryMethodsJson.CommonDeliveryMethodV2Json
): DeliveryMethod.Error? {
    return metdataDataJson?.invalid?.deliveryMethods?.firstOrNull {
        when (deliveryMethodjson.deliveryType?.toAccessMode()) {
            Store.AccessMode.DRIVE -> it.deliveryMethod == "DRIVE"
            Store.AccessMode.DRIVE24 -> it.deliveryMethod == "DRIVE_24"
            Store.AccessMode.PICKUP -> it.deliveryMethod == "STORE_PICK_UP"
            Store.AccessMode.SHIPPING -> it.deliveryMethod == "HOME_DELIVERY"
            else -> false
        }
    }?.authorizedPaymentTypes?.let {
        DeliveryMethod.Error.AuthorizedPaymentTypes(it.map { it.toPaymentType() })
    }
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
