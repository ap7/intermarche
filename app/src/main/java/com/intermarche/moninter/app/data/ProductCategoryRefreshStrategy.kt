package com.intermarche.moninter.app.data

import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import timber.log.Timber

class ProductCategoryRefreshStrategy(private val repository: ProductCategoryRepository,
                                     private val storesManager: UserStoresManager) {

    fun refreshProductCategories() {
        storesManager.observeStoreStatus()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.io())
                .filter { it is StorePresent }
                .map { (it as StorePresent).store }
                .subscribe({ store ->
                               repository.refresh(store.id)
                                       .retry(4)
                                       .subscribe({
                                                      Timber.i("Catalog refreshed")
                                                  },
                                                  { error ->
                                                      Timber.w(error)
                                                  })
                           },
                           { error ->
                               Timber.w(error)
                           })
    }
}

