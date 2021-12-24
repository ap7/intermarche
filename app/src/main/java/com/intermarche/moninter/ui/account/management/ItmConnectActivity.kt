package com.intermarche.moninter.ui.account.management

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.management.ItmConnectRedirections.Finish
import com.intermarche.moninter.ui.account.management.ItmConnectRedirections.RequestCode
import com.intermarche.moninter.ui.account.management.ItmConnectRedirections.SignOut
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class ItmConnectActivity : BaseActivity() {

    // ===============================================
    // Companion object
    // ===============================================

    companion object {
        const val FAIL_RESULT_CODE = 4
        private const val AUTH_REQUEST_CODE = 150

        fun createIntent(source: Activity) = source.intentFor<ItmConnectActivity>()
    }

    // ===============================================
    // Fields
    // ===============================================

    @Inject
    lateinit var factory: ItmConnectViewModelFactory
    private val viewModel by viewModels<ItmConnectViewModel> { factory }

    // ===============================================
    // Lifecycle
    // ===============================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)

        viewModel.redirectionAction.observe(this, ::onRedirection)

        viewModel.startDance()
        tagManager.sendAuthenticationViewTag()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == AUTH_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            viewModel.handleItmConnectResponse(data!!)
        } else {
            finishWithResult(Activity.RESULT_CANCELED)
        }

        super.onActivityResult(requestCode, resultCode, data)
    }

    // on case of error when loading user info
    override fun onSignOut() {
        finishWithResult(FAIL_RESULT_CODE)
    }

    override fun shouldLockOrientation(): Boolean {
        return false
    }

    // ================================================
    // Private
    // ================================================

    private fun onRedirection(redirection: ItmConnectRedirections) {
        when (redirection) {
            is RequestCode -> goTo(redirection.intent, AUTH_REQUEST_CODE)
            is Finish -> finishWithResult(redirection.resultCode)
            is SignOut -> showCustomTabSignOut()
        }
    }

    private fun finishWithResult(resultCode: Int) {
        setResult(resultCode)
        finish()
    }
}
