package com.intermarche.moninter.ui.favourite

import android.arch.lifecycle.Lifecycle
import android.arch.lifecycle.LifecycleObserver
import android.arch.lifecycle.OnLifecycleEvent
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
import com.intermarche.moninter.domain.product.ProductLocalPreferences
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.product.hasBenefit
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.store.NotECommerceStoreException
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.domain.store.user.StoreStatusException
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.cart.UiUniverse
import com.intermarche.moninter.ui.cart.toUiUniverse
import com.intermarche.moninter.ui.shared.logic.observeSearchAvailability
import com.intermarche.moninter.ui.shared.logic.observeShoppingCartForToolbar
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.CollectorViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary
import com.intermarche.moninter.ui.shared.views.benefit.UiBenefit
import com.intermarche.moninter.ui.shared.views.product.ProductCellLayout
import com.intermarche.moninter.ui.shared.views.product.combineWithShoppingCart
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.deleteIf
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.Observables
import timber.log.Timber
import java.util.Locale


class UsualProductsViewModel(
        context: Context,
        private val userSession: UserSession,
        private val resources: AndroidResources,
        private val userProfile: UserProfile,
        private val productLocalPreferences: ProductLocalPreferences,
        private val shoppingCart: ShoppingCart,
        private val storesManager: UserStoresManager,
        private val usualProductsRepository: ProductSearchRepository,
        private val productCategoryRepository: ProductCategoryRepository,
        private val locale: Locale = Locale.getDefault()) : ViewModel(), LifecycleObserver {

    //================================================
    // Listener
    //================================================

    interface UsualProductsListener {
        fun onQuickViewOpen(product: Product)
        fun onQuickViewClose(productId: String)
        fun onShoppingCartClick(model: ProductCellLayout.Model)
        fun onShoppingCartQuantityClick(model: ProductCellLayout.Model)
        fun onSignInClick()
        fun onSignUpClick()
        fun onStartShoppingClick()
        fun onSelectStoreClick()
        fun onShowDetails(product: Product, productCellLayout: ProductCellLayout)
        fun onStoreStatus(storeStatus: StoreStatus)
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

    private val compositeDisposable = CompositeDisposable()

    private val usualProductsDisposable = CompositeDisposable()

    init {
        observeSearchAvailability()
        observeShoppingCart()
    }

    @OnLifecycleEvent(Lifecycle.Event.ON_RESUME)
    fun initContent() {
        when {
            !userSession.isSignedIn() -> displayNotSignedInState()
            else -> observeUsualProducts()
        }
    }

    fun expandView(productId: String) {
        viewsExpanded.add(productId)
    }

    fun collapseView(productId: String) {
        viewsExpanded.remove(productId)
    }

    private fun observeSearchAvailability() {
        compositeDisposable += observeSearchAvailability(storesManager)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ isSearchAvailable.set(it) },
                           { error -> Timber.w(error) })
    }

    private fun observeShoppingCart() {
        compositeDisposable += observeShoppingCartForToolbar(storesManager, shoppingCart, locale)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ cart -> shoppingCartInfo.set(cart) },
                           { error -> Timber.w(error) })
    }

    private fun fetchUsualProducts(): Observable<List<ProductCellLayout.Model>> {
        return usualProductsRepository.usualProducts(accountId = userProfile.getAuthProfile()!!.accountId)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .doOnSubscribe {
                    isLoading.set(true)
                }
                .doFinally { isLoading.set(false) }
                .toObservable()
                .switchMap { it.combineWithShoppingCart(shoppingCart = shoppingCart, resources = resources, locale = locale) }
    }

    private fun observeUsualProducts() {
        clearContent()
        usualProductsDisposable.clear()
        usualProductsDisposable += observeStore()
                .subscribeOn(ItmSchedulers.io())
                .flatMap { storeStatus ->
                    when {
                        storeStatus is StorePresent && storeStatus.store.eCommerceIsAvailable() ->
                            Observables.combineLatest(fetchUsualProducts(), productCategoryRepository.observeUniverses())
                                    .map { (products, universes) ->
                                        products to universes.map { it.toUiUniverse() }
                                    }
                        storeStatus is StorePresent -> Observable.error(NotECommerceStoreException)
                        else -> Observable.error(StoreStatusException(storeStatus))

                    }
                }
                .subscribe(::updateContent, ::handleError)

    }

    private fun observeStore() = storesManager.observeStoreStatus()

    private fun updateContent(pair: Pair<List<ProductCellLayout.Model>, List<UiUniverse>>) {
        clearContent()
        if (pair.first.isEmpty()) {
            displayEmptyState()
        } else {
            productsViewModel.addAll(computeItemList(pair.first, pair.second))
        }
    }

    private fun computeItemList(productCellModels: List<ProductCellLayout.Model>, universes: List<UiUniverse>): MutableList<AutobindedViewModel> {
        productCellModels.partition { cell -> universes.any { it.id == cell.product.universeId } }.run {
            val productsGrouped = first.groupBy { it.product.universeId }
            val productsWithoutUniverses = second
            val resultList = mutableListOf<AutobindedViewModel>()
            if (!productLocalPreferences.userHasClosedUsualProductsTutorial) {
                resultList.add(UsualProductTutorialViewModel(::dismissTutorial))
            }
            universes.fold(resultList) { acc, universe ->
                //list all available products grouped by universe
                acc.apply {
                    productsGrouped[universe.id]?.let {
                        add(UsualProductHeaderViewModel(resources.getString(R.string.universe_products_list_header, universe.name, it.size)))
                        addAll(it.toUsualProductViewModel())
                    }
                }
            }.apply {
                with(productsWithoutUniverses.size) {
                    if (this > 0) {
                        add(UsualProductHeaderViewModel(resources.getString(R.string.universe_products_list_header_other_categories, this)))
                        addAll(productsWithoutUniverses.toUsualProductViewModel())
                    }
                }
            }
            return resultList
        }
    }

    private fun List<ProductCellLayout.Model>.toUsualProductViewModel(): List<UsualProductViewModel> {
        return this.map {
            UsualProductViewModel(cellModel = it,
                                  isExpanded = ObservableBoolean(viewsExpanded.contains(it.product.ean13)),
                                  listener = listener)
        }
    }

    private fun handleError(error: Throwable) {
        productsViewModel.clear()
        Timber.e(error)

        when (error) {
            is NotECommerceStoreException -> displayNoECommerceState()
            is StoreStatusException -> {
                displayNoECommerceState()
                listener?.onStoreStatus(error.storeStatus)
            }
            else -> emptyStateViewModel.set(EmptyStateViewModel(titleRes = error.toCommonErrorStringRes(),
                                                                actions = listOf(ActionViewModel(actionRes = R.string.retry, onClick = { observeUsualProducts() }))))
        }
    }

    fun updateShoppingCart(product: Product, newQuantity: Int) = shoppingCart.update(product, newQuantity)

    fun getShoppingCartItem(ean13: String): ShoppingCart.Item? = shoppingCart[ean13]

    private fun displayEmptyState() {
        productsViewModel.clear()
        emptyStateViewModel.set(EmptyStateViewModel(titleRes = R.string.usual_products_empty_state_title,
                                                    imageRes = R.drawable.img_usual_products,
                                                    infoRes = R.string.usual_products_empty_state_msg,
                                                    actions = listOf(ActionViewModel(actionRes = R.string.usual_products_empty_state_action,
                                                                                     onClick = { listener?.onStartShoppingClick() },
                                                                                     isPrimary = true))))
    }

    private fun displayNotSignedInState() {
        productsViewModel.clear()
        emptyStateViewModel.set(EmptyStateViewModel(titleRes = R.string.usual_products_not_signed_state_title,
                                                    imageRes = R.drawable.img_usual_products,
                                                    infoRes = R.string.usual_products_not_signed_state_msg,
                                                    actions = listOf(ActionViewModel(actionRes = R.string.usual_products_not_signed_state_sign_in,
                                                                                     onClick = { listener?.onSignInClick() },
                                                                                     isPrimary = true),
                                                                     ActionViewModel(actionRes = R.string.usual_products_not_signed_state_sign_up,
                                                                                     onClick = { listener?.onSignUpClick() },
                                                                                     isPrimary = false,
                                                                                     actionDescriptionRes = R.string.usual_products_not_signed_state_sign_up_desc))))
    }

    private fun displayNoECommerceState() {
        productsViewModel.clear()
        emptyStateViewModel.set(EmptyStateViewModel(titleRes = R.string.universes_not_an_ecommerce_store,
                                                    imageRes = R.drawable.img_store_not_ecommerce,
                                                    infoRes = R.string.universes_not_an_ecommerce_explain,
                                                    actions = listOf(
                                                            ActionViewModel(actionRes = R.string.home_change_store,
                                                                            onClick = { listener?.onSelectStoreClick() },
                                                                            isPrimary = true)
                                                    )))
    }

    private fun dismissTutorial() {
        productLocalPreferences.userHasClosedUsualProductsTutorial = true
        productsViewModel.deleteIf { it is UsualProductTutorialViewModel }
    }

    private fun clearContent() {
        emptyStateViewModel.set(null)
        productsViewModel.clear()
    }

    @OnLifecycleEvent(Lifecycle.Event.ON_PAUSE)
    fun clearUsualProductsObserver() {
        usualProductsDisposable.clear()
    }
    //================================================
    // Lifecycle
    //================================================

    override fun onCleared() {
        usualProductsDisposable.clear()
        compositeDisposable.clear()
        super.onCleared()
    }


}

