package com.intermarche.moninter.ui.home.v3

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.product.productcell.CellProductRenderChooser

@Composable
fun HomeShopCardSeeMoreProduct(
    shopId: String,
    onSeeMoreProductClick: (String) -> Unit
) {
    Card(
        elevation = CardDefaults.cardElevation(SHOP_CARD_ELEVATION),
        shape = RoundedCornerShape(SHOP_CARD_ROUNDED_CORNER_SHAPE),
        modifier = Modifier.width(SHOP_CARD_WIDTH).then(
            if (!CellProductRenderChooser.isProductCellRedesignEnabled) Modifier.height(
                SHOP_CARD_HEIGHT
            ) else Modifier.defaultMinSize(
                minHeight = SHOP_CARD_HEIGHT
            )
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
                .clickable { onSeeMoreProductClick(shopId) }
                .padding(8.dp)
        ) {
            TextContentSR(
                labelString = stringResource(R.string.home_promo_shops_card_see_more_products),
                textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.Center),
                color = ItmColors.red500,
                overflow = TextOverflow.Ellipsis,
                maxLines = 3
            )
        }
    }
}

@ExperimentalAnimationApi
@Preview(showBackground = true)
@Composable
fun CardSeeMoreProductPreview() {
    HomeShopCardSeeMoreProduct(
        shopId = "1332"
    ) {}
}
