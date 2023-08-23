package com.intermarche.moninter.ui.galleries

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.domain.store.shop.HomeShop.ShopImages
import com.intermarche.moninter.ui.ImageLoadingAnimation
import com.intermarche.moninter.ui.ImageLoadingOptions
import com.intermarche.moninter.ui.ImageLoadingPlaceholders
import com.intermarche.moninter.ui.LoadImage
import com.intermarche.moninter.ui.designsystem.atoms.ItmCard
import com.intermarche.moninter.ui.designsystem.atoms.ItmDivider
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme

@Composable
fun ShopListItem(
    shop: HomeShop,
    onItemClick: (HomeShop) -> Unit,
) {
    ItmCard(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp),
        onClick = {
            onItemClick(shop)
        },
        withElevation = true,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize(),
        ) {
            LoadImage(
                imageUrl = shop.images.mainImageUrl,
                imageOptions = ImageLoadingOptions(contentScale = ContentScale.Crop),
                imagePlaceholders = ImageLoadingPlaceholders(
                    previewPlaceHolder = R.drawable.ic_product_error,
                    error = R.drawable.ic_product_error,
                ),
                imageAnimation = ImageLoadingAnimation.CircularReveal(),
                modifier = Modifier.size(120.dp),
            )

            ItmDivider(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(1.dp),
            )
            Text(
                modifier = Modifier
                    .padding(16.dp)
                    .weight(1f),
                text = shop.title,
                style = MaterialTheme.typography.displaySmall,
            )
        }
    }
}

@ExperimentalAnimationApi
@Preview(showBackground = true)
@Composable
fun ShopListItemPreview() {
    val shopImg = ShopImages("", "")
    val shop = HomeShop(
        "7",
        "ON RECOMMENCE A ZERO",
        "",
        shopImg,
    )
    MonInterTheme {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            ShopListItem(shop) {}
        }
    }
}
