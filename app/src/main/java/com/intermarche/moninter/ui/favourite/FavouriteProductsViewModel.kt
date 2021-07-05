package com.intermarche.moninter.ui.favourite

import android.content.Context
import android.content.pm.FeatureGroupInfo
import android.os.CountDownTimer
import android.view.View
import androidx.databinding.BaseObservable
import androidx.databinding.Bindable
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import androidx.recyclerview.widget.DividerItemDecoration
import com.criteo.storetailsdk.view.models.StoFormat
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.analytics.data.favourites.UsualProductsStats
import com.intermarche.moninter.core.quantityLabel
import com.intermarche.moninter.core.toVolumeLabel
import com.intermarche.moninter.domain.NeedReLoggingException
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.favourite.FavouriteListsRepository
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.ProductLocalPreferences
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.product.details.isAvoidableScore
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.product.hasBenefit
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.store.NotECommerceStoreException
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.domain.store.user.StoreStatusException
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.favourite.ProductItemViewHolder.ScreenStatus
import com.intermarche.moninter.ui.favourite.ProductItemViewHolder.ScreenStatus.USER_CONNECTED_WITHOUT_ECOMMERCE
import com.intermarche.moninter.ui.favourite.ProductItemViewHolder.ScreenStatus.USER_CONNECTED_WITH_ECOMMERCE_LIST_EMPTY
import com.intermarche.moninter.ui.favourite.ProductItemViewHolder.ScreenStatus.USER_CONNECTED_WITH_ECOMMERCE_LIST_NOT_EMPTY
import com.intermarche.moninter.ui.favourite.ProductItemViewHolder.ScreenStatus.USER_NOT_CONNECTED
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel.BaseProductsListListener
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel.FavoriteCheckListener
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel.FavouriteProductsHeaderListener
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel.ProductRegularListener
import com.intermarche.moninter.ui.product.FlashSaleViewModel
import com.intermarche.moninter.ui.product.details.getCountDownTimerFlashSale
import com.intermarche.moninter.ui.product.formattedScore
import com.intermarche.moninter.ui.product.productInfoUnavailableType
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel
import com.intermarche.moninter.ui.shared.logic.observeEcommerceAvailable
import com.intermarche.moninter.ui.shared.logic.observeSearchTextAvailability
import com.intermarche.moninter.ui.shared.logic.observeShoppingCartForToolbar
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ProductHeaderViewModel
import com.intermarche.moninter.ui.shared.viewmodel.TutorialViewModel
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary.Model.EmptyCart
import com.intermarche.moninter.ui.shared.views.benefit.UiBenefit
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.ProductCellLayout
import com.intermarche.moninter.ui.shared.views.product.combineWithShoppingCart
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.android.toCategoryFormat
import com.intermarche.moninter.utils.countNumberOfPages
import com.intermarche.moninter.utils.deleteIf
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.Observables
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber
import java.util.Locale


