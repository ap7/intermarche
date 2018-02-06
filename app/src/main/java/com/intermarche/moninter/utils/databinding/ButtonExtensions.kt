package com.intermarche.moninter.utils.databinding

import android.databinding.BindingAdapter
import android.graphics.Rect
import android.support.annotation.DrawableRes
import android.view.View
import android.widget.Button
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.collapse
import com.intermarche.moninter.utils.expand
import com.intermarche.moninter.utils.setDrawableRight

/**
 * Expand or collapse target view on button click.
 * Use it inside XML by simply adding :
 * ```
 *     toggleView="@{refOfMyView}"
 * ```
 * ...where `refOfMyView` is the R.id name of the referenced view in camelCase. In case of doubt, use AndroidStudio
 * completion.
 */
@BindingAdapter("toggleView")
fun addToggleFeature(button: Button, targetView: View) {
    button.apply {
        setDrawableRight(if (targetView.visibility == View.VISIBLE) R.drawable.ic_keyboard_arrow_up else R.drawable.ic_keyboard_arrow_down)

        setOnClickListener {
            when (targetView.visibility) {
                View.VISIBLE -> {
                    targetView.collapse { setDrawableRight(R.drawable.ic_keyboard_arrow_down) }
                }
                View.GONE -> {
                    targetView.expand {
                        setDrawableRight(R.drawable.ic_keyboard_arrow_up)
                        val buttonRect = Rect()
                        button.getDrawingRect(buttonRect)
                        val targetRect = Rect()
                        targetView.getDrawingRect(targetRect)
                        targetRect.union(buttonRect)
                        button.requestRectangleOnScreen(targetRect)
                    }
                }
            }
        }
    }

}
