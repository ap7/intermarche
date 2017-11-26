package com.intermarche.moninter.app.data

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.safeSubscribe

class ProductCategoryRefreshStrategy(private val repository: ProductCategoryRepository,
                                     private val localPreferences: LocalPreferences) {

    fun refreshProductCategories() {
        localPreferences.observe()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.io())
                .safeSubscribe({ storeId -> repository.refresh(storeId).safeSubscribe() })
    }
}
