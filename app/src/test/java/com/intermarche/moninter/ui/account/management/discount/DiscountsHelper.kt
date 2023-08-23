package com.intermarche.moninter.ui.account.management.discount

import com.intermarche.moninter.domain.coupon.Coupon
import com.intermarche.moninter.domain.coupon.CouponStatus
import com.intermarche.moninter.domain.coupon.CouponStatus.ACTIVE
import com.intermarche.moninter.domain.coupon.CouponType
import com.intermarche.moninter.domain.coupon.CouponType.COMMERCIAL_GESTURE
import com.intermarche.moninter.domain.coupon.StoreCoupons
import com.intermarche.moninter.domain.discount.BenefitCode.DiscountBenefit
import com.intermarche.moninter.domain.discount.TermsOfUse
import com.intermarche.moninter.domain.discount.TermsOfUse.AccessMode.ALL
import com.intermarche.moninter.domain.discount.Type
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE
import com.intermarche.moninter.domain.store.Store.AccessMode.DRIVE24
import com.intermarche.moninter.domain.store.Store.AccessMode.PICKUP
import com.intermarche.moninter.domain.store.fullStoreName
import com.intermarche.moninter.ui.account.Data
import com.intermarche.moninter.utils.now
import org.threeten.bp.ZonedDateTime

fun storeCoupons(currentStore: Store = Data.store, coupons: List<Coupon>): StoreCoupons =
    StoreCoupons(
        currentStore.id,
        currentStore.fullStoreName,
        currentStore.address.townLabel.orEmpty(),
        currentStore.tradeNameLabel,
        coupons = coupons,
        expiration = coupons.minByOrNull { it.endDate }?.endDate
            ?: ZonedDateTime.now(),
    )

fun coupon(
    id: Int = 0,
    orderId: Int = 0,
    amount: Double = 1.0,
    creationDate: ZonedDateTime = now().minusHours(1),
    endDate: ZonedDateTime = now().plusDays(1),
    usageDate: ZonedDateTime = now().plusHours(5),
    status: CouponStatus = ACTIVE,
    type: CouponType = COMMERCIAL_GESTURE,
    deliveryModes: List<Store.AccessMode> = listOf(DRIVE, DRIVE24, PICKUP),
): Coupon =
    Coupon(
        id,
        orderId,
        amount,
        "internalComment",
        creationDate,
        endDate,
        usageDate,
        "emitter",
        "motive",
        status,
        type,
        deliveryModes,
    )

fun discount(
    code: String,
    startDate: ZonedDateTime? = null,
    endDate: ZonedDateTime? = null,
    label: String = "It's a good friend !",
    type: Type = Type.AMOUNT,
    deferredDiscountEndDate: ZonedDateTime? = null,
    amount: Double = 1.0,
    isImmediate: Boolean = true,
    minCartAmount: Double = 0.0,
): DiscountBenefit = DiscountBenefit(
    code = code,
    startDate = startDate,
    endDate = endDate,
    label = label,
    type = type,
    deferredDiscountEndDate = deferredDiscountEndDate,
    discountAmount = amount,
    isImmediate = isImmediate,
    minCartAmount = minCartAmount,
    termsOfUse = TermsOfUse(minCartAmount, null, ALL),
)
