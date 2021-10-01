package com.intermarche.moninter.ui.store.shop

import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.data.advertisement.AdsFactory
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.remoteParams.RemoteParamsUseCase
import com.intermarche.moninter.domain.store.shop.ShopRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ui.productList.BaseViewModelProductList
import com.intermarche.moninter.ui.shared.views.product.filter.Mode.CATEGORY
import java.util.Locale

abstract class ProductListViewModelFactory() {
    abstract fun supply(): BaseViewModelProductList<Any?>
}

class ProductListViewModelShopFactory(private val shopRepository: ShopRepository,
                                      val shoppingCart: ShoppingCart,
                                      private val locale: Locale,
                                      private val resources: AndroidResources,
                                      private val exceptionReporter: ExceptionReporter,
                                      private val userSession: UserSession,
                                      private val tagContext: TagContext,
                                      private val storesManager: UserStoresManager,
                                      val adsFactory: AdsFactory,
                                      val remoteParamsUseCase: RemoteParamsUseCase) : ProductListViewModelFactory() {
    override fun supply(): BaseViewModelProductList<Any?> {
        return BaseViewModelProductList(shopRepository, shoppingCart, locale, resources, exceptionReporter, userSession, tagContext, storesManager, adsFactory, modeFilter = CATEGORY, remoteParamsUseCase = remoteParamsUseCase)
    }
}
