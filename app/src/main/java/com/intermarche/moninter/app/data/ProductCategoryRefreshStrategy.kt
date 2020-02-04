package com.intermarche.moninter.app.data

import com.intermarche.moninter.data.network.NotModifiedException
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.store.NotECommerceStoreException
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber

class ProductCategoryRefreshStrategy(private val repository: ProductCategoryRepository,
                                     private val storesManager: UserStoresManager) {

    private val compositeDisposable = CompositeDisposable()

    fun refreshProductCategories() {
        compositeDisposable += storesManager.observeStoreStatus()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.io())
                .filter { it is StorePresent }
                .map { (it as StorePresent).store }
                .flatMapCompletable { store ->
                    if (!store.eCommerceIsAvailable()) throw NotECommerceStoreException else
                        repository.refresh(store.id)
                                .retry { attempt, error ->
                                    when {
                                        attempt >= 4 -> false
                                        error is NotModifiedException -> false
                                        else -> true
                                    }
                                }
                                .doOnError(Timber::w)
                                .onErrorComplete()
                }
                .subscribe({}, {
                    Timber.e(it)
                    CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.observeStoreStatus()")
                })

    }

    fun tearDown() {
        compositeDisposable.clear()
    }
}

