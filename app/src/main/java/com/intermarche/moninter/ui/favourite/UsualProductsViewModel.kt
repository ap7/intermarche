package com.intermarche.moninter.ui.favourite

import android.content.Context
import android.os.Build
import android.text.Html
import android.view.View
import android.widget.TextView
import androidx.databinding.BaseObservable
import androidx.databinding.Bindable
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import androidx.recyclerview.widget.DividerItemDecoration
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.core.toVolumeLabel
import com.intermarche.moninter.data.analytics.data.favourites.UsualProductsStats
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.ProductLocalPreferences
import com.intermarche.moninter.domain.product.category.ProductCategory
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
import com.intermarche.moninter.ui.favourite.UsualProductViewModel.ScreenStatus
import com.intermarche.moninter.ui.favourite.UsualProductViewModel.ScreenStatus.USER_CONNECTED_WITHOUT_ECOMMERCE
import com.intermarche.moninter.ui.favourite.UsualProductViewModel.ScreenStatus.USER_CONNECTED_WITH_ECOMMERCE_LIST_EMPTY
import com.intermarche.moninter.ui.favourite.UsualProductViewModel.ScreenStatus.USER_CONNECTED_WITH_ECOMMERCE_LIST_NOT_EMPTY
import com.intermarche.moninter.ui.favourite.UsualProductViewModel.ScreenStatus.USER_NOT_CONNECTED
import com.intermarche.moninter.ui.shared.dialog.QuantityPickerViewModel
import com.intermarche.moninter.ui.shared.logic.observeSearchAvailability
import com.intermarche.moninter.ui.shared.logic.observeShoppingCartForToolbar
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ProductHeaderViewModel
import com.intermarche.moninter.ui.shared.viewmodel.TutorialViewModel
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary
import com.intermarche.moninter.ui.shared.views.benefit.UiBenefit
import com.intermarche.moninter.ui.shared.views.loadUrl
import com.intermarche.moninter.ui.shared.views.product.ProductCellLayout
import com.intermarche.moninter.ui.shared.views.product.combineWithShoppingCart
import com.intermarche.moninter.ui.utils.ObservableTransactionalList
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.android.toOriginFormat
import com.intermarche.moninter.utils.android.toHtmlSpanned
import com.intermarche.moninter.utils.deleteIf
import com.intermarche.moninter.utils.show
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
        override val shoppingCart: ShoppingCart,
        private val storesManager: UserStoresManager,
        private val usualProductsRepository: ProductSearchRepository,
        private val productCategoryRepository: ProductCategoryRepository,
        private val locale: Locale = Locale.getDefault()) : QuantityPickerViewModel(shoppingCart = shoppingCart), LifecycleObserver {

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
        fun onSearch()
        fun sendScreenStatus(status: ScreenStatus)
    }

    //================================================
    // Exposed data
    //================================================

    val productsViewModel = ObservableTransactionalList<AutobindedViewModel>()
    val emptyStateViewModel = ObservableField<EmptyStateViewModel>()
    val itemDecoration = listOf(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))
    val isLoading = ObservableBoolean(false)
    val isSearchAvailable = ObservableBoolean(true)
    var shoppingCartInfo = ObservableField<ToolbarShoppingCartSummary.Model>()
    var visibilityPullToRefresh = ObservableBoolean(true)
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
                           Timber::w)
    }

    private fun fetchUsualProducts(noCache: Boolean = false): Observable<List<ProductCellLayout.Model>> {
        return storesManager
                .getStoreSafe()
                .subscribeOn(ItmSchedulers.io())
                .flatMap {
                    usualProductsRepository.usualProducts(accountId = userProfile.getAuthProfile()!!.accountId, store = it, noCache = noCache)
                }
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .doOnSubscribe {
                    isLoading.set(true)
                }
                .doFinally { isLoading.set(false) }
                .toObservable()
                .switchMap { it.combineWithShoppingCart(shoppingCart = shoppingCart, resources = resources, locale = locale) }
    }

    private fun observeUsualProducts(noCache: Boolean = false) {
        usualProductsDisposable.clear()
        usualProductsDisposable += observeStore()
                .subscribeOn(ItmSchedulers.io())
                .flatMap { storeStatus ->
                    when {
                        storeStatus is StorePresent && storeStatus.store.eCommerceIsAvailable() ->
                            Observables.combineLatest(fetchUsualProducts(noCache), productCategoryRepository.observeUniverses())
                                    .map { (products, universes) ->
                                        products to universes
                                    }
                        storeStatus is StorePresent -> Observable.error(NotECommerceStoreException)
                        else -> Observable.error(StoreStatusException(storeStatus))

                    }
                }
                .doFinally { isLoading.set(false) }
                .subscribe(::updateContent, ::handleError)

    }

    fun onRefresh() {
        observeUsualProducts(true)
    }

    private fun observeStore() = storesManager.observeStoreStatus()

    private fun updateContent(pair: Pair<List<ProductCellLayout.Model>, List<ProductCategory>>) {
        if (pair.first.isEmpty()) {
            displayEmptyState()
        } else {
            emptyStateViewModel.set(null)
            productsViewModel.replaceAll(computeItemList(pair.first, pair.second))
            listener?.sendScreenStatus(USER_CONNECTED_WITH_ECOMMERCE_LIST_NOT_EMPTY)
        }
    }

    private fun computeItemList(productCellModels: List<ProductCellLayout.Model>, universes: List<ProductCategory>): MutableList<AutobindedViewModel> {
        productCellModels.partition { cell -> universes.any { it.id == cell.product.universeId } }.run {
            val productsGrouped = first.groupBy { it.product.universeId }
            val productsWithoutUniverses = second
            val resultList = mutableListOf<AutobindedViewModel>()
            if (!productLocalPreferences.userHasClosedUsualProductsTutorial) {
                resultList.add(TutorialViewModel(titleRes = R.string.usual_products_tutorial_title,
                                                 messageRes = R.string.usual_products_tutorial_contents,
                                                 onDismissListener = ::dismissTutorial))
            }
            universes.fold(resultList) { acc, universe ->
                //list all available products grouped by universe
                acc.apply {
                    productsGrouped[universe.id]?.let {
                        add(ProductHeaderViewModel(resources.getString(R.string.universe_products_list_header, universe.name, it.size)))
                        addAll(it.toUsualProductViewModel())
                    }
                }
            }.apply {
                with(productsWithoutUniverses.size) {
                    if (this > 0) {
                        add(ProductHeaderViewModel(resources.getString(R.string.universe_products_list_header_other_categories, this)))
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
                                  expandedViews = viewsExpanded,
                                  listener = listener,
                                  resources = resources)
        }
    }

    private fun handleError(error: Throwable) {
        productsViewModel.clear()
        isLoading.set(false)
        Timber.e(error)

        when (error) {
            is NotECommerceStoreException -> {
                visibilityPullToRefresh.set(false)
                displayNoECommerceState()
            }
            is StoreStatusException -> {
                displayNoECommerceState()
                visibilityPullToRefresh.set(false)
                listener?.onStoreStatus(error.storeStatus)
            }
            else -> emptyStateViewModel.set(EmptyStateViewModel(titleRes = error.toCommonErrorStringRes(),
                                                                actions = listOf(ActionViewModel(actionRes = R.string.retry, onClick = { observeUsualProducts() }))))
        }
    }

    // fun updateShoppingCart(product: Product, newQuantity: Int) = shoppingCart.update(product, newQuantity)

    fun getShoppingCartItem(ean13: String): ShoppingCart.Item? = shoppingCart[ean13]

    private fun displayEmptyState() {
        productsViewModel.clear()
        emptyStateViewModel.set(EmptyStateViewModel(titleRes = R.string.usual_products_empty_state_title,
                                                    imageRes = R.drawable.img_usual_products,
                                                    infoRes = R.string.usual_products_empty_state_msg,
                                                    actions = listOf(ActionViewModel(actionRes = R.string.usual_products_empty_state_action,
                                                                                     onClick = { listener?.onStartShoppingClick() },
                                                                                     isPrimary = true))))
        listener?.sendScreenStatus(USER_CONNECTED_WITH_ECOMMERCE_LIST_EMPTY)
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
        listener?.sendScreenStatus(USER_NOT_CONNECTED)
    }

    private fun displayNoECommerceState() {
        productsViewModel.clear()
        emptyStateViewModel.set(EmptyStateViewModel(titleRes = R.string.not_an_ecommerce_store,
                                                    imageRes = R.drawable.img_usual_products,
                                                    infoRes = R.string.not_an_ecommerce_explain,
                                                    actions = listOf(
                                                            ActionViewModel(actionRes = R.string.home_change_store,
                                                                            onClick = { listener?.onSelectStoreClick() },
                                                                            isPrimary = true)
                                                    )))
        listener?.sendScreenStatus(USER_CONNECTED_WITHOUT_ECOMMERCE)
    }

    private fun dismissTutorial() {
        productLocalPreferences.userHasClosedUsualProductsTutorial = true
        productsViewModel.deleteIf { it is TutorialViewModel }
    }

    @OnLifecycleEvent(Lifecycle.Event.ON_PAUSE)
    fun clearUsualProductsObserver() {
        usualProductsDisposable.clear()
    }

    fun onSearch() = listener?.onSearch()

    //================================================
    // Lifecycle
    //================================================

    override fun onCleared() {
        usualProductsDisposable.clear()
        compositeDisposable.clear()
        super.onCleared()
    }

    /* *********************************************
     * Stats
     * *********************************************/
    val stats: UsualProductsStats
        get() = UsualProductsStats(productsArePresent = productsViewModel.isNotEmpty())

}

class UsualProductViewModel(val cellModel: ProductCellLayout.Model,
                            val resources: AndroidResources,
                            val listener: UsualProductsViewModel.UsualProductsListener?,
                            val expandedViews: MutableSet<String>,
                            override val layout: Int = R.layout.binded_product_list_item,
                            override val variable: Int = BR.model) : AutobindedViewModel, BaseObservable() {

    //================================================
    // Exposed data
    //================================================
    var isAvailable = cellModel.product.isAvailable
    var isProductInCart = ObservableBoolean(cellModel.quantity != 0)
    var quantityLabel: String = cellModel.quantityLabel
    val regulationPictoUrl = cellModel.product.pictograms.firstOrNull { it.idCategory == Product.Pictogram.CategoryType.QUALITY.id }?.imageUrl
            ?: ""
    val regulationPictoVisibility = cellModel.product.pictograms.firstOrNull { it.idCategory == Product.Pictogram.CategoryType.QUALITY.id } != null
    val description: CharSequence = cellModel.description
    val price: CharSequence = cellModel.price
    val priceOrigin: CharSequence? = cellModel.priceOrigin
    val pricePerUnit: CharSequence = cellModel.pricePerUnit
    val benefit: UiBenefit? = cellModel.benefit
    val hasBenefit: Boolean = cellModel.product.hasBenefit
    val benefitDescription: String? = cellModel.benefitDescription
    var isBenefitDescriptionVisible = ObservableBoolean(!cellModel.benefitDescription.isNullOrBlank() && expandedViews.contains(cellModel.product.ean13))
    val imageUrl: String? = cellModel.product.imageUrl
    val volume: String? = cellModel.product.toVolumeLabel()
    val hasVolume: Boolean? = !cellModel.product.toVolumeLabel().isNullOrEmpty()
    val productOrigin: String? = cellModel.productOrigin
    val conditioning: CharSequence = cellModel.product.conditioning
    val urlPicto1 = if (cellModel.pictogramsToQuickView.size > 0) cellModel.pictogramsToQuickView[0].imageUrl else ""
    val urlPicto2 = if (cellModel.pictogramsToQuickView.size > 1) cellModel.pictogramsToQuickView[1].imageUrl else ""
    val urlPicto3 = if (cellModel.pictogramsToQuickView.size > 2) cellModel.pictogramsToQuickView[2].imageUrl else ""
    val soldByVisibility = cellModel.marketPlaceSeller != null
    val deliveryVisibility = cellModel.marketPlaceDelivery != null

    val soldByText =
            cellModel.marketPlaceSeller?.let {
                resources.getString(R.string.solde_by, cellModel.marketPlaceSeller).toHtmlSpanned()
            } ?: ""

    fun getOrigin(context: Context): String = cellModel.productOrigin?.toOriginFormat(context) ?: ""

    @get:Bindable
    val isExpanded: Boolean
        get() = expandedViews.contains(cellModel.product.ean13)

    @get:Bindable("expanded")
    val hasPictogramsShown: Boolean
        get() = urlPicto1 != "" && isExpanded

    val hasImportantPicto = cellModel.importantPictoViewModel != null

    fun onShoppingCartQuantityClick(view: View? = null) {
        listener?.onShoppingCartQuantityClick(cellModel)
    }

    fun onShoppingCartClick(view: View? = null) {
        listener?.onShoppingCartClick(cellModel)
    }

    fun onProductClicked(view: View) {
        if (!isAvailable) return
        listener?.onShowDetails(cellModel.product, view as ProductCellLayout)
    }


    fun onQuickViewClose(view: View? = null) {
        listener?.onQuickViewClose(cellModel.product.ean13)
        expandedViews -= cellModel.product.ean13
        isBenefitDescriptionVisible.set(false)
        notifyPropertyChanged(BR.expanded)
    }

    fun transitionName(baseName: String) = "${baseName}_${cellModel.product.ean13}"

    enum class ScreenStatus {
        USER_CONNECTED_WITHOUT_ECOMMERCE,
        USER_CONNECTED_WITH_ECOMMERCE_LIST_EMPTY,
        USER_CONNECTED_WITH_ECOMMERCE_LIST_NOT_EMPTY,
        USER_NOT_CONNECTED
    }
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
