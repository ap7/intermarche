package com.intermarche.moninter.ui.shared.views.benefit

import android.content.res.ColorStateList
import android.text.SpannableString
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.Benefit
import com.intermarche.moninter.domain.product.ImmediateReduction
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.isInt
import timber.log.Timber
import java.util.Currency
import java.util.Locale

fun Benefit.toUiBenefit(resources: AndroidResources,
                        locale: Locale,
                        currency: Currency): UiBenefit? = when (this) {
    is ImmediateReduction -> UiBenefit(backgroundTint = resources.getColor(R.color.benefit_immediate_reduction).toColorStateList(),
                                       leftText = toLeftText(resources, locale, currency).toSpannable(),
                                       rightText = resources.getString(R.string.benefit_immediate_reduction_text).toSpannable())
    else -> {
        Timber.w("Unknown benefit $this")
        null
    }
}

private fun ImmediateReduction.toLeftText(resources: AndroidResources, locale: Locale, currency: Currency): String = when (type) {
    ImmediateReduction.Type.PERCENTAGE -> resources.getString(R.string.benefit_immediate_reduction_percentage_format, "${value.toInt()}")
    ImmediateReduction.Type.AMOUNT -> PriceFormatter.format(locale, currency, value, if (value.isInt()) 0 else 2)
}

private fun String.toSpannable() = SpannableString(this)
private typealias Color = Int
private fun Color.toColorStateList() = ColorStateList(arrayOf(intArrayOf()), intArrayOf(this))

