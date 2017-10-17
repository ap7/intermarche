package com.intermarche.moninter.ui.account.loyalty

import android.R.anim
import android.content.Context
import android.os.Bundle
import android.support.v4.widget.NestedScrollView
import android.support.v7.app.AlertDialog
import android.view.View
import android.view.animation.Animation
import android.view.animation.Animation.AnimationListener
import android.view.animation.AnimationUtils
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.TextView
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.rx.plusAssign
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber
import javax.inject.Inject


class LoyaltyTosActivity : LoyaltyFlowActivity(R.layout.loyalty_tos_activity) {

    companion object {
        fun createIntent(source: Context) = source.intentFor<LoyaltyTosActivity>()
    }

    @Inject override lateinit var viewModel: LoyaltyViewModel

    private val webView by bindView<WebView>(R.id.loyalty_tos_webview)
    private val scrollView by bindView<NestedScrollView>(R.id.loyalty_tos_scrollview)
    private val button by bindView<LoadingButton>(R.id.loyalty_tos_accept_button)
    private val msg by bindView<TextView>(R.id.loyalty_tos_msg)
    private var alertDialog: AlertDialog? = null

    private val compositeDisposable = CompositeDisposable()

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.signUpComponent().inject(this)
        super.onCreate(savedInstanceState)
        setSupportActionBar(findViewById(R.id.loyalty_toolbar))
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        //TODO Delete after including TOS real URL
        webView.settings.javaScriptEnabled = true
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                view.loadUrl(request.url.toString())
                return true
            }
        }

        webView.loadUrl(BuildConfig.TOS_BASE_URL)

        val fadeInAnimation = getFadeInAnimation()

        scrollView.setOnScrollChangeListener { v: NestedScrollView, _: Int, scrollY: Int, _: Int, _: Int ->

            val view = v.getChildAt(v.childCount - 1) as View
            val diff = view.bottom - (v.height + scrollY)

            if (diff == 0 && button.visibility != View.VISIBLE) {
                button.startAnimation(fadeInAnimation)
                msg.startAnimation(fadeInAnimation)
            }
        }

        button.setOnClickListener {
            compositeDisposable += viewModel.updateAccountWithLoyaltyInfo()
                    .subscribeOn(ItmSchedulers.io())
                    .observeOn(ItmSchedulers.mainThread())
                    .doOnSubscribe { button.startAnimation() }
                    .doFinally { button.revertAnimation() }
                    .subscribe(
                            {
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
                                    setTitle(R.string.loyalty_form_error_dialog_unkown_title)
                                    setMessage(R.string.loyalty_form_error_dialog_unkown_msg)
                                    setPositiveButton(android.R.string.ok) { dialog, _ -> dialog.dismiss() }
                                }
                            }
                    )
        }
    }

    private fun getFadeInAnimation(): Animation? {
        return AnimationUtils.loadAnimation(this, anim.fade_in).apply {
            fillAfter = true
            setAnimationListener(object : AnimationListener {

                override fun onAnimationStart(p0: Animation?) {
                    button.visibility = View.VISIBLE
                    msg.visibility = View.VISIBLE
                }

                override fun onAnimationRepeat(p0: Animation?) {}
                override fun onAnimationEnd(p0: Animation?) {}
            })
        }
    }

    override fun onPause() {
        alertDialog?.dismiss()
        super.onPause()
    }

    override fun onStop() {
        compositeDisposable.dispose()
        super.onStop()
    }

    override fun onDestroy() {
        button.dispose()
        super.onDestroy()
    }
}