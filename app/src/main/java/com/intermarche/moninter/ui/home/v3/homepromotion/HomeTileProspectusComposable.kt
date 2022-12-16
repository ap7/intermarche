package com.intermarche.moninter.ui.home.v3.homepromotion

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.LoadImage
import com.intermarche.moninter.ui.designsystem.atoms.ItmCard
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextContentLSB
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle1
import com.intermarche.moninter.ui.designsystem.utils.DP_16
import com.intermarche.moninter.ui.designsystem.utils.DP_24
import com.intermarche.moninter.ui.designsystem.utils.DP_8
import com.intermarche.moninter.ui.home.v2.HomePromoShopsViewModel.Companion.PROSPECTUS_ITEM_IMAGE_URL
import com.skydoves.landscapist.CircularReveal

@Composable
fun HomeTileProspectusComposable(
    onProspectusRedirection: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ItmColors.white)
            .padding(vertical = DP_24, horizontal = DP_16),
        verticalArrangement = Arrangement.spacedBy(DP_8)
    ) {
        TextTitle1(
            stringResource(R.string.home_promo_shops_prospectus_title),
            modifier = Modifier.fillMaxWidth()
        )
        ItmCard(
            modifier = Modifier
                .fillMaxWidth(),
            onClick = {
                onProspectusRedirection()
            },
            withElevation = true
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(DP_8)
            ) {
                LoadImage(
                    imageUrl = PROSPECTUS_ITEM_IMAGE_URL,
                    placeHolder = R.drawable.bg_product_placeholder,
                    error = R.drawable.ic_product_error,
                    modifier = Modifier
                        .size(84.dp),
                    contentScale = ContentScale.Fit,
                    circularReveal = CircularReveal(),
                    previewPlaceHolder = R.drawable.ic_product_error
                )

                TextContentLSB(
                    labelRes = R.string.prospectus_item_title,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    overflow = TextOverflow.Ellipsis
                )
            }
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
