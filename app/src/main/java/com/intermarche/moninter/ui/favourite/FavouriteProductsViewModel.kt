package com.intermarche.moninter.ui.favourite

import android.content.Context
import androidx.databinding.BaseObservable
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import androidx.recyclerview.widget.DividerItemDecoration
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.analytics.data.favourites.UsualProductsStats
import com.intermarche.moninter.core.quantityLabel
import com.intermarche.moninter.di.BackgroundDispatcher
import com.intermarche.moninter.domain.NeedReLoggingException
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.favourite.FavouriteListsRepository
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.ProductLocalPreferences
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.product.getIdProduct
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
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel.FavouriteProductsHeaderListener
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel
import com.intermarche.moninter.ui.shared.logic.observeEcommerceAvailable
import com.intermarche.moninter.ui.shared.logic.observeSearchTextAvailability
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ProductHeaderViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel.ScreenStatus
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel.ScreenStatus.USER_CONNECTED_WITHOUT_ECOMMERCE
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel.ScreenStatus.USER_CONNECTED_WITH_ECOMMERCE_LIST_EMPTY
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel.ScreenStatus.USER_CONNECTED_WITH_ECOMMERCE_LIST_NOT_EMPTY
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel.ScreenStatus.USER_NOT_CONNECTED
import com.intermarche.moninter.ui.shared.viewmodel.TutorialViewModel
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.combineWithShoppingCart
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.countNumberOfPages
import com.intermarche.moninter.utils.countryLocale
import com.intermarche.moninter.utils.deleteIf
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.Observables
import io.reactivex.rxkotlin.plusAssign
import java.util.Locale
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber

