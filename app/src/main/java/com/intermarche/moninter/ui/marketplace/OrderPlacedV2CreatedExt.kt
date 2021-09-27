package com.intermarche.moninter.ui.marketplace

import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.core.decorateLabel
import com.intermarche.moninter.domain.cart.ShippingTypeEnum
import com.intermarche.moninter.domain.order.ORDER_STATUS
import com.intermarche.moninter.domain.order.OrderPlacedV2Created
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import org.threeten.bp.ZonedDateTime

fun OrderPlacedV2Created.getUrlForParcel(): String {
    val shippingDetails = this.shippingDetails
    if (shippingDetails != null) {
        val url = shippingDetails.urlTracking
        if (url != null) {
            return url
        }
    }
    return ""
}

fun OrderPlacedV2Created.toDatePrevision(): ZonedDateTime? {
    val dateCreation = this.createdDate
    return if (FeatureFlippingConfig.isDeliveryTimeEnabled()) {
        val nbDaysBeforeDelivery = this.shippingDetails?.totalDeliveryTime
        nbDaysBeforeDelivery?.let { dateCreation.plusDays(it.toLong()) }
    } else {
        val leadTimeToShipDate = this.shippingDetails?.leadTimeToShip
        leadTimeToShipDate?.let { dateCreation.plusDays(it.toLong()) }
    }
}


fun OrderPlacedV2Created.isDataAvailableToShowDateIndicative(): Boolean {
    if (FeatureFlippingConfig.isDeliveryTimeEnabled()) {
        return this.shippingDetails?.totalDeliveryTime != 0
    } else {
        this.shippingDetails?.leadTimeToShip.let {
            return this.shippingDetails?.leadTimeToShip != 0
        }
    }
    return false
}

fun OrderPlacedV2Created.toProductList(): List<ProductDisplayForRecyclerViewMkp> = items.map { it.toProduct() }

fun OrderPlacedV2Created.Item.toProduct(): ProductDisplayForRecyclerViewMkp {
    return ProductDisplayForRecyclerViewMkp(
            description = decorateLabel,
            imageUrl = picture,
            quantityLabel = getQuantityLabel(),
            currency = currency,
            quantityIncrementCount = quantity,
            status = status,
            product = null,
            totalInitialPriceLabel = this.price,
            totalPriceLabel = this.price)
}

fun OrderPlacedV2Created.shouldShowCustomerName(): Boolean {
    return this.shippingDetails?.shippingTypeEnum != ShippingTypeEnum.RETPDV
}

fun OrderPlacedV2Created.Item.toCartProduct(): Product {
    return Product(
            imageUrl = picture,
            idProduit = this.id,
            itemId = this.id,
            quantityIncrement = this.quantity,
            itemParentId = this.itemParentId,
            isMarketPlace = true,
            brand = "",
            label = "",
            idProduitNtf = "",
            conditioning = "",
            volume = 0,
            initialPrice = initialPrice,
            pricePerUnit = 0.0,
            firstQuantityIncrement = 1,
            maxQuantityIncrementCount = 100,
            stock = 0,
            isSubstitutable = false,
            type = null,
            priceUnitLabel = "",
            imageUrls = null,
            benefits = listOf(),
            benefitsJson = null,
            productOrigin = null,
            privateData = null,
            universeId = null,
            shelveId = null,
            familyId = null,
            isCumbersome = false,
            pictograms = listOf(),
            isAvailableInStore = null,
            collector = null,
            offers = null,
            marketPlace = null,
            typeLot = null,
            lotItemQuantity = null,
            lotId = null,
            productsLotList = null,
            standardProductScoreInnit = null,
            customProductScoreInnit = null,
            weightUnit = null,
            libelleGrammage = null,
            isRecommended = false,
            provider = null,
            strikethroughPrice = null,
            category = null,
            trackingCode = null)

}

fun OrderPlacedV2Created.Item.getQuantityLabel(): String {
    return quantity.toString()
}

val OrderPlacedV2Created.Item.decorateLabel
        : CharSequence
    get() = decorateLabel(label, brandName)

