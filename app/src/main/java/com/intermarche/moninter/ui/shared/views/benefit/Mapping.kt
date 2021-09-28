package com.intermarche.moninter.ui.shared.views.benefit

import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication.Companion.getQuantityStringI18N
import com.intermarche.moninter.app.MonInterApplication.Companion.getStringI18N
import com.intermarche.moninter.domain.product.*
import com.intermarche.moninter.domain.store.prospectus.BenefitUiFlutter
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.android.toHtmlSpanned
import com.intermarche.moninter.utils.android.toSpannable
import com.intermarche.moninter.utils.android.withColor
import java.util.*

const val whiteSmallBoldBenefitTextSpan ="<span style=\"font-size: 13px;color:white;font-weight:bold\">"
const val whiteXSmallBoldBenefitTextSpan ="<span style=\"font-size: 9px;color:white;font-weight:bold\">"
const val whiteXXSmallBoldBenefitTextSpan ="<span style=\"font-size: 8px;color:white;font-weight:bold\">"
const val yellowXSmallBoldBenefitTextSpan ="<span style=\"color:#fff35f;font-weight:bold;font-size: 9px;\">"
const val endSpan=" </span>"
fun Benefit.toFlutter(resources: AndroidResources,
                      locale: Locale,
                      currency: Currency): BenefitUiFlutter {
    return when (this) {
        is ImmediateReduction -> BenefitUiFlutter(
                background = resources.getString(R.color.benefit_immediate_reduction),
                leftText = "$whiteSmallBoldBenefitTextSpan${toLeftText(resources, locale, currency)}$endSpan",
                rightText = "$whiteXSmallBoldBenefitTextSpan${getStringI18N(R.string.benefit_immediate_reduction_text)}$endSpan")

        is LoyaltyCardBenefit -> BenefitUiFlutter(background = resources.getString(R.color.benefit_loyalty_card),
                                                  leftText = "$whiteSmallBoldBenefitTextSpan${toLeftText(resources, locale, currency)}$endSpan",
                                                  rightText = "$whiteXXSmallBoldBenefitTextSpan${getQuantityStringI18N(R.plurals.benefit_loyalty_card_text, amount.toInt())}$endSpan")

        is BundleDiscount -> BenefitUiFlutter(background = resources.getString(R.color.benefit_bundle_discount),
                                              leftText = toLeftText(resources, locale, currency,true),
                                              rightText = toRightText(resources,true))

        is CurrentlyBenefit, is GoodDealBenefit -> BenefitUiFlutter(background = null,
                                                                    leftText = null,
                                                                    rightText = resources.getString(R.string.benefit_currently_text_right_flutter))
        else -> throw IllegalArgumentException("Unknown benefit $this")
    }
}

fun Benefit.toUiBenefit(resources: AndroidResources,
                        locale: Locale,
                        currency: Currency): UiBenefit = when (this) {
    is ImmediateReduction -> UiBenefit(backgroundTint = resources.getColor(R.color.benefit_immediate_reduction),
                                       leftText = toLeftText(resources, locale, currency).toHtmlSpanned(),
                                       rightText = getStringI18N(R.string.benefit_immediate_reduction_text).toHtmlSpanned(),
                                       endIcon = R.drawable.ic_bri_end,
                                       leftTextWidth = resources.getDimension(R.dimen.benefit_text_left_width_immediate_reduction))

    is LoyaltyCardBenefit -> UiBenefit(backgroundTint = resources.getColor(R.color.benefit_loyalty_card),
                                       leftText = toLeftText(resources, locale, currency).toHtmlSpanned(),
                                       rightText = getQuantityStringI18N(R.plurals.benefit_loyalty_card_text, amount.toInt()).toHtmlSpanned(),
                                       endIcon = R.drawable.ic_loyalty_card_benefit_end,
                                       leftTextWidth = resources.getDimension(R.dimen.benefit_text_left_width_loyalty_card))

    is BundleDiscount -> UiBenefit(backgroundTint = resources.getColor(R.color.benefit_bundle_discount),
                                   leftText = toLeftText(resources, locale, currency).toHtmlSpanned(),
                                   rightText = toRightText(resources,false).toHtmlSpanned(),
                                   endIcon = R.drawable.ic_bundle_end,
                                   leftTextWidth = resources.getDimension(if (type == BundleDiscount.Type.UNIT) R.dimen.benefit_text_left_width_bundle_discount_unit else R.dimen.benefit_text_left_width_bundle_discount))

    is CurrentlyBenefit, is GoodDealBenefit -> UiBenefit(backgroundTint = resources.getColor(R.color.benefit_currently),
                                                         leftText = null,
                                                         rightText = resources.getString(R.string.benefit_currently_text_right).toHtmlSpanned(),
                                                         leftTextWidth = 0)
    else -> throw IllegalArgumentException("Unknown benefit $this")
}

fun BundleDiscount.toText(resources: AndroidResources, locale: Locale, currency: Currency) = "${toLeftText(resources, locale, currency)} ${toRightText(resources)}".replace("\n", " ")

private fun ImmediateReduction.toLeftText(resources: AndroidResources, locale: Locale, currency: Currency) = toLeftText(type, (value
        ?: amount), resources, locale, currency)

private fun LoyaltyCardBenefit.toLeftText(resources: AndroidResources, locale: Locale, currency: Currency) = toLeftText(type, (value
        ?: amount), resources, locale, currency)

private fun toLeftText(type: BenefitType, value: Double, resources: AndroidResources, locale: Locale, currency: Currency): String = when (type) {
    BenefitType.PERCENTAGE -> resources.getString(R.string.benefit_percentage_format, "${value.toInt()}")
    BenefitType.AMOUNT -> PriceFormatter.format(locale, currency, value, round = true)
}

private fun BundleDiscount.toLeftText(resources: AndroidResources, locale: Locale, currency: Currency, isFlutter: Boolean = false) = when (type) {
    BundleDiscount.Type.PERCENTAGE -> "${if(isFlutter) whiteSmallBoldBenefitTextSpan else ""}-" + resources.getString(R.string.benefit_percentage_format, (value
            ?: amount).toInt()) + (if (isFlutter) endSpan else "")
    BundleDiscount.Type.AMOUNT -> "${if(isFlutter) whiteSmallBoldBenefitTextSpan else ""}-${PriceFormatter.format(locale, currency, (value ?: amount), round = true)}${if (isFlutter) endSpan else ""}"
    BundleDiscount.Type.UNIT -> resources.getString(if (isFlutter) R.string.benefit_unit_format_flutter else R.string.benefit_unit_format, paidUnits, freeUnits)
}

private fun BundleDiscount.toRightText(resources: AndroidResources, isFlutter: Boolean = false) = when (type) {
    BundleDiscount.Type.PERCENTAGE,
    BundleDiscount.Type.AMOUNT -> resources.getString(if (isFlutter) R.string.benefit_bundle_discount_text_flutter else  R.string.benefit_bundle_discount_text, "$bundleSize")
    BundleDiscount.Type.UNIT ->{
        val resourcesString  = resources.getPluralString(R.plurals.benefit_bundle_discount_unit_text, freeUnits)
        if (isFlutter){
            "$yellowXSmallBoldBenefitTextSpan${resourcesString}$endSpan"
        }else{
            "<font color=\"#fff35f\">$resourcesString</font>"
        }
    }
}



