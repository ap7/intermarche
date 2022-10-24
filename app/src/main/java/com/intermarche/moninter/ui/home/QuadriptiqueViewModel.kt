package com.intermarche.moninter.ui.home

import android.graphics.Rect
import android.view.View
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import androidx.databinding.BindingAdapter
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.retailmedia.Quadriptique
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel
import com.intermarche.moninter.ui.product.productcell.CellProductRenderChooser
import com.intermarche.moninter.ui.product.productcell.ProductItemViewCompose
import com.intermarche.moninter.ui.shared.retailmedia.RetailFormatInteractionListener
import com.intermarche.moninter.ui.shared.retailmedia.SliderProductsRetailMedia
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModelAdapter
import com.intermarche.moninter.utils.dpToPx
import dev.chrisbanes.snapper.ExperimentalSnapperApi
import dev.chrisbanes.snapper.SnapOffsets
import dev.chrisbanes.snapper.rememberSnapperFlingBehavior
import kotlinx.coroutines.launch

@Suppress("LongParameterList")
class QuadriptiqueViewModel(
    val quadriptique: Quadriptique,
    shoppingCart: ShoppingCart,
    onlinePreferences: OnlinePreferences,
    androidResources: AndroidResources,
    tagManager: TagManager,
    productListener: FavouriteProductsViewModel.ProductRegularListener?,
    retailFormatInteractionListener: RetailFormatInteractionListener,
    override val layout: Int = R.layout.quadriptique_layout,
    override val variable: Int = BR.model
) : AutobindedViewModel, SliderProductsRetailMedia(
    format = quadriptique,
    retailFormatInteractionListener = retailFormatInteractionListener,
    onlinePreferences = onlinePreferences,
    shoppingCart = shoppingCart,
    productListener = productListener,
    tagManager = tagManager,
    fromCalled = TagManager.RetailMediaFromCalled.HOME,
    androidResources = androidResources
) {
    val title = quadriptique.retailMediaAd.title
    val redirectionVisibility = quadriptique.shouldShowShopRedirection
}

@BindingAdapter("bindProducts", requireAll = false)
@Suppress("MagicNumber")
fun bindProducts(
    viewPager: ViewPager2,
    productItemViewModels: List<ProductItemViewModel>
) {
    if (CellProductRenderChooser.isProductCellRedesignEnabled) return
    if (viewPager.adapter == null) {
        viewPager.offscreenPageLimit = 1
        val offsetPx = viewPager.context.dpToPx(8F).toInt()
        val recyclerView = viewPager.getChildAt(0) as RecyclerView
        recyclerView.apply {
            this.setPadding(offsetPx, 0, offsetPx, 0)
            clipToPadding = false
            val itemDecoration = object : RecyclerView.ItemDecoration() {
                override fun getItemOffsets(
                    outRect: Rect,
                    view: View,
                    parent: RecyclerView,
                    state: RecyclerView.State
                ) {
                    outRect.right = viewPager.context.dpToPx(4.0F).toInt()
                    outRect.left = viewPager.context.dpToPx(4.0F).toInt()
                }
            }
            this.addItemDecoration(itemDecoration)
        }
        viewPager.adapter = AutobindedViewModelAdapter(viewPager.context)
    }
    val adapter = viewPager.adapter as? AutobindedViewModelAdapter
    adapter?.replaceData(productItemViewModels, false)
}

@BindingAdapter("bindSlider", requireAll = false)
fun bindSlider(
    view: View,
    productItemViewModels: List<ProductItemViewModel>
) {
    (view as? ComposeView)?.setContent {
        MonInterTheme {
            if (productItemViewModels.size == 1) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    ProductItemViewCompose(productItemViewModel = productItemViewModels.first())
                }
            } else {
                QuadriptiqueProductPager(productItemViewModels)
            }
        }
    }
}

@OptIn(ExperimentalSnapperApi::class)
@Composable
fun QuadriptiqueProductPager(productItemViewModels: List<ProductItemViewModel>) {
    val pagerState = rememberLazyListState()
    val currentItem = remember {
        derivedStateOf {
            if (pagerState.firstVisibleItemScrollOffset > 1) {
                pagerState.firstVisibleItemIndex + 1
            } else pagerState.firstVisibleItemIndex
        }
    }
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.Center
    ) {
        val coroutineScope = rememberCoroutineScope()
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            state = pagerState,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            flingBehavior = rememberSnapperFlingBehavior(
                lazyListState = pagerState,
                snapOffsetForItem = SnapOffsets.Start
            )
        ) {
            items(productItemViewModels, key = { item: ProductItemViewModel ->
                item.cellModel.product.itemId ?: item.cellModel.product.idProduit
            }) {
                ProductItemViewCompose(it)
            }
        }
        if (productItemViewModels.size > 1) {
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(productItemViewModels.size) {
                        Box(
                            Modifier.padding(vertical = 8.dp)
                                .size(16.dp)
                                .background(ItmColors.white, CircleShape)
                                .clickable {
                                    if (it != currentItem.value) {
                                        coroutineScope.launch {
                                            pagerState.scrollToItem(it)
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (it == currentItem.value) {
                                Box(
                                    modifier = Modifier.size(8.dp).background(
                                        ItmColors.red500,
                                        CircleShape
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
