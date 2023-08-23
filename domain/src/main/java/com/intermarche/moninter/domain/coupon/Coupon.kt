package com.intermarche.moninter.domain.coupon

import androidx.annotation.Keep
import com.intermarche.moninter.domain.store.Store.AccessMode
import org.threeten.bp.ZonedDateTime

@Keep
data class Coupon(
    val id: Int,
    val orderId: Int?,
    val amount: Double,
    val internalComment: String,
    val creationDate: ZonedDateTime,
    val endDate: ZonedDateTime,
    val usageDate: ZonedDateTime?,
    val emitter: String,
    val motive: String?,
    val status: CouponStatus,
    val type: CouponType,
    val deliveryModes: List<AccessMode>,
)

@Keep
enum class CouponStatus {
    ACTIVE,
    USED,
    EXPIRED,
    IN_CREATION,
    TECHNICAL_ERROR,
    UNKNOWN_STATUS,
}

@Keep
enum class CouponType {
    COMMERCIAL_GESTURE,
    REFUND_PRODUCT,
    REFUND_FEE,
    LOYALTY,
    DISCOVER,
    SPECIAL_OPERATION,
    SPONSORSHIP_SPONSOR,
    SPONSORSHIP_GODSON,
    ONLINE_PAYMENT_REFUND,
    DISCOUNT_CODE,
    UNKNOWN_TYPE,
}