class FavouriteProductsViewModel(
        context: Context,
        userSession: UserSession,
        private val resources: AndroidResources,
        private val userProfile: UserProfile,
        private val productLocalPreferences: ProductLocalPreferences,
        override val shoppingCart: ShoppingCart,
        private val storesManager: UserStoresManager,
        private val usualProductsRepository: ProductSearchRepository,
        private val productCategoryRepository: ProductCategoryRepository,
        private val locale: Locale = Locale.getDefault(),
        private val favouriteListsRepository: FavouriteListsRepository,
        tagContext: TagContext) : QuantityUpdateViewModel(shoppingCart = shoppingCart, userSession = userSession, tagContext = tagContext), LifecycleObserver {

    //================================================
    // Listener
    //================================================

    interface FavouriteProductsListener : ProductRegularListener {
        fun onQuickViewOpen(product: Product)
        fun onQuickViewClose(productId: String)
        fun onSignInClick()
        fun onSignUpClick()
        fun onStartShoppingClick()
        fun onSelectStoreClick()
        fun onStoreStatus(storeStatus: StoreStatus)
        fun onSearch()
        fun sendScreenStatus(status: ScreenStatus)
        fun onDeleteProductsError()
    }

    interface ProductRegularListener : BaseProductsListListener {
        fun onShoppingCartClick(model: CellProductModel, stoFormat: StoFormat? = null)
        fun onShoppingCartQuantityClick(model: CellProductModel, stoFormat: StoFormat? = null)
        fun onAddToFavouriteListClick(product: Product)
        fun onRecommendationClick(product: Product)

    }

    interface FavoriteCheckListener {
        fun onCheckStateChanged()
    }

    interface BaseProductsListListener {
        fun onShowDetails(product: Product, productCellLayout: ProductCellLayout, stoFormat: StoFormat?)


    }


    interface FavouriteProductsHeaderListener {
        fun onEditClicked()
        fun onCancelEditClicked()
        fun onRemoveClicked()
    }

    interface ListDetailsListener {
        fun onAddAllItems()
        fun onGoToUniverseClick(universe: ProductCategory)
        fun onGoToShelvesClick()
    }

    fun onLastPositionReached() {
        if (!isFavouriteListDetails) {
            return
        }
        val currentPageIndex = countNumberOfPages(productsViewModel.filterIsInstance<ProductItemViewHolder>().size, 100)
        if (currentPageIndex < maximumPagesToShow) {
            observeProducts(false, currentPageIndex + 1)
        }
    }

    //================================================
    // Exposed data
    //================================================

    val productsViewModel = ObservableArrayList<AutobindedViewModel>()
    val emptyStateViewModel = ObservableField<EmptyStateViewModel>()
    val headerListViewModel = ObservableField<UsualProductHeaderViewModel>()
    val itemDecoration = listOf(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))
    val isLoading = ObservableBoolean(false)
    val isSearchAvailable = ObservableBoolean(true)
    var shoppingCartInfo = ObservableField<ToolbarShoppingCartSummary.Model>()
    var visibilityPullToRefresh = ObservableBoolean(true)
    var listener: FavouriteProductsListener? = null
    private val viewsExpanded = mutableSetOf<String>()

    private val compositeDisposable = CompositeDisposable()

    private val productsDisposable = CompositeDisposable()

    var nbrProducts = 0

    //Product List Details
    var listId = 0
    var listMaximumSize = 0
    var maximumPagesToShow = 0
    var listName = ""
    var isFavouriteListDetails: Boolean = false
    val listDetailsVisibility = ObservableBoolean(false)
    val totalItemsText = ObservableField<String>()
    val allShoppingListProducts = ArrayList<Product>()
    val availableShoppingListProducts = ObservableArrayList<Product>()
    var listDetailsListener: ListDetailsListener? = null
    fun onAddAllItemsClick() {
        listDetailsListener?.onAddAllItems()
    }

    var headerListener = object : FavouriteProductsHeaderListener {
        override fun onEditClicked() {
            visibilityPullToRefresh.set(false)
            productsViewModel.forEach {
                if (it is ProductItemViewHolder) {
                    it.isEditMode.set(true)
                }
            }
        }

        override fun onCancelEditClicked() {
            productsViewModel.forEach {
                if (it is ProductItemViewHolder) {
                    it.isEditMode.set(false)
                    it.isEnabled.set(false)
                }
            }
            visibilityPullToRefresh.set(true)
        }

        override fun onRemoveClicked() {
            val products = mutableListOf<Product>()
            productsViewModel.filter { it is ProductItemViewHolder && it.isEnabled.get() }.map {
                products.add((it as ProductItemViewHolder).cellModel.product)
            }

            if (isFavouriteListDetails) {
                deleteProductsFromShoppingList(products)
            } else removeUsualProductsByID(products.map { it.idProduit })
        }
    }

    val checkedStateObserver = ObservableBoolean(false)

    private val checkedStateListener = object : FavoriteCheckListener {
        override fun onCheckStateChanged() {

            checkedStateObserver.set(productsViewModel.filterIsInstance<ProductItemViewHolder>().any {
                it.isEnabled.get()
            })

        }

    }

    @OnLifecycleEvent(Lifecycle.Event.ON_CREATE)
    fun initContent() {
        observeSearchAvailability()
        observeEcommAvailable()
        observeShoppingCart()
        if (userSession.isSignedIn()) {
            observeProducts()
        }
        if (isFavouriteListDetails) {
            maximumPagesToShow = countNumberOfPages(numberOfObjects = listMaximumSize, pageMaximumSize = 100)
        }
    }

    @OnLifecycleEvent(Lifecycle.Event.ON_RESUME)
    fun checkUserSession() {
        visibilityPullToRefresh.set(userSession.isSignedIn())
        if (!userSession.isSignedIn()) {
            displayNotSignedInState()
        } else {
            if (productsViewModel.isEmpty()) {
                observeProducts()
            }
            headerListViewModel.get()?.let {
                if (it.isEditMode.get()) {
                    visibilityPullToRefresh.set(false)
                }
            }
        }
    }


    private fun observeSearchAvailability() {
        compositeDisposable += observeSearchTextAvailability(storesManager)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ isSearchAvailable.set(it) },
                           { error -> Timber.w(error) })
    }

    private fun observeEcommAvailable() {
        compositeDisposable += observeEcommerceAvailable(storesManager)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ eCommerce ->
                               productsViewModel.filterIsInstance(ProductItemViewHolder::class.java).forEach {
                                   it.updateShoppingListAvailability(eCommerce)
                               }
                           },
                           { error -> Timber.w(error) })
    }

    private fun observeShoppingCart() {

        compositeDisposable += observeShoppingCartForToolbar(storesManager, shoppingCart, locale)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ cart ->
                               shoppingCartInfo.set(cart)
                               if (shoppingCartInfo.get() is EmptyCart) {
                                   productsViewModel.forEach {
                                       if (it is ProductItemViewHolder) {
                                           it.isProductInCart.set(false)
                                       }
                                   }
                               }
                           },
                           Timber::w)
        compositeDisposable += shoppingCart.observeItems(ITM)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                               it.forEach { shoppingCartItem ->
                                   val itemViewModel = productsViewModel.firstOrNull {
                                       it is ProductItemViewHolder && shoppingCartItem.product.idProduit == it.cellModel.product.idProduit
                                   }
                                   if (itemViewModel is ProductItemViewHolder) {
                                       updateCellItemQuantity(itemViewModel.cellModel.product, shoppingCartItem.quantityIncrementCount)
                                   }

                               }
                               productsViewModel.filter {
                                   it is ProductItemViewHolder
                               }.forEach { usualProductViewModel ->
                                   val containsInShoppingCart = shoppingCart.any {
                                       (usualProductViewModel is ProductItemViewHolder) && (it.product.idProduit == usualProductViewModel.cellModel.product.idProduit)
                                   }
                                   if (!containsInShoppingCart) {
                                       (usualProductViewModel as ProductItemViewHolder).isProductInCart.set(false)
                                   }
                               }
                           }, {
                               Timber.e(it.toString())
                               CrashlyticsExceptionReporter.reportNotFatalException(it, "${FavouriteProductsViewModel::class.java.simpleName} shoppingCart.observeItems")
                           })
    }

    fun filterAddAllProducts(): Pair<List<Product>, Boolean> {
        val filteredList = allShoppingListProducts.toList()
                .filter { product ->
                    if (!product.isAvailable) {
                        true
                    } else {
                        shoppingCart[product.getIdProduct()]?.let { item ->
                            item.quantityIncrementCount + 1 <= minOf(product.maxQuantityIncrementCount, product.stock)
                        } ?: true
                    }
                }
        return Pair(filteredList, filteredList.size == allShoppingListProducts.size)
    }

    private fun fetchUsualProducts(noCache: Boolean = false): Observable<List<CellProductModel>> {
        return storesManager
                .getStoreSafe()
                .subscribeOn(ItmSchedulers.io())
                .flatMap { store ->
                    userProfile.getAuthProfile()?.let {
                        usualProductsRepository.usualProducts(accountId = it.accountId, store = store, noCache = noCache)
                    } ?: kotlin.run {
                        Single.error<List<Product>>(NeedReLoggingException())
                    }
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

    private fun fetchListDetailsProducts(pageIndex: Int = 1): Observable<List<CellProductModel>> {
        return favouriteListsRepository.getFavouriteShoppingListDetails(listId.toString(), Query(pageIndex = pageIndex, pageSize = 100))
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .doOnSubscribe {
                    isLoading.set(true)
                }
                .doOnSuccess {
                    manageAddAllItemsSection(it, pageIndex)
                }
                .doFinally {
                    isLoading.set(false)
                }
                .toObservable()
                .switchMap { it.combineWithShoppingCart(shoppingCart = shoppingCart, resources = resources, locale = locale) }
    }

    private fun manageAddAllItemsSection(it: List<Product>, pageIndex: Int = 1) {
        if (pageIndex == 1) {
            allShoppingListProducts.clear()
            availableShoppingListProducts.clear()
        }
        allShoppingListProducts.addAll(it)
        availableShoppingListProducts.addAll(it.filter {
            it.isAvailable
        })
        totalItemsText.set(resources.getString(if (it.size > 1) R.string.favourite_shopping_list_details_total_products_number_plural else R.string.favourite_shopping_list_details_total_products_number, allShoppingListProducts.size))
    }

    fun observeProducts(noCache: Boolean = false, pageIndex: Int = 1) {
        productsDisposable.clear()
        productsDisposable += observeStore()
                .subscribeOn(ItmSchedulers.io())
                .flatMap { storeStatus ->
                    when {
                        storeStatus is StorePresent && storeStatus.store.eCommerceIsAvailable() ->
                            Observables.combineLatest(if (isFavouriteListDetails) fetchListDetailsProducts(pageIndex = pageIndex) else fetchUsualProducts(noCache), productCategoryRepository.observeUniverses())
                                    .map { (products, universes) ->
                                        products to universes
                                    }
                        storeStatus is StorePresent -> Observable.error(NotECommerceStoreException)
                        else -> Observable.error(StoreStatusException(storeStatus))

                    }
                }
                .observeOn(AndroidSchedulers.mainThread())
                .doFinally {
                    isLoading.set(false)
                }
                .subscribe({
                               updateContent(it, pageIndex)
                           }, { handleError(it, pageIndex) })

    }

    fun onRefresh() {
        if (userSession.isSignedIn()) {
            observeProducts(true)
        }
    }

    private fun observeStore() = storesManager.observeStoreStatus()

    private fun updateContent(pair: Pair<List<CellProductModel>, List<ProductCategory>>, pageIndex: Int = 1) {
        if (pageIndex > 1) {
            nbrProducts = pair.first.size
            productsViewModel.addAll(computeItemList(pair.first, pair.second))
            if (headerListViewModel.get()?.isEditMode?.get() == true) {
                headerListener.onEditClicked()
            }
            return
        }
        if (pair.first.isEmpty()) {
            displayEmptyState()
            headerListViewModel.set(null)
        } else {
            listDetailsVisibility.set(true)
            emptyStateViewModel.set(null)
            productsViewModel.clear()
            nbrProducts = pair.first.size

            headerListViewModel.set(UsualProductHeaderViewModel(nbrProducts, true, headerListener, isFavouriteListDetails, listName, checkedStateObserver))
            productsViewModel.addAll(computeItemList(pair.first, pair.second))
            listener?.sendScreenStatus(USER_CONNECTED_WITH_ECOMMERCE_LIST_NOT_EMPTY)
        }
        productsDisposable.clear()
    }

    private fun deleteProductsFromShoppingList(products: List<Product>) {
        compositeDisposable += favouriteListsRepository.updateProductsInList(listId = listId.toString(), productList = products, isAddCall = false)
                .doOnSubscribe { isLoading.set(true) }
                .doFinally { isLoading.set(false) }
                .observeOn(ItmSchedulers.mainThread())
                .subscribeOn(ItmSchedulers.io())
                .subscribe({
                               onRefresh()
                           }, {
                               listener?.onDeleteProductsError()
                           })
    }

    private fun removeUsualProductsByID(products: List<String>) {
        productsDisposable.clear()

        userProfile.getAuthProfile()?.let {
            productsDisposable += usualProductsRepository.deleteUsualProducts(accountId = it.accountId, products = products)
                    .subscribeOn(ItmSchedulers.io())
                    .observeOn(ItmSchedulers.mainThread())
                    .doOnSubscribe { isLoading.set(true) }
                    .doFinally {
                        visibilityPullToRefresh.set(true)
                        isLoading.set(false)
                    }
                    .subscribe({
                                   onRefresh()
                               }, {

                                   listener?.onDeleteProductsError()

                               })
        }
    }


    private fun updateCellItemQuantity(product: Product, newQuantity: Int) {
        val itemProductViewModel = productsViewModel.firstOrNull {
            (it is ProductItemViewHolder) && (it.cellModel.product.idProduit == product.idProduit)
        }
        if (itemProductViewModel is ProductItemViewHolder) {
            itemProductViewModel.isProductInCart.set(newQuantity > 0)
            itemProductViewModel.quantityLabel.set(quantityLabel(product, newQuantity, locale))

        }

    }

    private fun computeItemList(productCellModels: List<CellProductModel>, universes: List<ProductCategory>): MutableList<AutobindedViewModel> {

        productCellModels.partition { cell -> universes.any { it.id == cell.product.universeId } }.run {
            val productsGrouped = first.groupBy { it.product.universeId }
            val productsWithoutUniverses = second
            val resultList = mutableListOf<AutobindedViewModel>()
            if (!productLocalPreferences.userHasClosedUsualProductsTutorial && !isFavouriteListDetails) {
                resultList.add(TutorialViewModel(titleRes = R.string.usual_products_tutorial_title,
                                                 messageRes = R.string.usual_products_tutorial_contents,
                                                 onDismissListener = ::dismissTutorial))
            }
            universes.fold(resultList) { acc, universe ->
                //list all available products grouped by universe
                acc.apply {
                    productsGrouped[universe.id]?.let {
                        if (isFavouriteListDetails) {
                            add(FavouriteListProductHeaderViewModel(resources.getString(R.string.universe_products_list_header, universe.name, it.size), true, universe, onSeeUniverseClick = { productCategory ->
                                listDetailsListener?.onGoToUniverseClick(productCategory)
                            }))
                        } else {
                            add(ProductHeaderViewModel(resources.getString(R.string.universe_products_list_header, universe.name, it.size)))
                        }
                        addAll(it.toUsualProductViewModel())
                    }
                }
            }.apply {
                with(productsWithoutUniverses.size) {
                    if (this > 0) {
                        if (isFavouriteListDetails) {
                            add(FavouriteListProductHeaderViewModel(resources.getString(R.string.universe_products_list_header_other_categories, this)))
                        } else {
                            add(ProductHeaderViewModel(resources.getString(R.string.universe_products_list_header_other_categories, this)))
                        }
                        addAll(productsWithoutUniverses.toUsualProductViewModel())
                    }
                }
            }
            return resultList
        }
    }

    private fun List<CellProductModel>.toUsualProductViewModel(): List<ProductItemViewHolder> {
        return this.map {
            ProductItemViewHolder(cellModel = it,
                                  expandedViews = viewsExpanded,
                                  listener = listener,
                                  checkedStateListener = checkedStateListener,
                                  resources = resources)
        }
    }

    private fun handleError(error: Throwable, pageIndex: Int = 1) {
        if (pageIndex > 1) {
            return
        }
        productsViewModel.clear()
        isLoading.set(false)
        Timber.e(error)
        if (isFavouriteListDetails) {
            listDetailsVisibility.set(false)
        }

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
                                                                actions = listOf(ActionViewModel(actionRes = R.string.retry, onClick = { observeProducts() }))))
        }
    }

