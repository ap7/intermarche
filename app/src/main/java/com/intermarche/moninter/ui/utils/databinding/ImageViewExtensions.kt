package com.intermarche.moninter.ui.utils.databinding

import androidx.databinding.BindingAdapter
import android.graphics.drawable.Drawable
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import android.widget.ImageView
import com.intermarche.moninter.ui.shared.views.ImageOption
import com.intermarche.moninter.ui.shared.views.ImageOption.Companion
import com.intermarche.moninter.ui.shared.views.loadUrl


@BindingAdapter("drawableRes")
fun drawableRes(view: ImageView, @DrawableRes drawableRes: Int?) {
    if (drawableRes == null || drawableRes == 0) return
    view.setImageDrawable(ContextCompat.getDrawable(view.context, drawableRes))
}

@BindingAdapter("tintRes")
fun tintRes(view: ImageView, @ColorRes tintRes: Int) {
    if (tintRes == 0) return
    view.imageTintList = ContextCompat.getColorStateList(view.context, tintRes)
}

@BindingAdapter("imageUrl", "placeholder", "onError", "placeholderRes", "onErrorRes", requireAll = false)
fun loadImage(imageView: ImageView, url: String?, placeholder: Drawable?, onError: Drawable?, placeholderRes: Int?, onErrorRes: Int?) {
    val options = mutableListOf<ImageOption>()

    placeholder?.let { options.add(ImageOption.placeholder(it)) } ?: placeholderRes?.let { options.add(ImageOption.placeholder(it)) }

    onError?.let { options.add(ImageOption.error(it)) } ?: onErrorRes?.let { options.add(ImageOption.error(it)) }

    imageView.loadUrl(url, *options.toTypedArray())
}

