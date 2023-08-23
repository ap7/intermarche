package com.intermarche.moninter.ui.account.management.discount

import android.content.Context
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.TextAppearanceSpan
import androidx.databinding.ObservableBoolean
import androidx.databinding.library.baseAdapters.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.coupon.Coupon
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
import com.intermarche.moninter.domain.coupon.StoreCoupons
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.android.toSpannable
import com.intermarche.moninter.utils.android.withAppearance
import com.intermarche.moninter.utils.countryLocale

class AccountStoreCouponsViewModel(
    private val storeCoupons: StoreCoupons,
    initialStoreId: String,
    private val onStoreChosen: (String) -> Unit,
    override val layout: Int = R.layout.account_store_coupons_item,
    override val variable: Int = BR.model,
) : AutobindedViewModel {

    var currentStoreId: String = initialStoreId
        set(value) {
            field = value
            isMyStore.set(currentStoreId == storeCoupons.storeId)
        }

    val expirationDate = DateFormatter.format(storeCoupons.expiration.toLocalDate())

    val totalAmount: CharSequence = PriceFormatter.format(
        locale = countryLocale,
        currency = currency,
        price = storeCoupons.coupons.sumOf { it.amount },
        round = true,
    )

    val coupons: List<CouponViewModel> = storeCoupons.coupons.map { CouponViewModel(it) }

    val isMyStore = ObservableBoolean(currentStoreId == storeCoupons.storeId)

    fun getStoreName(context: Context): CharSequence =
        "${storeCoupons.storeName} ${storeCoupons.cityName}".let {
            val firstWhiteSpace = it.indexOfFirst { it == ' ' }
            if (firstWhiteSpace <= 0) {
                it
            } else {
                it.toSpannable().apply {
                    setSpan(
                        TextAppearanceSpan(
                            context,
                            R.style.AppTheme_TextAppearance,
                        ),
                        0,
                        firstWhiteSpace,
                        Spannable.SPAN_INCLUSIVE_EXCLUSIVE,
                    )
                }
            }
        }

    fun onStoreChosen() = onStoreChosen(storeCoupons.storeId)
}

class CouponViewModel(
    private val coupon: Coupon,
    override val layout: Int = R.layout.account_store_coupon,
    override val variable: Int = BR.model,
) : AutobindedViewModel {

    val amount = PriceFormatter.format(countryLocale, currency, coupon.amount, true)

    fun getDescription(context: Context): CharSequence = SpannableStringBuilder().apply {
        val expiration = DateFormatter.format(coupon.endDate.toLocalDate())

        val wording = when (coupon.type) {
            COMMERCIAL_GESTURE, DISCOVER, SPECIAL_OPERATION -> R.string.account_coupon_offered
            REFUND_PRODUCT, REFUND_FEE, ONLINE_PAYMENT_REFUND -> R.string.account_coupon_refund
            LOYALTY -> R.string.account_coupon_loyalty
            SPONSORSHIP_GODSON, SPONSORSHIP_SPONSOR -> R.string.account_coupon_sponsorship
            DISCOUNT_CODE -> R.string.account_coupon_reduction
            else -> R.string.account_coupon_offered
        }
        append(
            context.getString(wording)
                .withAppearance(context, R.style.AppTheme_TextAppearance),
        )
        append('\n')
        append(
            context.getString(R.string.account_coupon_expiration, expiration)
                .withAppearance(context, R.style.AppTheme_Legend),
        )
    }
}
