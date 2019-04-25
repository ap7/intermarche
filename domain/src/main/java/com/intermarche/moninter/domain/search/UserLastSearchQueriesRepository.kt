package com.intermarche.moninter.domain.search

import io.reactivex.Completable
import io.reactivex.Flowable
import io.reactivex.Observable
import io.reactivex.Single

interface UserLastSearchQueriesRepository {
    fun getLastUserQueries(accountId: String): Observable<LastSearchQuery>
    fun addToLastUserQueries(accountId: String, query: String): Completable
    fun removeExtrasLastUserQueries(accountId: String): Single<Int>
    fun removeQueries(ids:List<Long>)
    fun removeAllUserQueries(accountId: String)
}