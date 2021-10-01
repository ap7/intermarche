package com.intermarche.moninter.ui.search

import androidx.lifecycle.MutableLiveData
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.core.product.addPage
import com.intermarche.moninter.domain.NetworkInfo
import com.intermarche.moninter.domain.NetworkInfoStream
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.remoteParams.RemoteParamsUseCase
import com.intermarche.moninter.domain.store.shop.GetHomeGalleriesInteractor
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ui.home.view.HomeGalleryViewModel
import com.intermarche.moninter.ui.productList.BaseViewModelProductList
import com.intermarche.moninter.ui.productList.QueryParamsSearch
import com.intermarche.moninter.ui.shared.logic.observeSearchTextAvailability
import com.intermarche.moninter.ui.shared.logic.observeShoppingCartForToolbar
import com.intermarche.moninter.ui.shared.views.product.filter.Mode
import com.intermarche.moninter.ui.shared.views.product.filter.Mode.SEARCH
import io.reactivex.Single
import java.util.Locale
import kotlin.math.max


class SearchViewModelFactory(private val networkInfoStream: NetworkInfoStream,
                             private val productSearchRepository: ProductSearchRepository,
                             private val shoppingCart: ShoppingCart,
                             private val storesManager: UserStoresManager,
                             private val locale: Locale,
                             private val resources: AndroidResources,
                             private val exceptionReporter: ExceptionReporter,
                             private val userSession: UserSession,
                             private val tagContext: TagContext,
                             private val getHomeGalleriesInteractor: GetHomeGalleriesInteractor,
                             private val remoteParamsUseCase: RemoteParamsUseCase) {
    fun supply(): SearchViewModel {
        return SearchViewModel(networkInfoStream, productSearchRepository, shoppingCart, storesManager, locale, resources, exceptionReporter, userSession, tagContext, getHomeGalleriesInteractor, modeFilter = SEARCH, remoteParamsUseCase = remoteParamsUseCase)
    }
}

class SearchViewModel(private val networkInfoStream: NetworkInfoStream,
                      private val productSearchRepository: ProductSearchRepository,
                      override val shoppingCart: ShoppingCart,
                      private val storesManager: UserStoresManager,
                      locale: Locale,
                      resources: AndroidResources,
                      private val exceptionReporter: ExceptionReporter,
                      userSession: UserSession,
                      tagContext: TagContext,
                      private val getHomeGalleriesInteractor: GetHomeGalleriesInteractor,
                      override val remoteParamsUseCase: RemoteParamsUseCase,
                      modeFilter: Mode) : BaseViewModelProductList<kotlin.Any?>(productListRepository = productSearchRepository,
                                                                   shoppingCart = shoppingCart,
                                                                   storesManager = storesManager,
                                                                   userSession = userSession,
                                                                   tagContext = tagContext,
                                                                   resources = resources,
                                                                   adsFactory = null,
                                                                   exceptionReporter = exceptionReporter,
                                                                   locale = locale,
                                                                   modeFilter = modeFilter,
                                                                   remoteParamsUseCase = remoteParamsUseCase) {


    override fun onProductListUpdated(productList: ProductList): ProductList {
        return if (productList.lastPageIndex <= productList.totalPageCount) {
            lastProductList.addPage(productList, exceptionReporter)
        } else {
            ProductList.EMPTY_PRODUCT_LIST
        }
    }

    val galleries by lazy {
        HomeGalleryViewModel(getHomeGalleriesInteractor)
    }

    val emptyResultText = ObservableString("")

    var onShelvesClick = MutableLiveData<Unit>()

    fun goToShelves() {
        onShelvesClick.value = Unit
    }

    fun observeNetworkInfo(): Single<NetworkInfo> = networkInfoStream.observeNetworkInfo().firstOrError()

    fun setSearchQuery(query: String,
                       filters: List<Query.Filter>) {
        queryParams.accept(QueryParamsSearch(page = 1,
                                             searchText = query,
                                             filters = filters,
                                             totalPages = max(lastProductList.totalPageCount, 1)))
    }


    fun observeFiltersForQuery(query: String, filters: List<Int>): Single<List<Query.Filter>> {

        return storesManager.getStoreOrError()
                .flatMap {
                    productSearchRepository.getProductByQuery(it.id, Query(query))
                }
                .subscribeOn(ItmSchedulers.io())
                .map { it.filters.filter { filter -> filters.contains(filter.id.toIntOrNull()) } }
    }


    fun getShoppingCartItem(ean13: String): ShoppingCart.Item? = shoppingCart[ean13]
    fun getMKPCartItem(idPdrouct: String, offerId: String): ShoppingCart.Item? = shoppingCart[idPdrouct, offerId]
    fun observeShoppingCart() = observeShoppingCartForToolbar(storesManager, shoppingCart)


    fun observeEcommerceAvailability() = observeSearchTextAvailability(storesManager)
}


