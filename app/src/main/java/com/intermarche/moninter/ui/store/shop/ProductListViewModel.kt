package com.intermarche.moninter.ui.store.shop

import com.intermarche.moninter.core.analytics.TagContext
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.advertisement.LuckyCartUseCase
import com.intermarche.moninter.domain.cart.QuantityUpdateUseCase
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.store.shop.GetShopUseCase
import com.intermarche.moninter.domain.store.shop.ShopRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.consent.ConsentManager
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ui.productList.BaseViewModelProductList
import com.intermarche.moninter.ui.shared.views.product.filter.Mode.Category
import com.intermarche.moninter.ui.wine.WinePartnerProvider
import java.util.Locale

interface ProductListViewModelFactory {
    fun supply(): BaseViewModelProductList
}

@Suppress("LongParameterList")
class ProductListViewModelShopFactory(
    private val shopRepository: ShopRepository,
    val shoppingCart: ShoppingCart,
    private val locale: Locale,
    private val resources: AndroidResources,
    private val exceptionReporter: ExceptionReporter,
    private val userSession: UserSession,
    private val tagContext: TagContext,
    private val storesManager: UserStoresManager,
    private val luckyCartUseCase: LuckyCartUseCase,
    val localPreferences: LocalPreferences,
    val tagManager: TagManager,
    private val quantityUpdateUseCase: QuantityUpdateUseCase,
    private val getShopUseCase: GetShopUseCase,
    private val consentManager: ConsentManager,
    private val winePartnerProvider: WinePartnerProvider,
) : ProductListViewModelFactory {
    override fun supply(): BaseViewModelProductList {
        return BaseViewModelProductList(
            productListRepository = shopRepository,
            shoppingCart = shoppingCart,
            locale = locale,
            resources = resources,
            exceptionReporter = exceptionReporter,
            userSession = userSession,
            tagContext = tagContext,
            storesManager = storesManager,
            luckyCartUseCase = luckyCartUseCase,
            initialFilterMode = Category(),
            localPreferences = localPreferences,
            tagManager = tagManager,
            quantityUpdateUseCase = quantityUpdateUseCase,
            getShopUseCase = getShopUseCase,
            consentManager = consentManager,
            winePartnerProvider = winePartnerProvider,
        )
    }
}
