package com.intermarche.moninter.ui.checkout

import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.util.Log
import android.view.MenuItem
import android.view.ViewGroup
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.data.analytics.TagManager
import com.intermarche.moninter.di.DaggerComponentInjector
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.shared.views.FooterCartView
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import timber.log.Timber
import javax.inject.Inject

abstract class CheckoutFlowActivity(layoutId: Int, val checkUserInActivity: Boolean = true) : BaseActivity(layoutId) {

    abstract var viewModel: CheckoutViewModel

    protected var footerView: FooterCartView? = null

    @Inject lateinit var tagManager: TagManager

    private var isOnForeground = true
    private var mustShowPopupInactivity = false

    companion object {
        const val LEAVE_FLOW_RESULT_CODE = 700
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (resultCode == LEAVE_FLOW_RESULT_CODE) {
            leaveFlow(LEAVE_FLOW_RESULT_CODE)
        }
        super.onActivityResult(requestCode, resultCode, data)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            injectAndInit(savedInstanceState)
            supportActionBar?.setDisplayHomeAsUpEnabled(true)
        } catch (e: DaggerComponentInjector.UninitializedComponent) {
            Timber.e(e, "Checkout component must be initialized first")
            goTo(ShoppingCartActivity.createIntent(this))
            finish()
            return
        }
    }

    override fun onPause() {
        super.onPause()
        isOnForeground = false
    }


    override fun onResume() {
        super.onResume()
        isOnForeground = true
        if (footerView?.isDisplayingCartSummary == true)
            viewModel.cartFooter().apply {
                footerView!!.update(viewModel.totalPayableLabel(), itemCountLabel)
            }
        mustShowPopupInactivity = viewModel.didUserSpendAnHourInTunnel()
        Timber.e(mustShowPopupInactivity.toString())
        if (checkUserInActivity && mustShowPopupInactivity) {
            showPopupInActivity()
        }
    }

    override fun onUserInteraction() {
        super.onUserInteraction()
        mustShowPopupInactivity = viewModel.didUserSpendAnHourInTunnel()
        Timber.e(mustShowPopupInactivity.toString())
        if (mustShowPopupInactivity && isOnForeground && checkUserInActivity) {
            showPopupInActivity()
        }

    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.checkout_menu_leave -> {
                leaveFlow(LEAVE_FLOW_RESULT_CODE)
                return true
            }
        }
        return super.onOptionsItemSelected(item)
    }

    abstract fun injectAndInit(savedInstanceState: Bundle?)

    protected fun leaveFlow(resultCode: Int = RESULT_CANCELED) {
        viewModel.tearDown()
        injector.releaseCheckoutComponent()
        setResult(resultCode)
        tagManager.sendAbortCheckout()
        finish()
    }

    protected fun initCheckoutFooter(actionNameResource: Int,
                                     isDisplayingCartSummary: Boolean,
                                     footerAction: () -> Unit) {
        findViewById<ViewGroup>(R.id.shopping_cart_footer)?.run {
            footerView = FooterCartView(this,
                                        actionNameResource = actionNameResource,
                                        isDisplayingCartSummary = isDisplayingCartSummary,
                                        actionCart = footerAction)
        }
    }

    private fun showPopupInActivity() {
        showAlertDialog {
            setTitle(getString(R.string.title_inactivity_tunel_popup))
            setMessage(getString(string.message_inactivity_tunel_popup))
            setCancelable(false)
            setPositiveButton("OK") { dialogInterface, _ ->
                dialogInterface.dismiss()
            }
            setOnDismissListener(DialogInterface.OnDismissListener {
                leaveFlow(LEAVE_FLOW_RESULT_CODE)
            })

        }
    }

}