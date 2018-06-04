package com.intermarche.moninter.app.data

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import timber.log.Timber

class ProductCategoryRefreshStrategy(private val repository: ProductCategoryRepository,
                                     private val localPreferences: LocalPreferences) {

    fun refreshProductCategories() {
        localPreferences.observeStore()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.io())
                .filter { it.isPresent }
                .subscribe({ store ->
                               repository.refresh(store.get().id)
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

