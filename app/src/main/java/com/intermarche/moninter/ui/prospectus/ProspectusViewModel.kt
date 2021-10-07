package com.intermarche.moninter.ui.prospectus

import android.content.Context
import androidx.compose.ui.semantics.SemanticsProperties.Selected
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.OnLifecycleEvent
import androidx.recyclerview.widget.GridLayoutManager
import com.google.gson.Gson
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.core.getQuantityLabel
import com.intermarche.moninter.core.product.ProductListResult
import com.intermarche.moninter.core.product.ProspectusProductListResult
import com.intermarche.moninter.core.product.Sort
import com.intermarche.moninter.core.product.toResult
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.CartType.ALL
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.details.GetProductDetailsInteractor
import com.intermarche.moninter.domain.product.details.ProductDetails
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.remoteParams.RemoteParamsUseCase
import com.intermarche.moninter.domain.store.prospectus.*
import com.intermarche.moninter.domain.store.prospectus.Prospectus.ProspectusPage
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.account.signup.StoreNotSelectedException
import com.intermarche.moninter.ui.prospectus.ProspectusViewModel.Mode.GRID
import com.intermarche.moninter.ui.prospectus.ProspectusViewModel.Mode.LIST
import com.intermarche.moninter.ui.prospectus.ProspectusViewModel.Mode.SINGLE
import com.intermarche.moninter.ui.shared.dialog.QuantityUpdateViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.shared.views.product.filter.BaseParentFiltersViewModel
import com.intermarche.moninter.ui.shared.views.product.filter.Mode
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.Optional
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.disposables.Disposable
import io.reactivex.rxkotlin.plusAssign
import io.reactivex.subjects.BehaviorSubject
import timber.log.Timber


