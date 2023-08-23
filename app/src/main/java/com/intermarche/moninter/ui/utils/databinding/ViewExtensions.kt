package com.intermarche.moninter.ui.utils.databinding

import android.graphics.Color
import android.graphics.Rect
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.view.View.OnFocusChangeListener
import android.view.View.OnLayoutChangeListener
import android.view.ViewGroup
import android.view.ViewGroup.MarginLayoutParams
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.MenuRes
import androidx.cardview.widget.CardView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.Guideline
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.isVisible
import androidx.databinding.BindingAdapter
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.SimpleTarget
import com.bumptech.glide.request.transition.Transition
import com.google.android.material.card.MaterialCardView
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.collapse
import com.intermarche.moninter.utils.convertDpToPixel
import com.intermarche.moninter.utils.deepEnable
import com.intermarche.moninter.utils.expand
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.inputMethodManager
import com.intermarche.moninter.utils.show

/**
 * Databinding extension method to avoid using this kind of code inside the XML :
 * ```
 *     android:visibility="@{model.isShown ? View.VISIBLE : View.GONE}"
 * ```
 * Though this notation is valid, it is discouraged to have java code inside the XML, and it's better that the view
 * shall have no reference to the java variables. Then it's easier to have a simple `boolean` set to toggle the
 * visibility of the view, and more readable inside the unit tests of the viewModel.
 */
@BindingAdapter("visible", "whenNotVisible", "animated", requireAll = false)
fun setVisible(view: View, visible: Boolean?, whenNotVisible: String?, animated: Boolean = false) {
    if (visible == true) {
        view.show(animated)
    } else {
        when (whenNotVisible?.lowercase()) {
            "gone", null -> view.go(animated)
            "invisible" -> view.hide(animated)
            else -> throw IllegalStateException("Unknown visibility $whenNotVisible")
        }
    }
}

@BindingAdapter("animatedVisible")
fun setAnimatedVisible(view: View, visible: Boolean?) {
    val currentState = view.visibility == View.VISIBLE
    if (visible != null && visible != currentState) {
        if (visible) {
            view.show(true)
        } else {
            view.go(true)
        }
    }
}

const val BOTTOM_ANIMATION_APPEAR = 1
const val BOTTOM_ANIMATION_DISAPPEAR = 0

@BindingAdapter("bottomUpAnimation")
fun setBottomUpAnimation(view: View, animCode: Int?) {
    animCode?.let { animationNeeded ->
        val anim = when (animationNeeded) {
            BOTTOM_ANIMATION_APPEAR -> {
                AnimationUtils.loadAnimation(view.context, R.anim.appear_from_bottom)
            }
            BOTTOM_ANIMATION_DISAPPEAR -> {
                AnimationUtils.loadAnimation(view.context, R.anim.disappear_from_bottom)
            }
            else -> {
                null
            }
        }
        anim?.let {
            it.setAnimationListener(object : Animation.AnimationListener {
                override fun onAnimationRepeat(animation: Animation?) {
                }

                override fun onAnimationEnd(animation: Animation?) {
                    if (animationNeeded == BOTTOM_ANIMATION_DISAPPEAR) {
                        view.go()
                    }
                }

                override fun onAnimationStart(animation: Animation?) {
                    view.show()
                }
            })
            view.startAnimation(it)
        }
    }
}

/**
 * Expand the view if [expand] is true and view is not visible,
 * collapse the view if [expand] is false and view is visible,
 * otherwise, do nothing.
 */
@BindingAdapter("expand")
fun setExpandable(view: View, expand: Boolean?) {
    if (expand != null) {
        when {
            !expand && view.isVisible -> view.collapse()
            expand && !view.isVisible -> view.expand()
        }
    }
}

@BindingAdapter(
    "backgroundColorRes",
    "backgroundRes",
    "backgroundColorCode",
    "backgroundColor",
    requireAll = false,
)
fun setBackgroundColor(
    view: View,
    @ColorRes color: Int?,
    @DrawableRes drawableRes: Int?,
    colorCode: String?,
    colorValue: Int?,
) {
    when {
        color == null && drawableRes == null && colorCode == null && colorValue == null ->
            view.background =
                null
        drawableRes != null -> view.setBackgroundResource(drawableRes)
        color != null -> view.setBackgroundColor(
            ResourcesCompat.getColor(
                view.resources,
                color,
                null,
            ),
        )
        colorCode != null -> if (view is CardView) {
            view.setCardBackgroundColor(Color.parseColor(colorCode))
        } else {
            view.setBackgroundColor(Color.parseColor(colorCode))
        }
        colorValue != null -> {
            view.setBackgroundColor(colorValue)
        }
    }
}

