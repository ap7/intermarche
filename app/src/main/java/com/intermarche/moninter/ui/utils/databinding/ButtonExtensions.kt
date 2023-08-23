package com.intermarche.moninter.ui.utils.databinding

import android.graphics.Rect
import android.graphics.drawable.Drawable
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import androidx.databinding.BindingAdapter
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.collapse
import com.intermarche.moninter.utils.drawableLeft
import com.intermarche.moninter.utils.expand
import com.intermarche.moninter.utils.setDrawableLeftRes
import com.intermarche.moninter.utils.setDrawableRight

interface OnToggleChangeListener {
    fun onToggleChange(view: View?, isOpen: Boolean)
}

/**
 * Expand or collapse target view on button click.
 * Use it inside XML by simply adding :
 * ```
 *     toggleView="@{refOfMyView}"
 * ```
 * ...where `refOfMyView` is the R.id name of the referenced view in camelCase. In case of doubt, use AndroidStudio
 * completion.
 */
@BindingAdapter(
    "toggleView",
    "drawableLeft",
    "drawableLeftRes",
    "buttonToggleDrawableLeftUrl",
    "onToggle",
    requireAll = false,
)
fun addToggleFeature(
    button: TextView,
    targetView: View,
    drawableLeft: Drawable?,
    drawableLeftRes: Int?,
    leftDrawableUrl: String?,
    toggleListener: OnToggleChangeListener?,
) {
    button.apply {
        setDrawableRight(if (targetView.visibility == View.VISIBLE) R.drawable.ic_keyboard_arrow_up else R.drawable.ic_keyboard_arrow_down)
        setDrawableLeftRes(drawableLeftRes)
        drawableLeft?.let {
            button.drawableLeft = it
        }

        leftDrawableUrl?.let {
            loadLeftDrawable(button, it)
        }

        setOnClickListener {
            when (targetView.visibility) {
                View.VISIBLE -> {
                    targetView.collapse {
                        setDrawableRight(R.drawable.ic_keyboard_arrow_down)
                        toggleListener?.onToggleChange(this, false)
                    }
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
                        toggleListener?.onToggleChange(this, true)
                    }
                }
            }
        }
    }
}

@BindingAdapter("toggleView")
fun addToggleFeature(button: ImageButton, targetView: View) {
    button.apply {
        setImageResource(if (targetView.visibility == View.VISIBLE) R.drawable.ic_keyboard_arrow_up else R.drawable.ic_keyboard_arrow_down)

        setOnClickListener {
            when (targetView.visibility) {
                View.VISIBLE -> {
                    targetView.collapse { setImageResource(R.drawable.ic_keyboard_arrow_down) }
                }
                View.GONE -> {
                    targetView.expand {
                        setImageResource(R.drawable.ic_keyboard_arrow_up)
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

@BindingAdapter("disableButton")
fun disableButton(button: Button, disableButton: Boolean) {
    if (disableButton) {
        button.apply {
            isEnabled = false
            background.alpha = 70
        }
    }
}

fun loadLeftDrawable(button: TextView, url: String) {
    Glide.with(button.context)
        .load(url)
        .into(LeftDrawableTarget(button))
}

private class LeftDrawableTarget(private val button: TextView) : CustomTarget<Drawable>() {
    override fun onResourceReady(resource: Drawable, transition: Transition<in Drawable>?) {
        button.drawableLeft = resource
    }

    override fun onLoadCleared(placeholder: Drawable?) {
        // Nothing to DO
    }
}