// fun updateShoppingCart(product: Product, newQuantity: Int) = shoppingCart.update(product, newQuantity)

    fun getShoppingCartItem(ean13: String): ShoppingCart.Item? = shoppingCart[ean13]

    private fun displayEmptyState() {
        productsViewModel.clear()
        if (isFavouriteListDetails) {
            listDetailsVisibility.set(false)
            emptyStateViewModel.set(EmptyStateViewModel(titleRes = R.string.favourite_shopping_empty_lists_title,
                                                        imageRes = R.drawable.ic_empty_list_details,
                                                        infoRes = R.string.favourite_shopping_empty_list_details,
                                                        actions = listOf(ActionViewModel(actionRes = R.string.favourite_shopping_empty_list_details_button_text,
                                                                                         onClick = { listDetailsListener?.onGoToShelvesClick() },
                                                                                         isPrimary = true))))
        } else {
            emptyStateViewModel.set(EmptyStateViewModel(titleRes = R.string.usual_products_empty_state_title,
                                                        imageRes = R.drawable.img_usual_products,
                                                        infoRes = R.string.usual_products_empty_state_msg,
                                                        actions = listOf(ActionViewModel(actionRes = R.string.usual_products_empty_state_action,
                                                                                         onClick = { listener?.onStartShoppingClick() },
                                                                                         isPrimary = true))))
            listener?.sendScreenStatus(USER_CONNECTED_WITH_ECOMMERCE_LIST_EMPTY)
        }
    }

    private fun displayNotSignedInState(sendTag: Boolean = true) {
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
        if (sendTag) {
            listener?.sendScreenStatus(USER_NOT_CONNECTED)
        }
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
        productsDisposable.clear()
    }

    fun onSearch() = listener?.onSearch()

