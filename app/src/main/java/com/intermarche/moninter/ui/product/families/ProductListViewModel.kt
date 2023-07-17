package com.intermarche.moninter.ui.product.families

import androidx.lifecycle.viewModelScope
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.advertisement.LuckyCartUseCase
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.endcap.EndCapUseCase
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.store.shop.GetShopUseCase
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.consent.ConsentManager
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ui.product.productcell.WineProposalUiData
import com.intermarche.moninter.ui.productList.BaseViewModelProductList
import com.intermarche.moninter.ui.shared.views.product.filter.Mode
import com.intermarche.moninter.ui.shared.views.product.filter.Mode.Category
import com.intermarche.moninter.ui.store.shop.ProductListViewModelFactory
import com.intermarche.moninter.ui.wine.WinePartnerProvider
import com.intermarche.moninter.ui.wine.mapToUi
import java.util.Locale
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Suppress("LongParameterList")
class ProductListViewModel(
    val productSearchRepository: ProductSearchRepository,
    private val winePartnerProvider: WinePartnerProvider,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
    shoppingCart: ShoppingCart,
    locale: Locale,
    storesManager: UserStoresManager,
    resources: AndroidResources,
    exceptionReporter: ExceptionReporter,
    userSession: UserSession,
    tagContext: TagContext,
    luckyCartUseCase: LuckyCartUseCase,
    modeFilter: Mode,
    localPreferences: LocalPreferences,
    tagManager: TagManager,
    quantityUpdateUseCase: QuantityUpdateUseCase,
    getShopUseCase: GetShopUseCase,
    consentManager: ConsentManager,
    endCapUseCase: EndCapUseCase? = null,
) : BaseViewModelProductList(
    productListRepository = productSearchRepository,
    shoppingCart = shoppingCart,
    locale = locale,
    resources = resources,
    exceptionReporter = exceptionReporter,
    userSession = userSession,
    tagContext = tagContext,
    storesManager = storesManager,
    luckyCartUseCase = luckyCartUseCase,
    initialFilterMode = modeFilter,
    localPreferences = localPreferences,
    tagManager = tagManager,
    quantityUpdateUseCase = quantityUpdateUseCase,
    backgroundDispatcher = backgroundDispatcher,
    getShopUseCase = getShopUseCase,
    consentManager = consentManager,
    endCapUseCase = endCapUseCase
) {

    override fun updateWineProposalConfiguration(
        idCategory: String,
        idFamille: String
    ) {
        viewModelScope.launch(backgroundDispatcher) {
            val currentWineProposal: WineProposalUiData? = winePartnerProvider.fetchWineProposal(
                idCategory = idCategory,
                idFamille = idFamille
            ).mapToUi()
            wineProposalMutableState.update { currentWineProposal }
        }
    }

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
    val userSession: UserSession,
    private val tagContext: TagContext,
    private val storesManager: UserStoresManager,
    val luckyCartUseCase: LuckyCartUseCase,
    private val localPreferences: LocalPreferences,
    private val tagManager: TagManager,
    private val quantityUpdateUseCase: QuantityUpdateUseCase,
    private val getShopUseCase: GetShopUseCase,
    private val consentManager: ConsentManager,
    private val endCapUseCase: EndCapUseCase,
    private val winePartnerProvider: WinePartnerProvider
) : ProductListViewModelFactory {
    override fun supply(): BaseViewModelProductList {
        return ProductListViewModel(
            productSearchRepository = productSearchRepository,
            shoppingCart = shoppingCart,
            locale = locale,
            resources = resources,
            exceptionReporter = exceptionReporter,
            userSession = userSession,
            tagContext = tagContext,
            storesManager = storesManager,
            luckyCartUseCase = luckyCartUseCase,
            modeFilter = Category(),
            localPreferences = localPreferences,
            tagManager = tagManager,
            quantityUpdateUseCase = quantityUpdateUseCase,
            getShopUseCase = getShopUseCase,
            consentManager = consentManager,
            endCapUseCase = endCapUseCase,
            winePartnerProvider = winePartnerProvider
        )
    }
}
