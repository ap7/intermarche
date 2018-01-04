package com.intermarche.moninter.ui.account.management

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.support.v7.app.AppCompatActivity
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ext.rx.safeSubscribe
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.rootView
import io.reactivex.disposables.CompositeDisposable
import net.openid.appauth.AuthorizationException
import net.openid.appauth.AuthorizationResponse
import javax.inject.Inject

class ItmConnectActivity : AppCompatActivity() {

    //===============================================
    // Companion object
    //===============================================

    companion object {
        const val FAIL_RESULT_CODE = 4

        fun start(source: Activity, requestCode: Int) {
            val intent = source.intentFor<ItmConnectActivity>()
            source.startActivityForResult(intent, requestCode)
        }
    }

    //===============================================
    // Fields
    //===============================================

    @Inject lateinit var itmConnectProvider: ItmConnectProvider
    private val disposable = CompositeDisposable()

    //===============================================
    // Lifecycle
    //===============================================

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        setResult(Activity.RESULT_CANCELED)
        if (requestCode == AUTH_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            handleItmConnectResponse(data!!)
        } else {
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        injector.appComponent().inject(this)

        disposable += itmConnectProvider.observeItmConnectIntentRequest(this)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ intent -> startActivityForResult(intent, AUTH_REQUEST_CODE) },
                           {
                               setResult(FAIL_RESULT_CODE)
                               finish()
                           })
    }

    override fun onDestroy() {
        disposable.dispose()
        itmConnectProvider.authService?.dispose()
        super.onDestroy()
    }

    //================================================
    // Private
    //================================================

    private fun handleItmConnectResponse(data: Intent) {
        val authorizationResponse = AuthorizationResponse.fromIntent(data)
        val authorizationException = AuthorizationException.fromIntent(data)

        itmConnectProvider.authStateManager.updateAfterAuthorization(authorizationResponse, authorizationException)

        if (authorizationResponse != null) {
            itmConnectProvider.authService!!.performTokenRequest(
                    authorizationResponse.createTokenExchangeRequest(),
                    { tokenResponse, tokenAuthorizationException ->

                        itmConnectProvider.authStateManager.updateAfterTokenResponse(tokenResponse, tokenAuthorizationException)
                        if (tokenResponse != null) {
                            itmConnectProvider.authStateManager.replace(itmConnectProvider.authStateManager.currentState)
                            loadUserInfo()
                        }
                    })
        } else {
            finish()
        }
    }

    private fun loadUserInfo() {
        itmConnectProvider.loadUserInfo()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .doFinally { finish() }
                .subscribe({ setResult(Activity.RESULT_OK) },
                           { setResult(FAIL_RESULT_CODE) })
    }

}

const private val AUTH_REQUEST_CODE = 150