class UsualProductHeaderViewModel(val title: String,
                                  override val layout: Int = R.layout.universe_list_header,
                                  override val variable: Int = BR.model) : AutobindedViewModel

class UsualProductTutorialViewModel(private val onDismissListener: () -> Unit, override val layout: Int = R.layout.usual_product_tutorial, override val variable: Int = BR.model) : AutobindedViewModel {
    fun onDismiss() = onDismissListener()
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

    var isAvailable = cellModel.product.isAvailable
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
    val urlPicto1 = if (cellModel.pictogramsToQuickView.size > 0) cellModel.pictogramsToQuickView[0].imageUrl else ""
    val urlPicto2 = if (cellModel.pictogramsToQuickView.size > 1) cellModel.pictogramsToQuickView[1].imageUrl else ""
    val urlPicto3 = if (cellModel.pictogramsToQuickView.size > 2) cellModel.pictogramsToQuickView[2].imageUrl else ""
    var hasPictogramsShown = ObservableBoolean(!urlPicto1.equals("") && isExpanded.get())
    val hasCollector = cellModel.product.collector != null
    val collectorViewModel: CollectorViewModel? = cellModel.collectorViewModel

    fun onShoppingCartQuantityClick(view: View? = null) {
        listener?.onShoppingCartQuantityClick(cellModel)
    }

