package com.intermarche.moninter.ui.utils.databinding

import android.databinding.BindingAdapter
import android.databinding.BindingMethod
import android.databinding.BindingMethods
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.support.annotation.ColorRes
import android.support.annotation.DrawableRes
import android.support.annotation.StringRes
import android.support.v4.content.ContextCompat
import android.widget.TextView

@BindingAdapter("bold")
fun setBold(view: TextView, bold: Boolean) {
    val typeface = view.typeface
    view.setTypeface(typeface, if (bold) Typeface.BOLD else Typeface.NORMAL)
}

@BindingAdapter(value = ["textRes", "textArgs"], requireAll = false)
fun setTextResource(view: TextView, @StringRes stringRes: Int?, args: Array<Any?>?) {
    val stringRes = stringRes?:0

    if ( stringRes == 0) {
        view.text = ""
    } else {
        if(args == null){
            view.setText(stringRes)
        }else {
            view.text = view.context.getString(stringRes, *args)
        }
    }
}

@BindingAdapter("drawableStartRes", "drawableTopRes", "drawableEndRes", "drawableBottomRes", requireAll = false)
fun drawableRes(view: TextView, @DrawableRes start: Int?, @DrawableRes top: Int?, @DrawableRes end: Int?, @DrawableRes bottom: Int?) {
    view.setCompoundDrawablesRelativeWithIntrinsicBounds(start ?: 0, top ?: 0, end ?: 0, bottom ?: 0)
}

@BindingAdapter("drawableStart", "drawableTop", "drawableEnd", "drawableBottom", requireAll = false)
fun drawable(view: TextView, start: Drawable?, @DrawableRes top: Drawable?, @DrawableRes end: Drawable?, @DrawableRes bottom: Drawable?) {
    view.setCompoundDrawablesRelativeWithIntrinsicBounds(start, top, end, bottom)
}

@BindingAdapter("textColorRes")
fun textColorRes(view: TextView, @ColorRes colorRes: Int) {
    view.setTextColor(ContextCompat.getColor(view.context, colorRes))
}


@BindingMethods(BindingMethod(type = TextView::class, attribute = "maxLines", method = "setMaxLines"))
class TextViewExtensionsExtensions
