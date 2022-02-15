package com.intermarche.moninter.ui.shared.viewmodel

import android.content.Context
import android.os.CountDownTimer
import android.view.View
import android.view.ViewGroup
import androidx.databinding.BaseObservable
import androidx.databinding.Bindable
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.databinding.ObservableInt
import com.criteo.storetailsdk.view.models.StoFormat
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.core.toVolumeLabel
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.details.isAvoidableScore
import com.intermarche.moninter.domain.product.hasBenefit
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel
import com.intermarche.moninter.ui.product.FlashSaleViewModel
import com.intermarche.moninter.ui.product.details.ProductDetailsViewModel.Companion.FRANCO_SCORE_IMAGE_URL_PATH
import com.intermarche.moninter.ui.product.details.ProductDetailsViewModel.Companion.FRANCO_SCORE_REPO
import com.intermarche.moninter.ui.product.details.getCountDownTimerFlashSale
import com.intermarche.moninter.ui.product.formattedScore
import com.intermarche.moninter.ui.product.productInfoUnavailableType
import com.intermarche.moninter.ui.shared.views.benefit.UiBenefit
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.android.toCategoryFormat
import com.intermarche.moninter.utils.formatCDNImageUrl

open class ProductItemViewModel(
    val cellModel: CellProductModel,
    val resources: AndroidResources,
    val listener: FavouriteProductsViewModel.BaseProductsListListener?,
    val expandedViews: MutableSet<String> = mutableSetOf(),
    val isEditable: Boolean = false,
    val readOnly: Boolean = false,
    private val isUserConnected: Boolean = false,
    val checkedStateListener: FavouriteProductsViewModel.FavoriteCheckListener? = null,
    val isMatchParent: Boolean = false,
    override val layout: Int = R.layout.product_list_item,
    override val variable: Int = BR.model,
    val stoFormat: StoFormat? = null,
    val mentionProspectusVisibility: Boolean = false,
    val addToCartVisibility: ObservableBoolean = ObservableBoolean(true),
    val priceVisibility: ObservableBoolean = ObservableBoolean(false),
    val showSimilarProducts: Boolean = true,
    val isProductReplace: Boolean = false,
    val isInQuadriptique: Boolean = false,
    val invisibleFrancoScore: Boolean = false
) : AutobindedViewModel, BaseObservable() {

    // ================================================
    // Exposed data
    // ================================================

    var isAvailable = cellModel.product.productInfoUnavailableType == null
    val productInfoUnavailableType = cellModel.product.productInfoUnavailableType
    var isProductInCart = ObservableBoolean(cellModel.quantity != 0)
    var quantityLabel: ObservableString = ObservableString(cellModel.quantityLabel)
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
    val brand: String = cellModel.product.brand ?: ""
    val label: String = cellModel.product.label ?: ""
    val price: CharSequence = cellModel.price
    val priceOrigin: CharSequence? = cellModel.priceOrigin
    val pricePerUnit: CharSequence? = cellModel.pricePerUnit
    val priceColor =
        if (cellModel.benefit == null) R.color.grey900 else R.color.red500
    val benefit: UiBenefit? = cellModel.benefit
    val hasBenefit: Boolean = cellModel.product.hasBenefit
    var isBenefitDescriptionVisible = ObservableBoolean(
        !cellModel.benefitDescription.isNullOrBlank() && expandedViews.contains(cellModel.product.idProduit)
    )
    val imageUrl: String? = cellModel.product.imageUrl
    val volume: String? = cellModel.product.toVolumeLabel()
    val hasVolume: Boolean? = !cellModel.product.toVolumeLabel().isNullOrEmpty()
    val conditioning: CharSequence = cellModel.product.conditioning ?: ""
    val urlPicto1 =
        if (cellModel.pictogramsToQuickView.size > 0) cellModel.pictogramsToQuickView[0].imageUrl else ""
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
            showSimilarProducts && !mentionProspectusVisibility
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
        countDownTimerFlashSale = cellModel.product.benefits.firstOrNull()?.let {
            it.getCountDownTimerFlashSale(
                flashSaleViewModel, onFinished = {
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

    var isEnabled = ObservableBoolean(false)

    var isEditMode = ObservableBoolean(isEditable)

    fun onAddToShoppingListCLick() {
        if (listener is FavouriteProductsViewModel.ProductRegularListener) {
            listener.onAddToFavouriteListClick(cellModel.product, stoFormat)
        }
    }

    fun updateShoppingListAvailability(ecommerce: Boolean) {
        isAddToShoppingListVisible.set(
            ecommerce && !cellModel.product.isMarketPlace &&
                isUserConnected && !isProductReplace && cellModel.product.idProduit.isNotBlank()
        )
    }

    fun onCheckedChanged(checked: Boolean) {
        isEnabled.set(checked)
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
            listener.onShoppingCartQuantityClick(cellModel, stoFormat)
        }
    }

    fun onShoppingCartClick(view: View? = null) {
        if (listener is FavouriteProductsViewModel.ProductRegularListener) {
            if (!isProductReplace) {
                listener.onShoppingCartClick(cellModel, stoFormat)
            } else {
                listener.onShoppingCartQuantityClick(cellModel, stoFormat)
            }
        }
    }

    fun onRecommendationClick() {
        if (listener is FavouriteProductsViewModel.ProductRegularListener) {
            listener.onRecommendationClick(product = cellModel.product)
        }
    }

    fun onProductClicked(view: View) {
        listener?.onShowDetails(this, view as ViewGroup, stoFormat)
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
