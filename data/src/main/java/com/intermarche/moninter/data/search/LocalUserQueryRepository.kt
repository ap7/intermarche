package com.intermarche.moninter.data.search

import android.annotation.SuppressLint
import com.intermarche.moninter.domain.search.LastSearchQuery
import com.intermarche.moninter.domain.search.UserLastSearchQueriesRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Completable
import io.reactivex.Flowable
import io.reactivex.Observable
import io.reactivex.Scheduler
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import timber.log.Timber
import java.util.TooManyListenersException

class LocalUserQueryRepository(private val userQueryDao: UserQueryDao) : UserLastSearchQueriesRepository {
    override fun addToLastUserQueries(accountId: String, query: String): Completable {
        return userQueryDao.findUserQueryByQuery(query = query, accountId = accountId)
                .subscribeOn(ItmSchedulers.io())
                .flatMap {
                    if (it.isEmpty()) {
                        return@flatMap Observable.error<UserQuery>(ThrowableEmptyList())
                    }
                    return@flatMap Observable.fromIterable(it)
                            .subscribeOn(ItmSchedulers.io())

                }
                .firstOrError()
                .flatMapCompletable {
                    return@flatMapCompletable userQueryDao.updateUserQueryTimeStamp(it.copy(timestamp = System.currentTimeMillis()))
                            .subscribeOn(ItmSchedulers.io())
                            .toCompletable()

                }.onErrorResumeNext {
                    Timber.e(it.toString())
                    val userQuery = UserQuery(accountId = accountId, query = query, id = 0, timestamp = System.currentTimeMillis())
                    removeExtrasLastUserQueries(accountId)
                            .subscribeOn(ItmSchedulers.io())
                            .flatMapCompletable {
                                userQueryDao.insertRecentQuery(userQuery = userQuery)
                                        .subscribeOn(ItmSchedulers.io())


                            }
                }
                .observeOn(AndroidSchedulers.mainThread())

    }

    override fun getLastUserQueries(accountId: String): Observable<LastSearchQuery> {
        return userQueryDao.loadFiveUserQueryByUser(accountId)
                .subscribeOn(ItmSchedulers.io())
                .flatMapObservable {
                    Timber.e("getLastUserQueries ${it.size}")
                    Observable.fromIterable(it)
                }
                .map {
                    it.toLastSearchQuery()
                }
                .observeOn(AndroidSchedulers.mainThread())
    }


    override fun removeExtrasLastUserQueries(accountId: String): Single<Int> {
        return userQueryDao
                .loadAllUserQueryByUser(accountId)
                .subscribeOn(ItmSchedulers.io())
                .flatMapSingle {
                    Timber.e(it.toString())
                    if (it.size < 5) {
                        return@flatMapSingle Single.just(0)
                                .subscribeOn(ItmSchedulers.io())

                    } else {
                        userQueryDao.deleteUserQueries(it.subList(4, it.size - 1))
                                .subscribeOn(ItmSchedulers.io())
                    }

                }.first(0)

    }

    @SuppressLint("CheckResult")
    override fun removeQueries(ids: List<Long>) {
        userQueryDao.findUserQueryById(ids)
                .subscribeOn(Schedulers.computation())
                .flatMapSingle {
                    return@flatMapSingle userQueryDao.deleteUserQueries(it)
                            .subscribeOn(ItmSchedulers.io())

                }
                .first(0)
                .observeOn(ItmSchedulers.io())
                .subscribe({
                               Timber.e("$it row deleted")

                           }, {
                               Timber.e(it.toString())

                           })

    }

    @SuppressLint("CheckResult")
    override fun removeAllUserQueries(accountId: String) {
        userQueryDao.loadAllUserQueryByUser(accountId)
                .first(emptyList())
                .flatMap {
                    userQueryDao.deleteUserQueries(it)
                }
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.io())
                .subscribe({
                               Timber.e("$it row deleted clearItm")

                           }, {
                               Timber.e(it.toString())

                           })

    }
}

class ThrowableEmptyList() : Throwable()