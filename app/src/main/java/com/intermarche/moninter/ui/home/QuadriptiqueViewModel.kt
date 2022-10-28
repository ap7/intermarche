package com.intermarche.moninter.ui.home

import android.graphics.Rect
import android.view.View
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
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
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .height(IntrinsicSize.Max).padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            productItemViewModels.forEach {
                ProductItemViewCompose(it)
            }
        }
    }
}
