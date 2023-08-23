package com.intermarche.moninter.ui.product.universes.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.ui.ImageLoadingPlaceholders
import com.intermarche.moninter.ui.LoadImage
import com.intermarche.moninter.ui.designsystem.atoms.ItmDivider
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderLarge
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.TextContentLB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentLSB
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle1
import com.intermarche.moninter.ui.designsystem.organisms.EmptyState
import com.intermarche.moninter.ui.product.universes.ProductUniversesViewModel
import com.intermarche.moninter.ui.product.universes.UniversesItemType
import com.intermarche.moninter.ui.product.universes.UniversesListViewState
import com.intermarche.moninter.ui.utils.highLightPromotionBackground

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun UniversesScreen(
    productUniversesViewModel: ProductUniversesViewModel,
    onUniversesItemClicked: (ProductCategory?) -> Unit,
    onReload: () -> Unit,
    onChangeStore: () -> Unit,
) {
    val state = productUniversesViewModel.state.collectAsStateWithLifecycle()
    val pullRefreshState = rememberPullRefreshState(state.value.isLoading, { onReload() })
    when (val stateValue = state.value) {
        is UniversesListViewState.SplitListState -> {
            val universesItemMap = stateValue.map
            Box(
                modifier = Modifier
                    .pullRefresh(state = pullRefreshState)
                    .fillMaxSize(),
            ) {
                UniversesSplitListViewComposable(universesItemMap, onUniversesItemClicked)
                PullRefreshIndicator(
                    state.value.isLoading,
                    pullRefreshState,
                    Modifier.align(Alignment.TopCenter),
                )
            }
        }
        UniversesListViewState.NoEcommerce -> {
            EmptyState(
                titleRes = R.string.not_an_ecommerce_store,
                descRes = R.string.not_an_ecommerce_explain,
                imageRef = R.drawable.img_cart,
                primaryActionLabelRes = R.string.not_an_ecommerce_action,
                primaryAction = onChangeStore,
            )
        }
        is UniversesListViewState.ListState -> {
            Box(
                modifier = Modifier
                    .pullRefresh(pullRefreshState)
                    .fillMaxSize(),
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 16.dp),
                ) {
                    stateValue.list.forEachIndexed { index, universeItemViewHolder ->
                        item {
                            ItmDivider(Modifier.padding(horizontal = 16.dp))
                            UniversesItemCompose(
                                universeItemViewHolder = universeItemViewHolder,
                                onUniversesItemClicked = onUniversesItemClicked,
                            )
                            if (index == stateValue.list.lastIndex) {
                                ItmDivider(Modifier.padding(horizontal = 16.dp))
                            }
                        }
                    }
                }
                PullRefreshIndicator(
                    state.value.isLoading,
                    pullRefreshState,
                    Modifier.align(Alignment.TopCenter),
                )
            }
        }
        is UniversesListViewState.EmptyState -> {
            Box(
                Modifier
                    .pullRefresh(pullRefreshState)
                    .fillMaxSize(),
            ) {
                TextTitle1(
                    labelRes = R.string.universes_empty,
                    modifier = Modifier.align(
                        Alignment.Center,
                    ),
                )
                PullRefreshIndicator(
                    state.value.isLoading,
                    pullRefreshState,
                    Modifier.align(Alignment.TopCenter),
                )
            }
        }
        is UniversesListViewState.Init -> {
            ItmLoaderLarge()
        }
    }
}

@Composable
fun UniversesSplitListViewComposable(
    models: Map<UniversesItemType, List<UniverseItemViewHolder>>,
    onUniversesItemClicked: (ProductCategory?) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 24.dp),
    ) {
        models.entries.forEachIndexed { itemIndex, entry ->
            item(key = entry.key) {
                TextTitle1(
                    labelRes = entry.key.title,
                    modifier = Modifier.padding(
                        top = if (itemIndex > 0) 48.dp else 0.dp,
                        bottom = 12.dp,
                        start = 16.dp,
                        end = 16.dp,
                    ),
                )
            }
            itemsIndexed(items = entry.value, key = { _: Int, item: UniverseItemViewHolder ->
                item.name
            }) { index: Int, item ->
                ItmDivider(Modifier.padding(horizontal = 16.dp))
                UniversesItemCompose(
                    universeItemViewHolder = item,
                    onUniversesItemClicked = onUniversesItemClicked,
                )
                if (index == entry.value.lastIndex) {
                    ItmDivider(Modifier.padding(horizontal = 16.dp))
                }
            }
        }
    }
}

@Composable
fun UniversesItemCompose(
    modifier: Modifier = Modifier,
    universeItemViewHolder: UniverseItemViewHolder,
    onUniversesItemClicked: (ProductCategory?) -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = rememberRipple(bounded = true),
                role = Role.Button,
            ) {
                onUniversesItemClicked(universeItemViewHolder.productCategory)
            }
            .padding(horizontal = 16.dp)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,

    ) {
        universeItemViewHolder.imageUrl?.let {
            LoadImage(
                imageUrl = universeItemViewHolder.imageUrl,
                modifier = Modifier.size(32.dp),
                imagePlaceholders = ImageLoadingPlaceholders(
                    error = R.drawable.bg_product_placeholder,
                ),
            )
        } ?: kotlin.run {
            Image(
                painter = painterResource(
                    id = universeItemViewHolder.imageRes ?: R.drawable.bg_product_placeholder,
                ),
                modifier = Modifier.size(32.dp),
                contentDescription = universeItemViewHolder.name,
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
                color = universeItemViewHolder.resolveTextColor(),
            )
        } else {
            TextContentLSB(
                modifier = titleModifier,
                labelString = universeItemViewHolder.name,
                color = universeItemViewHolder.resolveTextColor(),
            )
        }
    }
}
