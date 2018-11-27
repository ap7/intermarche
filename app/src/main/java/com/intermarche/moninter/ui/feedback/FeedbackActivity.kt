package com.intermarche.moninter.ui.feedback

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import com.batch.android.Batch
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.data.analytics.TagManager
import com.intermarche.moninter.data.local.feedback.urlSuffix
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.feedback.FeedbackType
import com.intermarche.moninter.domain.feedback.FeedbackType.IN_APP_GENERIC
import com.intermarche.moninter.system.createFileChooserIntent
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.toast
import kotlinx.android.synthetic.main.feedback_webview_activity.*
import timber.log.Timber
import javax.inject.Inject


class FeedbackActivity : AppCompatActivity() {

    companion object {
        private const val ARG_FEEDBACK_TYPE = "FEEDBACK_TYPE"
        private const val REQUEST_CODE_CHOOSE_FILE = 3

        fun createIntent(context: Context, feedbackType: FeedbackType = IN_APP_GENERIC) = context.intentFor<FeedbackActivity>().apply {
            putExtra(ARG_FEEDBACK_TYPE, feedbackType)
        }
    }

    @Inject lateinit var userProfile: UserProfile
    @Inject lateinit var localPreferences: LocalPreferences
    @Inject lateinit var tagManager: TagManager

    private lateinit var feedbackType: FeedbackType

    private val surveyUrl: String
        get() {

            val account: Account? = userProfile.getAccount()


            val email = account?.email ?: ""
            val customerId = userProfile.getAuthProfile()?.accountId ?: ""
            val loyaltyID: String = account?.loyaltyCard?.cardNumber ?: ""
            val batchId: String = Batch.User.getInstallationID() ?: ""

            val queryString = "appVersion=${BuildConfig.VERSION_NAME}&deviceType=${Build.MODEL}&osVersion=Android_${Build.VERSION.RELEASE}&idTel=$batchId&idClient=$customerId&email=$email&idFID=fid-$loyaltyID"

            return when {
                intent.hasExtra(ARG_FEEDBACK_TYPE) -> {
                    feedbackType = intent.getSerializableExtra(ARG_FEEDBACK_TYPE) as FeedbackType
                    "${BuildConfig.FEEDBACK_URL}/${feedbackType.urlSuffix}?$queryString"
                }

                intent.data != null -> {
                    val urlSuffix = intent.data.lastPathSegment
                    "${BuildConfig.FEEDBACK_URL}/$urlSuffix?$queryString"
                }

                else -> {
                    throw IllegalStateException("No URL provided for feedback")
                }
            }
        }

    /**
     * Client for webview, that will allow overriding URL on feedback complete
     */
    private val webviewClient: WebViewClient = object : WebViewClient() {

        override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
            val url = request?.url ?: return false
            when {
                url.isCallbackUrl() -> onSuccess()
                else -> openCustomTab(url)
            }

            return true
        }

        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
            super.onPageStarted(view, url, favicon)
            // FIX for old Android versions :
            // - shouldOverrideUrlLoading is not reached
            // - this method is reached after page is loaded
            // So on old Android devices, the user will wait for page to be loaded (~300ms) before the form is closed
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
                url?.let {
                    if (Uri.parse(it).isCallbackUrl()) {
                        onSuccess()
                    }
                }
            }
        }
    }

    /**
     * Callback to restitute the list of files chosen by user
     */
    var fileChooserCallback: ValueCallback<Array<Uri>>? = null

    /**
     * Chrome Client that will activate content loading progressbar
     */
    private val webChromeClient: WebChromeClient = object : WebChromeClient() {
        override fun onProgressChanged(view: WebView?, newProgress: Int) {
            super.onProgressChanged(view, newProgress)
            if (newProgress >= 100) {
                progress.go()
            } else {
                progress.show()
                progress.progress = newProgress
            }
        }

        override fun onShowFileChooser(webView: WebView?, filePathCallback: ValueCallback<Array<Uri>>, fileChooserParams: FileChooserParams?): Boolean {
            fileChooserCallback = filePathCallback

            val intent = fileChooserParams?.createIntent() ?: createFileChooserIntent()
            startActivityForResult(intent, REQUEST_CODE_CHOOSE_FILE)

            return true
        }
    }

    private fun manageFileSelectorResult(resultCode: Int, data: Intent?) {
        when (resultCode) {
            Activity.RESULT_OK -> {
                data?.data?.let { uri ->
                    fileChooserCallback?.onReceiveValue(arrayOf(uri))
                }
            }
            else -> Timber.w("File chooser failed with result $resultCode")
        }
        fileChooserCallback = null
    }

    /* ****************************************
     * Lifecycle
     * ****************************************/

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        overridePendingTransition(R.anim.slide_in_down_smooth, android.R.anim.fade_out)

        setContentView(R.layout.feedback_webview_activity)
        setSupportActionBar(findViewById(R.id.toolbar))
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        injector.appComponent().inject(this)

        initWebView()
        tagManager.sendFeedbackVisited()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            REQUEST_CODE_CHOOSE_FILE -> manageFileSelectorResult(resultCode, data)
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun initWebView() {
        webview.webViewClient = webviewClient
        webview.webChromeClient = webChromeClient
        webview.settings.apply {
            javaScriptEnabled = true
            allowFileAccess = true
        }
        webview.loadUrl(surveyUrl)
    }

    private fun onSuccess() {
        toast(R.string.feedback_callback_message)
        localPreferences.answeredBetaQuestion(feedbackType)
        finish()
    }


    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    override fun finish() {
        super.finish()
        overridePendingTransition(0, R.anim.slide_out_up_smooth)
    }
}

private fun Uri.isCallbackUrl() =
        host.contains("intermarche.com", true) && pathSegments.contains("feedback")
