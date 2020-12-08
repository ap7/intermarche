package com.intermarche.moninter.system

import android.os.Bundle
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication
import com.intermarche.moninter.ui.MandatoryUpdateDialog
import com.intermarche.moninter.ui.checkout.payment.PaymentActivity
import com.intermarche.moninter.ui.splash.view.SplashFidHelperActivity
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.injector
import kotlinx.android.synthetic.main.splash_screen_layout.*
import timber.log.Timber
import javax.inject.Inject

class LinkDispatcherActivity : SplashFidHelperActivity(R.layout.splash_screen_layout), MandatoryUpdateDialog.Delegate {

    @Inject lateinit var uriToIntentMapperFactory: UriToIntentMapperFactory
    private var finishRequest: Boolean = false

    override val onFidClosed: () -> Unit
        get() = {
            if (!isCheckVersionServiceEmitting) {
                onAppVersionChecked()
            }
        }


    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.AppTheme)
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)

        try {
            //Started from a deep link
            intent.data?.let { uri ->
                //Only in case of online payment
                if (uri.getQueryParameter(PaymentActivity.PAYLINE_TOKEN_PARAMETER_NAME) != null && (application as MonInterApplication).isAppRunning(this)) {
                    val uriToIntentMapper = uriToIntentMapperFactory.supply(this, true)
                    uriToIntentMapper.dispatchData(uri)
                    finishRequest = true
                } else {
                    throw Exception("not able to continue application flow")
                }
            } ?: throw Exception("not able to handle deep link")
        } catch (e: Throwable) {
            Timber.e(e)
            continueDispatching()
        }
    }

    private fun continueDispatching() {
        viewModel.deepLink = intent.data
        viewModel.shortcut = intent?.action?.let { if (it.contains("shortcut")) it else null }
        splash_app_version_text.wording = if (BuildConfig.DEBUG) {
            resources.getString(R.string.app_version_debug, BuildConfig.BUILD_TYPE, BuildConfig.HEADER_VERSION)
        } else resources.getString(R.string.app_version, BuildConfig.HEADER_VERSION)
        prepareApplicationData(appAvailableAction = ::onAppVersionChecked)
    }

    /* *************************** */
    /*  Mandatory Update Delegate  */
    /* *************************** */

    override fun onUpdate(url: String) {
        startActivity(createIntent(url))
    }

    override fun onCancel() {
        finish()
    }

    override fun onPause() {
        super.onPause()
        if (finishRequest) {
            finish()
            finishRequest = false
        }
    }
}
