package com.intermarche.moninter.ui.search.scanResult

import android.view.ViewGroup
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.databinding.ObservableFloat
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_SCAN_RESULT_AVAILABLE
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_SCAN_RESULT_SOON
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_SCAN_RESULT_UNAVAILABLE
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.CartType.ALL
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.details.ProductDetails
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.product.scan.QuickViewUseCase
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel.ProductRegularListener
import com.intermarche.moninter.ui.product.ProductInfoUnavailableType
import com.intermarche.moninter.ui.product.details.AddToCartParams
import com.intermarche.moninter.ui.product.details.AddToShoppingList
import com.intermarche.moninter.ui.product.details.QuantityUpdateParams
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel
import com.intermarche.moninter.ui.shared.logic.observeEcommerceAvailable
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.toCellModel
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.countryLocale
import com.intermarche.moninter.utils.empty
import com.intermarche.moninter.utils.safeGet
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import timber.log.Timber

@Suppress("LongParameterList")
class ProductQuickViewViewModelFactory(
    private val storesManager: UserStoresManager,
    private val shoppingCart: ShoppingCart,
    private val userSession: UserSession,
    private val tagContext: TagContext,
    private val resources: AndroidResources,
    private val quickViewUseCase: QuickViewUseCase,
    private val quantityUpdateUseCase: QuantityUpdateUseCase,
) {
    fun supply(productDetails: ProductDetails): ProductQuickViewViewModel {
        return ProductQuickViewViewModel(
            storesManager,
            shoppingCart,
            userSession,
            tagContext,
            resources,
            productDetails,
            quickViewUseCase,
            quantityUpdateUseCase
        )
    }
}

abstract class BaseProductInteractionViewModel(
    protected val shoppingCart: ShoppingCart,
    quantityUpdateUseCase: QuantityUpdateUseCase,
    tagContext: TagContext
) : QuantityUpdateViewModel(quantityUpdateUseCase, tagContext), ProductRegularListener {

    val onAddToCart: MutableLiveData<AddToCartParams> = MutableLiveData()
    val onOpenQuantityPicker: MutableLiveData<QuantityUpdateParams> = MutableLiveData()
    val onAddToShoppingListClick: MutableLiveData<AddToShoppingList> = MutableLiveData()
    val onShowDetails: MutableLiveData<Product> = MutableLiveData()
    val onTrackingProductReady: MutableLiveData<String> = MutableLiveData()
    val onRecommendationClicked: MutableLiveData<Product> = MutableLiveData()

    override fun onShoppingCartClick(model: CellProductModel, auctionId: String?) {
        onAddToCart.value = AddToCartParams(model.product, null, null)
    }

    override fun onShoppingCartQuantityClick(model: CellProductModel, auctionId: String?) {
        onOpenQuantityPicker.value = QuantityUpdateParams(
            model.product,
            getShoppingCartItemQuantity(model.product) ?: 0,
            null
        )
    }

    override fun onAddToFavouriteListClick(product: Product) {
        onAddToShoppingListClick.value = AddToShoppingList(product, null)
    }

    override fun onRecommendationClick(product: Product) {
        onRecommendationClicked.value = product
    }

    override fun onShowDetails(
        productItemViewModel: ProductItemViewModel,
        productCellLayout: ViewGroup
    ) {
        onShowDetails.value = productItemViewModel.cellModel.product
    }
}

@Suppress("LongParameterList")
open class ProductQuickViewViewModel(
    storesManager: UserStoresManager,
    shoppingCart: ShoppingCart,
    userSession: UserSession,
    tagContext: TagContext,
    private val resources: AndroidResources,
    val productDetails: ProductDetails,
    private val quickViewUseCase: QuickViewUseCase,
    quantityUpdateUseCase: QuantityUpdateUseCase,
) : BaseProductInteractionViewModel(shoppingCart, quantityUpdateUseCase, tagContext) {
    val priceVisibility: ObservableBoolean =
        ObservableBoolean(
            if (productDetails.isFromZoom)
                !(
                    productDetails.product.idProduit.isBlank() &&
                        productDetails.product.addToCartRules?.addToCart == false
                    ) else false
        )

    private val compositeSubscription = CompositeDisposable()

    val brand = productDetails.product.brand
    var ecommerce = false
    val alphaProductDetails: ObservableFloat = ObservableFloat(0F)
    private val mentionProspectusVisibility =
        (productDetails.product.addToCartRules?.addToCart == false)
    private val addToCartVisibility: ObservableBoolean = ObservableBoolean(
        if (productDetails.product.idProduit.isBlank()) {
            false
        } else {
            productDetails.product.addToCartRules?.addToCart ?: true
        }
    )

    val productQuickView: ObservableField<ProductItemViewModel> = ObservableField()
    val shouldAskFeedbackLiveData = MutableLiveData(false)

    init {
        compositeSubscription += shoppingCart.observeItems(ALL)
            .map {
                shoppingCart[productDetails.product.getIdProduct()]?.let {
                    Optional(it)
                } ?: kotlin.run {
                    empty()
                }
            }
            .distinctUntilChanged()
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({ shoppingCartItemOptional ->
                productDetails.product.let {
                    val viewHolder = ProductItemViewModel(
                        it.toCellModel(
                            shoppingCartItemOptional.safeGet(),
                            countryLocale,
                            resources
                        ),
                        resources = resources,
                        listener = this,
                        isUserConnected = userSession.isSignedIn(),
                        mentionProspectusVisibility = mentionProspectusVisibility,
                        addToCartVisibility = addToCartVisibility,
                        priceVisibility = priceVisibility
                    )
                    viewHolder.updateShoppingListAvailability(ecommerce)
                    productQuickView.set(viewHolder)
                    onTrackingProductReady.value = when (viewHolder.productInfoUnavailableType) {
                        ProductInfoUnavailableType.PRODUCT_NOT_SOLD_IN_PDV -> SCREEN_SCAN_RESULT_UNAVAILABLE
                        ProductInfoUnavailableType.PRODUCT_STOCK_ZERO -> SCREEN_SCAN_RESULT_SOON
                        null -> SCREEN_SCAN_RESULT_AVAILABLE
                    }
                }
            }, {
                Timber.e(it.toString())
            })

        compositeSubscription += observeEcommerceAvailable(storesManager)
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread()).subscribe({ isEcommerce ->
                ecommerce = isEcommerce
                productQuickView.get()?.updateShoppingListAvailability(ecommerce)
            }, {
                Timber.e(it)
            })
    }

    override fun onCleared() {
        compositeSubscription.clear()
        super.onCleared()
    }

    fun checkFeedbackAvailability() {
        viewModelScope.launch(Dispatchers.IO) {
            if (quickViewUseCase.canAskForFeedback(productDetails)) {
                shouldAskFeedbackLiveData.postValue(true)
            }
        }
    }
}
