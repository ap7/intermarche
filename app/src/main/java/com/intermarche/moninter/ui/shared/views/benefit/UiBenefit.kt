package com.intermarche.moninter.ui.shared.views.benefit

import android.text.Spanned
import androidx.annotation.DrawableRes

data class UiBenefit(val backgroundTint: Int,
                     val leftText: Spanned?,
                     val rightText: Spanned,
                     val leftTextWidth: Int,
                     @DrawableRes val endIcon: Int= 0)
