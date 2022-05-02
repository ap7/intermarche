package com.intermarche.moninter.ui.designsystem.molecules

import android.graphics.drawable.LayerDrawable
import androidx.appcompat.widget.AppCompatRatingBar
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.graphics.BlendModeColorFilterCompat
import androidx.core.graphics.BlendModeCompat
import com.intermarche.moninter.R
import timber.log.Timber

@Composable
fun Rating(
    rating: Float,
    numberOfStar: Int = 5
) {
    AndroidView(factory = { context ->
        AppCompatRatingBar(context, null, android.R.attr.ratingBarStyleSmall).apply {
            setIsIndicator(true)
            this.rating = rating
            kotlin.runCatching {
                (progressDrawable as LayerDrawable).getDrawable(2)
                    .colorFilter =
                    BlendModeColorFilterCompat.createBlendModeColorFilterCompat(
                        ContextCompat.getColor(context, R.color.yellow900),
                        BlendModeCompat.SRC_ATOP
                    )
            }.onFailure {
                Timber.e("failed to set color ")
            }
            numStars = numberOfStar
        }
    })
}

@ExperimentalAnimationApi
@Preview(showBackground = true)
@Composable
fun RatingBarPreview() = Rating(rating = 3.5F)
