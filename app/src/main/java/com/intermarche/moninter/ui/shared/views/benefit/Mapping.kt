package com.intermarche.moninter.ui.shared.views.benefit

import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.ForegroundColorSpan
import androidx.annotation.ColorInt
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication.Companion.getQuantityStringI18N
import com.intermarche.moninter.app.MonInterApplication.Companion.getStringI18N
import com.intermarche.moninter.domain.product.Benefit
import com.intermarche.moninter.domain.product.BenefitType
import com.intermarche.moninter.domain.product.BundleDiscount
import com.intermarche.moninter.domain.product.CurrentlyBenefit
import com.intermarche.moninter.domain.product.GoodDealBenefit
import com.intermarche.moninter.domain.product.ImmediateReduction
import com.intermarche.moninter.domain.product.LoyaltyCardBenefit
import com.intermarche.moninter.domain.product.freeUnits
import com.intermarche.moninter.domain.product.paidUnits
import com.intermarche.moninter.domain.store.prospectus.BenefitUiFlutterLegacy
import com.intermarche.moninter.domain.store.prospectus.BenefitUiFulter
import com.intermarche.moninter.domain.store.prospectus.FlutterMultiFontColor
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.product.productcell.formatBenefitValue
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.android.toHtmlSpanned
import java.util.Currency
import java.util.Locale

@Suppress("LongMethod")
fun Benefit.toFlutter(): BenefitUiFulter? {
    return when (this) {
        is ImmediateReduction -> {
            val value = this.value ?: this.amount
            BenefitUiFulter(
                rightText = getStringI18N(R.string.benefit_immediate_reduction_text),
                leftText = formatBenefitValue(this.type == BenefitType.AMOUNT, value),
                textColor = ItmColors.defaultTextColor.toHexString(),
                background = ItmColors.benefitColor.toHexString(),
            )
        }
        is LoyaltyCardBenefit -> {
            val value = this.value ?: this.amount
            BenefitUiFulter(
                rightText = getQuantityStringI18N(
                    R.plurals.benefit_loyalty_card_text,
                    this.amount.toInt(),
                ),
                leftText = formatBenefitValue(this.type == BenefitType.AMOUNT, value),
                background = ItmColors.loyaltyColor.toHexString(),
                textColor = ItmColors.white.toHexString(),
            )
        }
        is BundleDiscount -> {
            when (this.type) {
                BundleDiscount.Type.UNIT -> {
                    BenefitUiFulter(
                        rightText = getQuantityStringI18N(
                            R.plurals.benefit_bundle_discount_unit_left,
                            this.freeUnits,
                        ),
                        leftText = "${this.paidUnits}+${this.freeUnits}",
                        textColor = ItmColors.defaultTextColor.toHexString(),
                        background = ItmColors.benefitColor.toHexString(),
                    )
                }
                else -> {
                    val value = this.value ?: this.amount

                    BenefitUiFulter(
                        leftText = "-${
                            formatBenefitValue(
                                isAmount = this.type == BundleDiscount.Type.AMOUNT,
                                value = value,
                            )
                        }",
                        textColor = ItmColors.defaultTextColor.toHexString(),
                        background = ItmColors.benefitColor.toHexString(),

                        rightText = getStringI18N(
                            R.string.benefit_bundle_discount_text_right,
                            this.bundleSize,
                        ),

                    )
                }
            }
        }
        else -> {
            null
        }
    }
}

private fun Color.toHexString(): String {
    return "#${Integer.toHexString(this.toArgb())}"
}

