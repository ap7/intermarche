package com.intermarche.moninter.ui.account.management

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import io.reactivex.disposables.CompositeDisposable
import net.openid.appauth.AuthorizationException
import net.openid.appauth.AuthorizationResponse
import net.openid.appauth.browser.BrowserSelector
import javax.inject.Inject


class ItmConnectActivity : BaseActivity() {

    //===============================================
    // Companion object
    //===============================================

    companion object {
        const val FAIL_RESULT_CODE = 4
        private const val AUTH_REQUEST_CODE = 150

        fun createIntent(source: Activity) = source.intentFor<ItmConnectActivity>()
    }

    //===============================================
    // Fields
    //===============================================

    @Inject lateinit var itmConnectProvider: ItmConnectProvider
    @Inject lateinit var crashlyticsExceptionReporter: ExceptionReporter
    private val disposable = CompositeDisposable()

    //===============================================
    // Lifecycle
    //===============================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        injector.appComponent().inject(this)

        disposable += itmConnectProvider.observeItmConnectIntentRequest()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ intent -> startActivityForResult(intent, AUTH_REQUEST_CODE) },
                           {
                               crashlyticsExceptionReporter.reportException(ItmConnectNotFatalException())
                               finishWithResult(FAIL_RESULT_CODE)
                           })

        tagManager.sendAuthenticationViewTag()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == AUTH_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            handleItmConnectResponse(data!!)
        } else {
            finishWithResult(Activity.RESULT_CANCELED)
        }
    }

    override fun onDestroy() {
        disposable.clear()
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
            itmConnectProvider.authorizationService.performTokenRequest(
                    authorizationResponse.createTokenExchangeRequest()) { tokenResponse, tokenAuthorizationException ->

                itmConnectProvider.authStateManager.updateAfterTokenResponse(tokenResponse, tokenAuthorizationException)
                if (tokenResponse != null) {
                    itmConnectProvider.authStateManager.replace(itmConnectProvider.authStateManager.currentState)
                    loadUserInfo()
                } else {
                    finishWithResult(Activity.RESULT_CANCELED)
                }
            }
        } else {
            finishWithResult(Activity.RESULT_CANCELED)
        }
    }

    private fun loadUserInfo() {
        disposable += itmConnectProvider.loadUserInfo()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ finishWithResult(Activity.RESULT_OK) },
                           {
                               showCustomTabSignOut()
                           })
    }

    //on case of error when loading user info
    override fun onSignOut() {
        super.onSignOut()
        finishWithResult(FAIL_RESULT_CODE)
    }

    private fun finishWithResult(resultCode: Int) {
        setResult(resultCode)
        finish()
    }

    override fun shouldLockOrientation(): Boolean {
        return false
    }
}