fun OrderPlacedV2Created.toOriginalStringFr(): Int = when (this.status) {
    ORDER_STATUS.PENDING -> R.string.status_command_pending
    ORDER_STATUS.VALIDATED -> R.string.status_command_validated
    ORDER_STATUS.PREPARATION_IN_PROGRESS -> R.string.status_command_preparation_in_progress
    ORDER_STATUS.PREPARED -> R.string.status_command_prepared
    ORDER_STATUS.DELIVERY_IN_PROGRESS -> R.string.status_command_delivery_in_progess
    ORDER_STATUS.DELIVERED -> R.string.status_command_delivered
    ORDER_STATUS.CANCELED -> R.string.status_command_canceled
    ORDER_STATUS.CLOSED -> R.string.status_command_close
    ORDER_STATUS.REFUNDED -> R.string.status_command_refunded
    ORDER_STATUS.INCIDENT_OPEN -> R.string.status_command_incipent_open
    else -> 0
}

fun OrderPlacedV2Created.whichIconForStatus(): Int = when (this.status) {
    ORDER_STATUS.CREATION_IN_PROGRESS -> R.drawable.ic_commande_enregistree
    ORDER_STATUS.PENDING -> R.drawable.ic_commande_enregistree
    ORDER_STATUS.VALIDATED -> R.drawable.ic_livree_prete
    ORDER_STATUS.PREPARATION_IN_PROGRESS -> R.drawable.ic_commande_enregistree
    ORDER_STATUS.DELIVERY_IN_PROGRESS -> R.drawable.ic_en_cours
    ORDER_STATUS.DELIVERED -> R.drawable.ic_livree_prete
    ORDER_STATUS.REFUSED -> R.drawable.ic_commande_enregistree
    ORDER_STATUS.CLOSED -> R.drawable.ic_order_cancelled
    ORDER_STATUS.REFUNDED -> R.drawable.ic_commande_enregistree
    ORDER_STATUS.INCIDENT_OPEN -> R.drawable.ic_order_cancelled
    ORDER_STATUS.UNKNOWN -> R.drawable.ic_commande_enregistree
    ORDER_STATUS.ABORTED -> R.drawable.ic_commande_enregistree
    else -> R.drawable.ic_order_cancelled
}

fun OrderPlacedV2Created.getIfShouldShowFollowParcel(): Boolean {
    return (this.shippingDetails?.urlTracking !== null && this.shippingDetails?.urlTracking !== "")
}

fun OrderPlacedV2Created.getIfShouldShowDeliveryFees(): Boolean {
    return this.shippingDetails?.price != null
}

fun OrderPlacedV2Created.getWhereToDeliver(): String {
    val detailsShipping = this.shippingDetails
    if (detailsShipping != null) {
        return detailsShipping.label
    }
    return ""
}

fun OrderPlacedV2Created.getCustomerName(): String {
    if (this.billingAddress != null) {
        val firstName = this.billingAddress?.userInfo?.firstName
        val lastName = this.billingAddress?.userInfo?.lastName
        return "$firstName $lastName"
    }
    return ""
}

fun OrderPlacedV2Created.getCustomerAddress(): String {
    val mainAddress = this.shippingAddress?.addressInfo?.mainAddress
    val zipCode = this.shippingAddress?.addressInfo?.zipCode
    val cityName = this.shippingAddress?.addressInfo?.cityName
    return "$mainAddress $zipCode $cityName"
}

fun OrderPlacedV2Created.getTitleForWhereToDeliver(): Int {
    when (this.shippingDetails?.shippingTypeEnum) {
        ShippingTypeEnum.RETPDV -> return R.string.mkp_detail_where_delivery_pdv
        ShippingTypeEnum.EXP -> return R.string.mkp_detail_where_delivery_customer
        ShippingTypeEnum.PDOM -> return R.string.mkp_detail_where_delivery_customer
        ShippingTypeEnum.ETG -> return R.string.mkp_detail_where_delivery_customer
        ShippingTypeEnum.STD -> return R.string.mkp_detail_where_delivery_customer
    }
    return 0
}

fun OrderPlacedV2Created.getIconForDeliveryMode(): Int = when (this.shippingDetails?.shippingTypeEnum) {
    ShippingTypeEnum.RETPDV -> R.drawable.ic_drive
    else -> R.drawable.ic_delivery_house
}
