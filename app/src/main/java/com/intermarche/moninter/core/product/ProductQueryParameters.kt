package com.intermarche.moninter.core.product

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.product.search.Query
import com.jakewharton.rxrelay2.BehaviorRelay
import com.jakewharton.rxrelay2.PublishRelay
import io.reactivex.Observable
import io.reactivex.Single

class ProductQueryParameters(private val localPreferences: LocalPreferences) {
    private val paginationRelay = BehaviorRelay.create<Int>().apply { accept(0) }
    private val sortRelay = BehaviorRelay.create<Sort>()
    private val retryRelay = PublishRelay.create<Int>()

    fun observePagination(): Observable<Int> = paginationRelay
    fun observeRetry(): PublishRelay<Int> = retryRelay
    fun observeSort(): Observable<Sort> = sortRelay.startWith(Sort.DEFAULT)
    fun observeStore(): Observable<String> = Single.create<String> { emitter ->
        localPreferences.getDriveStore()?.let { emitter.onSuccess(it.id) } ?: emitter.onError(NullPointerException("Store not registered"))
    }.toObservable()

    fun retry(): Unit = retryRelay.accept(1)
    fun setSort(sort: Sort): Unit = sortRelay.accept(sort)
    fun nextPage(): Unit = paginationRelay.accept(paginationRelay.value + 1)
}

enum class Sort(val value: Int, val criteria: Query.SortCriteria, val order: Query.SortOrder) {
    DEFAULT(0, Query.SortCriteria.RELEVANCE, Query.SortOrder.ASCENDING),
    PRICE_ASCENDING(1, Query.SortCriteria.PRICE, Query.SortOrder.ASCENDING),
    PRICE_DESCENDING(2, Query.SortCriteria.PRICE, Query.SortOrder.DESCENDING),
    PRICE_PER_KILO_ASCENDING(3, Query.SortCriteria.PRICE_PER_KILO, Query.SortOrder.ASCENDING),
    PRICE_PER_KILO_DESCENDING(4, Query.SortCriteria.PRICE_PER_KILO, Query.SortOrder.DESCENDING)
}