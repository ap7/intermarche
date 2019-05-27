package com.intermarche.moninter.ui.product.details

import android.content.Context
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.lifecycle.Lifecycle.Event.ON_PAUSE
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
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber
import java.util.Locale

class ProductDetailsViewModelFactory(private val storesManager: UserStoresManager,
                                     private val shoppingCart: ShoppingCart,
                                     private val productDetailsInteractor: GetProductDetailsInteractor) {
    fun supply(product: Product, productDetails: ProductDetails?) = ProductDetailsViewModel(storesManager, shoppingCart, productDetailsInteractor, product, productDetails)
}

class ProductDetailsViewModel(private val storesManager: UserStoresManager,
                              override val shoppingCart: ShoppingCart,
                              productDetailsInteractor: GetProductDetailsInteractor,
                              private val product: Product,
                              productDetails: ProductDetails?) : QuantityPickerViewModel(shoppingCart), LifecycleObserver {

    companion object {
        const val NUMBER_OF_PICTOGRAM_TO_SHOW = 6
    }

    /* ****************************************
     * Listener
     * ****************************************/
    interface Listener {
        fun onGotoShoppingCart()
        fun onSearchProduct()
        fun onOpenQuantityPicker(product: Product, quantityIncrementCount: Int)
        fun onEcoTaxClick()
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

    fun openEcoTaxInfoPopup() {
        listener?.onEcoTaxClick()
    }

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

    /* ****************************************
     * Async fetched productInfo
     * ****************************************/
    val isLoading = ObservableBoolean(false)
    val productInfo = ObservableField<ProductInfoViewModel>()
    val nutritionFacts = ObservableField<ProductNutritionFactsViewModel>()
    val productNutriscore = ObservableField<ProductNutriscoreViewModel>()
    val nutritionGroupLabel = ObservableField<String>()
    val productDetailsInfoVisibility = ObservableBoolean(false)
    val ecoTaxPrice = ObservableField<Double>()
    //Brand Section
    val brandImageUrl = ObservableField<String>()
    val brandImageVisibility = ObservableBoolean(false)
    //Picto Section
    val layoutWeightSum = ObservableField<Float>()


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

        if (productDetails != null) {
            setDetails(productDetails)
        }
    }

    private fun setDetails(productDetails: ProductDetails) {
        productDetails.productBrandImage?.let {
            brandImageVisibility.set(true)
            brandImageUrl.set(it)
        }
        productDetails.ecoparticipationDeee?.let { ecoTaxPrice.set(it) }
        productDetailsInfoVisibility.set(productDetails.informations != null || productDetails.nutrition != null || productDetails.nutriscore != null)
        nutritionGroupLabel.set(productDetails.nutrition?.label)
        productNutriscore.set(ProductNutriscoreViewModel(productDetails.nutriscore, productDetails.nutrition))
        productInfo.set(productDetails.informations?.let { ProductInfoViewModel(it, productDetails.origin) })
        nutritionFacts.set(productDetails.nutrition?.let { ProductNutritionFactsViewModel(it) })
        showPictograms(productDetails.product.pictograms)
    }

    private fun showPictograms(productPictos: List<Pictogram>) {
        val pictoList = productPictos.take(NUMBER_OF_PICTOGRAM_TO_SHOW)
        val pictoElementViewWeight = calculateWeightForPictos(pictoList)
        pictoList.map {
            qualityPictogramItemViewModel.add(QualityPictogramItemViewModel(picto = it, layoutWeight = pictoElementViewWeight))
        }
        visibilityPictos.set(qualityPictogramItemViewModel.size > 0)
    }

    private fun calculateWeightForPictos(pictoList: List<Pictogram>): Float {
        val listSize = pictoList.size
        return if (listSize >= 4) {
            1F
        } else {
            layoutWeightSum.set(1.0F)
            0.25F
        }
    }

    @OnLifecycleEvent(ON_PAUSE)
    fun onStop() = compositeDisposable.clear()


}

class QualityPictogramItemViewModel(layoutWeight: Float, picto: Pictogram, override val layout: Int = R.layout.quality_picto_item, override val variable: Int = BR.model) : AutobindedViewModel {
    val imageUrl = picto.imageUrl
    val pictogramWeightValue = layoutWeight
}

