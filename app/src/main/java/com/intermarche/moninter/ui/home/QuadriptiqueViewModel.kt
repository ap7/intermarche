package com.intermarche.moninter.ui.home

import android.graphics.Rect
import android.view.View
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import androidx.databinding.BindingAdapter
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.RetailMediaFromCalled
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.analytics.trackers.pixie.PixieTagManager.Direction.LEFT
import com.intermarche.moninter.analytics.trackers.pixie.PixieTagManager.Direction.RIGHT
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.retailmedia.Quadriptique
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel
import com.intermarche.moninter.ui.home.view.QuadriptiqueRedirectionUiModel
import com.intermarche.moninter.ui.home.view.QuadriptiqueV2Compose
import com.intermarche.moninter.ui.home.view.ScrollDirection
import com.intermarche.moninter.ui.home.view.ScrollDirection.BOTTOM_TO_TOP
import com.intermarche.moninter.ui.home.view.ScrollDirection.END_TO_START
import com.intermarche.moninter.ui.home.view.ScrollDirection.START_TO_END
import com.intermarche.moninter.ui.home.view.ScrollDirection.TOP_TO_BOTTOM
import com.intermarche.moninter.ui.product.productcell.ProductItemViewCompose
import com.intermarche.moninter.ui.shared.retailmedia.RetailFormatInteractionListener
import com.intermarche.moninter.ui.shared.retailmedia.SliderProductsRetailMedia
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.utils.INVALID_COLOR_ID
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModelAdapter
import com.intermarche.moninter.utils.dpToPx
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

@Suppress("LongParameterList")
class QuadriptiqueViewModel(
    val quadriptique: Quadriptique,
    shoppingCart: ShoppingCart,
    onlinePreferences: OnlinePreferences,
    androidResources: AndroidResources,
    tagManager: TagManager,
    productListener: FavouriteProductsViewModel.ProductRegularListener?,
    retailFormatInteractionListener: RetailFormatInteractionListener,
    override val layout: Int = if (FeatureFlippingConfig.isQuadriptiqueV2Enabled()) {
        R.layout.quadriptique_v2_layout
    } else {
        R.layout.quadriptique_layout
    },
    override val variable: Int = BR.model,
) : AutobindedViewModel, SliderProductsRetailMedia(
    format = quadriptique,
    retailFormatInteractionListener = retailFormatInteractionListener,
    onlinePreferences = onlinePreferences,
    shoppingCart = shoppingCart,
    productListener = productListener,
    tagManager = tagManager,
    fromCalled = RetailMediaFromCalled.HOME,
    androidResources = androidResources,
) {
    private val isQuadriptiqueV2Enabled: Boolean = FeatureFlippingConfig.isQuadriptiqueV2Enabled()
    val title = quadriptique.retailMediaAd.title
    val redirectionVisibility = quadriptique.shouldShowShopRedirection

    val stateFlow: MutableStateFlow<List<ProductItemViewModel>> = MutableStateFlow(emptyList())

    override fun notifyProductListChange(list: List<ProductItemViewModel>) {
        if (isQuadriptiqueV2Enabled) {
            stateFlow.update { list }
        } else {
            super.notifyProductListChange(list)
        }
    }
}

@BindingAdapter("bindProducts", requireAll = false)
@Suppress("MagicNumber")
fun bindProducts(
    viewPager: ViewPager2,
    productItemViewModels: List<ProductItemViewModel>,
) {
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
                    state: RecyclerView.State,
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
    adapter?.replaceData(productItemViewModels, true)
}

@BindingAdapter("bindSlider", requireAll = false)
fun bindSlider(
    view: View,
    productItemViewModels: List<ProductItemViewModel>,
) {
    (view as? ComposeView)?.setContent {
        MonInterTheme {
            QuadriptiqueProductPager(productItemViewModels)
        }
    }
}

@Composable
fun QuadriptiqueProductPager(productItemViewModels: List<ProductItemViewModel>) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .height(IntrinsicSize.Max)
            .padding(horizontal = 8.dp, vertical = 16.dp),
        horizontalArrangement = if (productItemViewModels.size > 1) {
            Arrangement.spacedBy(4.dp)
        } else {
            Arrangement.Center
        },
    ) {
        productItemViewModels.forEach {
            ProductItemViewCompose(it)
        }
    }
}

@BindingAdapter("bindQuadriptyque", requireAll = false)
fun bindQuadriptyqueV2(
    view: View?,
    viewModel: QuadriptiqueViewModel?,
) {
    if (view is ComposeView && viewModel != null) {
        val quadriptiqueRedirectionUiModel = QuadriptiqueRedirectionUiModel(
            foregroundImage = viewModel.brandImageUrl.orEmpty(),
            isRedirectionEnabled = viewModel.redirectionVisibility,
            redirectionText = viewModel.redirectionText.orEmpty(),
            redirectionTextColor = Color(viewModel.redirectionTextColor),
            redirectionBackground = viewModel.redirectionBackground.takeIf {
                it != INVALID_COLOR_ID
            }?.let {
                Color(it)
            },
        )
        view.setContent {
            MonInterTheme {
                val productUiState = viewModel.stateFlow.collectAsStateWithLifecycle()

                QuadriptiqueV2Compose(
                    redirectionUiModel = quadriptiqueRedirectionUiModel,
                    productUiList = productUiState.value,
                    bannerBackgroundImage = viewModel.bannerBackground,
                    onClick = viewModel::onRedirectionClicked,
                    onScrollChangeListener = { scrollDirection, _ ->
                        viewModel.onScrollChangeListener(scrollDirection)
                    },
                )
            }
        }
    }
}

fun SliderProductsRetailMedia.onScrollChangeListener(
    scrollDirection: ScrollDirection,
) {
    when (scrollDirection) {
        START_TO_END -> RIGHT
        END_TO_START -> LEFT
        TOP_TO_BOTTOM, BOTTOM_TO_TOP -> null
    }?.let {
        this.sendUserSlideInteraction(scrollDirection = it)
    }
}
