package com.intermarche.moninter.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.intermarche.moninter.R

@Composable
fun LoadImage(
    imageUrl: String?,
    modifier: Modifier = Modifier,
    imageOptions: ImageLoadingOptions = ImageLoadingOptions(),
    imageAnimation: ImageLoadingAnimation? = null,
    imagePlaceholders: ImageLoadingPlaceholders = ImageLoadingPlaceholders(),
) {
    LandcapistLoadImage(
        imageUrl = imageUrl,
        modifier = modifier,
        imageOptions = imageOptions,
        imageAnimation = imageAnimation,
        imagePlaceholders = imagePlaceholders,
    )
}

@Composable
fun ImagePlaceholder(imgRes: Int, scope: BoxScope) {
    scope.apply {
        Box(modifier = Modifier.matchParentSize()) {
            Image(
                painterResource(id = imgRes),
                null,
                modifier = Modifier.align(Alignment.Center),
            )
        }
    }
}

sealed class ImageLoadingAnimation {
    object None : ImageLoadingAnimation()
    class CircularReveal(val duration: Int = 350) : ImageLoadingAnimation()
}

data class ImageLoadingOptions(
    val contentScale: ContentScale = ContentScale.Fit,
    val alignment: Alignment = Alignment.Center,
    val colorFilter: ColorFilter? = null,
    val resizeData: Pair<Int, Int> = Pair(-1, -1),
)

data class ImageLoadingPlaceholders(
    @DrawableRes val placeHolder: Int? = null,
    @DrawableRes val error: Int? = null,
    @DrawableRes val previewPlaceHolder: Int = R.drawable.bg_product_placeholder,
)