//================================================
// Lifecycle
//================================================

    override fun onCleared() {
        productsDisposable.clear()
        compositeDisposable.clear()
        super.onCleared()
    }

    /* *********************************************
     * Stats
     * *********************************************/
    val stats: UsualProductsStats
        get() = UsualProductsStats(productsArePresent = productsViewModel.isNotEmpty())

}


class FavouriteProductsViewModelFactory(private val resources: AndroidResources,
                                        private val context: Context,
                                        private val userProfile: UserProfile,
                                        private val userSession: UserSession,
                                        private val shoppingCart: ShoppingCart,
                                        private val storesManager: UserStoresManager,
                                        private val productLocalPreferences: ProductLocalPreferences,
                                        private val productCategoryRepository: ProductCategoryRepository,
                                        private val usualProductsRepository: ProductSearchRepository,
                                        private val favouriteListsRepository: FavouriteListsRepository,
                                        private val tagContext: TagContext) {
    fun supply() = FavouriteProductsViewModel(context = context,
                                              resources = resources,
                                              userProfile = userProfile,
                                              userSession = userSession,
                                              shoppingCart = shoppingCart,
                                              productCategoryRepository = productCategoryRepository,
                                              usualProductsRepository = usualProductsRepository,
                                              productLocalPreferences = productLocalPreferences,
                                              storesManager = storesManager,
                                              favouriteListsRepository = favouriteListsRepository,
                                              tagContext = tagContext
    )
}

