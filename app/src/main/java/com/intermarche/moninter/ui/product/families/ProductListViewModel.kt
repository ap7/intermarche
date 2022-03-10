package com.intermarche.moninter.ui.product.families

import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.advertisement.LuckyCartUseCase
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.remoteParams.RemoteParamsUseCase
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ui.productList.BaseViewModelProductList
import com.intermarche.moninter.ui.shared.views.product.filter.Mode
import com.intermarche.moninter.ui.shared.views.product.filter.Mode.CATEGORY
import com.intermarche.moninter.ui.store.shop.ProductListViewModelFactory
import java.util.Locale

@Suppress("LongParameterList")
class ProductListViewModel(
    val productSearchRepository: ProductSearchRepository,
    override val shoppingCart: ShoppingCart,
    locale: Locale,
    storesManager: UserStoresManager,
    resources: AndroidResources,
    userSession: UserSession,
    exceptionReporter: ExceptionReporter,
    tagContext: TagContext,
    luckyCartUseCase: LuckyCartUseCase,
    modeFilter: Mode,
    remoteParamsUseCase: RemoteParamsUseCase,
    localPreferences: LocalPreferences,
    tagManager: TagManager
) : BaseViewModelProductList(
    productSearchRepository,
    shoppingCart,
    locale,
    resources,
    exceptionReporter,
    userSession,
    tagContext,
    storesManager,
    luckyCartUseCase,
    modeFilter,
    remoteParamsUseCase = remoteParamsUseCase,
    localPreferences,
    tagManager = tagManager
) {

    override fun onProductListUpdated(productList: ProductList): ProductList {
        tagContext.updateSearchResult(productList.totalPageCount, productList.totalCount)
        return super.onProductListUpdated(productList)
    }
}

@Suppress("LongParameterList")
class ProductListViewModelFamilyFactory(
    private val productSearchRepository: ProductSearchRepository,
    val shoppingCart: ShoppingCart,
    private val locale: Locale,
    private val resources: AndroidResources,
    private val exceptionReporter: ExceptionReporter,
    private val userSession: UserSession,
    private val tagContext: TagContext,
    private val storesManager: UserStoresManager,
    val luckyCartUseCase: LuckyCartUseCase,
    private val remoteParamsUseCase: RemoteParamsUseCase,
    private val localPreferences: LocalPreferences,
    private val tagManager: TagManager
) : ProductListViewModelFactory {
    override fun supply(): BaseViewModelProductList {
        return ProductListViewModel(
            productSearchRepository,
            shoppingCart,
            locale,
            resources = resources,
            exceptionReporter = exceptionReporter,
            userSession = userSession,
            tagContext = tagContext,
            storesManager = storesManager,
            luckyCartUseCase = luckyCartUseCase,
            modeFilter = CATEGORY,
            remoteParamsUseCase = remoteParamsUseCase,
            localPreferences = localPreferences,
            tagManager = tagManager
        )
    }
}
