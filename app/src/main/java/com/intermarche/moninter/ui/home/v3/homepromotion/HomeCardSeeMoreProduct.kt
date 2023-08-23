package com.intermarche.moninter.ui.home.v3.homepromotion

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.intermarche.moninter.ui.product.productcell.CellProductRenderChooser

@Composable
fun HomeShopCardSeeMoreProduct(
    shopId: String,
    onSeeMoreProductClick: (String) -> Unit,
) {
    SliderSeeMoreProductBloc(
        modifier = Modifier
            .width(SHOP_CARD_WIDTH)
            .then(
                if (!CellProductRenderChooser.isProductCellRedesignEnabled) {
                    Modifier.height(
                        SHOP_CARD_HEIGHT,
                    )
                } else {
                    Modifier.defaultMinSize(
                        minHeight = SHOP_CARD_HEIGHT,
                    )
                },
            ),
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
