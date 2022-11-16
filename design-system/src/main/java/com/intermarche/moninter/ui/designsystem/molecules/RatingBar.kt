package com.intermarche.moninter.ui.designsystem.molecules

import android.graphics.drawable.LayerDrawable
import androidx.appcompat.widget.AppCompatRatingBar
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.graphics.BlendModeColorFilterCompat
import androidx.core.graphics.BlendModeCompat
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme

@Composable
fun ItmRatingPost(
    rating: Float,
    postName: String,
    postDate: String?,
    comment: String?,
    modifier: Modifier = Modifier
) {
    Column(modifier = Modifier) {
        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Rating(rating)
            Text(
                postName,
                style = MaterialTheme.typography.headlineLarge
            )
        }
        if (postDate != null) {
            Text(
                postDate,
                color = ItmColors.grey600,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        if (comment != null) {
            Spacer(Modifier.height(8.dp))
            Text(comment, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
fun ItmRatingGlobal(rating: Float, globalLabel: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Rating(rating)
        Text(
            globalLabel,
            style = MaterialTheme.typography.titleMedium
        )
    }
}

@Composable
private fun Rating(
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
                        ItmColors.yellow900.toArgb(),
                        BlendModeCompat.SRC_ATOP
                    )
            }
            numStars = numberOfStar
        }
    })
}

@ExperimentalAnimationApi
@Preview(showBackground = true)
@Composable
fun RatingBarPreview() = Rating(rating = 3.5F)

@Preview
@Composable
fun ItmRatingGlobalPreview() {
    MonInterTheme {
        ItmRatingGlobal(2.5F, "(2.5/5) avis")
    }
}

@Preview
@Composable
fun ItmRatingPostPreview() {
    MonInterTheme {
        ItmRatingPost(2.5F, "Aurore", "posté le 03/04/2020", "comments")
    }
}
