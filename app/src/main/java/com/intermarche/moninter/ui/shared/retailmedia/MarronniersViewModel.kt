package com.intermarche.moninter.ui.shared.retailmedia

import android.view.View
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.databinding.BindingAdapter
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.core.analytics.RetailMediaFromCalled
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.retailmedia.Marronniers
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel
import com.intermarche.moninter.ui.home.onScrollChangeListener
import com.intermarche.moninter.ui.home.view.QuadriptiqueRedirectionUiModel
import com.intermarche.moninter.ui.home.view.QuadriptiqueV2Compose
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.utils.INVALID_COLOR_ID
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.toColor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

@Suppress("LongParameterList")
class MarronniersViewModel(
    val marronniers: Marronniers,
    shoppingCart: ShoppingCart,
    onlinePreferences: OnlinePreferences,
    androidResources: AndroidResources,
    tagManager: TagManager,
    productListener: FavouriteProductsViewModel.ProductRegularListener?,
    override val layout: Int = R.layout.marroniers_layout,
    override val variable: Int = BR.model,
) : AutobindedViewModel, DiptyqueViewModel, SliderProductsRetailMedia(
    format = marronniers,
    retailFormatInteractionListener = null,
    onlinePreferences = onlinePreferences,
    shoppingCart = shoppingCart,
    productListener = productListener,
    tagManager = tagManager,
    fromCalled = RetailMediaFromCalled.HOME,
    androidResources = androidResources,
) {
    val quadriptiqueRedirectionUiModel = QuadriptiqueRedirectionUiModel(
        foregroundImage = brandImageUrl.orEmpty(),
        isRedirectionEnabled = false,
        redirectionText = redirectionText.orEmpty(),
    )
    val backgroundColor =
        marronniers.retailMediaAd.borderColor?.toColor().takeUnless { it == INVALID_COLOR_ID }

    val stateFlow: MutableStateFlow<List<ProductItemViewModel>> = MutableStateFlow(emptyList())

    override fun notifyProductListChange(list: List<ProductItemViewModel>) {
        stateFlow.update { list }
    }

    fun resolveProductPosition(product: Product): Int? =
        stateFlow.value.indexOfFirst {
            it.cellModel.product.getIdProduct() == product.getIdProduct()
        }
            .takeUnless { it < 0 }

    override fun equals(other: Any?): Boolean =
        other is MarronniersViewModel && other.marronniers == this.marronniers

    override fun hashCode(): Int {
        var result = marronniers.hashCode()
        result = 31 * result + layout
        result = 31 * result + variable
        result = 31 * result + quadriptiqueRedirectionUiModel.hashCode()
        result = 31 * result + (backgroundColor ?: 0)
        result = 31 * result + stateFlow.hashCode()
        return result
    }
}

@BindingAdapter("bindMarroniers", requireAll = false)
fun bindMarroniers(
    view: View?,
    viewModel: MarronniersViewModel?,
) {
    if (view is ComposeView && viewModel != null) {
        view.setContent {
            MonInterTheme {
                val productUiState = viewModel.stateFlow.collectAsStateWithLifecycle()
                QuadriptiqueV2Compose(
                    redirectionUiModel = viewModel.quadriptiqueRedirectionUiModel,
                    productUiList = productUiState.value,
                    bannerBackgroundColor = viewModel.backgroundColor?.let { Color(it) },
                    onClick = viewModel::onRedirectionClicked,
                    onScrollChangeListener = { scrollDirection, _ ->
                        viewModel.onScrollChangeListener(scrollDirection)
                    },
                )
            }
        }
    }
}
