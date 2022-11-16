package com.intermarche.moninter.ui.home.v3

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.LoadImage
import com.intermarche.moninter.ui.designsystem.foundations.TextContentLSB
import com.intermarche.moninter.ui.product.productcell.CellProductRenderChooser

@Composable
fun HomeVisualShop(
    shopId: String,
    shopTitle: String,
    imageUrl: String?,
    onVisualShopClick: (String) -> Unit
) {
    Card(
        elevation = CardDefaults.cardElevation(SHOP_CARD_ELEVATION),
        shape = RoundedCornerShape(SHOP_CARD_ROUNDED_CORNER_SHAPE),
        modifier = Modifier
            .width(SHOP_CARD_WIDTH)
            .then(
                if (!CellProductRenderChooser.isProductCellRedesignEnabled) Modifier.height(
                    SHOP_CARD_HEIGHT
                ) else Modifier.defaultMinSize(
                    minHeight = SHOP_CARD_HEIGHT
                )
            )

    ) {
        Column(
            modifier = Modifier
                .clickable {
                    onVisualShopClick(shopId)
                }
                .fillMaxSize(),
            verticalArrangement = Arrangement.Center
        ) {
            LoadImage(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(128.dp)
                    .padding(8.dp),
                imageUrl = imageUrl,
                placeHolder = R.drawable.bg_product_placeholder,
                error = R.drawable.ic_product_error,
                contentScale = ContentScale.Fit,
                previewPlaceHolder = R.drawable.ic_product_error
            )

            TextContentLSB(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.CenterHorizontally)
                    .padding(8.dp),
                labelString = shopTitle,
                textAlign = TextAlign.Center,
                overflow = TextOverflow.Ellipsis,
                maxLines = 3
            )
        }
    }
}

@ExperimentalAnimationApi
@Preview(showBackground = true)
@Composable
fun VisualShopPreview() {
    HomeVisualShop(
        shopId = "1332",
        shopTitle = "Toute nos promos",
        imageUrl = "https://driveimg1.intermarche.com/fr/Ressources/images/publication/29810.jpg"
    ) {}
}
