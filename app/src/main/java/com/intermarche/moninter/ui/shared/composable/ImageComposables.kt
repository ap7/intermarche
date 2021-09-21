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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.intermarche.moninter.R

@Composable
fun LoadImage(modifier: Modifier, url: String?, placeholderRes: Int, grayScale: Boolean = false) {
    val colorFilter = if (grayScale) ColorFilter.colorMatrix(grayScaleMatrix) else null
    if (LocalInspectionMode.current) {
        // Glide breaks Compose Preview mode, use this snippet while debugging the view.
        modifier.apply { 
            background(color = colorResource(id = R.color.order_status_pending))
        }
        Image(
            painter = painterResource(id = R.drawable.ic_objet_question),
            contentDescription = "",
            modifier = modifier,
            colorFilter = colorFilter,
        )
    } else {
        LoadPictureWithUrl(
            url = url,
            placeholder = placeholderRes
        ).value?.let { bitmap ->
            val imageRes = bitmap.asImageBitmap()
            Image(
                bitmap = imageRes,
                contentDescription = "",
                modifier = modifier,
                colorFilter = colorFilter
            )
        }
    }
}

@Composable
fun LoadPictureWithUrl(url: String?, @DrawableRes placeholder: Int): MutableState<Bitmap?> {
    val bitmapState: MutableState<Bitmap?> = remember {
        mutableStateOf(null)
    }

    Glide.with(LocalContext.current).asBitmap().load(placeholder)
        .into(object : CustomTarget<Bitmap>() {
            override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap>?) {
                bitmapState.value = resource
            }

            override fun onLoadCleared(placeholder: Drawable?) {
            }
        })

    url?.let {
        Glide.with(LocalContext.current).asBitmap().load(url).into(object : CustomTarget<Bitmap>() {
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
