/*
 * Copyright(c) $year PagesJaunes, SoLocal Group - All Rights Reserved.
 *
 * Unauthorized copying of this file, via any medium is strictly prohibited. Proprietary and confidential
 */

package com.intermarche.moninter.utils

import android.graphics.Paint
import android.graphics.Typeface
import android.text.TextPaint
import android.text.style.MetricAffectingSpan

class CustomTypefaceSpan(private val normalTypeface: Typeface, private val boldTypeface: Typeface) :
    MetricAffectingSpan() {

    override fun updateDrawState(paint: TextPaint) {
        applyCustomTypeFace(paint)
    }

    override fun updateMeasureState(paint: TextPaint) {
        applyCustomTypeFace(paint)
    }

    private fun applyCustomTypeFace(paint: Paint) {
        val oldTypeface = paint.typeface
        var typeface = normalTypeface

        if (oldTypeface != null) {
            val isBold = oldTypeface.isBold
            val isItalic = oldTypeface.isItalic

            if (isBold) {
                typeface = boldTypeface
            }

            if (isItalic) {
                paint.textSkewX = -0.25f
            }
        }

        paint.typeface = typeface
    }
}
