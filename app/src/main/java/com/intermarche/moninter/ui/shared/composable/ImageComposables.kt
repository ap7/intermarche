package com.intermarche.moninter.ui.shared.composable

import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.ContentScale.Companion
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.intermarche.moninter.R

@Composable
fun LoadImage(
    modifier: Modifier,
    url: String?,
    placeholderRes: Int? = null,
    errorRes: Int? = null,
    grayScale: Boolean = false,
    contentScale: ContentScale = ContentScale.Fit
) {
    val colorFilter = if (grayScale) ColorFilter.colorMatrix(grayScaleMatrix) else null
    if (LocalInspectionMode.current) {
        // Glide breaks Compose Preview mode, use this snippet while debugging the view.
        modifier.apply {
            background(color = ItmColors.orange500)
        }
        Image(
            painter = painterResource(id = R.drawable.ic_objet_question),
            contentDescription = "",
            modifier = modifier,
            colorFilter = colorFilter,
            contentScale = contentScale
        )
    } else {
        LoadImageWithGlide(
            url = url,
            placeholderRes = placeholderRes,
            errorRes = errorRes
        ).value?.let { bitmap ->
            val imageRes = bitmap.asImageBitmap()
            Image(
                bitmap = imageRes,
                contentDescription = "",
                modifier = modifier,
                colorFilter = colorFilter,
                contentScale = contentScale
            )
        }
    }
}

@Composable
fun LoadImageWithGlide(
    url: String?,
    @DrawableRes placeholderRes: Int?,
    @DrawableRes errorRes: Int?
): MutableState<Bitmap?> {
    val bitmapState: MutableState<Bitmap?> = remember {
        mutableStateOf(null)
    }
    var bitmapError: Bitmap? = null

    errorRes?.let {
        Glide.with(LocalContext.current).asBitmap().load(errorRes)
            .into(object : CustomTarget<Bitmap>() {
                override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap>?) {
                    bitmapError = resource
                }

                override fun onLoadCleared(placeholder: Drawable?) {}
            })
    }

    placeholderRes?.let {
        Glide.with(LocalContext.current).asBitmap().load(placeholderRes)
            .into(object : CustomTarget<Bitmap>() {
                override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap>?) {
                    bitmapState.value = resource
                }

                override fun onLoadCleared(placeholder: Drawable?) {}
            })
    }

    url?.let {
        Glide.with(LocalContext.current).asBitmap().load(url).into(object : CustomTarget<Bitmap>() {
            override fun onLoadFailed(errorDrawable: Drawable?) {
                super.onLoadFailed(errorDrawable)
                errorDrawable?.let {
                    bitmapState.value = bitmapError
                }
            }

            override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap>?) {
                bitmapState.value = resource
            }

            override fun onLoadCleared(placeholder: Drawable?) {
            }
        })
    }
    return bitmapState
}

val grayScaleMatrix = ColorMatrix(
    floatArrayOf(
        0.88f, 0.88f, 0.88f, 0f, 0f,
        0.88f, 0.88f, 0.88f, 0f, 0f,
        0.88f, 0.88f, 0.88f, 0f, 0f,
        0f, 0f, 0f, 1f, 0f
    )
)
