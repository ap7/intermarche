package com.intermarche.moninter.ui.shared.views.benefit

import android.content.res.ColorStateList
import android.text.Spanned

data class UiBenefit(val backgroundTint: ColorStateList,
                     val leftText: Spanned,
                     val rightText: Spanned,
                     val leftTextWidth: Int)