@Suppress("TooManyFunctions", "LongParameterList", "LargeClass")
class FavouriteProductsViewModel(
    context: Context,
    private val userSession: UserSession,
    private val resources: AndroidResources,
    private val userProfile: UserProfile,
    private val productLocalPreferences: ProductLocalPreferences,
    val shoppingCart: ShoppingCart,
    private val storesManager: UserStoresManager,
    private val quantityUpdateUseCase: QuantityUpdateUseCase,
    private val usualProductsRepository: ProductSearchRepository,
    private val productCategoryRepository: ProductCategoryRepository,
    private val locale: Locale = countryLocale,
    private val favouriteListsRepository: FavouriteListsRepository,
    tagContext: TagContext,
    private val tagManager: TagManager,
    @BackgroundDispatcher
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) : QuantityUpdateViewModel(quantityUpdateUseCase, tagContext), DefaultLifecycleObserver {

    // ================================================
    // Listener
    // ================================================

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
        fun onShoppingCartClick(model: CellProductModel, auctionId: String?)
        fun onShoppingCartQuantityClick(model: CellProductModel, auctionId: String?)
        fun onAddToFavouriteListClick(product: Product)
        fun onRecommendationClick(product: Product)
    }

    interface BaseProductsListListener {
        fun onShowDetails(
            productItemViewModel: ProductItemViewModel
        )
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
        val currentPageIndex =
            countNumberOfPages(productsViewModel.filterIsInstance<ProductItemViewModel>().size, 100)
        if (currentPageIndex < maximumPagesToShow) {
            observeProducts(false, currentPageIndex + 1)
        }
    }

    // ================================================
    // Exposed data
    // ================================================

    val productsViewModel = ObservableArrayList<AutobindedViewModel>()
    val emptyStateViewModel = ObservableField<EmptyStateViewModel>()
    val headerListViewModel = ObservableField<UsualProductHeaderViewModel>()
    val itemDecoration =
        listOf(
            DividerItemDecoration
            (context, DividerItemDecoration.VERTICAL)
        )
    val isLoading = ObservableBoolean(false)
    val isSearchAvailable = ObservableBoolean(true)
    var visibilityPullToRefresh = ObservableBoolean(true)
    var listener: FavouriteProductsListener? = null

    private val _onSelectionChanged: MutableSharedFlow<Unit> =
        MutableSharedFlow(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    private val compositeDisposable = CompositeDisposable()

    private val productsDisposable = CompositeDisposable()

    var nbrProducts = 0

    // Product List Details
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

    var universes: List<ProductCategory> = emptyList()
    fun onAddAllItemsClick() {
        listDetailsListener?.onAddAllItems()
    }

    var headerListener = object : FavouriteProductsHeaderListener {
        override fun onEditClicked() {
            visibilityPullToRefresh.set(false)
            productsViewModel.filterIsInstance(ProductItemViewModel::class.java).forEach {
                it.selectionEnable.set(true)
            }
        }

        override fun onCancelEditClicked() {
            productsViewModel.filterIsInstance(ProductItemViewModel::class.java).forEach {
                it.selectionEnable.set(false)
                it.selected.set(false)
            }
            visibilityPullToRefresh.set(true)
        }

        override fun onRemoveClicked() {
            val productsToDelete =
                productsViewModel.filterIsInstance(ProductItemViewModel::class.java)
                    .filter { it.selected.get() }
                    .map {
                        it.cellModel.product
                    }

            if (isFavouriteListDetails) {
                deleteProductsFromShoppingList(productsToDelete)
            } else removeUsualProductsByID(productsToDelete.map { it.idProduit })
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun onCreate(owner: LifecycleOwner) {
        super.onCreate(owner)
        initContent()
        viewModelScope.launch(Dispatchers.IO) {
            _onSelectionChanged.mapLatest {
                productsViewModel.filterIsInstance(ProductItemViewModel::class.java)
                    .any {
                        it.selected.get()
                    }
            }.collectLatest {
                withContext(Dispatchers.Main) {
                    headerListViewModel.get()?.checkedStateObserver?.set(it)
                }
            }
        }
    }

    fun initContent() {
        observeSearchAvailability()
        observeEcommAvailable()
        observeShoppingCart()
        if (userSession.isSignedIn()) {
            observeProducts()
        }
        if (isFavouriteListDetails) {
            maximumPagesToShow =
                countNumberOfPages(numberOfObjects = listMaximumSize, pageMaximumSize = 100)
        }
    }

    override fun onResume(owner: LifecycleOwner) {
        super.onResume(owner)
        checkUserSession()
    }

    fun checkUserSession() {
        viewModelScope.launch {
            val isUserSignedIn = withContext(backgroundDispatcher) {
                userSession.isSignedIn()
            }

            visibilityPullToRefresh.set(userSession.isSignedIn())
            if (!isUserSignedIn) {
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
    }

    private fun observeSearchAvailability() {
        compositeDisposable += observeSearchTextAvailability(storesManager)
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe(
                { isSearchAvailable.set(it) },
                { error -> Timber.w(error) }
            )
    }

    private fun observeEcommAvailable() {
        compositeDisposable += observeEcommerceAvailable(storesManager)
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe(
                { eCommerce ->
                    productsViewModel.filterIsInstance(ProductItemViewModel::class.java).forEach {
                        it.updateShoppingListAvailability(eCommerce)
                    }
                },
                { error -> Timber.w(error) }
            )
    }

    private fun observeShoppingCart() {
        compositeDisposable += shoppingCart.observeItems(ITM)
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({
                it.forEach { shoppingCartItem ->
                    val itemViewModel = productsViewModel.firstOrNull {
                        it is ProductItemViewModel &&
                            shoppingCartItem.product.idProduit == it.cellModel.product.idProduit
                    }
                    if (itemViewModel is ProductItemViewModel) {
                        updateCellItemQuantity(
                            itemViewModel.cellModel.product,
                            shoppingCartItem.quantityIncrementCount
                        )
                    }
                }
                productsViewModel.filterIsInstance<ProductItemViewModel>()
                    .forEach { usualProductViewModel ->
                        val containsInShoppingCart = shoppingCart.any {
                            (
                                it.product.idProduit ==
                                    usualProductViewModel.cellModel.product.idProduit
                                )
                        }
                        if (!containsInShoppingCart) {
                            usualProductViewModel.quantityInCart.set(0)
                            usualProductViewModel.isProductInCart.set(
                                false
                            )
                        }
                    }
            }, {
                Timber.e(it.toString())
                CrashlyticsExceptionReporter.reportNotFatalException(
                    it,
                    "${FavouriteProductsViewModel::class.java.simpleName} shoppingCart.observeItems"
                )
            })
    }

    fun filterAddAllProducts(): Pair<List<Product>, Boolean> {
        val filteredList = allShoppingListProducts.toList()
            .filter { product ->
                if (!product.isAvailable) {
                    true
                } else {
                    shoppingCart[product.getIdProduct()]?.let { item ->
                        item.quantityIncrementCount + 1 <= minOf(
                            product.maxQuantityIncrementCount,
                            product.stock
                        )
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
                    usualProductsRepository.usualProducts(
                        accountId = it.accountId,
                        store = store,
                        noCache = noCache
                    )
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
            .switchMap {
                it.combineWithShoppingCart(
                    shoppingCart = shoppingCart,
                    resources = resources,
                    locale = locale
                )
            }
    }

    private fun fetchListDetailsProducts(pageIndex: Int = 1): Observable<List<CellProductModel>> {
        return favouriteListsRepository.getFavouriteShoppingListDetails(
            listId.toString(),
            Query(pageIndex = pageIndex, pageSize = 100)
        )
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
            .switchMap {
                it.combineWithShoppingCart(
                    shoppingCart = shoppingCart,
                    resources = resources,
                    locale = locale
                )
            }
    }

    private fun manageAddAllItemsSection(it: List<Product>, pageIndex: Int = 1) {
        if (pageIndex == 1) {
            allShoppingListProducts.clear()
            availableShoppingListProducts.clear()
        }
        allShoppingListProducts.addAll(it)
        availableShoppingListProducts.addAll(
            it.filter {
                it.isAvailable
            }
        )
        totalItemsText.set(
            resources.getString(
                if (it.size > 1) {
                    R.string.favourite_shopping_list_details_total_products_number_plural
                } else R.string.favourite_shopping_list_details_total_products_number,
                allShoppingListProducts.size
            )
        )
    }

    fun observeProducts(noCache: Boolean = false, pageIndex: Int = 1) {
        productsDisposable.clear()
        productsDisposable += observeStore()
            .subscribeOn(ItmSchedulers.io())
            .flatMap { storeStatus ->
                when {
                    storeStatus is StorePresent && storeStatus.store.eCommerceIsAvailable() ->
                        Observables.combineLatest(
                            if (isFavouriteListDetails) fetchListDetailsProducts(
                                pageIndex = pageIndex
                            ) else fetchUsualProducts(noCache),
                            productCategoryRepository.observeUniverses()
                        )
                            .map { (products, universes) ->
                                this.universes = universes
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

    private fun updateContent(
        pair: Pair<List<CellProductModel>, List<ProductCategory>>,
        pageIndex: Int = 1
    ) {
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

            headerListViewModel.set(
                UsualProductHeaderViewModel(
                    nbrProducts,
                    true,
                    headerListener,
                    isFavouriteListDetails,
                    listName
                )
            )
            productsViewModel.addAll(computeItemList(pair.first, pair.second))
            listener?.sendScreenStatus(USER_CONNECTED_WITH_ECOMMERCE_LIST_NOT_EMPTY)
        }
        productsDisposable.clear()
    }

    private fun deleteProductsFromShoppingList(products: List<Product>) {
        compositeDisposable += favouriteListsRepository.updateProductsInList(
            listId = listId.toString(),
            productList = products,
            isAddCall = false
        )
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

        productsDisposable += Single.fromCallable {
            userProfile.getAuthProfile()
        }.flatMapCompletable {
            usualProductsRepository.deleteUsualProducts(
                accountId = it.accountId,
                products = products
            )
        }.subscribeOn(ItmSchedulers.io())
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

    private fun updateCellItemQuantity(product: Product, newQuantity: Int) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val itemProductViewModel = productsViewModel.firstOrNull {
                    (it is ProductItemViewModel) &&
                        (it.cellModel.product.idProduit == product.idProduit)
                }
                if (itemProductViewModel is ProductItemViewModel) {
                    itemProductViewModel.quantityInCart.set(newQuantity)
                    itemProductViewModel.isProductInCart.set(newQuantity > 0)
                    itemProductViewModel.quantityLabel.set(
                        quantityLabel(product, newQuantity, locale)
                    )
                }
            }
        }
    }

    private fun computeItemList(
        productCellModels: List<CellProductModel>,
        universes: List<ProductCategory>
    ): MutableList<AutobindedViewModel> {
        productCellModels.partition { cell -> universes.any { it.id == cell.product.universeId } }
            .run {
                val productsGrouped = first.groupBy { it.product.universeId }
                val productsWithoutUniverses = second
                val resultList = mutableListOf<AutobindedViewModel>()
                if (!productLocalPreferences.userHasClosedUsualProductsTutorial &&
                    !isFavouriteListDetails
                ) {
                    resultList.add(
                        TutorialViewModel(
                            titleRes = R.string.usual_products_tutorial_title,
                            messageRes = R.string.usual_products_tutorial_contents,
                            onDismissListener = ::dismissTutorial
                        )
                    )
                }
                universes.fold(resultList) { acc, universe ->
                    // list all available products grouped by universe
                    acc.apply {
                        productsGrouped[universe.id]?.let {
                            if (isFavouriteListDetails) {
                                add(
                                    FavouriteListProductHeaderViewModel(
                                        resources.getString(
                                            R.string.universe_products_list_header,
                                            universe.name,
                                            it.size
                                        ),
                                        true,
                                        universe,
                                        onSeeUniverseClick = { productCategory ->
                                            listDetailsListener?.onGoToUniverseClick(
                                                productCategory
                                            )
                                        }
                                    )
                                )
                            } else {
                                add(
                                    ProductHeaderViewModel(
                                        resources.getString(
                                            R.string.universe_products_list_header,
                                            universe.name,
                                            it.size
                                        )
                                    )
                                )
                            }
                            addAll(it.toUsualProductViewModel())
                        }
                    }
                }.apply {
                    with(productsWithoutUniverses.size) {
                        if (this > 0) {
                            if (isFavouriteListDetails) {
                                add(
                                    FavouriteListProductHeaderViewModel(
                                        resources.getString(
                                            R.string.universe_products_list_header_other_categories,
                                            this
                                        )
                                    )
                                )
                            } else {
                                add(
                                    ProductHeaderViewModel(
                                        resources.getString(
                                            R.string.universe_products_list_header_other_categories,
                                            this
                                        )
                                    )
                                )
                            }
                            addAll(productsWithoutUniverses.toUsualProductViewModel())
                        }
                    }
                }
                return resultList
            }
    }

    private fun List<CellProductModel>.toUsualProductViewModel(): List<ProductItemViewModel> {
        return this.map {
            ProductItemViewModel(
                cellModel = it,
                resources = resources,
                listener = listener,
                isUserConnected = userSession.isSignedIn(),
                onSelectionChanged = _onSelectionChanged
            )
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
            else -> emptyStateViewModel.set(
                EmptyStateViewModel(
                    titleRes = error.toCommonErrorStringRes(),
                    actions = listOf(
                        ActionViewModel(
                            actionRes = R.string.retry,
                            onClick = { observeProducts() }
                        )
                    )
                )
            )
        }
    }

// fun updateShoppingCart(product: Product, newQuantity: Int) = shoppingCart.update(product, newQuantity)

    private fun displayEmptyState() {
        productsViewModel.clear()
        if (isFavouriteListDetails) {
            listDetailsVisibility.set(false)
            emptyStateViewModel.set(
                EmptyStateViewModel(
                    titleRes = R.string.favourite_shopping_empty_lists_title,
                    imageRes = R.drawable.ic_empty_list_details,
                    infoRes = R.string.favourite_shopping_empty_list_details,
                    actions = listOf(
                        ActionViewModel(
                            actionRes = R.string.favourite_shopping_empty_list_details_button_text,
                            onClick = { listDetailsListener?.onGoToShelvesClick() },
                            isPrimary = true
                        )
                    )
                )
            )
        } else {
            emptyStateViewModel.set(
                EmptyStateViewModel(
                    titleRes = R.string.usual_products_empty_state_title,
                    imageRes = R.drawable.img_usual_products,
                    infoRes = R.string.usual_products_empty_state_msg,
                    actions = listOf(
                        ActionViewModel(
                            actionRes = R.string.usual_products_empty_state_action,
                            onClick = { listener?.onStartShoppingClick() },
                            isPrimary = true
                        )
                    )
                )
            )
            listener?.sendScreenStatus(USER_CONNECTED_WITH_ECOMMERCE_LIST_EMPTY)
        }
    }

    private fun displayNotSignedInState(sendTag: Boolean = true) {
        productsViewModel.clear()
        emptyStateViewModel.set(
            EmptyStateViewModel(
                titleRes = R.string.usual_products_not_signed_state_title,
                imageRes = R.drawable.img_usual_products,
                infoRes = R.string.usual_products_not_signed_state_msg,
                actions = listOf(
                    ActionViewModel(
                        actionRes = R.string.usual_products_not_signed_state_sign_in,
                        onClick = { listener?.onSignInClick() },
                        isPrimary = true
                    ),
                    ActionViewModel(
                        actionRes = R.string.usual_products_not_signed_state_sign_up,
                        onClick = { listener?.onSignUpClick() },
                        isPrimary = false,
                        actionDescriptionRes = R.string.usual_products_not_signed_state_sign_up_desc
                    )
                )
            )
        )
        if (sendTag) {
            listener?.sendScreenStatus(USER_NOT_CONNECTED)
        }
    }

    fun addAllProductsToCart(products: List<Product>) {
        ProcessLifecycleOwner.get().lifecycleScope.launch(backgroundDispatcher) {
            quantityUpdateUseCase.addAllToCart(products.map { it to 1 })
            products.forEach {
                val itemQuantity = quantityUpdateUseCase.getShoppingCartItemQuantity(it) ?: 0
                tagManager.tagAddToCart(
                    it,
                    itemQuantity + 1,
                    itemQuantity,
                    from = TagManager.ADD_TO_CART_FROM.SHOPPING_LIST_ALL
                )
            }
        }
    }

    private fun displayNoECommerceState() {
        productsViewModel.clear()
        emptyStateViewModel.set(
            EmptyStateViewModel(
                titleRes = R.string.not_an_ecommerce_store,
                imageRes = R.drawable.img_usual_products,
                infoRes = R.string.not_an_ecommerce_explain,
                actions = listOf(
                    ActionViewModel(
                        actionRes = R.string.home_change_store,
                        onClick = { listener?.onSelectStoreClick() },
                        isPrimary = true
                    )
                )
            )
        )
        listener?.sendScreenStatus(USER_CONNECTED_WITHOUT_ECOMMERCE)
    }

    private fun dismissTutorial() {
        productLocalPreferences.userHasClosedUsualProductsTutorial = true
        productsViewModel.deleteIf { it is TutorialViewModel }
    }

    override fun onPause(owner: LifecycleOwner) {
        super.onPause(owner)
        clearUsualProductsObserver()
    }

    fun clearUsualProductsObserver() {
        productsDisposable.clear()
    }

    fun onSearch() = listener?.onSearch()

// ================================================
// Lifecycle
// ================================================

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

@Suppress("LongParameterList")
class FavouriteProductsViewModelFactory(
    private val resources: AndroidResources,
    private val context: Context,
    private val userProfile: UserProfile,
    private val userSession: UserSession,
    private val shoppingCart: ShoppingCart,
    private val storesManager: UserStoresManager,
    private val quantityUpdateUseCase: QuantityUpdateUseCase,
    private val productLocalPreferences: ProductLocalPreferences,
    private val productCategoryRepository: ProductCategoryRepository,
    private val usualProductsRepository: ProductSearchRepository,
    private val favouriteListsRepository: FavouriteListsRepository,
    private val tagContext: TagContext,
    private val tagManager: TagManager
) {
    fun supply() = FavouriteProductsViewModel(
        context = context,
        resources = resources,
        userProfile = userProfile,
        userSession = userSession,
        shoppingCart = shoppingCart,
        productCategoryRepository = productCategoryRepository,
        usualProductsRepository = usualProductsRepository,
        productLocalPreferences = productLocalPreferences,
        storesManager = storesManager,
        quantityUpdateUseCase = quantityUpdateUseCase,
        favouriteListsRepository = favouriteListsRepository,
        tagContext = tagContext,
        tagManager = tagManager
    )
}

class UsualProductHeaderViewModel(
    nbrProducts: Int,
    showHeader: Boolean,
    var listener: FavouriteProductsHeaderListener,
    isFavouriteListDetails: Boolean,
    listName: String,
    override val layout: Int = R.layout.usual_product_list_header,
    override val variable: Int = BR.model
) : AutobindedViewModel, BaseObservable() {

    val checkedStateObserver = ObservableBoolean(false)
    var labelNbrProducts: ObservableString =
        ObservableString(if (isFavouriteListDetails) listName else "$nbrProducts Produits")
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