class UsualProductHeaderViewModel(nbrProducts: Int,
                                  showHeader: Boolean,
                                  var listener: FavouriteProductsHeaderListener,
                                  isFavouriteListDetails: Boolean,
                                  listName: String,
                                  val checkedStateObserver: ObservableBoolean,
                                  override val layout: Int = R.layout.usual_product_list_header,
                                  override val variable: Int = BR.model) : AutobindedViewModel, BaseObservable() {

    var labelNbrProducts: ObservableString = ObservableString(if (isFavouriteListDetails) listName else "$nbrProducts Produits")
    var isEditMode: ObservableBoolean = ObservableBoolean(false)
    var shouldShowHeader: ObservableBoolean = ObservableBoolean(showHeader)


    fun onEditClicked() {
        isEditMode.set(true)
        listener.onEditClicked()
    }

    fun onCancelEditClicked() {
        isEditMode.set(false)
        listener.onCancelEditClicked()
    }

    fun onRemoveClicked() {
        listener.onRemoveClicked()
    }

}


class AlternativeProductItemViewHolder(cellModel: CellProductModel,
                                       resources: AndroidResources,
                                       listener: BaseProductsListListener?,
                                       isUserConnected: Boolean = false,
                                       layout: Int = R.layout.alternative_product_item) : ProductItemViewHolder(cellModel, resources, listener, expandedViews = hashSetOf(), isUserConnected = isUserConnected, layout = layout) {

    fun isOriginValid(): Boolean {
        cellModel.product.productOrigin?.let {
            return it.isNotBlank() && !it.equals("-", false)
        }
        return false
    }
}

