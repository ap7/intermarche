package com.intermarche.moninter.ui.product.shelves.view

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.ui.ImageLoadingOptions
import com.intermarche.moninter.ui.LoadImage
import com.intermarche.moninter.ui.designsystem.atoms.ItmDivider
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.TextContentLSB

private val PRODUCT_CATEGORY_IMAGE_SIZE = 40.dp
private const val SHELVES_TYPE = "SHELVES"
private const val CONTRIBUTION_TILE = "CONTRIBUTION_TILE"

data class ShelvesUiData(
    val categories: List<ProductCategory>,
    val navigationTile: ContributionTileUi?,
    val showShelfAlcohol: Boolean = false
)

data class ContributionTileUi(
    val imageUrl: String,
    val uri: Uri,
    val trackingLabel: String
)

@Composable
fun ShelvesContentCompose(
    modifier: Modifier = Modifier,
    uiData: ShelvesUiData,
    onClick: (ProductCategory) -> Unit = {},
    onNavigationTileClick: (Uri) -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ItmColors.white)
    ) {
        LazyColumn(
            modifier = Modifier
                .weight(1F),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            val lastIndex = uiData.categories.lastIndex
            itemsIndexed(
                items = uiData.categories,
                contentType = { _, _ -> SHELVES_TYPE },
                key = { _, category -> category.id },
            ) { index, category ->
                if (index != 0) {
                    ItmDivider(Modifier.padding(horizontal = 16.dp))
                }
                ShelvesItemBlocCompose(category = category, onClick = onClick)
                if (index == lastIndex) {
                    ItmDivider(Modifier.padding(horizontal = 16.dp))
                }
            }

            uiData.navigationTile?.let { navigationTile ->
                item(
                    key = navigationTile.imageUrl,
                    contentType = CONTRIBUTION_TILE
                ) {
                    ContributionTileBlocComposable(
                        onNavigationTileClick = onNavigationTileClick,
                        navigationTile = navigationTile
                    )
                }
            }
        }

        if (uiData.showShelfAlcohol) {
            ItmDivider()
            Image(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                painter = painterResource(id = R.drawable.illu_alcohol_shelf),
                contentScale = ContentScale.Fit,
                contentDescription = null
            )
        }
    }
}

@Composable
fun ContributionTileBlocComposable(
    modifier: Modifier = Modifier,
    onNavigationTileClick: (Uri) -> Unit,
    navigationTile: ContributionTileUi
) {
    LoadImage(
        modifier = modifier
            .fillMaxWidth()
            .clickable {
                onNavigationTileClick.invoke(navigationTile.uri)
            },
        imageUrl = navigationTile.imageUrl,
        imageOptions = ImageLoadingOptions(
            contentScale = ContentScale.Fit
        )
    )
}

@Composable
fun ShelvesItemBlocCompose(
    modifier: Modifier = Modifier,
    category: ProductCategory,
    onClick: (ProductCategory) -> Unit = {}
) {
    with(LocalDensity.current) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .clickable(onClick = { onClick.invoke(category) })
                .defaultMinSize(minHeight = 56.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = CenterVertically
        ) {
            val imageSize = PRODUCT_CATEGORY_IMAGE_SIZE.roundToPx()
            LoadImage(
                modifier = Modifier.size(PRODUCT_CATEGORY_IMAGE_SIZE),
                imageUrl = category.imageUrl,
                imageOptions = ImageLoadingOptions(
                    resizeData = Pair(imageSize, imageSize)
                )
            )
            Spacer(modifier = Modifier.size(16.dp))
            TextContentLSB(
                modifier = Modifier.weight(1F),
                labelString = category.name,
                maxLines = 2
            )
        }
    }
}
