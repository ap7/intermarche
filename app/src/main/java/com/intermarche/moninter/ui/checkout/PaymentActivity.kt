package com.intermarche.moninter.ui.checkout

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.databinding.DataBindingUtil
import android.os.Bundle
import android.support.design.widget.Snackbar
import android.support.v7.app.AlertDialog
import android.view.Menu
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.PaymentActivityBinding
import com.intermarche.moninter.domain.account.BillingAddress
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.tools.analytics.sendPaymentView
import com.intermarche.moninter.tools.analytics.sendPlaceOrder
import com.intermarche.moninter.ui.account.management.address.AccountEditBillingAddressActivity
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.rootView
import io.reactivex.disposables.CompositeDisposable
import javax.inject.Inject

class PaymentActivity : CheckoutFlowActivity(R.layout.payment_activity) {

    companion object {
        fun createIntent(source: Context) = source.intentFor<PaymentActivity>()

        private const val EDIT_ADDRESS_REQUEST_CODE = 1
        private const val ONLINE_PAYMENT_REQUEST_CODE = 2
    }

    //================================================
    // Fields
    //================================================

    @Inject lateinit var tagManager: TagManager
    @Inject override lateinit var viewModel: CheckoutViewModel
    @Inject lateinit var paymentViewModelFactory: PaymentViewModelFactory

    private lateinit var paymentViewModel: PaymentViewModel
    lateinit var viewManager: PaymentViewManager
    private val disposables = CompositeDisposable()
    private var dialog: AlertDialog? = null

    //================================================
    // Lifecycle
    //================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.checkoutComponent().inject(this)
        super.onCreate(savedInstanceState)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        initCheckoutFooter(actionNameResource = R.string.payment_footer_action,
                           isDisplayingCartSummary = false) { validate() }
        viewManager = PaymentViewManager(view = rootView,
                                         model = viewModel.paymentSummary(),
                                         defaultPaymentOption = viewModel.form.paymentMethod,
                                         paymentSelectionAction = {
                                             viewModel.form.paymentMethod = it
                                         },
                                         paymentCardSelectionAction = {
                                             viewModel.form.paymentCard = it
                                         })
        paymentViewModel = getViewModel { paymentViewModelFactory.supply(viewModel) }

        DataBindingUtil.bind<PaymentActivityBinding>(findViewById(R.id.payment_activity)).apply {
            viewModel = paymentViewModel
        }

        tagManager.sendPaymentView()
    }

    override fun onResume() {
        super.onResume()
        paymentViewModel.listener = paymentListener
    }

    override fun onPause() {
        dialog?.dismiss()
        disposables.clear()
        paymentViewModel.listener = null
        super.onPause()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (resultCode != Activity.RESULT_OK) return

        when (requestCode) {
            EDIT_ADDRESS_REQUEST_CODE -> {
                displaySnackbar(R.string.full_form_submit_success_message, Snackbar.LENGTH_LONG)
            }
            ONLINE_PAYMENT_REQUEST_CODE -> {
                data?.let { when(it.extras[PaymentWebViewActivity.PAYMENT_STATUS_PARAMETER]) {
                    PaymentStatus.SUCCESS -> goTo(OrderRecapActivity.createIntent(this))
                    else -> {displaySnackbar(R.string.error_operation_failed, Snackbar.LENGTH_LONG)}
                } }
            }
        }
    }

    override fun onSupportNavigateUp() = finish().let { true }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.checkout_menu, menu)
        return super.onCreateOptionsMenu(menu)
    }

    //================================================
    // Private methods
    //================================================

    private fun validate() {
        if (!paymentViewModel.validate()) return
        if (isPaymentValid()) {
            if (viewModel.isOnlinePayment()) placeOrderWithPayment()
            else placeOrder()
        }
    }

    private fun placeOrder() {
        disposables += viewModel.observePlacingOrder()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .doOnSubscribe { footerView?.startLoading() }
                .doFinally { footerView?.stopLoading() }
                .subscribe(
                        {
                            goTo(OrderRecapActivity.createIntent(this))
                        },
                        { throwable ->
                            val message = throwable.toCommonErrorStringRes()
                            displaySnackbar(view = rootView.findViewById(R.id.payment_snackbar_container),
                                            messageResId = message,
                                            duration = Snackbar.LENGTH_SHORT)
                        }
                )
        tagManager.sendPlaceOrder(viewModel.form.pickedDeliveryMethod)
    }

    private fun placeOrderWithPayment() {
        disposables += viewModel.observePlacingOrderWithPayment()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .doOnSubscribe { footerView?.startLoading() }
                .doFinally { footerView?.stopLoading() }
                .subscribe(
                        {
                            goTo(PaymentWebViewActivity.createIntent(this, viewModel.orderPaymentRedirection!!.url), ONLINE_PAYMENT_REQUEST_CODE)
                        },
                        { throwable ->
                            val message = throwable.toCommonErrorStringRes()
                            displaySnackbar(view = rootView.findViewById(R.id.payment_snackbar_container),
                                            messageResId = message,
                                            duration = Snackbar.LENGTH_SHORT)
                        }
                )
        tagManager.sendPlaceOrder(viewModel.form.pickedDeliveryMethod)
    }

    private fun isPaymentValid(): Boolean {
        val validationResult = viewModel.validatePaymentOption()
        val paymentCardResult = viewModel.validatePaymentCard().apply { viewManager.showCardSelectionError(!value) }
        return validationResult.value && paymentCardResult.value
    }

    /* *********************************************
     * Listener
     * *********************************************/
    private val paymentListener = object : PaymentViewModel.Listener {
        override fun onCashbackActivation(isActive: Boolean) {
            viewManager.updateCashbackActivation(isActive)
        }

        override fun onEditBillingAddress(address: BillingAddress) {
            goTo(AccountEditBillingAddressActivity.createIntent(this@PaymentActivity, address), EDIT_ADDRESS_REQUEST_CODE)
        }
    }
}