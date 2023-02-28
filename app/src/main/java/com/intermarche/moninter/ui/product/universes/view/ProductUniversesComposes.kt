package com.intermarche.moninter.ui.product.universes.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Divider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.SwipeRefreshState
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.ui.ImageLoadingPlaceholders
import com.intermarche.moninter.ui.LoadImage
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.TextContentLB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentLSB
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle1
import com.intermarche.moninter.ui.designsystem.organisms.EmptyState
import com.intermarche.moninter.ui.product.universes.ProductUniversesViewModel
import com.intermarche.moninter.ui.product.universes.UniversesItemType
import com.intermarche.moninter.ui.product.universes.UniversesListViewState
import com.intermarche.moninter.ui.utils.highLightPromotionBackground

@Composable
fun UniversesScreen(
    productUniversesViewModel: ProductUniversesViewModel,
    onUniversesItemClicked: (ProductCategory?) -> Unit,
    onReload: () -> Unit,
    onChangeStore: () -> Unit
) {
    val state = productUniversesViewModel.state.collectAsState()

    when (val stateValue = state.value) {
        is UniversesListViewState.ListState, is UniversesListViewState.Loading -> {
            SwipeRefresh(
                state = SwipeRefreshState(stateValue.isLoading),
                swipeEnabled = !stateValue.isLoading,
                onRefresh = {
                    onReload()
                }
            ) {
                val universesItemMap = stateValue.universesItemMap
                if (universesItemMap != null) {
                    if (universesItemMap.isEmpty()) {
                        Box(Modifier.fillMaxSize()) {
                            TextTitle1(
                                labelRes = R.string.universes_empty,
                                modifier = Modifier.align(
                                    Alignment.Center
                                )
                            )
                        }
                    } else {
                        UniversesListViewComposable(universesItemMap, onUniversesItemClicked)
                    }
                }
            }
        }

        UniversesListViewState.NoEcommerce -> {
            EmptyState(
                titleRes = R.string.not_an_ecommerce_store,
                descRes = R.string.not_an_ecommerce_explain,
                imageRef = R.drawable.img_cart,
                primaryActionLabelRes = R.string.not_an_ecommerce_action,
                primaryAction = onChangeStore
            )
        }
    }
}

@Composable
fun UniversesListViewComposable(
    models: Map<UniversesItemType, List<UniverseItemViewHolder>>,
    onUniversesItemClicked: (ProductCategory?) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 24.dp)
    ) {
        models.entries.forEachIndexed { index, entry ->
            item(key = entry.key) {
                TextTitle1(
                    labelRes = entry.key.title,
                    modifier = Modifier.padding(top = if (index > 0) 48.dp else 0.dp, bottom = 12.dp)
                )
            }
            itemsIndexed(items = entry.value, key = { _: Int, item: UniverseItemViewHolder ->
                item.name
            }) { index: Int, item ->
                Divider(
                    color = ItmColors.outline,
                    thickness = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                )
                UniversesItemCompose(
                    universeItemViewHolder = item,
                    onUniversesItemClicked = onUniversesItemClicked
                )
                if (index == entry.value.lastIndex) {
                    Divider(
                        color = ItmColors.outline,
                        thickness = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
fun UniversesItemCompose(
    universeItemViewHolder: UniverseItemViewHolder,
    onUniversesItemClicked: (ProductCategory?) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .clickable(role = Role.Button) {
                onUniversesItemClicked(universeItemViewHolder.productCategory)
            }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically

    ) {
        universeItemViewHolder.imageUrl?.let {
            LoadImage(
                imageUrl = universeItemViewHolder.imageUrl,
                modifier = Modifier.size(32.dp),
                imagePlaceholders = ImageLoadingPlaceholders(
                    error = R.drawable.bg_product_placeholder
                )
            )
        } ?: kotlin.run {
            Image(
                painter = painterResource(
                    id = universeItemViewHolder.imageRes ?: R.drawable.bg_product_placeholder
                ),
                modifier = Modifier.size(32.dp),
                contentDescription = universeItemViewHolder.name
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        val titleModifier = if (universeItemViewHolder.showHighLightText) {
            Modifier.highLightPromotionBackground(color = ItmColors.benefitColor)
        } else {
            Modifier
        }
        if (universeItemViewHolder.isTextBold()) {
            TextContentLB(
                modifier = titleModifier,
                labelString = universeItemViewHolder.name,
                color = universeItemViewHolder.resolveTextColor()
            )
        } else {
            TextContentLSB(
                modifier = titleModifier,
                labelString = universeItemViewHolder.name,
                color = universeItemViewHolder.resolveTextColor()
            )
        }
    }
}
