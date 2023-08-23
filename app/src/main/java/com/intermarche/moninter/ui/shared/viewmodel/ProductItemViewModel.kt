package com.intermarche.moninter.ui.shared.viewmodel

import android.content.Context
import android.os.CountDownTimer
import android.view.View
import androidx.compose.ui.platform.ComposeView
import androidx.databinding.BindingAdapter
import androidx.databinding.Observable
import androidx.databinding.Observable.OnPropertyChangedCallback
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.databinding.ObservableInt
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.core.toVolumeLabel
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.details.isAvoidableScore
import com.intermarche.moninter.domain.product.hasBenefit
import com.intermarche.moninter.domain.product.isRecommendable
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel
import com.intermarche.moninter.ui.product.FlashSaleViewModel
import com.intermarche.moninter.ui.product.details.getCountDownTimerFlashSale
import com.intermarche.moninter.ui.product.formattedScore
import com.intermarche.moninter.ui.product.productInfoUnavailableType
import com.intermarche.moninter.ui.product.productcell.CellProductRenderChooser
import com.intermarche.moninter.ui.product.productcell.ProductItemViewCompose
import com.intermarche.moninter.ui.shared.views.benefit.UiBenefit
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.android.toCategoryFormat
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow

data class ProductItemViewModel(
    val cellModel: CellProductModel,
    val resources: AndroidResources,
    val listener: FavouriteProductsViewModel.BaseProductsListListener?,
    val readOnly: Boolean = false,
    val isUserConnected: Boolean = false,
    override val layout: Int = if (CellProductRenderChooser.isProductCellRedesignEnabled) {
        R.layout.compose_view_cell_product_binded
    } else {
        R.layout.product_list_item_old
    },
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

    var isAvailable = cellModel.product.productInfoUnavailableType == null
    val productInfoUnavailableType = cellModel.product.productInfoUnavailableType
    val quantityInCart: ObservableInt = ObservableInt(cellModel.quantity)
    val quantityInCartState: MutableStateFlow<Int> = MutableStateFlow(cellModel.quantity)

    var isProductInCart: ObservableBoolean = ObservableBoolean(cellModel.quantity != 0)

    var quantityLabel: ObservableField<String> = ObservableField(cellModel.quantityLabel)
    var quantityLabelState: MutableStateFlow<String> = MutableStateFlow(cellModel.quantityLabel)

    val regularPictoQuality: ObservableField<String?> =
        ObservableField(
            cellModel.product.pictograms.firstOrNull { pictogram ->
                pictogram.idCategory == Product.Pictogram.CategoryType.QUALITY.id
            }?.imageUrl,
        )
    val regularPictoQualityLocalProducer: ObservableField<String?> =
        ObservableField(
            cellModel.product.pictograms.firstOrNull { pictogram ->
                pictogram.idCategory == Product.Pictogram.CategoryType.QUALITY_LOCAL_PRODUCER.id
            }?.imageUrl,
        )
    val numberOfRegularPictoGrams: ObservableInt =
        ObservableInt(
            cellModel.product.pictograms.filter {
                it.idCategory in listOf(
                    Product.Pictogram.CategoryType.QUALITY.id,
                    Product.Pictogram.CategoryType.QUALITY_LOCAL_PRODUCER.id,
                )
            }.size,
        )
    val description: CharSequence = cellModel.description
    val brand: String? = cellModel.product.brand
    val label: String = cellModel.product.label
    val price: CharSequence = cellModel.price
    val priceOrigin: CharSequence? = cellModel.priceOrigin
    val pricePerUnit: CharSequence? = cellModel.pricePerUnit
    val priceColor =
        if (cellModel.benefit == null) R.color.default_text_color else R.color.primary
    val benefit: UiBenefit? = cellModel.benefit
    val hasBenefit: Boolean = cellModel.product.hasBenefit

    val imageUrl: String? = cellModel.product.imageUrl
    val volume: String? = cellModel.product.toVolumeLabel()
    val hasVolume: Boolean = !cellModel.product.toVolumeLabel().isNullOrEmpty()
    val conditioning: CharSequence = cellModel.product.conditioning ?: ""
    val urlPicto1 =
        if (cellModel.pictogramsToQuickView.size > 0) {
            cellModel.pictogramsToQuickView[0]
        } else {
            ""
        }
    val urlPicto2 =
        if (cellModel.pictogramsToQuickView.size > 1) {
            cellModel.pictogramsToQuickView[1]
        } else {
            ""
        }
    val urlPicto3 =
        if (cellModel.pictogramsToQuickView.size > 2) {
            cellModel.pictogramsToQuickView[2]
        } else {
            ""
        }
    val deliveryVisibility = cellModel.marketPlaceDelivery != null
    val mkpDelivery = cellModel.marketPlaceDelivery
    val mkpSellerVisibility = cellModel.marketPlaceSeller != null
    val mkpSeller = cellModel.marketPlaceSeller

    val origin = cellModel.productOrigin
    val flashSaleViewModel = FlashSaleViewModel(isInCell = true)
    private var countDownTimerFlashSale: CountDownTimer? = null
    val scoreInnitFormatted: String = cellModel.product.getScoreInnit()?.formattedScore() ?: ""
    val productScoreInnit = cellModel.product.getScoreInnit()
    val isCategoryVisible = cellModel.product.category?.isNotBlank() ?: false
    val isSimilarProductsAvailable =
        !readOnly && !isAvailable && showSimilarProducts && !mentionProspectusVisibility &&
            cellModel.product.isRecommendable()
    val isSimilarProductsLabelVisible = FeatureFlippingConfig.isSimilarProductsButtonLabelEnabled()
    val readOnlyQuantityVisible = readOnly

    val addToCartIconRes =
        if (isProductReplace) R.drawable.ic_substitution else R.drawable.ic_cart_add
    val textColorRes = R.color.default_text_color
    var isAddToShoppingListVisible =
        ObservableBoolean(
            !cellModel.product.isMarketPlace && isUserConnected &&
                !isProductReplace && cellModel.product.idProduit.isNotBlank(),
        )

    init {
        quantityInCart.addOnPropertyChangedCallback(object : OnPropertyChangedCallback() {
            override fun onPropertyChanged(sender: Observable?, propertyId: Int) {
                quantityInCartState.value = quantityInCart.get()
            }
        })
        quantityLabel.addOnPropertyChangedCallback(object : OnPropertyChangedCallback() {
            override fun onPropertyChanged(sender: Observable?, propertyId: Int) {
                quantityLabelState.value = quantityLabel.get() ?: ""
            }
        })

        selected.addOnPropertyChangedCallback(object : OnPropertyChangedCallback() {
            override fun onPropertyChanged(sender: Observable?, propertyId: Int) {
                onSelectionChanged?.tryEmit(Unit)
            }
        })

        if (!CellProductRenderChooser.isProductCellRedesignEnabled) {
            countDownTimerFlashSale = cellModel.product.benefits.firstOrNull()?.let {
                it.getCountDownTimerFlashSale(
                    flashSaleViewModel,
                    onFinished = {
                        countDownTimerFlashSale?.cancel()
                        flashSaleViewModel.isFlashSale.set(false)
                    },
                    product = cellModel.product,
                    resources = resources,
                )
            }
        }
    }

    fun getProductCategory(context: Context): String {
        return cellModel.product.category?.toCategoryFormat(context) ?: ""
    }

    var isAddToListVisible = listener != null

    fun onAddToShoppingListCLick() {
        if (listener is FavouriteProductsViewModel.ProductRegularListener) {
            listener.onAddToFavouriteListClick(cellModel.product)
        }
    }

    fun updateShoppingListAvailability(ecommerce: Boolean) {
        isAddToShoppingListVisible.set(
            ecommerce && !cellModel.product.isMarketPlace &&
                isUserConnected && !isProductReplace && cellModel.product.idProduit.isNotBlank(),
        )
    }

    fun isAvoidableScore() = productScoreInnit?.isAvoidableScore() ?: false

    @Suppress("UnusedPrivateMember")
    fun onShoppingCartQuantityClick(view: View? = null) {
        if (listener is FavouriteProductsViewModel.ProductRegularListener) {
            listener.onShoppingCartQuantityClick(cellModel, null)
        }
    }

    @Suppress("UnusedPrivateMember")
    fun onShoppingCartClick(view: View? = null) {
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

    @Suppress("UnusedPrivateMember")
    fun onProductClicked(view: View) {
        listener?.onShowDetails(this)
    }

    override fun onCleared() {
        super.onCleared()
        countDownTimerFlashSale?.cancel()
        countDownTimerFlashSale = null
    }

    fun transitionName(baseName: String) = "${baseName}_${cellModel.product.idProduit}"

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
                isInSlider == other.isInSlider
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

    enum class ScreenStatus {
        USER_CONNECTED_WITHOUT_ECOMMERCE,
        USER_CONNECTED_WITH_ECOMMERCE_LIST_EMPTY,
        USER_CONNECTED_WITH_ECOMMERCE_LIST_NOT_EMPTY,
        USER_NOT_CONNECTED,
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
