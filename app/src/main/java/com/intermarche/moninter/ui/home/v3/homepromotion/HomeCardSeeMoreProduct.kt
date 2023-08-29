package com.intermarche.moninter.ui.home.v3.homepromotion

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun HomeShopCardSeeMoreProduct(
    shopId: String,
    onSeeMoreProductClick: (String) -> Unit,
) {
    SliderSeeMoreProductBloc(
        modifier = Modifier
            .width(SHOP_CARD_WIDTH)
            .defaultMinSize(SHOP_CARD_WIDTH),
    ) {
        onSeeMoreProductClick(shopId)
    }
}

@ExperimentalAnimationApi
@Preview(showBackground = true)
@Composable
fun CardSeeMoreProductPreview() {
    HomeShopCardSeeMoreProduct(
        shopId = "1332",
    ) {}
}
