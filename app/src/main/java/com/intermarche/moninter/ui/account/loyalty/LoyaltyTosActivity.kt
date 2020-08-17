package com.intermarche.moninter.ui.account.loyalty

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import android.util.AttributeSet
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.LinearLayout
import android.widget.ProgressBar
import androidx.appcompat.app.AlertDialog
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.data.local.IntermarcheLocalPreferences
import com.intermarche.moninter.domain.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.environmentswitch.UrlEnvConfig
import com.intermarche.moninter.ui.account.activation.EmailActivationActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyCardActivationReceiver.Companion.ACTION_ACTIVATION_COLLAPSED
import com.intermarche.moninter.ui.account.loyalty.LoyaltyFlowViewModel.FlowType.CREATION
import com.intermarche.moninter.ui.account.loyalty.LoyaltyFlowViewModel.FlowType.LINKING
import com.intermarche.moninter.ui.account.loyalty.LoyaltyFlowViewModel.FlowType.LS_CARD_FLOW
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
        private const val CARD_CREATION_SCREEN_NAME = "creation_carte_fid_cgu_carte_fid"
        private const val CARD_LINKING_SCREEN_NAME = "rattachement_carte_fid_cgu_carte_fid"
        fun createIntent(source: Context) = source.intentFor<LoyaltyTosActivity>()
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
    private var cardConflict = false
    private var isCardOperational = false
    private val compositeDisposable = CompositeDisposable()

    //================================================
    // Lifecycle
    //================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.signUpComponent().inject(this)
        super.onCreate(savedInstanceState)
        isLinkingOperation = viewModel.flowType !is CREATION
        isCardOperational = viewModel.flowType is LINKING
        cardConflict = viewModel.userHasCardNumber()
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

    override fun onResume() {
        initScreenTagName()
        super.onResume()
    }

    //================================================
    // WebView Scroll Listener
    //================================================

    override fun onBottomReached() {
        enableButton()
    }

    private fun enableButton() {
        button.isEnabled = true
        button.alpha = 1F
    }

    //================================================
    // Private
    //================================================

    private fun initViews() {
        button.setOnClickListener {
            if (viewModel.userHasCardNumber()) {
                showConflictLoyatyDialog()
            } else {
                var eventLabel = getString(R.string.op_card)
                when (val localFlowType = viewModel.flowType) {
                    is CREATION -> {
                        updateAccount()
                    }
                    is LINKING -> {
                        updateAccount()
                    }
                    is LS_CARD_FLOW -> {
                        eventLabel = getString(R.string.ls_card)
                        if (localFlowType.withAccountCreation) {
                            updateAccount()
                        } else {
                            activateCard(attach = true)
                        }
                    }
                }
                tagManager.tagEvent(this, getString(R.string.interaction_loyalty_cgu_validate), eventLabel)

            }
        }

        errorLayout.setOnClickListener { loadTermsOfUse() }
    }

    private fun initScreenTagName() {
        screenName = if (viewModel.flowType is CREATION) {
            CARD_CREATION_SCREEN_NAME
        } else CARD_LINKING_SCREEN_NAME
    }


    private fun startActivationAlarm() {
        val alarmManager: AlarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent: PendingIntent = PendingIntent.getBroadcast(this, 100, Intent().apply { action = ACTION_ACTIVATION_COLLAPSED }, 0)
        alarmManager.set(AlarmManager.ELAPSED_REALTIME, SystemClock.elapsedRealtime() + IntermarcheLocalPreferences.LS_ATTACHMENT_DELAY, pendingIntent)
    }

    private fun activateCard(attach: Boolean = true) {
        compositeDisposable += viewModel.activateLsCard(attach)
                .doOnSubscribe { button.startAnimation() }
                .doFinally { button.revertAnimation() }
                .subscribe({
                               onActivateCard(attach)
                           }, { t ->
                               Timber.e(t)
                               onErrorLinkingCard(t)
                           })
    }

    private fun onActivateCard(attach: Boolean) {
        goTo(LoyaltySuccessActivity.createIntent(this))
        if (attach) {
            startActivationAlarm()
        }
    }

    private fun onErrorLinkingCard(throwable: Throwable) {
        Timber.e(throwable)
        if (throwable is UserNotConnectedException) leaveFlow()
        alertDialog = showAlertDialog {
            setTitle(string.loyalty_form_error_dialog_unkown_title)
            setMessage(if (isLinkingOperation) string.loyalty_linking_error_dialog_unkown_msg else string.loyalty_form_error_dialog_unkown_msg)
            setPositiveButton(string.ok) { dialog, _ -> dialog.dismiss() }
        }
    }

    private fun updateAccount() {
        compositeDisposable += viewModel.updateAccountWithLoyaltyInfo()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .doOnSubscribe { button.startAnimation() }
                .doFinally { button.revertAnimation() }
                .subscribe(
                        {
                            tagManager.sendLoyaltyTermsConfirmed(viewModel.flowType is CREATION)
                            if (viewModel.userHasCardNumber())
                                goTo(LoyaltySuccessActivity.createIntent(this))
                            else {
                                leaveFlow()
                            }
                        },
                        { t ->
                            Timber.e(t)
                            onErrorLinkingCard(t)
                        }
                )
    }

    private fun showConflictLoyatyDialog() {
        tagManager.tagScreenView(this, getString(R.string.screen_sscard_has_card_choice))
        showAlertDialog {
            setTitle(R.string.card_conflit_title_alert)
            setMessage(if (isCardOperational) R.string.card_conflit_msg_opreational_alert else R.string.card_conflit_msg_ls_alert)
            setPositiveButton(R.string.card_conflit_attach_card) { dialogInterface, _ ->
                if (isCardOperational) {
                    dialogInterface.dismiss()
                    updateAccount()
                } else {
                    compositeDisposable += viewModel.removeLoyaltyCard()
                            .subscribeOn(ItmSchedulers.io())
                            .observeOn(ItmSchedulers.mainThread())
                            .andThen(viewModel.activateLsCard(true))
                            .subscribe({
                                           tagManager.tagEvent(this@LoyaltyTosActivity, getString(R.string.interaction_loyalty_new_card), if (isCardOperational) getString(R.string.op_card) else getString(R.string.ls_card),eventPageName = getString(R.string.screen_sscard_has_card_choice))
                                           onActivateCard(true)
                                       }, {
                                           onErrorLinkingCard(it)
                                       })
                }

            }
            setNegativeButton(R.string.card_conflit_keep_card) { dialogInterface, _ ->
                tagManager.tagEvent(this@LoyaltyTosActivity, getString(R.string.interaction_loyalty_new_card), if (isCardOperational) getString(R.string.op_card) else getString(R.string.ls_card))
                if (isCardOperational) {
                    dialogInterface.dismiss()
                    leaveFlow()
                } else {
                    if (viewModel.flowType is LS_CARD_FLOW) {
                        (viewModel.flowType as LS_CARD_FLOW).isActivationOnly = true
                    }
                    activateCard(false)
                }

            }
        }
    }

    private fun leaveFlow() {
        injector.releaseSignUpComponent()
        compositeDisposable.clear()
        if (viewModel.flowType.withAccountCreation) {
            val isLsCardFlow = LocalFeatureFlipping.isFeatureLsCardEnabled() && viewModel.flowType is LS_CARD_FLOW
            goTo(EmailActivationActivity.createFirstStepIntent(this, viewModel.getUserEmail(), isLsCardFlow))
            finishAffinity()
        } else {
            goTo(LoyaltyActivity.createIntent(this))
            finish()
        }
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
