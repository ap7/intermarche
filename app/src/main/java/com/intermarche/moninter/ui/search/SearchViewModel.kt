package com.intermarche.moninter.ui.search

import com.intermarche.moninter.data.ProductRepository
import com.intermarche.moninter.data.ProductRepository.Query
import com.intermarche.moninter.network.NetworkInfo
import com.intermarche.moninter.network.NetworkInfoService
import com.jakewharton.rxrelay2.PublishRelay
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.schedulers.Schedulers

class SearchViewModel(private val networkInfoService: NetworkInfoService,
                      private val productRepository: ProductRepository) {

    private val queryRelay = PublishRelay.create<Query>()

    fun observeNetworkInfo(): Single<NetworkInfo> {
        return Single.create<NetworkInfo> { emitter -> emitter.onSuccess(networkInfoService.getNetworkInfo()) }
    }

    fun observeSearchResults(): Observable<List<Result>> {
        return queryRelay
                .switchMap { query -> productRepository.searchProduct(query).subscribeOn(Schedulers.io()).toObservable() }
                .map { products -> products.map { Result(it.articleLabel) } }
    }

    fun setSearchQuery(pdv: Int, query: CharSequence) {
        queryRelay.accept(Query(pdv, query.toString()))
    }

    data class Result(val title: String)
}