package com.intermarche.moninter.ui.shared.viewmodel

import android.content.Context
import android.os.CountDownTimer
import android.view.View
import androidx.compose.ui.platform.ComposeView
import androidx.databinding.BaseObservable
import androidx.databinding.Bindable
import androidx.databinding.BindingAdapter
import androidx.databinding.Observable
import androidx.databinding.Observable.OnPropertyChangedCallback
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.databinding.ObservableInt
import androidx.lifecycle.MutableLiveData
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
import com.intermarche.moninter.ui.product.details.ProductDetailsViewModel.Companion.FRANCO_SCORE_IMAGE_URL_PATH
import com.intermarche.moninter.ui.product.details.ProductDetailsViewModel.Companion.FRANCO_SCORE_REPO
import com.intermarche.moninter.ui.product.details.getCountDownTimerFlashSale
import com.intermarche.moninter.ui.product.formattedScore
import com.intermarche.moninter.ui.product.productInfoUnavailableType
import com.intermarche.moninter.ui.product.productcell.CellProductRenderChooser
import com.intermarche.moninter.ui.product.productcell.ProductItemViewCompose
import com.intermarche.moninter.ui.shared.views.benefit.UiBenefit
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.android.toCategoryFormat
import com.intermarche.moninter.utils.formatCDNImageUrl
import kotlinx.coroutines.flow.MutableStateFlow

