package com.intermarche.moninter.ui.utils.databinding

import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.PorterDuff
import android.graphics.drawable.Drawable
import android.view.View
import android.widget.ImageView
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat
import androidx.databinding.BindingAdapter
import com.intermarche.moninter.ui.shared.views.ImageOption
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

@BindingAdapter("tintColor")
fun tintColor(view: ImageView, tintColor: Int) {
    if (tintColor == 0) return
    ImageViewCompat.setImageTintList(view, ColorStateList.valueOf(tintColor))
}

@BindingAdapter("imageVisibility")
fun setImageViewVisibility(imageView: ImageView, isVisible: Boolean) {
    imageView.visibility = if (isVisible) View.VISIBLE else View.GONE
}

@BindingAdapter(
    "imageUrl",
    "placeholder",
    "onError",
    "placeholderRes",
    "onErrorRes",
    requireAll = false,
)
fun loadImage(
    imageView: ImageView,
    url: String?,
    placeholder: Drawable?,
    onError: Drawable?,
    placeholderRes: Int?,
    onErrorRes: Int?,
) {
    val options = mutableListOf<ImageOption>()

    placeholder?.let { options.add(ImageOption.placeholder(it)) }
        ?: placeholderRes?.let { options.add(ImageOption.placeholder(it)) }

    onError?.let { options.add(ImageOption.error(it)) }
        ?: onErrorRes?.let { options.add(ImageOption.error(it)) }

    if (!url.isNullOrBlank()) {
        imageView.loadUrl(url, *options.toTypedArray())
    } else if (!options.isNullOrEmpty()) {
        imageView.loadUrl(null, *options.toTypedArray())
    }
}

@BindingAdapter("gray")
fun setGray(view: ImageView, isGray: Boolean) {
    if (isGray) {
        val matrix = ColorMatrix()
        matrix.setSaturation(0f)
        view.colorFilter = ColorMatrixColorFilter(matrix)
    } else {
        view.clearColorFilter()
    }
}

@BindingAdapter("colorFilter")
fun setColorFilter(imageView: ImageView, color: Int) {
    imageView.setColorFilter(color, PorterDuff.Mode.SRC_ATOP)
}

@BindingAdapter("android:contentDescription")
fun setContentDescriptionRes(imageView: ImageView, resId: Int) {
    imageView.contentDescription = imageView.resources.getString(resId)
}

@BindingAdapter("bitmap")
fun setBitmap(imageView: ImageView, bitmap: Bitmap?) {
    if (bitmap == null) return
    imageView.setImageBitmap(bitmap)
}
