package com.intermarche.moninter.ui.account.management.discount

import android.content.Context
import android.widget.Toast
import androidx.annotation.DrawableRes
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.discount.BenefitCode
import com.intermarche.moninter.domain.discount.BenefitCode.DiscountBenefit
import com.intermarche.moninter.domain.discount.BenefitCode.GiftBenefit
import com.intermarche.moninter.domain.discount.TermsOfUse.AccessMode.ALL
import com.intermarche.moninter.domain.discount.TermsOfUse.AccessMode.DRIVE
import com.intermarche.moninter.domain.discount.TermsOfUse.AccessMode.DRIVE24
import com.intermarche.moninter.domain.discount.TermsOfUse.AccessMode.DRIVELIGHT
import com.intermarche.moninter.domain.discount.TermsOfUse.AccessMode.DRIVESOLO
import com.intermarche.moninter.domain.discount.TermsOfUse.AccessMode.PICKUP
import com.intermarche.moninter.domain.discount.TermsOfUse.AccessMode.SHIPPING
import com.intermarche.moninter.domain.discount.Type.AMOUNT
import com.intermarche.moninter.domain.discount.Type.PERCENTAGE
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.copyToClipboard
import com.intermarche.moninter.utils.shareText
import kotlin.math.roundToInt

class AccountDiscountCodeViewModel(val code: BenefitCode, private val onShowDetails: (BenefitCode) -> Unit, override val layout: Int = R.layout.account_discount_code_item, override val variable: Int = BR.model) : AutobindedViewModel {
    @DrawableRes val image: Int = when {
        code is DiscountBenefit && code.type == AMOUNT -> R.drawable.ic_wallet
        code is DiscountBenefit && code.type == PERCENTAGE -> R.drawable.ic_discount_percent
        code is GiftBenefit -> R.drawable.ic_discount_code
        else -> R.drawable.ic_discount
    }

    val discountCode = code.code

    fun getTitle(context: Context): String {
        if (code is GiftBenefit) {
            return context.getString(string.account_discount_code_gift, code.description)
        }
        if (code !is DiscountBenefit) {
            return ""
        }

        val what = when (code.type) {
            AMOUNT -> PriceFormatter.format(currency = currency, price = code.discountAmount, round = true)
            PERCENTAGE -> "${code.discountAmount.roundToInt()}%"
        }

        val template = when {
            code.isImmediate && code.minCartAmount == 0.0 -> string.account_discount_code_immediate_no_cond
            code.isImmediate -> string.account_discount_code_immediate_with_min
            !code.isImmediate && code.minCartAmount == 0.0 -> string.account_discount_code_deferred_no_cond
            !code.isImmediate -> string.account_discount_code_deferred_with_min
            else -> return ""
        }

        val minAmount = PriceFormatter.format(currency = currency, price = code.minCartAmount, round = true)
        return context.getString(template, what, minAmount)
    }

    val deliveryModes: List<Int> = when (code.termsOfUse.accessMode) {
        ALL -> listOf(R.drawable.ic_shipping, R.drawable.ic_pickup, R.drawable.ic_drive, R.drawable.ic_drive_24)
        SHIPPING -> listOf(R.drawable.ic_shipping)
        PICKUP -> listOf(R.drawable.ic_pickup)
        DRIVE, DRIVELIGHT, DRIVESOLO -> listOf(R.drawable.ic_drive)
        DRIVE24 -> listOf(R.drawable.ic_drive_24)
    }

    fun getDeliveryModesContentDesc(context: Context): String = context.getString(when (code.termsOfUse.accessMode) {
                                                                              SHIPPING -> R.string.delivery_access_mode_shipping
                                                                              PICKUP -> R.string.delivery_access_mode_pickup
                                                                              DRIVE, DRIVELIGHT, DRIVESOLO -> R.string.delivery_access_mode_drive
                                                                              DRIVE24 -> R.string.delivery_access_mode_drive24
                                                                              else -> R.string.account_discounts_codes_all_access_modes
                                                                          })


    fun getApplicationPeriod(context: Context): CharSequence? {
        val start = code.startDate?.toLocalDate() ?: return null
        val end = code.endDate?.toLocalDate() ?: return null

        return context.getString(string.account_discount_code_application_period, DateFormatter.format(start), DateFormatter.format(end))
    }

    fun onShowDetails() = onShowDetails(code)

    fun onCopyToClipboard(context: Context) {
        context.copyToClipboard(context.getString(R.string.account_discount_code_clipboard_label), discountCode)
        Toast.makeText(context, R.string.account_discount_code_clipboard_success, Toast.LENGTH_LONG).show()
    }

    fun onShare(context: Context) {
        val contents = context.getString(R.string.account_discount_code_share_intent, discountCode, getTitle(context))
        val title = context.getString(R.string.account_discount_code_share_intent_title)
        context.shareText(contents, title)
    }

}

