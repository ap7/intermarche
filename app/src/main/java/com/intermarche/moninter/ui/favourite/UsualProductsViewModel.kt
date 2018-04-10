package com.intermarche.moninter.ui.favourite

import android.arch.lifecycle.ViewModel
import android.content.Context
import android.databinding.ObservableArrayList
import android.databinding.ObservableBoolean
import android.databinding.ObservableField
import android.support.v7.widget.DividerItemDecoration
import android.view.View
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.core.toVolumeLabel
import com.intermarche.moninter.core.update
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.hasBenefit
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.shared.logic.observeSearchAvailability
import com.intermarche.moninter.ui.shared.logic.observeShoppingCartForToolbar
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary
import com.intermarche.moninter.ui.shared.views.benefit.UiBenefit
import com.intermarche.moninter.ui.shared.views.product.ProductCellLayout
import com.intermarche.moninter.ui.shared.views.product.ProductListAdapter
import com.intermarche.moninter.ui.shared.views.product.combineWithShoppingCart
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber
import java.util.Locale


class UsualProductsViewModel(
        context: Context,
        userSession: UserSession,
        private val resources: AndroidResources,
        private val userProfile: UserProfile,
        private val shoppingCart: ShoppingCart,
        private val usualProductsRepository: ProductSearchRepository,
        private val locale: Locale = Locale.getDefault()) : ViewModel() {

    //================================================
    // Listener
    //================================================

    interface UsualProductsListener {
        fun onQuickViewOpen(productId: String)
        fun onQuickViewClose(productId: String)
        fun onShoppingCartClick(model: ProductCellLayout.Model)
        fun onShoppingCartQuantityClick(model: ProductCellLayout.Model)
    }

    //================================================
    // Exposed data
    //================================================

    val productsViewModel = ObservableArrayList<AutobindedViewModel>()
    val emptyStateViewModel = ObservableField<EmptyStateViewModel>()
    val itemDecoration = listOf(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))
    val isLoading = ObservableBoolean(false)
    val isSearchAvailable = ObservableBoolean(true)
    var shoppingCartInfo = ObservableField<ToolbarShoppingCartSummary.Model>()

    var listener: UsualProductsListener? = null

    private val viewsExpanded = mutableSetOf<String>()

    val compositeDisposable = CompositeDisposable()

    init {
        observeSearchAvailability()
        observeShoppingCart()
        if (userSession.isSignedIn()) {
            emptyStateViewModel.set(null)
            getUsualProducts()
        } else {
            emptyStateViewModel.set(EmptyStateViewModel(titleRes = R.string.usual_products_not_signed_state_title,
                                                        imageRes = R.drawable.ic_cart_empty,
                                                        infoRes = R.string.usual_products_not_signed_state_msg))
        }
    }

    fun expandView(productId: String) {
        viewsExpanded.add(productId)
    }

    fun collapseView(productId: String) {
        viewsExpanded.remove(productId)
    }

    private fun observeSearchAvailability() {
        compositeDisposable += observeSearchAvailability(userProfile)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ isSearchAvailable.set(it) },
                           { error -> Timber.w(error) })
    }

    fun observeShoppingCart() {
        compositeDisposable += observeShoppingCartForToolbar(userProfile, shoppingCart, locale)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ cart -> shoppingCartInfo.set(cart) },
                           { error -> Timber.w(error) })
    }

    fun updateShoppingCart(product: Product, newQuantity: Int) = shoppingCart.update(product, newQuantity)
    fun getShoppingCartItem(ean13: String): ShoppingCart.Item? = shoppingCart[ean13]


    private fun getUsualProducts() {
        compositeDisposable += usualProductsRepository.usualProducts(accountId = userProfile.getAuthProfile()!!.accountId,
                                                                     storeId = userProfile.getDriveStore()!!.id)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .doOnSubscribe { isLoading.set(true) }
                .doFinally { isLoading.set(false) }
                .toObservable()
                .switchMap { it.combineWithShoppingCart(shoppingCart = shoppingCart, resources = resources, locale = locale) }
                .subscribe(::updateProducts, ::handleError)
    }

    private fun updateProducts(productCellModels: List<ProductCellLayout.Model>) {
        productsViewModel.clear()
        if (productCellModels.isEmpty()) {
            emptyStateViewModel.set(EmptyStateViewModel(titleRes = R.string.usual_products_empty_state_title,
                                                        imageRes = R.drawable.ic_cart_empty,
                                                        infoRes = R.string.usual_products_empty_state_msg))
        } else {
            productsViewModel.addAll(productCellModels.map {
                UsualProductViewModel(cellModel = it,
                                      isExpanded = ObservableBoolean(viewsExpanded.contains(it.product.ean13)),
                                      listener = listener)
            })
            emptyStateViewModel.set(null)
        }
    }

    private fun handleError(error: Throwable) {
        Timber.e(error)
        emptyStateViewModel.set(EmptyStateViewModel(error.toCommonErrorStringRes(),
                                                    actions = listOf(ActionViewModel(actionRes = R.string.retry, onClick = { getUsualProducts() }))))
    }

    //================================================
    // Lifecycle
    //================================================

    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }


}
@Suppress("UNUSED_PARAMETER")
class UsualProductViewModel(val cellModel: ProductCellLayout.Model,
                            val listener: UsualProductsViewModel.UsualProductsListener?,
                            val isExpanded: ObservableBoolean,
                            override val layout: Int = R.layout.usual_product_list_item,
                            override val variable: Int = BR.model) : AutobindedViewModel {

    //================================================
    // Exposed data
    //================================================

    var isProductInCart = ObservableBoolean(cellModel.quantity != 0)
    var quantityLabel: String = cellModel.quantityLabel
    val description: CharSequence = cellModel.description
    val price: CharSequence = cellModel.price
    val priceOrigin: CharSequence? = cellModel.priceOrigin
    val pricePerUnit: CharSequence = cellModel.pricePerUnit
    val benefit: UiBenefit? = cellModel.benefit
    val hasBenefit: Boolean = cellModel.product.hasBenefit
    val benefitDescription: String? = cellModel.benefitDescription
    var isBenefitDescriptionVisible = ObservableBoolean(!cellModel.benefitDescription.isNullOrBlank() && isExpanded.get())
    val imageUrl: String? = cellModel.product.imageUrl
    val volume: String? = cellModel.product.toVolumeLabel()
    val hasVolume: Boolean? = !cellModel.product.toVolumeLabel().isNullOrEmpty()
    val conditioning: CharSequence = cellModel.product.conditioning

    fun onShoppingCartQuantityClick(view: View? = null) {
        listener?.onShoppingCartQuantityClick(cellModel)
    }

    fun onShoppingCartClick(view: View? = null) {
        listener?.onShoppingCartClick(cellModel)
    }

    fun onQuickViewOpen(view: View? = null) {
        listener?.onQuickViewOpen(cellModel.product.ean13)
        isExpanded.set(true)
        isBenefitDescriptionVisible.set(!cellModel.benefitDescription.isNullOrBlank())
    }

    fun onQuickViewClose(view: View? = null) {
        listener?.onQuickViewClose(cellModel.product.ean13)
        isExpanded.set(false)
        isBenefitDescriptionVisible.set(false)
    }

}

class UsualProductsViewModelFactory(val resources: AndroidResources,
                                    val context: Context,
                                    val userProfile: UserProfile,
                                    val userSession: UserSession,
                                    val shoppingCart: ShoppingCart,
                                    private val usualProductsRepository: ProductSearchRepository) {
    fun supply() = UsualProductsViewModel(context = context,
                                          resources = resources,
                                          userProfile = userProfile,
                                          userSession = userSession,
                                          shoppingCart = shoppingCart,
                                          usualProductsRepository = usualProductsRepository)
}