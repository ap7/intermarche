package com.intermarche.moninter.ui.shared.views.benefit

import android.content.res.ColorStateList
import android.text.SpannableString
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.Benefit
import com.intermarche.moninter.domain.product.ImmediateReduction
import com.intermarche.moninter.system.AndroidResources
import timber.log.Timber
import java.util.Locale

fun Benefit.toUiBenefit(resources: AndroidResources,
                        locale: Locale): UiBenefit? = when (this) {
    is ImmediateReduction -> UiBenefit(backgroundTint = resources.getColor(R.color.benefit_immediate_reduction).toColorStateList(),
                                       leftText = toLeftText(resources).toSpannable(),
                                       rightText = resources.getString(R.string.benefit_immediate_reduction_message).toSpannable())
    else -> {
        Timber.w("Unknown benefit $this")
        null
    }
}

private fun ImmediateReduction.toLeftText(resources: AndroidResources): String = when (type) {
    ImmediateReduction.Type.PERCENTAGE -> resources.getString(R.string.benefit_immediate_reduction_percentage_format, "${value.toInt()}")
    ImmediateReduction.Type.AMOUNT -> "Coming soon..."
}

private fun String.toSpannable() = SpannableString(this)
private typealias Color = Int
private fun Color.toColorStateList() = ColorStateList(arrayOf(intArrayOf()), intArrayOf(this))
