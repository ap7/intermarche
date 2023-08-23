package com.intermarche.moninter.ui.shared.retailmedia

import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.view.View
import androidx.databinding.BindingAdapter
import com.intermarche.moninter.ui.utils.Color
import com.intermarche.moninter.utils.convertDpToPixel

@BindingAdapter("borderColor")
fun setBorderColorDiptyque(view: View, borderColor: Color?) {
    borderColor?.let {
        val foreground = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setStroke(
                view.context?.convertDpToPixel(2)
                    ?: 2,
                borderColor,
            )
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            view.foreground = foreground
        }
    }
}
