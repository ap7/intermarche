package com.intermarche.moninter.ui.account.loyalty

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import android.util.AttributeSet
import android.view.View
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.LinearLayout
import android.widget.ProgressBar
import androidx.appcompat.app.AlertDialog
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.data.local.IntermarcheLocalPreferences
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.environmentswitch.UrlEnvConfig
import com.intermarche.moninter.ui.account.loyalty.LoyaltyFlowViewModel.FlowType.*
import com.intermarche.moninter.ui.account.loyalty.ToSWebView.OnScrollListener
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.ui.account.loyalty.LoyaltyCardActivationReceiver.Companion.ACTION_ACTIVATION_COLLAPSED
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
        const val IS_CARD_OPERATIONAL = "is_card_operational"
        fun createIntent(source: Context, isCardOperational: Boolean = false, isLinking: Boolean = false) = source.intentFor<LoyaltyTosActivity>().apply {
            putExtra(IS_LINKING_OPERATION, isLinking)
            putExtra(IS_CARD_OPERATIONAL, isCardOperational)
        }
    }

    //================================================
    // Fields
    //================================================

    @Inject override lateinit var viewModel: LoyaltyFlowViewModel
    @Inject lateinit var urlEnvConfig: UrlEnvConfig

    private val webView by bindView<ToSWebView>(R.id.loyalty_tos_webview)
    private val button by bindView<LoadingButton>(R.id.loyalty_tos_accept_button)
    private val loader by bindView<ProgressBar>(R.id.loyalty_tos_loader)
    private val errorLayout by bindView<LinearLayout>(R.id.loyalty_tos_error_layout)
    private var alertDialog: AlertDialog? = null
    private var isLinkingOperation = false
    private var isCardOperational = false
    private val compositeDisposable = CompositeDisposable()

    //================================================
    // Lifecycle
    //================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.signUpComponent().inject(this)
        super.onCreate(savedInstanceState)
        isLinkingOperation = intent?.getBooleanExtra(IS_LINKING_OPERATION, false) ?: false
        isCardOperational = intent?.getBooleanExtra(IS_CARD_OPERATIONAL, false) ?: false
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
            if (isCardOperational) {
                updateAccount()
            } else {
                activateCard()
            }
        }

        errorLayout.setOnClickListener { loadTermsOfUse() }
    }

    private fun startActivationAlarm() {
        val alarmManager: AlarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent: PendingIntent = PendingIntent.getBroadcast(this, 100, Intent().apply { action = ACTION_ACTIVATION_COLLAPSED }, 0)
        alarmManager.set(AlarmManager.ELAPSED_REALTIME, SystemClock.elapsedRealtime() + IntermarcheLocalPreferences.LS_ATTACHMENT_DELAY, pendingIntent)
    }

    private fun activateCard() {
        compositeDisposable += viewModel.activateLsCard()
                .doOnSubscribe { button.startAnimation() }
                .doFinally { button.revertAnimation() }
                .subscribe({
                    tagManager.sendLoyaltyTermsConfirmed(viewModel.flowType == CREATION)
                    goTo(LoyaltySuccessActivity.createIntent(this))
                    startActivationAlarm()
                }, { t ->
                    Timber.e(t)
                    alertDialog = showAlertDialog {
                        setTitle(string.loyalty_form_error_dialog_unkown_title)
                        setMessage(if (isLinkingOperation) string.loyalty_linking_error_dialog_unkown_msg else string.loyalty_form_error_dialog_unkown_msg)
                        setPositiveButton(string.ok) { dialog, _ -> dialog.dismiss() }
                    }
                })
    }

    private fun updateAccount() {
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
                                setMessage(if (isLinkingOperation) string.loyalty_linking_error_dialog_unkown_msg else string.loyalty_form_error_dialog_unkown_msg)
                                setPositiveButton(string.ok) { dialog, _ -> dialog.dismiss() }
                            }
                        }
                )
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

    override fun onOverScrolled(scrollX: Int, scrollY: Int, clampedX: Boolean, clampedY: Boolean) {
        super.onOverScrolled(scrollX, scrollY, clampedX, clampedY)
        if (clampedY && scrollY != 0) {
            scrollListener?.onBottomReached()
        }
    }
}