fun Benefit.toFlutterLegacy(
    resources: AndroidResources,
    locale: Locale,
    currency: Currency,
): BenefitUiFlutterLegacy {
    return when (this) {
        is ImmediateReduction -> BenefitUiFlutterLegacy(
            background = resources.getString(R.color.primary),
            leftText = toLeftText(resources, locale, currency).toFlutterMultiFontColor(15.0),
            rightText = getStringI18N(R.string.benefit_immediate_reduction_text).toFlutterMultiFontColor(
                10.0,
            ),
        )

        is LoyaltyCardBenefit -> BenefitUiFlutterLegacy(
            background = resources.getString(R.color.loyalty_color),
            leftText = toLeftText(resources, locale, currency).toFlutterMultiFontColor(15.0),
            rightText = getQuantityStringI18N(
                R.plurals.benefit_loyalty_card_text,
                amount.toInt(),
            ).toFlutterMultiFontColor(10.0),
        )

        is BundleDiscount -> BenefitUiFlutterLegacy(
            background = resources.getString(R.color.benefit_color),
            leftText = toLeftText(resources, locale, currency).toFlutterMultiFontColor(15.0),
            rightText = toRightText(resources).toFlutterMultiFontColor(10.0),
        )

        is CurrentlyBenefit, is GoodDealBenefit -> BenefitUiFlutterLegacy(
            background = null,
            leftText = null,
            rightText = resources.getString(R.string.benefit_currently_text_right)
                .replace("<b>", "").replace("</b>", "").trim().toFlutterMultiFontColor(15.0),
        )
        else -> throw IllegalArgumentException("Unknown benefit $this")
    }
}

fun Benefit.toUiBenefit(
    resources: AndroidResources,
    locale: Locale,
    currency: Currency,
): UiBenefit = when (this) {
    is ImmediateReduction -> UiBenefit(
        backgroundTint = resources.getColor(R.color.benefit_color),
        leftText = toLeftText(resources, locale, currency).toHtmlSpanned(),
        rightText = getStringI18N(R.string.benefit_immediate_reduction_text).toHtmlSpanned(),
        endIcon = R.drawable.ic_bri_end,
        leftTextWidth = resources.getDimension(R.dimen.benefit_text_left_width_immediate_reduction),
    )

    is LoyaltyCardBenefit -> UiBenefit(
        backgroundTint = resources.getColor(R.color.loyalty_color),
        leftText = toLeftText(resources, locale, currency).toColorSpan(resources.getColor(R.color.white)),
        rightText = getQuantityStringI18N(
            R.plurals.benefit_loyalty_card_text,
            amount.toInt(),
        ).toColorSpan(resources.getColor(R.color.white)),
        endIcon = R.drawable.ic_loyalty_card_benefit_end,
        leftTextWidth = resources.getDimension(R.dimen.benefit_text_left_width_loyalty_card),
    )

    is BundleDiscount -> UiBenefit(
        backgroundTint = resources.getColor(R.color.benefit_color),
        leftText = toLeftText(resources, locale, currency).toHtmlSpanned(),
        rightText = toRightText(resources, false).toHtmlSpanned(),
        endIcon = R.drawable.ic_bundle_end,
        leftTextWidth = resources.getDimension(if (type == BundleDiscount.Type.UNIT) R.dimen.benefit_text_left_width_bundle_discount_unit else R.dimen.benefit_text_left_width_bundle_discount),
    )

    is CurrentlyBenefit, is GoodDealBenefit -> UiBenefit(
        backgroundTint = resources.getColor(R.color.shade_white_75),
        leftText = null,
        rightText = resources.getString(R.string.benefit_currently_text_right).toHtmlSpanned(),
        leftTextWidth = 0,
    )
    else -> throw IllegalArgumentException("Unknown benefit $this")
}

fun BundleDiscount.toText(resources: AndroidResources, locale: Locale, currency: Currency) = "${
    toLeftText(
        resources,
        locale,
        currency,
    ).toHtmlSpanned()
} ${toRightText(resources).toHtmlSpanned()}".replace("\n", " ")

private fun ImmediateReduction.toLeftText(
    resources: AndroidResources,
    locale: Locale,
    currency: Currency,
) = toLeftText(
    type,
    (
        value
            ?: amount
        ),
    resources,
    locale,
    currency,
)

private fun LoyaltyCardBenefit.toLeftText(
    resources: AndroidResources,
    locale: Locale,
    currency: Currency,
) = toLeftText(
    type,
    (
        value
            ?: amount
        ),
    resources,
    locale,
    currency,
)

