package com.intermarche.moninter.ui.product.families

import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.core.product.Sort
import com.intermarche.moninter.data.advertisement.AdsFactory
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.store.shop.ShopRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ui.productList.BaseViewModelProductList
import com.intermarche.moninter.ui.shared.views.product.filter.Mode
import com.intermarche.moninter.ui.shared.views.product.filter.Mode.CATEGORY
import com.intermarche.moninter.ui.store.shop.ProductListViewModelFactory
import java.util.Locale


class ProductListViewModel(val productSearchRepository: ProductSearchRepository,
                           override val shoppingCart: ShoppingCart,
                           locale: Locale,
                           storesManager: UserStoresManager,
                           resources: AndroidResources,
                           userSession: UserSession,
                           exceptionReporter: ExceptionReporter,
                           tagContext: TagContext,
                           adsFactory: AdsFactory,
                           modeFilter:Mode) : BaseViewModelProductList(productSearchRepository, shoppingCart, locale, resources, exceptionReporter, userSession, tagContext, storesManager, adsFactory,modeFilter) {


    override fun onProductListUpdated(productList: ProductList) {
        tagContext.updateSearchResult(productList.lastPageIndex, productList.totalCount)
    }
}


class ProductListViewModelFamilyFactory(private val productSearchRepository: ProductSearchRepository,
                                        val shoppingCart: ShoppingCart,
                                        private val locale: Locale,
                                        private val resources: AndroidResources,
                                        private val exceptionReporter: ExceptionReporter,
                                        private val userSession: UserSession,
                                        private val tagContext: TagContext,
                                        private val storesManager: UserStoresManager,
                                        val adsFactory: AdsFactory): ProductListViewModelFactory(){
   override fun supply(): BaseViewModelProductList {
       return BaseViewModelProductList(productSearchRepository,shoppingCart,locale,resources,exceptionReporter,userSession,tagContext,storesManager,adsFactory,modeFilter = CATEGORY)
    }
}