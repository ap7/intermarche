package com.intermarche.moninter.ui.home.v3.homepromotion

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.ImageLoadingAnimation
import com.intermarche.moninter.ui.ImageLoadingPlaceholders
import com.intermarche.moninter.ui.LoadImage
import com.intermarche.moninter.ui.designsystem.atoms.ItmCard
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextSubtitle
import com.intermarche.moninter.ui.designsystem.utils.DP_16
import com.intermarche.moninter.ui.designsystem.utils.DP_8
import com.intermarche.moninter.ui.home.v2.HomePromoShopsViewModel.Companion.PROSPECTUS_ITEM_IMAGE_URL

@Composable
fun HomeTileProspectusComposable(
    onProspectusRedirection: () -> Unit
) {
    ItmCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = DP_16),
        onClick = {
            onProspectusRedirection()
        },
        withElevation = true,
        containerColor = ItmColors.white
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(DP_8)
        ) {
            LoadImage(
                imageUrl = PROSPECTUS_ITEM_IMAGE_URL,
                imagePlaceholders = ImageLoadingPlaceholders(
                    previewPlaceHolder = R.drawable.ic_product_error,
                    error = R.drawable.ic_product_error,
                ),
                imageAnimation = ImageLoadingAnimation.CircularReveal(),
                modifier = Modifier.requiredWidth(84.dp)
            )

            TextSubtitle(
                labelRes = R.string.prospectus_item_title,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@ExperimentalAnimationApi
@Preview(showBackground = true)
@Composable
fun HomeTileProspectusComposablePreview() {
    MonInterTheme {
        HomeTileProspectusComposable() {}
    }
}
