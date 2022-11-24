package com.intermarche.moninter.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.intermarche.moninter.R
import com.skydoves.landscapist.CircularReveal
import com.skydoves.landscapist.glide.GlideImage
import com.skydoves.landscapist.glide.GlideImageState

@Composable
fun LoadImage(
    imageUrl: String?,
    @DrawableRes placeHolder: Int?,
    @DrawableRes error: Int?,
    contentScale: ContentScale = ContentScale.Fit,
    modifier: Modifier,
    colorFilter: ColorFilter? = null,
    @DrawableRes previewPlaceHolder: Int = R.drawable.bg_product_placeholder,
    circularReveal: CircularReveal? = null,
) {
    GlideImage(
        imageModel = imageUrl,
        placeHolder = placeHolder?.let { painterResource(id = placeHolder) },
        error = error?.let { painterResource(id = error) },
        contentScale = contentScale,
        modifier = modifier,
        colorFilter = colorFilter,
        previewPlaceholder = previewPlaceHolder,
        circularReveal = circularReveal
    )
}

@Composable
fun LoadImage(
    imageUrl: String?,
    loading: @Composable() (BoxScope.(imageState: GlideImageState.Loading) -> Unit)? = null,
    failure: @Composable() (BoxScope.(imageState: GlideImageState.Failure) -> Unit)? = null,
    contentScale: ContentScale = ContentScale.Fit,
    alignment: Alignment = Alignment.Center,
    modifier: Modifier,
    colorFilter: ColorFilter? = null,
    @DrawableRes previewPlaceHolder: Int = R.drawable.bg_product_placeholder,
    circularReveal: CircularReveal? = null,
) {
    GlideImage(
        imageModel = imageUrl,
        loading = loading,
        failure = failure,
        contentScale = contentScale,
        alignment = alignment,
        colorFilter = colorFilter,
        circularReveal = circularReveal,
        modifier = modifier,
        previewPlaceholder = previewPlaceHolder,
    )
}
