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


fun Benefit.toFlutter(resources: AndroidResources,
                      locale: Locale,
                      currency: Currency): BenefitUiFlutter {
    return when (this) {
        is ImmediateReduction -> BenefitUiFlutter(
                background = resources.getString(R.color.benefit_immediate_reduction),
                leftText = toLeftText(resources, locale, currency),
                rightText = getStringI18N(R.string.benefit_immediate_reduction_text))

        is LoyaltyCardBenefit -> BenefitUiFlutter(background = resources.getString(R.color.benefit_loyalty_card),
                                                  leftText = toLeftText(resources, locale, currency),
                                                  rightText = getQuantityStringI18N(R.plurals.benefit_loyalty_card_text, amount.toInt()))

        is BundleDiscount -> BenefitUiFlutter(background = resources.getString(R.color.benefit_bundle_discount),
                                              leftText = toLeftText(resources, locale, currency).toString(),
                                              rightText = toRightText(resources).toString())

        is CurrentlyBenefit, is GoodDealBenefit -> BenefitUiFlutter(background = null,
                                                                    leftText = null,
                                                                    rightText = resources.getString(R.string.benefit_currently_text_right_no_html))
        else -> throw IllegalArgumentException("Unknown benefit $this")
    }
}

fun Benefit.toUiBenefit(resources: AndroidResources,
                        locale: Locale,
                        currency: Currency): UiBenefit = when (this) {
    is ImmediateReduction -> UiBenefit(backgroundTint = resources.getColor(R.color.benefit_immediate_reduction),
                                       leftText = toLeftText(resources, locale, currency).toSpannable(),
                                       rightText = getStringI18N(R.string.benefit_immediate_reduction_text).toSpannable(),
                                       endIcon = R.drawable.ic_bri_end,
                                       leftTextWidth = resources.getDimension(R.dimen.benefit_text_left_width_immediate_reduction))

    is LoyaltyCardBenefit -> UiBenefit(backgroundTint = resources.getColor(R.color.benefit_loyalty_card),
                                       leftText = toLeftText(resources, locale, currency).toSpannable(),
                                       rightText = getQuantityStringI18N(R.plurals.benefit_loyalty_card_text, amount.toInt()).toSpannable(),
                                       endIcon = R.drawable.ic_loyalty_card_benefit_end,
                                       leftTextWidth = resources.getDimension(R.dimen.benefit_text_left_width_loyalty_card))

    is BundleDiscount -> UiBenefit(backgroundTint = resources.getColor(R.color.benefit_bundle_discount),
                                   leftText = toLeftText(resources, locale, currency).toSpannable(),
                                   rightText = toRightText(resources),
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

private fun BundleDiscount.toLeftText(resources: AndroidResources, locale: Locale, currency: Currency) = when (type) {
    BundleDiscount.Type.PERCENTAGE -> "-" + resources.getString(R.string.benefit_percentage_format, (value
            ?: amount).toInt())
    BundleDiscount.Type.AMOUNT -> "-${PriceFormatter.format(locale, currency, (value ?: amount), round = true)}"
    BundleDiscount.Type.UNIT -> resources.getString(R.string.benefit_unit_format, paidUnits, freeUnits).toHtmlSpanned()
}

private fun BundleDiscount.toRightText(resources: AndroidResources) = when (type) {
    BundleDiscount.Type.PERCENTAGE,
    BundleDiscount.Type.AMOUNT -> resources.getString(R.string.benefit_bundle_discount_text, "$bundleSize").toHtmlSpanned()
    BundleDiscount.Type.UNIT -> resources.getPluralString(R.plurals.benefit_bundle_discount_unit_text, freeUnits).toSpannable()
            .withColor(resources.getColor(R.color.benefit_bundle_discount_highlight_text))
}


