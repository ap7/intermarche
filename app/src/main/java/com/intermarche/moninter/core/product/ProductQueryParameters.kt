package com.intermarche.moninter.core.product

import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.product.SortOrder
import com.jakewharton.rxrelay2.BehaviorRelay
import com.jakewharton.rxrelay2.PublishRelay
import io.reactivex.Observable
import io.reactivex.Single

class ProductQueryParameters(private val localPreferences: LocalPreferences) {
    private val paginationRelay = BehaviorRelay.create<Int>().apply { accept(0) }
    private val sortOrderRelay = BehaviorRelay.create<SortOrder>()
    private val retryRelay = PublishRelay.create<Int>()

    fun observePagination(): Observable<Int> = paginationRelay
    fun observeRetry(): PublishRelay<Int> = retryRelay
    fun observeSortOrder(): Observable<SortOrder> = sortOrderRelay.startWith(SortOrder.DEFAULT)
    fun observeStore(): Observable<String> = Single.create<String> { emitter ->
        localPreferences.getDriveStore()?.let { emitter.onSuccess(it.id) } ?: emitter.onError(NullPointerException("Store not registered"))
    }.toObservable()

    fun retry(): Unit = retryRelay.accept(1)
    fun setSortOrder(sortOrder: SortOrder): Unit = sortOrderRelay.accept(sortOrder)
    fun nextPage(): Unit = paginationRelay.accept(paginationRelay.value + 1)
}