    fun onShoppingCartClick(view: View? = null) {
        listener?.onShoppingCartClick(cellModel)
    }

    fun onQuickViewOpen(view: View) {
        if (!isAvailable) return
        val wasExpanded = isExpanded.get()
        if (wasExpanded) {
            listener?.onShowDetails(cellModel.product, view as ProductCellLayout)
        } else {
            listener?.onQuickViewOpen(cellModel.product)
            isExpanded.set(true)
        }
        isBenefitDescriptionVisible.set(!cellModel.benefitDescription.isNullOrBlank())
        hasPictogramsShown.set(!urlPicto1.equals(""))
    }


    fun onQuickViewClose(view: View? = null) {
        listener?.onQuickViewClose(cellModel.product.ean13)
        isExpanded.set(false)
        isBenefitDescriptionVisible.set(false)
        hasPictogramsShown.set(false)
    }

    fun transitionName(baseName: String) = "${baseName}_${cellModel.product.ean13}"
}

class UsualProductsViewModelFactory(private val resources: AndroidResources,
                                    private val context: Context,
                                    private val userProfile: UserProfile,
                                    private val userSession: UserSession,
                                    private val shoppingCart: ShoppingCart,
                                    private val storesManager: UserStoresManager,
                                    private val productLocalPreferences: ProductLocalPreferences,
                                    private val productCategoryRepository: ProductCategoryRepository,
                                    private val usualProductsRepository: ProductSearchRepository) {
    fun supply() = UsualProductsViewModel(context = context,
                                          resources = resources,
                                          userProfile = userProfile,
                                          userSession = userSession,
                                          shoppingCart = shoppingCart,
                                          productCategoryRepository = productCategoryRepository,
                                          usualProductsRepository = usualProductsRepository,
                                          productLocalPreferences = productLocalPreferences,
                                          storesManager = storesManager)
}
