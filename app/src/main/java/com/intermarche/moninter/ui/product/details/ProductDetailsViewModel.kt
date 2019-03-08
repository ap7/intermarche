package com.intermarche.moninter.ui.product.details

import android.content.Context
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.lifecycle.Lifecycle.Event.ON_RESUME
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.core.decoratePrice
import com.intermarche.moninter.core.decoratePriceBeforeDiscount
import com.intermarche.moninter.core.getQuantityLabel
import com.intermarche.moninter.core.toPricePerUnitLabel
import com.intermarche.moninter.core.toVolumeLabel
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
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
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber
import java.util.Locale

class ProductDetailsViewModelFactory(private val storesManager: UserStoresManager,
                                     private val shoppingCart: ShoppingCart,
                                     private val productDetailsInteractor: GetProductDetailsInteractor) {
    fun supply(product: Product) = ProductDetailsViewModel(storesManager, shoppingCart, productDetailsInteractor, product)
}

class ProductDetailsViewModel(private val storesManager: UserStoresManager,
                              override val shoppingCart: ShoppingCart,
                              productDetailsInteractor: GetProductDetailsInteractor,
                              private val product: Product) : QuantityPickerViewModel(shoppingCart), LifecycleObserver {

    /* ****************************************
     * Listener
     * ****************************************/
    interface Listener {
        fun onGotoShoppingCart()
        fun onSearchProduct()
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
    val volume = product.toVolumeLabel()
    val visibilityPictos = ObservableField<Boolean>(false)
    val picto1ImageUrl = ObservableField<String>("")
    val picto2ImageUrl = ObservableField<String>("")
    val picto3ImageUrl = ObservableField<String>("")
    val picto4ImageUrl = ObservableField<String>("")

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
        Timber.e(productDetails.pictograms.toString())
        visibilityPictos.set(productDetails.pictograms.isNotEmpty())
        if (productDetails.pictograms.isNotEmpty())
            picto1ImageUrl.set(productDetails.pictograms[0].imageUrl)
        if (productDetails.pictograms.size > 1)
            picto2ImageUrl.set(productDetails.pictograms[1].imageUrl)
        if (productDetails.pictograms.size > 2)
            picto3ImageUrl.set(productDetails.pictograms[2].imageUrl)
        if (productDetails.pictograms.size > 3)
            picto4ImageUrl.set(productDetails.pictograms[4].imageUrl)

    }

    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }

}