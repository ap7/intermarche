package com.intermarche.moninter.ui.search.scanResult

import android.view.ViewGroup
import androidx.databinding.Observable
import androidx.databinding.Observable.OnPropertyChangedCallback
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.databinding.ObservableFloat
import androidx.lifecycle.MutableLiveData
import com.criteo.storetailsdk.view.models.StoFormat
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_SCAN_RESULT_AVAILABLE
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_SCAN_RESULT_SOON
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_SCAN_RESULT_UNAVAILABLE
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.CartType.ALL
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.details.ProductDetails
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel.ProductRegularListener
import com.intermarche.moninter.ui.product.ProductInfoUnavailableType
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.product.details.AddToCartParams
import com.intermarche.moninter.ui.product.details.AddToShoppingList
import com.intermarche.moninter.ui.product.details.QuantityUpdateParams
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel
import com.intermarche.moninter.ui.shared.logic.observeEcommerceAvailable
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.toCellModel
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber
import java.util.Locale


class ProductQuickViewViewModelFactory(
        private val storesManager: UserStoresManager,
        private val shoppingCart: ShoppingCart,
        private val userSession: UserSession,
        private val tagContext: TagContext,
        private val resources: AndroidResources) {
    fun supply(productDetails: ProductDetails): ProductQuickViewViewModel {
        return ProductQuickViewViewModel(storesManager, shoppingCart, userSession, tagContext, resources, productDetails)
    }
}

abstract class BaseProductInteractionViewModel(shoppingCart: ShoppingCart,
                                               userSession: UserSession,
                                               tagContext: TagContext) : QuantityUpdateViewModel(shoppingCart, userSession, tagContext), ProductRegularListener {

    val onAddToCart: MutableLiveData<AddToCartParams> = MutableLiveData()
    val onOpenQuantityPicker: MutableLiveData<QuantityUpdateParams> = MutableLiveData()
    val onAddToShoppingListClick: MutableLiveData<AddToShoppingList> = MutableLiveData()
    val onShowDetails: MutableLiveData<Product> = MutableLiveData()
    val onTrackingProductReady: MutableLiveData<String> = MutableLiveData()

    override fun onShoppingCartClick(model: CellProductModel, stoFormat: StoFormat?) {
        onAddToCart.value = AddToCartParams(model.product, null, null)
    }

    override fun onShoppingCartQuantityClick(model: CellProductModel, stoFormat: StoFormat?) {
        onOpenQuantityPicker.value = QuantityUpdateParams(model.product, shoppingCart[model.product.getIdProduct()]?.quantityIncrementCount
                ?: 0, null)
    }

    override fun onAddToFavouriteListClick(product: Product) {
        onAddToShoppingListClick.value = AddToShoppingList(product, null)
    }

    override fun onRecommendationClick(product: Product) {

    }

    override fun onShowDetails(productItemViewModel: ProductItemViewModel, productCellLayout: ViewGroup, stoFormat: StoFormat?) {
        onShowDetails.value = productItemViewModel.cellModel.product
    }

}

open class ProductQuickViewViewModel(
        storesManager: UserStoresManager,
        shoppingCart: ShoppingCart,
        userSession: UserSession,
        tagContext: TagContext,
        private val resources: AndroidResources,
        val productDetails: ProductDetails) : BaseProductInteractionViewModel(shoppingCart, userSession, tagContext) {
    val priceVisibility: ObservableBoolean = ObservableBoolean(if (productDetails.isFromZoom) !(productDetails.product.idProduit.isBlank() && productDetails.product.addToCartRules?.addToCart == false) else false)
    val isFromZoom: Boolean = productDetails.isFromZoom


    val productQuickViewVisibility: ObservableBoolean = ObservableBoolean(true)
    private val compositeSubscription = CompositeDisposable()

    val brand = productDetails.product.brand
    var ecommerce = false
    val alphaProductDetails: ObservableFloat = ObservableFloat(0F).apply {

    }
    private val mentionProspectusVisibility = (productDetails.product.addToCartRules?.addToCart == false)
    private val addToCartVisibility: ObservableBoolean = ObservableBoolean(if (productDetails.product.idProduit.isBlank()) {
        false
    } else {
        productDetails.product.addToCartRules?.addToCart ?: true
    })

    val productQuickView: ObservableField<ProductItemViewModel> = ObservableField()


    init {
        alphaProductDetails.addOnPropertyChangedCallback(object : OnPropertyChangedCallback() {
            override fun onPropertyChanged(sender: Observable?, propertyId: Int) {
                productQuickViewVisibility.set(alphaProductDetails.get() <= 1.0)
            }

        })
        compositeSubscription += shoppingCart.observeItems(ALL)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({
                               productDetails.product.let {
                                   val viewHolder = ProductItemViewModel(
                                           it.toCellModel(shoppingCart[it.getIdProduct()], Locale.getDefault(), resources),
                                           resources = resources,
                                           listener = this,
                                           isUserConnected = userSession.isSignedIn(),
                                           mentionProspectusVisibility = mentionProspectusVisibility,
                                           addToCartVisibility = addToCartVisibility,
                                           priceVisibility = priceVisibility,
                                           grayImage = isFromZoom)
                                   viewHolder.updateShoppingListAvailability(ecommerce)
                                   productQuickView.set(viewHolder)
                                   onTrackingProductReady.value = when (viewHolder.productInfoUnavailableType) {
                                       ProductInfoUnavailableType.PRODUCT_NOT_SOLD_IN_PDV -> SCREEN_SCAN_RESULT_UNAVAILABLE
                                       ProductInfoUnavailableType.PRODUCT_STOCK_ZERO -> SCREEN_SCAN_RESULT_SOON
                                       null -> SCREEN_SCAN_RESULT_AVAILABLE
                                   }
                               }
                           }, {

                           })

        compositeSubscription += observeEcommerceAvailable(storesManager).subscribe({ isEcommerce ->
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
}

