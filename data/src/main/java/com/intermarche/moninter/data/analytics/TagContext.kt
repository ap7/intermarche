package com.intermarche.moninter.data.analytics

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import timber.log.Timber

class TagContext(private val storesManager: UserStoresManager,
                 private val onlinePreferences: OnlinePreferences,
                 private val productCategoryRepository: ProductCategoryRepository,
                 val userSession: UserSession) {

    init {
        observePdv()
        observeCategories()
    }

    //================================================
    // Exposed data
    //================================================

    val isConnected: Int
        get() = if (userSession.isSignedIn()) 1 else 0
    val customerTypeCrm: Int
        get() = if (onlinePreferences.getAccount()?.isPro == true) 1 else 0
    var pdvId: String? = null
        private set
    var pdvZipCode: String? = null
        private set
    val hasLoyalty: Boolean
        get() = onlinePreferences.getAccount()?.loyaltyCard != null
    var pdvName: String? = null
        private set

    val clientID: String?
        get() = onlinePreferences.getAuthProfile()?.accountId

    var categoriesById: Map<Int, ProductCategory> = HashMap()

    //================================================
    // Private method
    //================================================

    private fun observePdv() {
        storesManager.observeStoreStatus()
                .subscribeOn(ItmSchedulers.io())
                .subscribe({ status ->
                               when (status) {
                                   is StorePresent -> {
                                       pdvId = status.store.id
                                       pdvZipCode = status.store.address.postCode
                                       pdvName = status.store.tradeNameLabel
                                   }
                               }
                           }, {
                               Timber.e(it)
                           })
    }

    private fun observeCategories() {
        productCategoryRepository.observeCategories()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.io())
                .subscribe({ categories ->
                               categoriesById = categories.associateBy { it.id }
                           }, {
                               Timber.e(it)
                           })
    }
}
