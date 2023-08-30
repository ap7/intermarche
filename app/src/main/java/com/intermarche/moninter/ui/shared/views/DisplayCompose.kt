package com.intermarche.moninter.ui.shared.views

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.core.analytics.RetailMediaFromCalled
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.domain.retailmedia.DisplayFormat
import com.intermarche.moninter.ui.LoadImage
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.shared.views.product.BannerConfig.DISPLAY_RATIO
import com.intermarche.moninter.ui.utils.clickhandler.handleDisplayRetailMediaClick

@Composable
fun DisplayRetailMediaCompose(
    displayFormat: DisplayFormat?,
    tagManager: TagManager,
    fromCalled: RetailMediaFromCalled,
) {
    if (displayFormat != null) {
        MonInterTheme {
            val context = LocalContext.current
            val shopId = displayFormat.retailMediaAd.callToAction?.shopId
            if (shopId != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(ratio = DISPLAY_RATIO)
                        .clickable {
                            displayFormat.handleDisplayRetailMediaClick(
                                context,
                                tagManager,
                                shopId,
                                fromCalled = fromCalled,
                                auctionId = displayFormat.retailMediaAd.auctionId,
                            )
                        },
                ) {
                    LoadImage(
                        imageUrl = displayFormat.retailMediaAd.bannerImageUrl,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    displayFormat.retailMediaAd.callToAction?.let {
                        ItmFilledButton(
                            labelString = it.text,
                            onClick = {
                                displayFormat.handleDisplayRetailMediaClick(
                                    context,
                                    tagManager,
                                    shopId,
                                    fromCalled = fromCalled,
                                    auctionId = displayFormat.retailMediaAd.auctionId,
                                )
                            },
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 16.dp),
                        )
                    }
                }
            }
        }
    }
}
