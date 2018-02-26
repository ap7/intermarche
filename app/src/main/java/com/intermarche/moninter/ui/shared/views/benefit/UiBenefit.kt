package com.intermarche.moninter.ui.shared.views.benefit

import android.content.res.ColorStateList
import android.text.Spannable

data class UiBenefit(val backgroundTint: ColorStateList,
                     val leftText: Spannable,
                     val rightText: Spannable,
                     val leftTextWidth: Int)