open class ProductItemViewModel(
    val cellModel: CellProductModel,
    val resources: AndroidResources,
    val listener: FavouriteProductsViewModel.BaseProductsListListener?,
    val expandedViews: MutableSet<String> = mutableSetOf(),
    val isEditable: Boolean = false,
    val readOnly: Boolean = false,
    val isUserConnected: Boolean = false,
    val checkedStateListener: FavouriteProductsViewModel.FavoriteCheckListener? = null,
    val isMatchParent: Boolean = false,
    override val layout: Int = if (CellProductRenderChooser.isProductCellRedesignEnabled) {
        if (isEditable) {
            R.layout.product_list_item_new
        } else {
            R.layout.compose_view_cell_product_binded
        }
    } else R.layout.product_list_item_old,
    override val variable: Int = BR.model,
    val mentionProspectusVisibility: Boolean = false,
    val addToCartVisibility: ObservableBoolean = ObservableBoolean(true),
    val priceVisibility: ObservableBoolean = ObservableBoolean(false),
    val showSimilarProducts: Boolean = true,
    val isProductReplace: Boolean = false,
    val isInSlider: Boolean = false,
    val invisibleFrancoScore: Boolean = false
) : AutobindedViewModel, BaseObservable() {

    // ================================================
    // Exposed data
    // ================================================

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
            }?.imageUrl
        )
    val regularPictoQualityLocalProducer: ObservableField<String?> =
        ObservableField(
            cellModel.product.pictograms.firstOrNull { pictogram ->
                pictogram.idCategory == Product.Pictogram.CategoryType.QUALITY_LOCAL_PRODUCER.id
            }?.imageUrl
        )
    val numberOfRegularPictoGrams: ObservableInt =
        ObservableInt(
            cellModel.product.pictograms.filter {
                it.idCategory in listOf(
                    Product.Pictogram.CategoryType.QUALITY.id,
                    Product.Pictogram.CategoryType.QUALITY_LOCAL_PRODUCER.id
                )
            }.size
        )
    val francoScoreImageUrl = cellModel.product.francoScore?.let {
        formatCDNImageUrl(FRANCO_SCORE_REPO, "$FRANCO_SCORE_IMAGE_URL_PATH$it")
    }
    val francoScoreVisibility: ObservableBoolean =
        ObservableBoolean(cellModel.product.francoScore != null)
    val description: CharSequence = cellModel.description
    val brand: String? = cellModel.product.brand
    val label: String = cellModel.product.label ?: ""
    val price: CharSequence = cellModel.price
    val priceOrigin: CharSequence? = cellModel.priceOrigin
    val pricePerUnit: CharSequence? = cellModel.pricePerUnit
    val priceColor =
        if (cellModel.benefit == null) R.color.grey900 else R.color.red500
    val benefit: UiBenefit? = cellModel.benefit
    val hasBenefit: Boolean = cellModel.product.hasBenefit
    var isBenefitDescriptionVisible = ObservableBoolean(
        !cellModel.benefitDescription.isNullOrBlank() && expandedViews.contains(
            cellModel.product.idProduit
        )
    )
    val imageUrl: String? = cellModel.product.imageUrl
    val volume: String? = cellModel.product.toVolumeLabel()
    val hasVolume: Boolean? = !cellModel.product.toVolumeLabel().isNullOrEmpty()
    val conditioning: CharSequence = cellModel.product.conditioning ?: ""
    val urlPicto1 =
        if (cellModel.pictogramsToQuickView.size > 0) {
            cellModel.pictogramsToQuickView[0].imageUrl
        } else ""
    val urlPicto2 =
        if (cellModel.pictogramsToQuickView.size > 1) cellModel.pictogramsToQuickView[1].imageUrl else ""
    val urlPicto3 =
        if (cellModel.pictogramsToQuickView.size > 2) cellModel.pictogramsToQuickView[2].imageUrl else ""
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
        !readOnly && !isAvailable && FeatureFlippingConfig.isPocEmerchEnabled() &&
            showSimilarProducts && !mentionProspectusVisibility && cellModel.product.isRecommendable()
    val isSimilarProductsLabelVisible = FeatureFlippingConfig.isSimilarProductsButtonLabelEnabled()
    val readOnlyQuantityVisible = readOnly

    val addToCartIconRes =
        if (isProductReplace) R.drawable.ic_substitution else R.drawable.ic_cart_add
    val textColorRes = R.color.grey900
    var isAddToShoppingListVisible =
        ObservableBoolean(
            !cellModel.product.isMarketPlace && isUserConnected &&
                !isProductReplace && cellModel.product.idProduit.isNotBlank()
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

        countDownTimerFlashSale = cellModel.product.benefits.firstOrNull()?.let {
            it.getCountDownTimerFlashSale(
                flashSaleViewModel,
                onFinished = {
                    countDownTimerFlashSale?.cancel()
                    flashSaleViewModel.isFlashSale.set(false)
                },
                product = cellModel.product,
                resources = resources
            )
        }
    }

    fun getProductCategory(context: Context): String {
        return cellModel.product.category?.toCategoryFormat(context) ?: ""
    }

    var isAddToListVisible = listener != null

    var isEnabled = MutableLiveData(false)

    var isEditMode = MutableLiveData(isEditable)

    fun onAddToShoppingListCLick() {
        if (listener is FavouriteProductsViewModel.ProductRegularListener) {
            listener.onAddToFavouriteListClick(cellModel.product)
        }
    }

    fun updateShoppingListAvailability(ecommerce: Boolean) {
        isAddToShoppingListVisible.set(
            ecommerce && !cellModel.product.isMarketPlace &&
                isUserConnected && !isProductReplace && cellModel.product.idProduit.isNotBlank()
        )
    }

    fun onCheckedChanged(checked: Boolean) {
        isEnabled.postValue(checked)
        checkedStateListener?.onCheckStateChanged()
    }

    fun isAvoidableScore() = productScoreInnit?.isAvoidableScore() ?: false

    @get:Bindable
    val isExpanded: Boolean
        get() = expandedViews.contains(cellModel.product.idProduit)

    @get:Bindable("expanded")
    val hasPictogramsShown: Boolean
        get() = urlPicto1 != "" && isExpanded

    fun onShoppingCartQuantityClick(view: View? = null) {
        if (listener is FavouriteProductsViewModel.ProductRegularListener) {
            listener.onShoppingCartQuantityClick(cellModel, null)
        }
    }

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

    enum class ScreenStatus {
        USER_CONNECTED_WITHOUT_ECOMMERCE,
        USER_CONNECTED_WITH_ECOMMERCE_LIST_EMPTY,
        USER_CONNECTED_WITH_ECOMMERCE_LIST_NOT_EMPTY,
        USER_NOT_CONNECTED
    }
}

@BindingAdapter("bindCell")
fun bindCell(view: View, productItemViewModel: ProductItemViewModel) {
    (view as? ComposeView)?.setContent {
        MonInterTheme {
            ProductItemViewCompose(productItemViewModel)
        }
    }
}
