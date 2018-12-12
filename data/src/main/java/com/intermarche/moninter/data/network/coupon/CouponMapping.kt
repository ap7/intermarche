package com.intermarche.moninter.data.network.coupon

import com.intermarche.moninter.data.network.account.management.CouponJson
import com.intermarche.moninter.data.network.account.management.StoreCouponsJson
import com.intermarche.moninter.domain.coupon.Coupon
import com.intermarche.moninter.domain.coupon.CouponStatus
import com.intermarche.moninter.domain.coupon.CouponStatus.ACTIVE
import com.intermarche.moninter.domain.coupon.CouponStatus.EXPIRED
import com.intermarche.moninter.domain.coupon.CouponStatus.IN_CREATION
import com.intermarche.moninter.domain.coupon.CouponStatus.TECHNICAL_ERROR
import com.intermarche.moninter.domain.coupon.CouponStatus.UNKNOWN_STATUS
import com.intermarche.moninter.domain.coupon.CouponStatus.USED
import com.intermarche.moninter.domain.coupon.CouponType
import com.intermarche.moninter.domain.coupon.CouponType.COMMERCIAL_GESTURE
import com.intermarche.moninter.domain.coupon.CouponType.DISCOUNT_CODE
import com.intermarche.moninter.domain.coupon.CouponType.DISCOVER
import com.intermarche.moninter.domain.coupon.CouponType.LOYALTY
import com.intermarche.moninter.domain.coupon.CouponType.ONLINE_PAYMENT_REFUND
import com.intermarche.moninter.domain.coupon.CouponType.REFUND_FEE
import com.intermarche.moninter.domain.coupon.CouponType.REFUND_PRODUCT
import com.intermarche.moninter.domain.coupon.CouponType.SPECIAL_OPERATION
import com.intermarche.moninter.domain.coupon.CouponType.SPONSORSHIP_GODSON
import com.intermarche.moninter.domain.coupon.CouponType.SPONSORSHIP_SPONSOR
import com.intermarche.moninter.domain.coupon.CouponType.UNKNOWN_TYPE
import com.intermarche.moninter.domain.coupon.StoreCoupons
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.Store.AccessMode.SHIPPING
import timber.log.Timber

fun StoreCouponsJson.toModel(): StoreCoupons =
        StoreCoupons(storeId = store.id,
                     storeName = store.name,
                     cityName = store.cityName,
                     vocation = store.vocation,
                     coupons = coupons.map { it.toCouponModel() },
                     expiration = expirationDate)


private fun CouponJson.toCouponModel(): Coupon =
        Coupon(id = id,
               type = this.type.toTypeModel(),
               status = status.toStatusModel(),
               amount = amount,
               creationDate = creationDate,
               deliveryModes = deliveryMode.toDeliveryMethods(),
               emitter = emitter,
               endDate = endDate,
               internalComment = internalComment,
               motive = motive,
               orderId = orderId,
               usageDate = usageDate)

private fun String?.toDeliveryMethods(): List<AccessMode> = when (this) {
    null, "TOUS" -> AccessMode.values().toList() // I've heard that all coupons have this value...
    "DOMICILE" -> listOf(SHIPPING)
    "DRIVEPIETON", "DRIVE", "DRIVELIGHT", "DRIVESOLO" -> listOf(AccessMode.DRIVE)
    "DRIVE24" -> listOf(AccessMode.DRIVE24)
    else -> emptyList<AccessMode>().also { Timber.w("Unknown deliveryMode for coupon : $this") }
}

private fun String.toTypeModel(): CouponType = when (this) {
    "GESTE_COMMERCIAL" -> COMMERCIAL_GESTURE
    "REMBOURSEMENT_PRODUIT" -> REFUND_PRODUCT
    "REMBOURSEMENT_FRAIS" -> REFUND_FEE
    "CLIENT_FIDELE" -> LOYALTY
    "DECOUVERTE" -> DISCOVER
    "OPERATION_SPECIALE" -> SPECIAL_OPERATION
    "PARRAINAGE_PARRAIN" -> SPONSORSHIP_SPONSOR
    "PARRAINAGE_FILLEUL" -> SPONSORSHIP_GODSON
    "REMBOURSEMENT_PAIEMENT_EN_LIGNE_AUTOMATIQUE" -> ONLINE_PAYMENT_REFUND
    "AVEC_CODE_REDUCTION" -> DISCOUNT_CODE
    else -> UNKNOWN_TYPE.also { Timber.w("Unknown code for coupon : $this") }
}

private fun String.toStatusModel(): CouponStatus = when (this) {
    "ACTIF" -> ACTIVE
    "UTILISE" -> USED
    "EXPIRE" -> EXPIRED
    "EN_COURS_DE_CREATION" -> IN_CREATION
    "ERREUR_TECHNIQUE" -> TECHNICAL_ERROR
    else -> UNKNOWN_STATUS.also { Timber.w("Unknown status for coupon : $this") }
}