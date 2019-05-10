package com.intermarche.moninter.ui.product.details

import android.content.Context
import androidx.databinding.Observable
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.lifecycle.Lifecycle.Event.ON_RESUME
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.core.decoratePrice
import com.intermarche.moninter.core.decoratePriceBeforeDiscount
import com.intermarche.moninter.core.getQuantityLabel
import com.intermarche.moninter.core.toPricePerUnitLabel
import com.intermarche.moninter.core.toVolumeLabel
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.Pictogram
import com.intermarche.moninter.domain.product.SimilarOffer
import com.intermarche.moninter.domain.product.benefit
import com.intermarche.moninter.domain.product.details.GetProductDetailsInteractor
import com.intermarche.moninter.domain.product.details.ProductDetails
import com.intermarche.moninter.domain.product.hasBenefit
import com.intermarche.moninter.domain.product.hasUnitDiscount
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerViewModel
import com.intermarche.moninter.ui.shared.logic.observeShoppingCartForToolbar
import com.intermarche.moninter.ui.shared.viewmodel.ImportantPictoViewModel
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary.Model.UnavailableCart
import com.intermarche.moninter.ui.shared.views.benefit.toUiBenefit
import com.intermarche.moninter.ui.shared.views.product.chooseImportantPictoAsViewModel
import com.intermarche.moninter.ui.shared.views.product.toDescription
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.android.toHtmlSpanned
import com.intermarche.moninter.utils.formatPrice
import com.intermarche.moninter.utils.isNullOrEmpty
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber
import java.util.Locale

class ProductDetailsViewModelFactory(private val storesManager: UserStoresManager,
                                     private val shoppingCart: ShoppingCart,
                                     private val productDetailsInteractor: GetProductDetailsInteractor) {
    fun supply(product: Product, resources: AndroidResources) = ProductDetailsViewModel(storesManager, shoppingCart, productDetailsInteractor, product, resources)
}