@BindingAdapter("backgroundTintRes")
fun setBackgroundTint(view: View, colorRes: Int?) {
    colorRes?.let {
        if (it != 0) {
            view.backgroundTintList = ContextCompat.getColorStateList(view.context, colorRes)
        }
    }
}

@BindingAdapter("viewLayoutWeight")
fun setLayoutWeight(view: View, weight: Float) {
    val layoutParams = view.layoutParams as? LinearLayout.LayoutParams
    layoutParams?.let {
        it.weight = weight
        view.layoutParams = it
    }
}

@BindingAdapter("blockTouchEvents")
fun blockTouchEvents(view: View, block: Boolean) {
    if (block) {
        view.setOnTouchListener { _, _ -> true }
    } else {
        view.setOnTouchListener(null)
    }
}

@BindingAdapter("enabled")
fun enable(view: View, enable: Boolean) {
    view.deepEnable(enable)
}

@BindingAdapter(
    "backgroundUrl",
    "backgroundPlaceholder",
    "backgroundPlaceholderRes",
    requireAll = false,
)
fun setBackgroundUrl(
    view: View,
    url: String?,
    placeholder: Drawable?,
    @DrawableRes placeholderRes: Int?,
) {
    placeholderRes?.let { view.setBackgroundResource(it) }
    placeholder?.let { view.background = it }

    if (url.isNullOrBlank()) {
        return
    }

    if (!loadIntoBackground(view, url)) {
        view.addOnLayoutChangeListener(object : OnLayoutChangeListener {
            override fun onLayoutChange(
                v: View?,
                left: Int,
                top: Int,
                right: Int,
                bottom: Int,
                oldLeft: Int,
                oldTop: Int,
                oldRight: Int,
                oldBottom: Int,
            ) {
                if (loadIntoBackground(view, url)) view.removeOnLayoutChangeListener(this)
            }
        })
    }
}

private fun loadIntoBackground(view: View, url: String?): Boolean {
    return if (view.width > 0 && view.height > 0) {
        Glide.with(view)
            .load(url)
            .into(BackgroundTarget(view))
        true
    } else {
        false
    }
}

private class BackgroundTarget(private val view: View) :
    SimpleTarget<Drawable>(view.width, view.height) {
    override fun onResourceReady(resource: Drawable, transition: Transition<in Drawable>?) {
        view.background = resource
    }
}

@BindingAdapter("solid")
fun setSolid(view: View, color: Int?) {
    if (color != null) {
        (view.background as? GradientDrawable)?.setColor(color)
    }
}

@BindingAdapter("stroke")
fun setStroke(view: View, color: Int?) {
    if (color != null) {
        (view.background as? GradientDrawable)?.setStroke(
            view.context?.convertDpToPixel(1)
                ?: 1,
            color,
        )
    }
}

@BindingAdapter("margin")
fun setMargin(view: View, margin: Int) {
    val layoutParams = view.layoutParams
    if (layoutParams is MarginLayoutParams) {
        layoutParams.setMargins(
            view.context.convertDpToPixel(margin),
            view.context.convertDpToPixel(margin),
            view.context.convertDpToPixel(margin),
            view.context.convertDpToPixel(margin),
        )
        view.requestLayout()
    }
}

@BindingAdapter("strokeWidth")
fun setStrokeWidth(view: MaterialCardView, width: Int) {
    view.strokeWidth = view.context.convertDpToPixel(width)
}

@BindingAdapter("layoutMarginTop")
fun setLayoutMarginTop(view: View, dimen: Float) {
    val layoutParams = view.layoutParams as MarginLayoutParams
    layoutParams.topMargin = dimen.toInt()
    view.layoutParams = layoutParams
}

@BindingAdapter("layoutMarginTopDp")
fun setLayoutMarginTopDp(view: View, dimenDp: Int) {
    val layoutParams = view.layoutParams as MarginLayoutParams
    layoutParams.topMargin = view.context.convertDpToPixel(dimenDp)
    view.layoutParams = layoutParams
}

@BindingAdapter("layoutMarginBottom")
fun setLayoutMarginBottom(view: View, dimen: Float) {
    val layoutParams = view.layoutParams as MarginLayoutParams
    layoutParams.bottomMargin = dimen.toInt()
    view.layoutParams = layoutParams
}

@BindingAdapter("layoutMarginLeft")
fun setLayoutMarginLeft(view: View, dimen: Float) {
    val layoutParams = view.layoutParams as MarginLayoutParams
    layoutParams.leftMargin = dimen.toInt()
    view.layoutParams = layoutParams
}