private fun toLeftText(
    type: BenefitType,
    value: Double,
    resources: AndroidResources,
    locale: Locale,
    currency: Currency,
): String = when (type) {
    BenefitType.PERCENTAGE -> resources.getString(
        R.string.benefit_percentage_format,
        "${value.toInt()}",
    )
    BenefitType.AMOUNT -> PriceFormatter.format(locale, currency, value, round = true)
}

private fun BundleDiscount.toLeftText(
    resources: AndroidResources,
    locale: Locale,
    currency: Currency,
) = when (type) {
    BundleDiscount.Type.PERCENTAGE -> "-" + resources.getString(
        R.string.benefit_percentage_format,
        (
            value
                ?: amount
            ).toInt(),
    )
    BundleDiscount.Type.AMOUNT ->
        "-${
            PriceFormatter.format(
                locale,
                currency,
                (value ?: amount),
                round = true,
            )
        }"
    BundleDiscount.Type.UNIT -> resources.getString(
        R.string.benefit_unit_format,
        paidUnits,
        freeUnits,
    )
}

private fun BundleDiscount.toRightText(resources: AndroidResources, isFlutter: Boolean = false) =
    when (type) {
        BundleDiscount.Type.PERCENTAGE,
        BundleDiscount.Type.AMOUNT,
        -> resources.getString(
            R.string.benefit_bundle_discount_text,
            "$bundleSize",
        )
        BundleDiscount.Type.UNIT -> if (freeUnits == 1) {
            resources.getString(R.string.benefit_bundle_discount_unit_text)
        } else {
            resources.getString(
                R.string.benefit_bundle_discount_unit_plurals_text,
            )
        }
    }

fun String.toFlutterMultiFontColor(
    defaultTextSize: Double = 13.0,
    defaultTextColor: String = "#FFFFFF",
): List<FlutterMultiFontColor> {
    val htmlClean = this.replace("<br />", "\n").replace("<br/>", "\n")
    var i = 0
    var currentString = StringBuilder("")
    val arrayListStrings = ArrayList<FlutterMultiFontColor>()
    while (i < htmlClean.length) {
        if (i == (htmlClean.length - 1)) {
            currentString.append(htmlClean[i].toString())

            arrayListStrings.add(
                FlutterMultiFontColor(
                    text = currentString.toString(),
                    textColor = defaultTextColor,
                    textSize = defaultTextSize,
                ),
            )
            i++
        } else {
            if (htmlClean.substring(i, i + 2) != "<f" || i == (htmlClean.length - 1)) {
                currentString.append(htmlClean[i].toString())

                i++
            } else {
                arrayListStrings.add(
                    FlutterMultiFontColor(
                        text = currentString.toString(),
                        textColor = defaultTextColor,
                        textSize = defaultTextSize,
                    ),
                )

                val fontTag = htmlClean.substring(i)
                val endTag = fontTag.indexOf(">")
                val end = fontTag.indexOf("</font>")
                var color: String? = null
                try {
                    println("substring = $fontTag")
                    val indexOfcolor = fontTag.indexOf("color") + "color=\"".length
                    color = fontTag.substring(indexOfcolor, endTag)
                } catch (e: StringIndexOutOfBoundsException) {
                }

                arrayListStrings.add(
                    FlutterMultiFontColor(
                        text = fontTag.substring(endTag + 1, end),
                        textSize = defaultTextSize,
                        textColor = color
                            ?: "#FFFFFF",
                    ),
                )
                i += end + "</font>".length
                currentString = StringBuilder("")
            }
        }
    }
    return arrayListStrings.map { it.copy(text = it.text) }.toList()
}

private fun String.toColorSpan(@ColorInt color: Int): Spannable {
    val spannable = SpannableStringBuilder(this)
    spannable.setSpan(ForegroundColorSpan(color), 0, this.length, Spannable.SPAN_EXCLUSIVE_INCLUSIVE)
    return spannable
}
