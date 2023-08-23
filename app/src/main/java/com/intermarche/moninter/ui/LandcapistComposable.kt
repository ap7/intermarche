package com.intermarche.moninter.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntSize
import com.skydoves.landscapist.ImageOptions
import com.skydoves.landscapist.animation.circular.CircularRevealPlugin
import com.skydoves.landscapist.components.rememberImageComponent
import com.skydoves.landscapist.glide.GlideImage
import com.skydoves.landscapist.plugins.ImagePlugin

@Composable
fun LandcapistLoadImage(
    imageUrl: String?,
    modifier: Modifier = Modifier,
    imageOptions: ImageLoadingOptions = ImageLoadingOptions(),
    imageAnimation: ImageLoadingAnimation? = null,
    imagePlaceholders: ImageLoadingPlaceholders = ImageLoadingPlaceholders(),
) {
    GlideImage(
        imageModel = { imageUrl },
        imageOptions = imageOptions.convertToLandcapistOptions(),
        modifier = modifier,
        component = rememberImageComponent {
            imageAnimation?.convertToLandcapistAnimation()?.let { +it }
        },
        previewPlaceholder = imagePlaceholders.previewPlaceHolder,
        loading = { imagePlaceholders.placeHolder?.let { ImagePlaceholder(it, this) } },
        failure = { imagePlaceholders.error?.let { ImagePlaceholder(it, this) } },
    )
}

fun ImageLoadingAnimation.convertToLandcapistAnimation(): ImagePlugin.PainterPlugin? =
    when (this) {
        is ImageLoadingAnimation.CircularReveal -> CircularRevealPlugin(duration)
        ImageLoadingAnimation.None -> null
    }

fun ImageLoadingOptions.convertToLandcapistOptions(): ImageOptions {
    return ImageOptions(
        contentScale = contentScale,
        alignment = alignment,
        colorFilter = colorFilter,
        requestSize = IntSize(resizeData.first, resizeData.second),
    )
}
