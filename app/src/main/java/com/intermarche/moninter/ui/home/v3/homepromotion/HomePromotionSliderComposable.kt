package com.intermarche.moninter.ui.home.v3.homepromotion

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalOverscrollConfiguration
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderLarge
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMSB
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle2
import com.intermarche.moninter.ui.designsystem.organisms.ErrorState
import com.intermarche.moninter.ui.home.v3.HomeVisualShop
import com.intermarche.moninter.ui.product.productcell.CellProduct
import com.intermarche.moninter.ui.product.productcell.CellProductActions
import com.intermarche.moninter.ui.product.productcell.CellProductCartRendering
import com.intermarche.moninter.ui.product.productcell.CellProductRenderChooser
import com.intermarche.moninter.ui.shared.views.product.CellProductModel

@Suppress("LongMethod")
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomePromotionSliderComposable(
    modifier: Modifier = Modifier,
    shopsState: HomePromotionSliderState,
    onHomeShopSelected: (HomeShop) -> Unit,
    retryFetch: () -> Unit,
    listenerCellProduct: (CellProductActions, CellProductModel) -> Unit,
    onHomeShopRedirection: (String) -> Unit,
) {
    if (shopsState.homeShops.isNotEmpty()) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .background(ItmColors.blueGrey)
                .padding(top = 8.dp, bottom = 16.dp),

        ) {
            TextTitle2(
                stringResource(R.string.home_promo_shops_slider_title),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            )

            Spacer(Modifier.height(8.dp))
            SliderPromotionTitles(
                titlesList = shopsState.homeShops.map {
                    HomeShopTitleItem(title = it.title, id = it.shopId)
                },
                selectedHomeShopId = shopsState.selectedHomeShopId,
                onSelectedItem = { selectedId ->
                    shopsState.homeShops.firstOrNull { it.shopId == selectedId }?.let { homeShop ->
                        onHomeShopSelected(homeShop)
                    }
                },
            )
            Spacer(Modifier.height(16.dp))
            if (shopsState.loading) {
                ItmLoaderLarge(modifier = Modifier.height(SHOP_CARD_HEIGHT))
            } else {
                val error = shopsState.error
                if (error != null) {
                    ErrorState(
                        throwable = error,
                        onClickPrimaryAction = {
                            retryFetch()
                        },
                    )
                } else {
                    if (shopsState.productList.isNotEmpty()) {
                        CompositionLocalProvider(
                            LocalOverscrollConfiguration provides null,
                        ) {
                            if (CellProductRenderChooser.isProductCellRedesignEnabled) {
                                HomePromotionProductListSlider(
                                    shopsState,
                                    onHomeShopRedirection,
                                    listenerCellProduct,
                                )
                            } else {
                                HomePromotionProductListSliderLegacy(
                                    shopsState,
                                    onHomeShopRedirection,
                                    listenerCellProduct,
                                )
                            }
                        }
                    } else {
                        HomePromotionEmptyState(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 8.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HomePromotionProductListSlider(
    shopsState: HomePromotionSliderState,
    onHomeShopRedirection: (String) -> Unit,
    listenerCellProduct: (CellProductActions, CellProductModel) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .height(IntrinsicSize.Max)
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        shopsState.selectedHomeShopId?.let { shopId ->
            shopsState.homeShops.firstOrNull { item ->
                item.shopId == shopId
            }?.let { selectedShop ->
                HomeVisualShop(
                    shopId = shopId,
                    shopTitle = selectedShop.title,
                    imageUrl = selectedShop.images.mainImageUrl,
                    onVisualShopClick = {
                        onHomeShopRedirection(it)
                    },

                )
            }
        }
        shopsState.productList.forEach {
            CellProduct(
                cellModel = it,
                shoppingListAllowed = shopsState.isAddToShoListAllowed,
                cartRendering = CellProductCartRendering.SLIDER,
                listener = listenerCellProduct,
            )
        }
        shopsState.selectedHomeShopId?.let { shopId ->
            HomeShopCardSeeMoreProduct(
                shopId = shopId,
                onSeeMoreProductClick = {
                    onHomeShopRedirection(it)
                },
            )
        }
    }
}

@Composable
fun HomePromotionProductListSliderLegacy(
    shopsState: HomePromotionSliderState,
    onHomeShopRedirection: (String) -> Unit,
    listenerCellProduct: (CellProductActions, CellProductModel) -> Unit,
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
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
                            onHomeShopRedirection(it)
                        },

                    )
                }
            }
        }

        /***
         * Slider that contain 5 products
         */

        items(shopsState.productList, key = {
            it.product.itemId ?: it.product.idProduit
        }) { productCell ->
            CellProduct(
                cellModel = productCell,
                shoppingListAllowed = shopsState.isAddToShoListAllowed,
                cartRendering = CellProductCartRendering.SLIDER,
                listener = listenerCellProduct,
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
                        onHomeShopRedirection(it)
                    },
                )
            }
        }
    }
}

@Composable
fun HomePromotionEmptyState(modifier: Modifier) {
    Column(
        modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Image(painterResource(R.drawable.img_no_product), null)
        TextContentMSB(
            labelRes = R.string.shop_no_product,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
