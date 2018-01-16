package com.intermarche.moninter.ui.account.management

import com.intermarche.moninter.data.local.AuthStateManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Single
import net.openid.appauth.AuthorizationService
import timber.log.Timber


//class Toto(val accountApi: AccountApi,
//           val authConfig: AuthConfig) {
//    fun get() {
//
//        authConfig
//                .makeNetworkRequest { accountApi.getAccount("").toObservable() }
//                .makeNetworkRequest(authConfig) { accountApi.createAccount(it).toObservable<Any>() }
//
//        Observable.just(1).flatMap { accountApi.getAccount("").toObservable() }
//        Observable.just(1).makeNetworkRequest(authConfig) {
//            accountApi.getAccount("").toObservable()
//        }
//        authConfig.makeNetworkRequest { accountApi.getAccount("") }
//    }
//}

class AuthConfig(val authStateManager: AuthStateManager, val authorizationService: AuthorizationService) {
//    inline fun <R> makeNetworkRequest(crossinline f: () -> Observable<R>): Observable<R> {
//        return f().retryWhen { attempts ->
//            Observables
//                    .zip(attempts, Observable.range(1, 3))
//                    .flatMap {
//                        Observable.create<Any> { emitter ->
//                            authStateManager.currentState.performActionWithFreshTokens(authorizationService) { _, _, authException ->
//                                try {
//                                    authStateManager.replace(authStateManager.currentState)
//                                    emitter.onComplete()
//                                } catch (e: Exception) {
//                                    emitter.onError(e)
//                                }
//                            }
//                        }
//                    }
//        }
//    }

    inline fun <R> makeNetworkRequest(crossinline f: () -> Single<R>): Single<R> {

        if (authStateManager.currentState.needsTokenRefresh) {
            Timber.e("Need Refresh")
            Timber.e("Thead: " + Thread.currentThread())

            return Single.create<Any> { emitter ->
                Timber.e("Thead Single creating: " + Thread.currentThread())

                authStateManager.currentState.performActionWithFreshTokens(authorizationService) { _, _, authException ->
                    try {
                        authStateManager.replace(authStateManager.currentState)
                        Timber.e("Thead refreshing: " + Thread.currentThread())
                        emitter.onSuccess("")
                    } catch (e: Exception) {
                        Timber.e("Retry Failed")
                        Timber.e(e)
                        emitter.onError(e)
                    }
                }
            }.observeOn(ItmSchedulers.io())
                    .flatMap {
                Timber.e("Thead flat: " + Thread.currentThread())
                f()
            }
        }
        else {
            Timber.e("No need refresh")
            return f()
        }

//        return f().retryWhen { error ->
//                    error.flatMap {
//                        Flowable.create<Any>({ emitter ->
//                            authStateManager.currentState.performActionWithFreshTokens(authorizationService) { _, _, authException ->
//                                try {
//                                    authStateManager.replace(authStateManager.currentState)
//                                    Timber.e("Retry Completed")
//                                    emitter.onComplete()
//                                    Timber.e("Retry Completed 2")
//                                } catch (e: Exception) {
//                                    Timber.e("Retry Failed")
//                                    Timber.e(e)
//                                    emitter.onError(e)
//                                }
//                            }
//                        }, BUFFER)
//                    }
//        }
    }
//        return f().retryWhen { attempts ->
//            Singles.zip(attempts.toSingle(), Single.just(1)).flatMap { Single.create<Any> { emitter ->
//                                            authStateManager.currentState.performActionWithFreshTokens(authorizationService) { _, _, authException ->
//                                try {
//                                    authStateManager.replace(authStateManager.currentState)
//                                    emitter.onSuccess()
//                                } catch (e: Exception) {
//                                    emitter.onError(e)
//                                }
//                            }
//                        }
//            }
//                    .flatMap {
//                        Single.create<Any> { emitter ->
//                            authStateManager.currentState.performActionWithFreshTokens(authorizationService) { _, _, authException ->
//                                try {
//                                    authStateManager.replace(authStateManager.currentState)
//                                    emitter.onSuccess()
//                                } catch (e: Exception) {
//                                    emitter.onError(e)
//                                }
//                            }
//                        }
//                    }
        }
//    }
//}

//inline fun <T, R> Observable<T>.makeNetworkRequest(authConfig: AuthConfig, crossinline f: (T) -> Observable<R>): Observable<R> {
//    return flatMap { authConfig.makeNetworkRequest { f(it) } }
//}

inline fun <T, R> Single<T>.makeNetworkRequest(authConfig: AuthConfig, crossinline f: (T) -> Single<R>): Single<R> {
    return flatMap { authConfig.makeNetworkRequest { f(it) } }
}

//inline fun <T, R> Observable<T>.makeNetworkRequest(authConfig: AuthConfig, crossinline f: (T) -> Observable<R>): Observable<R> {
//    return flatMap { authConfig.makeNetworkRequest { f(it) } }
//}