open class ProductItemViewHolder(val cellModel: CellProductModel,
                                 val resources: AndroidResources,
                                 val listener: BaseProductsListListener?,
                                 val expandedViews: MutableSet<String> = mutableSetOf(),
                                 val isEditable: Boolean = false,
                                 val readOnly: Boolean = false,
                                 private val isUserConnected: Boolean = false,
                                 val checkedStateListener: FavoriteCheckListener? = null,
                                 val isMatchParent: Boolean = false,
                                 override val layout: Int = R.layout.product_list_item,
                                 override val variable: Int = BR.model,
                                 val stoFormat: StoFormat? = null,
                                 val mentionProspectusVisibility: Boolean = false,
                                 val addToCartVisibility: ObservableBoolean = ObservableBoolean(true),
                                 val priceVisibility: ObservableBoolean = ObservableBoolean(false),
                                 val grayImage: Boolean = false) : AutobindedViewModel, BaseObservable() {

    //================================================
    // Exposed data
    //================================================
    var isAvailable = cellModel.product.productInfoUnavailableType == null
    val productInfoUnavailableType = cellModel.product.productInfoUnavailableType
    var isProductInCart = ObservableBoolean(cellModel.quantity != 0)
    var quantityLabel: ObservableString = ObservableString(cellModel.quantityLabel)
    val regulationPictoUrl = cellModel.product.pictograms.firstOrNull { it.idCategory == Product.Pictogram.CategoryType.QUALITY.id }?.imageUrl
            ?: ""
    val regulationPictoVisibility = cellModel.product.pictograms.firstOrNull { it.idCategory == Product.Pictogram.CategoryType.QUALITY.id } != null
    val description: CharSequence = cellModel.description
    val brand: String = cellModel.product.brand ?: ""
    val label: String = cellModel.product.label ?: ""
    val price: CharSequence = cellModel.price
    val priceOrigin: CharSequence? = cellModel.priceOrigin
    val pricePerUnit: CharSequence? = cellModel.pricePerUnit
    val benefit: UiBenefit? = cellModel.benefit
    val hasBenefit: Boolean = cellModel.product.hasBenefit
    var isBenefitDescriptionVisible = ObservableBoolean(!cellModel.benefitDescription.isNullOrBlank() && expandedViews.contains(cellModel.product.idProduit))
    val imageUrl: String? = cellModel.product.imageUrl
    val volume: String? = cellModel.product.toVolumeLabel()
    val hasVolume: Boolean? = !cellModel.product.toVolumeLabel().isNullOrEmpty()
    val conditioning: CharSequence = cellModel.product.conditioning ?: ""
    val urlPicto1 = if (cellModel.pictogramsToQuickView.size > 0) cellModel.pictogramsToQuickView[0].imageUrl else ""
    val urlPicto2 = if (cellModel.pictogramsToQuickView.size > 1) cellModel.pictogramsToQuickView[1].imageUrl else ""
    val urlPicto3 = if (cellModel.pictogramsToQuickView.size > 2) cellModel.pictogramsToQuickView[2].imageUrl else ""
    val textColorLight = R.color.text_light
    val textColorBlack = R.color.text_black
    val deliveryVisibility = cellModel.marketPlaceDelivery != null
    val origin = cellModel.productOrigin
    val flashSaleViewModel = FlashSaleViewModel(isInCell = true)
    private var countDownTimerFlashSale: CountDownTimer? = null
    val scoreInnitFormatted: String = cellModel.product.getScoreInnit()?.formattedScore() ?: ""
    val productScoreInnit = cellModel.product.getScoreInnit()
    val isCategoryVisible = cellModel.product.category?.isNotBlank() ?: false
    val isSimilarProductsAvailable = !readOnly && !isAvailable && FeatureFlippingConfig.isPocEmerchEnabled() // TODO: is there a flag in product ?
    val isSimilarProductsLabelVisible = FeatureFlippingConfig.isSimilarProductsButtonLabelEnabled()
    val readOnlyQuantityVisible = readOnly && isAvailable


    init {
        countDownTimerFlashSale = cellModel.product.benefits.firstOrNull()?.let {
            it.getCountDownTimerFlashSale(flashSaleViewModel, onFinished = {
                countDownTimerFlashSale?.cancel()
                flashSaleViewModel.isFlashSale.set(false)
            },
                                          product = cellModel.product,
                                          resources = resources)
        }


    }

    fun getProductCategory(context: Context): String {
        return cellModel.product.category?.toCategoryFormat(context) ?: ""
    }

    var isAddToListVisible = listener != null


    var isEnabled = ObservableBoolean(false)

    var isEditMode = ObservableBoolean(isEditable)

    fun onAddToShoppingListCLick() {
        if (listener is ProductRegularListener) {
            listener.onAddToFavouriteListClick(cellModel.product)
        }
    }

    var isAddToShoppingListVisible = ObservableBoolean(!cellModel.product.isMarketPlace && isUserConnected)

    fun updateShoppingListAvailability(ecommerce: Boolean) {
        isAddToShoppingListVisible.set(ecommerce && !cellModel.product.isMarketPlace && isUserConnected)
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

    val hasImportantPicto = cellModel.importantPictoViewModel != null

    fun onShoppingCartQuantityClick(view: View? = null) {
        if (listener is ProductRegularListener) {
            listener.onShoppingCartQuantityClick(cellModel, stoFormat)
        }
    }

    fun onShoppingCartClick(view: View? = null) {
        if (listener is ProductRegularListener) {
            listener.onShoppingCartClick(cellModel, stoFormat)
        }
    }

    fun onRecommendationClick() {
        if (listener is ProductRegularListener) {
            listener.onRecommendationClick(product = cellModel.product)
        }
    }

    fun onProductClicked(view: View) {
        listener?.onShowDetails(cellModel.product, view as ProductCellLayout, stoFormat)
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