@BindingAdapter("layoutMarginRight")
fun setLayoutMarginRight(view: View, dimen: Float) {
    val layoutParams = view.layoutParams as MarginLayoutParams
    layoutParams.rightMargin = dimen.toInt()
    view.layoutParams = layoutParams
}

@BindingAdapter("layoutCardWidth", "horizontalScrolling", requireAll = true)
fun setCardLayoutWidth(view: View, width: Int, horizontalScrolling: Boolean) {
    if (horizontalScrolling) {
        val offset = view.context.resources.getDimension(R.dimen.value_64dp)
        val layoutParams = view.layoutParams as MarginLayoutParams
        layoutParams.width = width - offset.toInt()
        view.layoutParams = layoutParams
    }
}

@BindingAdapter("layoutCardHeight", "verticalScrolling", requireAll = true)
fun setCardLayoutHeight(view: View, height: Int, verticalScrolling: Boolean) {
    if (verticalScrolling) {
        val offset = view.context.resources.getDimension(R.dimen.value_152dp)
        val layoutParams = view.layoutParams as MarginLayoutParams
        layoutParams.height = height - offset.toInt()
        view.layoutParams = layoutParams
    }
}

fun View.isPartiallyVisible(): Boolean {
    val scrollBounds = Rect()
    getHitRect(scrollBounds)
    return getLocalVisibleRect(scrollBounds)
}

fun View.isFullyVisible(): Boolean {
    val rect = Rect()
    if (this.getGlobalVisibleRect(rect) && this.height == rect.height() && this.width == rect.width()) {
        return true
    }
    return false
}

@BindingAdapter("setHorizontalBias")
fun setHorizontalBias(view: View, bias: Float) {
    val params = view.layoutParams as ConstraintLayout.LayoutParams
    params.horizontalBias = bias
    view.layoutParams = params
}

@BindingAdapter("focusFlag")
fun setViewFocus(editText: EditText, isFocused: Boolean) {
    if (isFocused) {
        editText.requestFocus()
        editText.context.inputMethodManager.showSoftInput(editText, 0)
    } else {
        editText.windowToken?.let {
            editText.context.inputMethodManager.hideSoftInputFromWindow(
                it,
                0,
            )
        }
    }
}

@BindingAdapter("widthDp", "heightDp", requireAll = false)
fun setLayoutWidthHeightDp(view: View, width: Int?, height: Int?) {
    val toLayoutParamsValue = { dimenDp: Int ->
        when (dimenDp) {
            ViewGroup.LayoutParams.MATCH_PARENT -> ViewGroup.LayoutParams.MATCH_PARENT
            ViewGroup.LayoutParams.WRAP_CONTENT -> ViewGroup.LayoutParams.WRAP_CONTENT
            else -> view.context.convertDpToPixel(dimenDp)
        }
    }
    val layoutParams = view.layoutParams
    if (width != null) layoutParams.width = toLayoutParamsValue(width)
    if (height != null) layoutParams.height = toLayoutParamsValue(height)
    view.layoutParams = layoutParams
}

fun View.showMoreMenu(@MenuRes moreMenuId: Int, onItemSelected: (itemId: Int) -> Boolean) {
    PopupMenu(context, this).apply {
        setOnMenuItemClickListener { menuItem ->
            onItemSelected(menuItem.itemId)
        }
        inflate(moreMenuId)
    }.show()
}

@BindingAdapter("onFocusChanged")
fun setOnFocusChangedListener(view: View, listener: OnFocusChangeListener?) {
    view.onFocusChangeListener = listener
}

@BindingAdapter("constraintVerticalBias")
fun setConstraintVerticalBias(view: View, bias: Float?) {
    val params = view.layoutParams as? ConstraintLayout.LayoutParams
    if (params != null && bias != null) {
        params.verticalBias = bias
    }
}

@BindingAdapter("clipToOutline")
fun setClipToOutline(view: View, clipToOutLine: Boolean?) {
    clipToOutLine?.let { view.clipToOutline = it }
}

@BindingAdapter("onLongClick")
fun setOnLongClick(view: View, action: () -> Unit) {
    view.setOnLongClickListener {
        action()
        return@setOnLongClickListener true
    }
}

@BindingAdapter("layout_constraintGuide_begin")
fun setLayoutConstraintGuideBegin(guideline: Guideline, percent: Float) {
    val params = guideline.layoutParams as ConstraintLayout.LayoutParams
    params.guidePercent = percent
    guideline.layoutParams = params
}

@BindingAdapter("load_dynamic_string", "format_dynamic_string")
fun setLoadFormatDynamicString(textview: TextView, stringId: Int, formatValue: String) {
    if (stringId != 0 && formatValue.isNotEmpty()) {
        textview.text = textview.context.getString(stringId, formatValue)
    }
}
