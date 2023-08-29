package com.intermarche.moninter.ui.shared.viewmodel

import android.view.View
import androidx.compose.ui.platform.ComposeView
import androidx.databinding.BindingAdapter
import androidx.databinding.Observable
import androidx.databinding.Observable.OnPropertyChangedCallback
import androidx.databinding.ObservableBoolean
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel
import com.intermarche.moninter.ui.product.productInfoUnavailableType
import com.intermarche.moninter.ui.product.productcell.ProductItemViewCompose
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

@Suppress("DataClassContainsFunctions")
data class ProductItemViewModel(
    val cellModel: CellProductModel,
    val resources: AndroidResources,
    val listener: FavouriteProductsViewModel.BaseProductsListListener?,
    val readOnly: Boolean = false,
    val isUserConnected: Boolean = false,
    override val layout: Int = R.layout.compose_view_cell_product_binded,
    override val variable: Int = BR.model,
    val mentionProspectusVisibility: Boolean = false,
    val addToCartVisibility: Boolean = true,
    val priceVisibility: ObservableBoolean = ObservableBoolean(false),
    val showSimilarProducts: Boolean = true,
    val isProductReplace: Boolean = false,
    val isInSlider: Boolean = false,
    private val onSelectionChanged: MutableSharedFlow<Unit>? = null,
) : AutobindedViewModel {

    // ================================================
    // Exposed data
    // ================================================

    val selected: ObservableBoolean = ObservableBoolean(false)
    val selectionEnable: ObservableBoolean = ObservableBoolean(false)

    val productInfoUnavailableType = cellModel.product.productInfoUnavailableType

    val isAddToShoppingListVisible: MutableStateFlow<Boolean> = MutableStateFlow(
        !cellModel.product.isMarketPlace && isUserConnected &&
            !isProductReplace && cellModel.product.idProduit.isNotBlank(),
    )

    init {

        selected.addOnPropertyChangedCallback(object : OnPropertyChangedCallback() {
            override fun onPropertyChanged(sender: Observable?, propertyId: Int) {
                onSelectionChanged?.tryEmit(Unit)
            }
        })
    }

    fun onAddToShoppingListCLick() {
        if (listener is FavouriteProductsViewModel.ProductRegularListener) {
            listener.onAddToShoppingListClick(cellModel.product)
        }
    }

    fun updateShoppingListAvailability(ecommerce: Boolean) {
        isAddToShoppingListVisible.update {
            ecommerce && !cellModel.product.isMarketPlace &&
                isUserConnected && !isProductReplace && cellModel.product.idProduit.isNotBlank()
        }
    }

    fun onShoppingCartQuantityClick() {
        if (listener is FavouriteProductsViewModel.ProductRegularListener) {
            listener.onShoppingCartQuantityClick(cellModel, null)
        }
    }

    fun onShoppingCartClick() {
        if (listener is FavouriteProductsViewModel.ProductRegularListener) {
            if (!isProductReplace) {
                listener.onShoppingCartClick(cellModel, null)
            } else {
                listener.onShoppingCartQuantityClick(cellModel, null)
            }
        }
    }

    fun onRecommendationClick() {
        if (listener is FavouriteProductsViewModel.ProductRegularListener) {
            listener.onRecommendationClick(product = cellModel.product)
        }
    }

    override fun isSameItem(other: AutobindedViewModel?): Boolean {
        return (this === other) || (
            other is ProductItemViewModel &&
                cellModel.product == other.cellModel.product
            )
    }

    override fun equals(other: Any?): Boolean {
        return (this === other) || (
            other is ProductItemViewModel &&
                cellModel == other.cellModel &&
                isUserConnected == other.isUserConnected &&
                readOnly == other.readOnly &&
                mentionProspectusVisibility == other.mentionProspectusVisibility &&
                addToCartVisibility == other.addToCartVisibility &&
                showSimilarProducts == other.showSimilarProducts &&
                isProductReplace == other.isProductReplace &&
                isInSlider == other.isInSlider &&
                selected.get() == other.selected.get() &&
                selectionEnable.get() == other.selectionEnable.get()
            )
    }

    override fun hashCode(): Int {
        var result = cellModel.hashCode()
        result = 31 * result + readOnly.hashCode()
        result = 31 * result + isUserConnected.hashCode()
        result = 31 * result + mentionProspectusVisibility.hashCode()
        result = 31 * result + addToCartVisibility.hashCode()
        result = 31 * result + showSimilarProducts.hashCode()
        result = 31 * result + isProductReplace.hashCode()
        result = 31 * result + isInSlider.hashCode()
        return result
    }
}

@BindingAdapter("bindCell")
fun bindCell(view: View, productItemViewModel: ProductItemViewModel?) {
    val composeView = view as? ComposeView
    if (composeView != null && productItemViewModel != null) {
        composeView.setContent {
            MonInterTheme {
                ProductItemViewCompose(productItemViewModel)
            }
        }
    }
}
