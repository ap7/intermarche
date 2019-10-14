package com.intermarche.moninter.ui.account.loyalty

import android.content.Context
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import android.util.AttributeSet
import android.view.View
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.LinearLayout
import android.widget.ProgressBar
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.data.analytics.TagManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.environmentswitch.UrlEnvConfig
import com.intermarche.moninter.ui.account.loyalty.LoyaltyFlowViewModel.FlowType.CREATION
import com.intermarche.moninter.ui.account.loyalty.ToSWebView.OnScrollListener
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.android.toHtmlSpanned
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.show
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber
import javax.inject.Inject


class LoyaltyTosActivity : LoyaltyFlowActivity(R.layout.loyalty_tos_activity), OnScrollListener {

    companion object {
        const val IS_LINKING_OPERATION = "is_linking_operation"
        fun createIntent(source: Context, isLinking: Boolean = false) = source.intentFor<LoyaltyTosActivity>().apply {
            putExtra(IS_LINKING_OPERATION, isLinking)
        }
    }

    //================================================
    // Fields
    //================================================

    @Inject override lateinit var viewModel: LoyaltyFlowViewModel
    @Inject lateinit var urlEnvConfig: UrlEnvConfig
    //@Inject lateinit var tagManager: TagManager

    private val webView by bindView<ToSWebView>(R.id.loyalty_tos_webview)
    private val button by bindView<LoadingButton>(R.id.loyalty_tos_accept_button)
    private val loader by bindView<ProgressBar>(R.id.loyalty_tos_loader)
    private val errorLayout by bindView<LinearLayout>(R.id.loyalty_tos_error_layout)
    private var alertDialog: AlertDialog? = null
    private var isLinkingOperation = false
    private val compositeDisposable = CompositeDisposable()

    //================================================
    // Lifecycle
    //================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.signUpComponent().inject(this)
        super.onCreate(savedInstanceState)
        isLinkingOperation = intent?.getBooleanExtra(IS_LINKING_OPERATION, false) ?: false
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                view.loadUrl(request.url.toString())
                return true
            }
        }

        loadTermsOfUse()
        initViews()
    }

    override fun onPause() {
        alertDialog?.dismiss()
        super.onPause()
    }

    override fun onStop() {
        compositeDisposable.clear()
        super.onStop()
    }

    override fun onDestroy() {
        button.dispose()
        super.onDestroy()
    }

    //================================================
    // WebView Scroll Listener
    //================================================

    override fun onBottomReached() {
        if (button.visibility != View.VISIBLE) button.show()
    }

    //================================================
    // Private
    //================================================

    private fun initViews() {
        button.setOnClickListener {
            compositeDisposable += viewModel.updateAccountWithLoyaltyInfo()
                    .subscribeOn(ItmSchedulers.io())
                    .observeOn(ItmSchedulers.mainThread())
                    .doOnSubscribe { button.startAnimation() }
                    .doFinally { button.revertAnimation() }
                    .subscribe(
                            {
                                tagManager.sendLoyaltyTermsConfirmed(viewModel.flowType == CREATION)

                                if (viewModel.userHasCardNumber())
                                    goTo(LoyaltySuccessActivity.createIntent(this))
                                else {
                                    goTo(LoyaltyActivity.createIntent(this))
                                    injector.releaseSignUpComponent()
                                }
                            },
                            { t ->
                                Timber.e(t)
                                alertDialog = showAlertDialog {
                                    setTitle(string.loyalty_form_error_dialog_unkown_title)
                                    setMessage(if (isLinkingOperation) R.string.loyalty_linking_error_dialog_unkown_msg else R.string.loyalty_form_error_dialog_unkown_msg)
                                    setPositiveButton(string.ok) { dialog, _ -> dialog.dismiss() }
                                }
                            }
                    )
        }

        errorLayout.setOnClickListener { loadTermsOfUse() }
    }

    private fun loadTermsOfUse() {
        compositeDisposable += viewModel.observeTermsOfService()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .doOnSubscribe {
                    loader.show()
                    errorLayout.hide()
                }
                .doOnSuccess { loader.hide() }
                .subscribe({ rawToS ->
                               webView.loadDataWithBaseURL(null, rawToS.toHtmlSpanned().toString(), "text/html", "utf-8", null)
                               webView.setOnScrollListener(this)
                           },
                           {
                               Timber.e("Failed to load Terms of service")
                               loader.hide()
                               errorLayout.show()
                           })
    }
}

class ToSWebView(context: Context?, attrs: AttributeSet? = null) : WebView(context, attrs) {

    interface OnScrollListener {
        fun onBottomReached()
    }

    private var scrollListener: OnScrollListener? = null

    fun setOnScrollListener(listener: OnScrollListener) {
        scrollListener = listener
    }

    override fun onScrollChanged(l: Int, t: Int, oldl: Int, oldt: Int) {
        super.onScrollChanged(l, t, oldl, oldt)
        val contentHeight = Math.round(computeVerticalScrollRange() * scaleY)
        val cutoff = contentHeight - height - 10
        if (scrollY >= cutoff) scrollListener?.onBottomReached()
    }
}