class ProductDetailsViewModel(private val storesManager: UserStoresManager,
                              override val shoppingCart: ShoppingCart,
                              productDetailsInteractor: GetProductDetailsInteractor,
                              private val product: Product,
                              private val resources: AndroidResources) : QuantityPickerViewModel(shoppingCart), LifecycleObserver {

    /* ****************************************
     * Listener
     * ****************************************/
    interface Listener {
        fun onGotoShoppingCart()
        fun onSearchProduct()
        fun onShowStatePopup()
        fun onOpenQuantityPicker(product: Product, quantityIncrementCount: Int)
    }

    var listener: Listener? = null


    /* ****************************************
     * Exposed vals : static
     * ****************************************/

    val imageUrl = product.imageUrl
    val brand = product.brand
    val description = product.label
    val conditioning = product.conditioning
    val isMarketPlace = product.marketPlace != null
    val state = product.marketPlace?.state?.value?.let {
        resources.getString(R.string.marketplace_state, it).toHtmlSpanned()
    } ?: ""
    val hasSimilarOffer = product.marketPlace?.similarOffers?.isNotEmpty()?.let {
        it
    } ?: false
    val similarOfferViewModels = ObservableArrayList<SimilarOffersItemViewModel>()

    init {
        product.marketPlace?.similarOffers?.forEach { similarOffer ->
            similarOfferViewModels.add(SimilarOffersItemViewModel(androidResources = resources, similarOffer = similarOffer))
        }
    }

    val volume = product.toVolumeLabel()

    val qualityPictogramItemViewModel = ObservableArrayList<QualityPictogramItemViewModel>()
    val visibilityPictos = ObservableField<Boolean>(false)

    fun getPrice(context: Context) = product.decoratePrice(AndroidResources(context), Locale.getDefault())
    val originPrice = with(product) {
        if (hasUnitDiscount)
            decoratePriceBeforeDiscount(Locale.getDefault(), currency, 1)
        else
            null
    }
    val pricePerUnit = product.toPricePerUnitLabel(Locale.getDefault())

    private val benefit = product.benefit
    val hasBenefit = product.hasBenefit
    fun getBenefit(context: Context) = benefit?.toUiBenefit(AndroidResources(context), Locale.getDefault(), currency)
    fun getBenefitConditions(context: Context) = benefit?.toDescription(Locale.getDefault(), AndroidResources(context))

    // Shopping cart (for toolbar)
    val shoppingCartInfo = ObservableField<ToolbarShoppingCartSummary.Model>()

    /* ****************************************
     * Exposed dynamic vals
     * ****************************************/

    val isInCart = ObservableBoolean()
    val currentQuantity = ObservableField<CharSequence>()

    val isLoading = ObservableBoolean()
    val storeId = productDetailsInteractor.getStoreId()

    val importantPictoViewModel: ImportantPictoViewModel? = product.chooseImportantPictoAsViewModel()

    /* ****************************************
     * Exposed events (user interactions)
     * ****************************************/

    fun addToCart() = updateItemQuantity(product, 1)

    fun onSearch() {
        listener?.onSearchProduct()
    }

    fun onGotoShoppingCart() {
        val shoppingCartInfo = shoppingCartInfo.get()
        when (shoppingCartInfo) {
            is UnavailableCart -> {/* Do nothing */
            }
            else -> listener?.onGotoShoppingCart()
        }
    }

    fun openQuantityPicker() = listener?.onOpenQuantityPicker(
            product = product,
            quantityIncrementCount = shoppingCart[product.ean13]?.quantityIncrementCount ?: 0
    )

    fun onShowStatePopupClicked() {
        listener?.onShowStatePopup()
    }

    /* ****************************************
     * Async fetched productInfo
     * ****************************************/
    val productInfo = ObservableField<ProductInfoViewModel>()
    val nutritionFacts = ObservableField<ProductNutritionFactsViewModel>()

    /* ****************************************
     * Lifecycle
     * ****************************************/

    private val compositeDisposable = CompositeDisposable()

    @OnLifecycleEvent(ON_RESUME)
    fun onResume() {
        compositeDisposable += observeShoppingCartForToolbar(storesManager, shoppingCart)
                .subscribeOn(ItmSchedulers.computation())
                .subscribe { shoppingCartInfo.set(it) }
    }

    init {
        compositeDisposable += shoppingCart.observeItems()
                .subscribeOn(ItmSchedulers.computation())
                .subscribe { cart ->
                    val myProductInCart = cart.firstOrNull { it.product.ean13 == this.product.ean13 }
                    if (myProductInCart == null) {
                        isInCart.set(false)
                        currentQuantity.set(null)
                    } else {
                        isInCart.set(true)
                        currentQuantity.set(myProductInCart.getQuantityLabel())
                    }
                }

        compositeDisposable += productDetailsInteractor.get(product)
                .subscribeOn(ItmSchedulers.io())
                .doOnSubscribe { isLoading.set(true) }
                .doFinally { isLoading.set(false) }
                .subscribe(::setDetails, Timber::w)
    }

    private fun setDetails(productDetails: ProductDetails) {
        productInfo.set(ProductInfoViewModel(productDetails.productInfo))
        nutritionFacts.set(productDetails.nutritionFacts?.let { ProductNutritionFactsViewModel(it) })
        productDetails.pictograms.map {
            qualityPictogramItemViewModel.add(QualityPictogramItemViewModel(picto = it))
        }
        visibilityPictos.set(qualityPictogramItemViewModel.size > 0)
    }

    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }

}

class QualityPictogramItemViewModel(picto: Pictogram, override val layout: Int = R.layout.quality_picto_item, override val variable: Int = BR.model) : AutobindedViewModel {
    val imageUrl = picto.imageUrl
}

class SimilarOffersItemViewModel(androidResources: AndroidResources, similarOffer: SimilarOffer, override val layout: Int = R.layout.similar_offer_market_place_item_view, override val variable: Int = BR.model) : AutobindedViewModel {
    val nameSeller = similarOffer.vendeur?.name?.let {
        it
    } ?: ""
    val ratingSeller = similarOffer.vendeur?.ratings?.rate?.let {
        it
    } ?: 0.0F
    val reviewsCountSeller = similarOffer.vendeur?.ratings?.reviewsCount?.let {
        "($it avis)"
    } ?: ""
    val price = similarOffer.price?.formatPrice()?.let {
        it
    } ?: ""

    var deliveryMention = similarOffer.delivery?.label?.let {
        it
    } ?: ""


}

