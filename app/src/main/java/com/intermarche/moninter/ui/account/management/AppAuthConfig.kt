package com.intermarche.moninter.ui.account.management

import com.intermarche.moninter.data.local.AuthStateManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Single
import net.openid.appauth.AuthorizationService


class AppAuthConfig(val authStateManager: AuthStateManager, val authorizationService: AuthorizationService) {

    inline fun <R> makeNetworkRequest(crossinline f: () -> Single<R>): Single<R> {

        if (authStateManager.currentState.needsTokenRefresh) {
            return Single.create<Any> { emitter ->
                authStateManager.currentState.performActionWithFreshTokens(authorizationService) { accessToken, idToken, authException ->
                    try {
                        emitter.onSuccess("")
                    } catch (e: Exception) {
                        emitter.onError(e)
                    }
                }
            }
                    .subscribeOn(ItmSchedulers.mainThread())    // Callback is done on mainThread to we have to subscribeOn mainThread
                    .observeOn(ItmSchedulers.io())              // Then we want to make our WS call on ioThread
                    .flatMap {
                        f()
                    }
        } else {
            return f()
        }
    }
}
