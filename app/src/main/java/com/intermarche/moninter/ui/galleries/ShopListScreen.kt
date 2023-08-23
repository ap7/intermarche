package com.intermarche.moninter.ui.galleries

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderLarge
import com.intermarche.moninter.ui.designsystem.organisms.EmptyState
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes

@Composable
fun ShopListScreen(
    viewModel: GalleriesViewModel,
    onRetry: () -> Unit,
    onItemShopClicked: (HomeShop) -> Unit,
) {
    Surface {
        val shopList = viewModel.shopList.observeAsState(emptyList())
        val loading = viewModel.loadingShoplist.observeAsState(true)
        val error = viewModel.error.observeAsState(null)
        error.value?.let {
            EmptyState(
                titleRes = it.toCommonErrorStringRes(),
                primaryActionLabelRes = string.retry,
                primaryAction = { onRetry() },
            )
        } ?: run {
            when {
                loading.value -> {
                    ItmLoaderLarge()
                }
                shopList.value.isEmpty() -> {
                    EmptyState(
                        titleRes = R.string.error_unexpected,
                        descRes = string.shop_no_product,
                        primaryActionLabelRes = string.usual_products_empty_state_action,
                        primaryAction = { onRetry() },
                    )
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        itemsIndexed(
                            items = shopList.value ?: emptyList(),
                        ) { _, shop ->
                            ShopListItem(
                                shop = shop,
                                onItemClick = { shopClicked: HomeShop ->
                                    onItemShopClicked(
                                        shopClicked,
                                    )
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}
