package com.intermarche.moninter.ui.product.universes

import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.asObservable
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.ui.ShoppingCartInfos
import com.intermarche.moninter.ui.product.universes.view.UiCategory
import com.intermarche.moninter.utils.PriceFormatter
import io.reactivex.Observable
import java.util.Locale

class ProductUniversesViewModel(private val repository: ProductCategoryRepository,
                                private val localPreferences: LocalPreferences,
                                private val shoppingCart: ShoppingCart,
                                private val locale: Locale) {

    fun observeCategories(): Observable<List<UiCategory>> = repository.observeUniverses()
            .flatMap { categories ->
                if (categories.isEmpty()) {
                    // No root categories, we try to download catalog
                    // If it fails, we display an empty list
                    localPreferences.getDriveStore()?.id?.let { storeId ->
                        repository.refresh(storeId)
                                .andThen(Observable.empty<List<UiCategory>>())
                                .onErrorReturn { listOf() }
                    } ?: Observable.just(listOf())
                } else {
                    Observable.create<List<UiCategory>> { emitter ->
                        emitter.onNext(categories.map { UiCategory(it) })
                        emitter.onComplete()
                    }
                }
            }

    fun observeShoppingCart(): Observable<ShoppingCartInfos> = shoppingCart.asObservable()
            .map { (price, count, _) -> ShoppingCartInfos(PriceFormatter.format(locale, currency, price), count) }
}
