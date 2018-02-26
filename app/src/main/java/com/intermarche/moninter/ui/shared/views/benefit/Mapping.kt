package com.intermarche.moninter.ui.shared.views.benefit

import android.content.res.ColorStateList
import android.text.SpannableString
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.Benefit
import com.intermarche.moninter.domain.product.BenefitType
import com.intermarche.moninter.domain.product.ImmediateReduction
import com.intermarche.moninter.domain.product.LoyaltyCardBenefit
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.isInt
import java.util.Currency
import java.util.Locale


fun Benefit.toUiBenefit(resources: AndroidResources,
                        locale: Locale,
                        currency: Currency): UiBenefit = when (this) {
    is ImmediateReduction -> UiBenefit(backgroundTint = resources.getColor(R.color.benefit_immediate_reduction).toColorStateList(),
                                       leftText = toLeftText(resources, locale, currency).toSpannable(),
                                       rightText = resources.getString(R.string.benefit_immediate_reduction_text).toSpannable(),
                                       leftTextWidth = resources.getDimension(R.dimen.benefit_text_left_width_immediate_reduction))
    is LoyaltyCardBenefit -> UiBenefit(backgroundTint = resources.getColor(R.color.benefit_loyalty_card).toColorStateList(),
                                       leftText = toLeftText(resources, locale, currency).toSpannable(),
                                       rightText = resources.getString(R.plurals.benefit_loyalty_card_text, amount.toInt()).toSpannable(),
                                       leftTextWidth = resources.getDimension(R.dimen.benefit_text_left_width_loyalty_card))
    else -> throw IllegalArgumentException("Unknown benefit $this")
}

private fun ImmediateReduction.toLeftText(resources: AndroidResources, locale: Locale, currency: Currency) = toLeftText(type, value, resources, locale, currency)
private fun LoyaltyCardBenefit.toLeftText(resources: AndroidResources, locale: Locale, currency: Currency) = toLeftText(type, value, resources, locale, currency)

private fun toLeftText(type: BenefitType, value: Double, resources: AndroidResources, locale: Locale, currency: Currency): String = when (type) {
    BenefitType.PERCENTAGE -> resources.getString(R.string.benefit_percentage_format, "${value.toInt()}")
    BenefitType.AMOUNT -> PriceFormatter.format(locale, currency, value, if (value.isInt()) 0 else 2)
}

private fun String.toSpannable() = SpannableString(this)
private typealias Color = Int
private fun Color.toColorStateList() = ColorStateList(arrayOf(intArrayOf()), intArrayOf(this))