class ProspectusViewModel(val title: String,
                          val id: Int,
                          private val prospectusProviderUseCase: ProspectusProviderUseCase,
                          private val userStoresManager: UserStoresManager,
                          val getProductDetailsInteractor: GetProductDetailsInteractor,
                          val productsViewModel: ProspectusProductListViewModel,
                          shoppingCart: ShoppingCart,
                          userSession: UserSession,
                          tagContext: TagContext,
                          override val remoteParamsUseCase: RemoteParamsUseCase) : BaseParentFiltersViewModel<ProspectusProductListResult>(shoppingCart, userSession, tagContext, remoteParamsUseCase, modeFilter = com.intermarche.moninter.ui.shared.views.product.filter.Mode.PROSPECTUS), LifecycleObserver {

    /* *********************************************
     * Exposed pagination
     * *********************************************/

    /**
     * Proxy value for [firstPageShown] in single page viewer
     */
    var uniquePageShown: Int
        set(value) {
            if (firstPageShown == value && lastPageShown == value) return
            lastPageShown = value
            firstPageShown = value
        }
        get() = firstPageShown

    /**
     * First page currently visible on screen
     */
    var firstPageShown: Int = 0
        set(value) {
            field = value
            updatePagePositionDisplay()
        }

    /**
     * Last page visible on screen
     */
    var lastPageShown: Int = 0
        set(value) {
            field = value
            updatePagePositionDisplay()
        }

    private val _onProspectus: MutableLiveData<Prospectus> = MutableLiveData()
    val onProspectus: LiveData<Prospectus> = _onProspectus
    var prospectusProducts: List<ProspectusProduct> = emptyList()
    private val _onCartChanged: MutableLiveData<String> = MutableLiveData()
    private val _onProspectusProductsListUpdate: MutableLiveData<FlutterProspectusProductUpdateData> = MutableLiveData()
    val prospectusProductsListUpdate: LiveData<FlutterProspectusProductUpdateData> = _onProspectusProductsListUpdate
    val onCartChanged: LiveData<String> = _onCartChanged
    /* *********************************************
     * Listener
     * *********************************************/

    /**
     * Activity/Fragment listener
     */
    interface Listener {
        fun onSinglePageChosen()
        fun onGridPageChosen()
        fun onSortedListChosen()
        fun onShowBrandFilters()
        fun onShowUniverseFilters()
        fun onFiltersBack(): Boolean
        fun onFiltersApply(brands: Set<String>, universes: Set<ProspectusUniverse>)
    }

    var listener: Listener? = null

    //================================================
    // LifeCycle
    //================================================
    private val disposables = CompositeDisposable()
    private var prospectusRequest: Disposable? = null

    init {
        productsViewModel.filtersViewModel.listener = object : ProspectusProductFiltersViewModel.Listener {
            override fun onShowBrandFilters() {
                listener?.onShowBrandFilters()
            }

            override fun onShowUniverseFilters() {
                listener?.onShowUniverseFilters()
            }
        }

    }

    @OnLifecycleEvent(Lifecycle.Event.ON_CREATE)
    fun refreshData() {
        isLoading.set(true)
        disposables += shoppingCart.observeItems(ALL)
                .map {
                    it.filter { it.product.itemId != null && it.quantityIncrementCount > 0 }.map { FlutterCartItem(itemId = it.product.itemId!!, quantityLabel = it.getQuantityLabel(), quantity = it.quantityIncrementCount, lastQuantity = it.quantityIncrementCount) }
                }
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                    _onCartChanged.value = Gson().toJson(it)
                }, {

                })
        prospectusRequest = userStoresManager.observeStoreStatus()
                .flatMapSingle { storeStatus ->
                    when (storeStatus) {
                        is StorePresent -> prospectusProviderUseCase.getProspectus(storeStatus.store.id, id)
                                .flatMap { prospectus ->
                                    prospectusProviderUseCase.getProspectusProductsAndFilters(storeStatus.store.id, id)
                                            .map { prospectusProducts ->
                                                prospectus.prospectusProducts = prospectusProducts
                                                prospectus.copy(hasFilter = FeatureFlippingConfig.isFilterUiV2Enabled() && (prospectusProducts.filters.brands.isNotEmpty() || prospectusProducts.filters.universes.isNotEmpty()) )
                                            }.onErrorReturn {
                                                Timber.e("${it}")
                                                prospectus.prospectusProducts = null
                                                prospectus.copy(hasFilter = false)
                                            }
                                }
                        else -> throw StoreNotSelectedException()
                    }
                }
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                    it.prospectusProducts?.toResult()?.let {
                        allFilters = it.availableFilters
                        productListSubject.onNext(State.Success(it))
                    }
                    showProspectus(it)
                }, {
                    productListSubject.onNext(State.Error(it))
                    onError(it)
                })
    }

    fun getProspectus(brands: Set<String>, universes: Set<Int>) {

    }

    @OnLifecycleEvent(Lifecycle.Event.ON_DESTROY)
    fun onDestroy() {
        disposables.clear()
        productsViewModel.tearDown()
    }

    fun getProductByItemId(itemId: String): Product? {
        return prospectusProducts.firstOrNull { it.itemId == itemId }?.toProduct()
    }

    fun getProductById(id: Long): Product? {
        return prospectusProducts.firstOrNull { it.id == id }?.toProduct()
    }

    fun getProductByEan(ean: String): Product? {
        return prospectusProducts.firstOrNull { it.ean13 == ean }?.toProduct()
    }

    fun getProductByZoomId(zoomId: Int): ProductDetails? {
        val zoom = onProspectus.value?.pages?.flatMap { it.zooms }?.firstOrNull { it.id == zoomId }
        val ean = zoom?.productEAN
        var productDetails: ProductDetails? = null
        if (ean != null && ean.isNotBlank()) {
            productDetails = prospectusProducts.firstOrNull { it.ean13 == ean }?.toProductDetails()
        }
        if (productDetails == null) {
            productDetails = zoom?.toProductDetails()
        }

        return productDetails
    }


    fun isUserSignIn(): Boolean {
        return userSession.isSignedIn()
    }

    /* *********************************************
     * Internal
     * *********************************************/

    /**
     * Count number of prospectus
     */
    private var count = 0
        set(value) {
            field = value
            updatePagePositionDisplay()
        }

    private fun showProspectus(prospectus: Prospectus) {
        Timber.d("FLUTTER showProspectus")
        prospectusProducts = prospectus.prospectusProducts?.products ?: emptyList()
        _onProspectus.value = prospectus
        productsViewModel.manageProductsList(prospectus.prospectusProducts)

        isLoading.set(false)
        emptyState.set(null)

        prospectusPages.clear()
        prospectusPages.addAll(prospectus.pages.map { it.pageImageUrl })

        prospectusThumbnails.clear()
        prospectusThumbnails.addAll(prospectus.pages.map { ProspectusThumbnailViewModel(it, onItemClick = ::showSingleProspectusPage) })

        count = prospectus.pages.count()

        when (mode.get()) {
            Mode.SINGLE -> listener?.onSinglePageChosen()
            Mode.GRID -> listener?.onGridPageChosen()
            Mode.LIST -> listener?.onSortedListChosen()
        }
    }

    private fun showSingleProspectusPage(prospectusPage: ProspectusPage) {
        onSinglePageChosen(prospectusPage.position)
    }

    private fun onError(throwable: Throwable) {
        isLoading.set(false)
        emptyState.set(EmptyStateViewModel(titleRes = throwable.toCommonErrorStringRes(false),
                actions = listOf(ActionViewModel(actionRes = R.string.retry, onClick = ::refreshData, isPrimary = false))))
    }

    //================================================
    // Commons
    //================================================
    val emptyState = ObservableField<EmptyStateViewModel>()
    val isLoading = ObservableBoolean(false)
    val pagePositionDisplay = ObservableField("1/$count")

    private fun updatePagePositionDisplay() {
        if (firstPageShown != lastPageShown) pagePositionDisplay.set("${firstPageShown + 1}-${lastPageShown + 1}/$count")
        else pagePositionDisplay.set("${firstPageShown + 1}/$count")
    }

    //================================================
    // Viewer mode
    //================================================
    val mode = ObservableField<Mode>(SINGLE)

    enum class Mode {
        SINGLE, GRID, LIST
    }

    @JvmOverloads
    fun onSinglePageChosen(position: Int = firstPageShown) {
        firstPageShown = position
        listener?.onSinglePageChosen()
        mode.set(SINGLE)
    }

    @JvmOverloads
    fun onGridPageChosen(position: Int = firstPageShown) {
        firstPageShown = position
        listener?.onGridPageChosen()
        mode.set(GRID)
    }

    @JvmOverloads
    fun onSortedListChosen(position: Int = firstPageShown) {
        firstPageShown = position
        listener?.onSortedListChosen()
        mode.set(LIST)
    }

    /* *********************************************
     * Single
     * *********************************************/
    val prospectusPages = ObservableArrayList<String>()

    /* *********************************************
     * Grid
     * *********************************************/
    fun getLayoutManager(context: Context) = GridLayoutManager(context, 2)

    val prospectusThumbnails = ObservableArrayList<AutobindedViewModel>()

    /* *********************************************
     * Filters
     * *********************************************/
    val isFiltersOpened = ObservableBoolean(false)

    fun openFilters() {
        isFiltersOpened.set(true)
    }

    fun onApplyFilters() {
        listener?.onFiltersBack()
        listener?.onFiltersApply(productsViewModel.filtersViewModel.checkedBrands, productsViewModel.filtersViewModel.checkedUniverses)
        isFiltersOpened.set(false)
    }

    fun onUpPressed() {
        if (listener?.onFiltersBack() == false) {
            isFiltersOpened.set(false)
        }
    }

    val productListSubject = BehaviorSubject.create<State<ProspectusProductListResult>>()

    override val productList: Observable<State<ProspectusProductListResult>> = productListSubject

    override fun setSort(sort: Sort) {

    }


    override fun updateFilters() {
        prospectusRequest?.dispose()
        prospectusRequest = userStoresManager.observeStoreStatus()
                .flatMapSingle { storeStatus ->
                    val brands = allFilters?.filter { it.state == Query.FilterState.SELECTED && it.type == Query.Filter.Type.BRAND }?.map { it.name }?.toList()
                            ?: emptyList()
                    val universes = allFilters?.filter { it.state == Query.FilterState.SELECTED && it.type == Query.Filter.Type.UNIVERSE }?.map { it.id.toInt() }?.toList()
                            ?: emptyList()
                    when (storeStatus) {

                        is StorePresent -> prospectusProviderUseCase.getProspectusProductsAndFilters(storeStatus.store.id, id, forceLoad = true, brands = brands, universes = universes)
                        else -> throw StoreNotSelectedException()
                    }
                }
                .map { products ->
                    val result = products.toResult()
                    allFilters?.map {
                        it.state = if (it !in result.availableFilters) Query.FilterState.DISABLED else if (it.state == Query.FilterState.SELECTED) Query.FilterState.SELECTED else Query.FilterState.ENABLED
                        it
                    }
                    result

                }
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .doOnSubscribe {
                    productListSubject.onNext(State.Loading())
                }
                .subscribe({
                    productListSubject.onNext(State.Success(it))
                    _onProspectusProductsListUpdate.value = FlutterProspectusProductUpdateData(products = it.prospectusProducts, filterSelected = getSelectedFilters().map { it.name })
                }, {
                    productListSubject.onNext(State.Error(it))
                    onError(it)
                })
    }

    override fun retry() {

    }
}


