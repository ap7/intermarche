package com.intermarche.moninter.domain.search

import io.reactivex.Completable
import io.reactivex.Single

interface UserLastSearchQueriesRepository {
    suspend fun getLastUserQueries(accountId: String): List<LastSearchQuery>
    fun addToLastUserQueries(accountId: String, query: String): Completable
    fun removeExtrasLastUserQueries(accountId: String): Single<Int>
    fun removeQueries(ids: List<Long>)
    fun removeAllUserQueries(accountId: String)
}
