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
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.hasBenefit
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.system.AndroidResources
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
        val resources: AndroidResources,
        val userProfile: UserProfile,
        val userSession: UserSession,
        val shoppingCart: ShoppingCart,
        private val localPreferences: LocalPreferences,
        private val usualProductsRepository: ProductSearchRepository) : ViewModel() {

    //================================================
    // Listener
    //================================================

    interface ProductClickListener {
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
    var diffUtilCallback = { old: List<AutobindedViewModel>, new: List<AutobindedViewModel> ->
        ProductListAdapter.DiffUtilCallback(oldItems = old.map { (it as UsualProductViewModel).cellModel }, newItems = new.map { (it as UsualProductViewModel).cellModel })
    }
    val isLoading = ObservableBoolean(false)
    var shoppingCartInfo = ObservableField<ToolbarShoppingCartSummary.Model>()

    var listener: ProductClickListener? = null

    private val viewsExpanded = mutableSetOf<String>()

    val compositeDisposable = CompositeDisposable()

    init {
        if (userSession.isSignedIn()) {
            emptyStateViewModel.set(null)
            getUsualProducts()
        } else {
            emptyStateViewModel.set(EmptyStateViewModel(titleRes = R.string.usual_products_not_signed_state_msg,
                                                        imageRes = R.drawable.ic_cart_empty,
                                                        infoRes = R.string.usual_products_not_signed_state_title))
        }
        observeShoppingCart()
    }

    fun expandView(productId: String) {
        viewsExpanded.add(productId)
    }

    fun collapseView(productId: String) {
        viewsExpanded.remove(productId)
    }

    fun observeShoppingCart() {
        compositeDisposable += observeShoppingCartForToolbar(localPreferences, shoppingCart)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ cart -> shoppingCartInfo.set(cart) },
                           { error -> Timber.w(error) })
    }

    fun addOrUpdateShoppingCart(product: Product, newQuantity: Int) = shoppingCart.update(product, newQuantity)
    fun getShoppingCartItem(ean13: String): ShoppingCart.Item? = shoppingCart[ean13]


    private fun getUsualProducts() {
        compositeDisposable += usualProductsRepository.usualProducts(accountId = userProfile.getAuthProfile()!!.accountId,
                                                                     storeId = userProfile.getDriveStore()!!.id)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .doOnSubscribe { isLoading.set(true) }
                .doFinally { isLoading.set(false) }
                .toObservable()
                .switchMap { it.combineWithShoppingCart(shoppingCart = shoppingCart, resources = resources, locale = Locale.getDefault()) }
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
                                      resources = resources,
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

class UsualProductViewModel(val cellModel: ProductCellLayout.Model,
                            val resources: AndroidResources,
                            val listener: UsualProductsViewModel.ProductClickListener?,
                            val isExpanded: ObservableBoolean,
                            override val layout: Int = R.layout.usual_product_list_item,
                            override val variable: Int = BR.model) : AutobindedViewModel {

    //================================================
    // Exposed data
    //================================================

    var isInCart = ObservableBoolean(cellModel.quantity != 0)
    var quantityLabel: String = cellModel.quantityLabel
    val description: CharSequence = cellModel.description
    val price: CharSequence = cellModel.price
    val priceOrigin: CharSequence? = cellModel.priceOrigin
    val pricePerUnit: CharSequence = cellModel.pricePerUnit
    val benefit: UiBenefit? = cellModel.benefit
    val hasBenefit: Boolean = cellModel.product.hasBenefit
    val benefitDescription: String? = cellModel.benefitDescription
    val imageUrl: String? = cellModel.product.imageUrl
    val volume: String? = cellModel.product.toVolumeLabel()
    val hasVolume: Boolean? = !cellModel.product.toVolumeLabel().isNullOrBlank()
    val conditioning: CharSequence = cellModel.product.conditioning

    fun onShoppingCartQuantityClick(view: View) {
        listener?.onShoppingCartQuantityClick(cellModel)
    }

    fun onShoppingCartClick(view: View) {
        listener?.onShoppingCartClick(cellModel)
    }

    fun onQuickViewOpen(view: View) {
//        (view as ViewGroup).layoutTransition.enableTransitionType(LayoutTransition.CHANGING)
        listener?.onQuickViewOpen(cellModel.product.ean13)
        isExpanded.set(true)
    }

    fun onQuickViewClose(view: View) {
        listener?.onQuickViewClose(cellModel.product.ean13)
        isExpanded.set(false)
    }

}

class UsualProductsViewModelFactory(val resources: AndroidResources,
                                    val context: Context,
                                    val userProfile: UserProfile,
                                    val userSession: UserSession,
                                    val shoppingCart: ShoppingCart,
                                    val localPreferences: LocalPreferences,
                                    private val usualProductsRepository: ProductSearchRepository) {
    fun supply() = UsualProductsViewModel(context = context,
                                          resources = resources,
                                          userProfile = userProfile,
                                          userSession = userSession,
                                          shoppingCart = shoppingCart,
                                          localPreferences = localPreferences,
                                          usualProductsRepository = usualProductsRepository)
}