/**
 * Thumbnail viewModel
 */
class ProspectusThumbnailViewModel(private val item: ProspectusPage,
                                   private val onItemClick: ((ProspectusPage) -> Unit),
                                   override val layout: Int = R.layout.prospectus_thumbnail_item,
                                   override val variable: Int = BR.model) : AutobindedViewModel {
    val imageUrl = item.pageImageUrl

    fun onProspectusPageClick() {
        onItemClick(item)
    }
}

/* *********************************************
 * Factory part
 * *********************************************/

class ProspectusViewModelFactory(private val prospectusProviderUseCase: ProspectusProviderUseCase,
                                 private val userStoresManager: UserStoresManager,
                                 val getProductDetailsInteractor: GetProductDetailsInteractor,
                                 private val shoppingCart: ShoppingCart,
                                 private val userSession: UserSession,
                                 private val tagContext: TagContext,
                                 private val remoteParamsUseCase: RemoteParamsUseCase) {
    fun supply(prospectusTitle: String, prospectusId: Int) = ProspectusViewModel(id = prospectusId,
            title = prospectusTitle,
            prospectusProviderUseCase = prospectusProviderUseCase,
            userStoresManager = userStoresManager,
            getProductDetailsInteractor = getProductDetailsInteractor,
            productsViewModel = ProspectusProductListViewModel(prospectusId, prospectusProviderUseCase, ProspectusProductFiltersViewModel(), userStoresManager),
            shoppingCart = shoppingCart,
            userSession = userSession,
            tagContext = tagContext,
            remoteParamsUseCase = remoteParamsUseCase)
}


data class FlutterCartItem(val itemId: String, val quantityLabel: String, val quantity: Int, val lastQuantity: Int)
