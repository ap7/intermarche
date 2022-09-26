package com.intermarche.moninter.ui.home.v3

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.LocalOverScrollConfiguration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.databinding.BindingAdapter
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle2
import com.intermarche.moninter.ui.designsystem.organisms.ErrorState
import com.intermarche.moninter.ui.designsystem.organisms.Loader
import com.intermarche.moninter.ui.product.productcell.CellProduct
import com.intermarche.moninter.ui.product.productcell.CellProductActions
import com.intermarche.moninter.ui.product.productcell.CellProductCartRendering
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import kotlinx.coroutines.flow.StateFlow

class HomeShopsViewHolder(
    override val layout: Int = R.layout.home_shops_list_compose_view,
    override val variable: Int = BR.model,
    val homeShopsState: StateFlow<HomeShopsState>,
    val onHomeShopSelected: (HomeShop) -> Unit,
    val onHomeShopRedirection: (String) -> Unit,
    val retryFetch: () -> Unit,
    val listenerCellProduct: (CellProductActions, CellProductModel) -> Unit
) : AutobindedViewModel {
    fun onHomeShopClicked(homeShopId: String) {
        if (homeShopId != homeShopsState.value.selectedHomeShopId) {
            homeShopsState.value.homeShops.firstOrNull { it.shopId == homeShopId }?.let {
                onHomeShopSelected(it)
            }
        }
    }
}

data class HomeShopsState(
    val homeShops: List<HomeShop>,
    val selectedHomeShopId: String?,
    val productList: List<CellProductModel> = emptyList(),
    val loading: Boolean = false,
    val isAddToShoListAllowed: Boolean = false,
    val error: Throwable?
)

@Suppress("LongMethod")
@OptIn(ExperimentalFoundationApi::class)
@BindingAdapter("bindHomeShops")
fun bindHomeShops(view: ComposeView, viewModel: HomeShopsViewHolder) {
    view.setContent {
        MonInterTheme {
            val state = viewModel.homeShopsState.collectAsState()
            state.value.let { shopsState ->
                // Promotions section
                if (shopsState.homeShops.isNotEmpty()) {
                    Column(
                        Modifier.fillMaxWidth().background(ItmColors.blueGrey)
                            .padding(vertical = 24.dp)

                    ) {
                        TextTitle2(
                            stringResource(R.string.home_promo_shops_slider_title),
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                        )

                        Spacer(Modifier.height(8.dp))
                        SliderPromotionTitles(
                            titlesList = shopsState.homeShops.map {
                                HomeShopTitleItem(title = it.title, id = it.shopId)
                            },
                            selectedHomeShopId = shopsState.selectedHomeShopId,
                            onSelectedItem = {
                                viewModel.onHomeShopClicked(it)
                            }
                        )
                        Spacer(Modifier.height(16.dp))
                        if (shopsState.loading) {
                            Loader(modifier = Modifier.height(200.dp))
                        } else {
                            val error = shopsState.error
                            if (error != null) {
                                ErrorState(
                                    throwable = error,
                                    onClickPrimaryAction = {
                                        viewModel.retryFetch()
                                    }
                                )
                            }
                            if (shopsState.productList.isNotEmpty()) {
                                CompositionLocalProvider(
                                    LocalOverScrollConfiguration provides null
                                ) {
                                    LazyRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        contentPadding = PaddingValues(horizontal = 16.dp)
                                    ) {
                                        /***
                                         * Card visual shop to see more product
                                         */
                                        shopsState.selectedHomeShopId?.let { shopId ->
                                            shopsState.homeShops.firstOrNull { item ->
                                                item.shopId == shopId
                                            }?.let { selectedShop ->
                                                item {
                                                    HomeVisualShop(
                                                        shopId = shopId,
                                                        shopTitle = selectedShop.title,
                                                        imageUrl = selectedShop.images.mainImageUrl,
                                                        onVisualShopClick = {
                                                            viewModel.onHomeShopRedirection(it)
                                                        }

                                                    )
                                                }
                                            }
                                        }

                                        /***
                                         * Slider that contain 5 products
                                         */
                                        items(shopsState.productList) { productCell ->
                                            CellProduct(
                                                cellModel = productCell,
                                                shoppingListAllowed = shopsState.isAddToShoListAllowed,
                                                cartRendering = CellProductCartRendering.SLIDER,
                                                listener = viewModel.listenerCellProduct
                                            )
                                        }

                                        /***
                                         * Card to see more product
                                         */
                                        item {
                                            shopsState.selectedHomeShopId?.let { shopId ->
                                                HomeShopCardSeeMoreProduct(
                                                    shopId = shopId,
                                                    onSeeMoreProductClick = {
                                                        viewModel.onHomeShopRedirection(it)
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
