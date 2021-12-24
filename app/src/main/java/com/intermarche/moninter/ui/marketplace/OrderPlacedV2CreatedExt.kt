package com.intermarche.moninter.ui.marketplace

import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.core.decorateLabel
import com.intermarche.moninter.domain.cart.ShippingTypeEnum
import com.intermarche.moninter.domain.order.ORDER_STATUS.ABORTED
import com.intermarche.moninter.domain.order.ORDER_STATUS.CANCELED
import com.intermarche.moninter.domain.order.ORDER_STATUS.CLOSED
import com.intermarche.moninter.domain.order.ORDER_STATUS.CONTACT_STORE
import com.intermarche.moninter.domain.order.ORDER_STATUS.CREATION_IN_PROGRESS
import com.intermarche.moninter.domain.order.ORDER_STATUS.DELIVERED
import com.intermarche.moninter.domain.order.ORDER_STATUS.DELIVERY_IN_PROGRESS
import com.intermarche.moninter.domain.order.ORDER_STATUS.INCIDENT_OPEN
import com.intermarche.moninter.domain.order.ORDER_STATUS.PENDING
import com.intermarche.moninter.domain.order.ORDER_STATUS.PENDING_DEBIT
import com.intermarche.moninter.domain.order.ORDER_STATUS.PENDING_DEBIT_PAYMENT
import com.intermarche.moninter.domain.order.ORDER_STATUS.PREPARATION_IN_PROGRESS
import com.intermarche.moninter.domain.order.ORDER_STATUS.PREPARED
import com.intermarche.moninter.domain.order.ORDER_STATUS.REFUNDED
import com.intermarche.moninter.domain.order.ORDER_STATUS.REFUSED
import com.intermarche.moninter.domain.order.ORDER_STATUS.UNKNOWN
import com.intermarche.moninter.domain.order.ORDER_STATUS.VALIDATED
import com.intermarche.moninter.domain.order.OrderPlacedV2Created
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.ProductMarketPlace
import com.intermarche.moninter.domain.product.SimilarOffer
import com.intermarche.moninter.domain.product.Vendeur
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
    return if (FeatureFlippingConfig.isDeliveryTimeEnabled()) {
        this.shippingDetails?.totalDeliveryTime != 0
    } else {
        this.shippingDetails?.leadTimeToShip?.let {
            it != 0
        } ?: false
    }
}

fun OrderPlacedV2Created.toProductList(): List<ProductDisplayForRecyclerViewMkp> =
    items.map { it.toProduct() }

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
        totalPriceLabel = this.price
    )
}

fun OrderPlacedV2Created.shouldShowCustomerName(): Boolean {
    return this.shippingDetails?.shippingTypeEnum != ShippingTypeEnum.RETPDV
}

fun OrderPlacedV2Created.Item.toCartProduct(seller: Vendeur): Product {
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
        marketPlace = ProductMarketPlace(
            offerId = this.id,
            seller = seller,
            state = null,
            benefits = null,
            delivery = null,
            offers = listOf(
                SimilarOffer(
                    true,
                    itemId = this.id,
                    itemParentId = this.itemParentId,
                    offerId = this.id,
                    seller = seller,
                    delivery = null,
                    benefits = emptyList(),
                    state = null,
                    amount = null,
                    price = price
                )
            )
        ),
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
        category = null
    )
}

fun OrderPlacedV2Created.Item.getQuantityLabel(): String {
    return quantity.toString()
}

val OrderPlacedV2Created.Item.decorateLabel: CharSequence
    get() = decorateLabel(label, brandName)

fun OrderPlacedV2Created.toOriginalStringFr(): Int = when (this.status) {
    PENDING, PENDING_DEBIT, PENDING_DEBIT_PAYMENT, CREATION_IN_PROGRESS -> R.string.status_command_pending
    VALIDATED -> R.string.status_command_validated
    PREPARATION_IN_PROGRESS -> R.string.status_command_preparation_in_progress
    PREPARED -> R.string.status_command_prepared
    DELIVERY_IN_PROGRESS -> R.string.status_command_delivery_in_progess
    DELIVERED -> R.string.status_command_delivered
    CANCELED -> R.string.status_command_canceled
    CLOSED -> R.string.status_command_close
    REFUNDED -> R.string.status_command_refunded
    INCIDENT_OPEN -> R.string.order_status_incident_open
    ABORTED, REFUSED -> R.string.order_status_refused
    UNKNOWN -> R.string.empty
    CONTACT_STORE -> R.string.order_mkp_status_contact_store
}

fun OrderPlacedV2Created.whichIconForStatus(): Int = when (this.status) {
    PENDING, VALIDATED, PENDING_DEBIT_PAYMENT, PENDING_DEBIT -> R.drawable.ic_commande_enregistree
    PREPARATION_IN_PROGRESS, PREPARED, CREATION_IN_PROGRESS -> R.drawable.ic_en_cours
    DELIVERY_IN_PROGRESS -> R.drawable.ic_delivery_white
    DELIVERED, CLOSED, REFUNDED -> R.drawable.ic_livree_prete
    CANCELED, REFUSED, ABORTED -> R.drawable.ic_order_cancelled
    INCIDENT_OPEN, CONTACT_STORE -> R.drawable.ic_alerte
    UNKNOWN -> R.drawable.ic_commande_enregistree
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
        ShippingTypeEnum.EXP, ShippingTypeEnum.PDOM, ShippingTypeEnum.ETG, ShippingTypeEnum.STD -> return R.string.mkp_detail_where_delivery_customer
    }
    return 0
}

fun OrderPlacedV2Created.getIconForDeliveryMode(): Int =
    when (this.shippingDetails?.shippingTypeEnum) {
        ShippingTypeEnum.RETPDV -> R.drawable.ic_drive
        else -> R.drawable.ic_delivery_house
    }
