package com.intermarche.moninter.ui.checkout.payment

import android.app.Activity
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP
import android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.Menu
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.databinding.ViewDataBinding
import androidx.databinding.library.baseAdapters.BR
import androidx.lifecycle.Observer
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.analytics.trackers.google.CHECKOUT_STEP.PAIMENT
import com.intermarche.moninter.data.network.checkout.OnlinePaymentNotSupportedException
import com.intermarche.moninter.data.network.checkout.RefusedPaymentException
import com.intermarche.moninter.data.util.toSlugify
import com.intermarche.moninter.domain.UnavailableServiceException
import com.intermarche.moninter.domain.checkout.CBPaymentStatus
import com.intermarche.moninter.domain.checkout.CBPaymentStatus.ERROR
import com.intermarche.moninter.domain.checkout.CBPaymentStatus.FAIL
import com.intermarche.moninter.domain.checkout.CBPaymentStatus.FAIL_SECURITY
import com.intermarche.moninter.domain.checkout.CBPaymentStatus.SUCCESS
import com.intermarche.moninter.domain.checkout.CBPaymentStatus.TIMEOUT
import com.intermarche.moninter.domain.checkout.newcheckout.OrderResponse.OrderStatus.SENT_BO
import com.intermarche.moninter.domain.order.*
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig.isNetworkErrorCodeDisplayEnabled
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.tools.wording.WordingServiceImp
import com.intermarche.moninter.ui.AlertDialogHelper
import com.intermarche.moninter.ui.account.management.address.AccountEditBillingAddressActivity
import com.intermarche.moninter.ui.cart.view.ShoppingCartStockChangedDialogFragment
import com.intermarche.moninter.ui.checkout.CheckoutFlowActivity
import com.intermarche.moninter.ui.checkout.CheckoutViewModel
import com.intermarche.moninter.ui.checkout.delivery.DeliveryMethodsActivity
import com.intermarche.moninter.ui.checkout.recap.OrderRecapActivity
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.utils.error.toCommonErrorString
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.*
import io.reactivex.disposables.CompositeDisposable
import javax.inject.Inject

class PaymentActivity : CheckoutFlowActivity(
        if (FeatureFlippingConfig.isMkpV2Enabled()) R.layout.payment_activity
        else R.layout.payment_activity_premkpv2
), DialogInterface.OnDismissListener {


    override var id: Int? = null
    override var screenNamesList: List<String>? = listOf(javaClass.simpleName)

    companion object {
        fun createIntent(source: Context) = source.intentFor<PaymentActivity>()

        private const val EDIT_ADDRESS_REQUEST_CODE = 1
        private const val ONLINE_PAYMENT_REQUEST_CODE = 2

        const val PAYLINE_ORDER_SUCCESS_ACTION = "PAYLINE_ORDER_SUCCESS_ACTION"
        const val PAYLINE_ERROR_INVALID_SNAPSHOT_ACTION = "PAYLINE_ERROR_INVALID_SNAPSHOT_ACTION"
        const val PAYLINE_ERROR_MEAN_OF_PAYMENT_ACTION = "PAYLINE_ERROR_MEAN_OF_PAYMENT_ACTION"
        const val PAYLINE_ERROR_SESSION_EXPIRED_ACTION = "PAYLINE_ERROR_SESSION_EXPIRED_ACTION"
        const val PAYLINE_TOKEN_PARAMETER_NAME = "token"
    }

    /* ****************** */
    /*       Fields       */
    /* ****************** */

    @Deprecated("")
    @Inject override lateinit var viewModel: CheckoutViewModel
    @Inject lateinit var paymentViewModelFactory: PaymentViewModelFactory

    private val paymentViewModel: PaymentViewModel by viewModels<PaymentViewModel> { paymentViewModelFactory }
    private val bindings by bind<ViewDataBinding>(R.id.payment_activity)

    private val disposables = CompositeDisposable()
    private var dialog: AlertDialog? = null

    /* ******************* */
    /*      Lifecycle      */
    /* ******************* */

    override fun injectAndInit(savedInstanceState: Bundle?) {
        injector.checkoutComponent().inject(this)
        if (paymentViewModel.isOldFooter) {
            initCheckoutFooter(actionNameResource = R.string.payment_footer_action,
                               isDisplayingCartSummary = false) { paymentViewModel.order() }
            paymentViewModel.isLoading.observe(this, Observer {
                if (it) footerView?.startLoading() else footerView?.stopLoading()
            })
        }

        bindings.setVariable(BR.viewModel, paymentViewModel)
        bindings.lifecycleOwner = this

        paymentViewModel.sendPaymentViewTagBundle?.let {
            tagManager.sendPaymentView(it.first, it.second, it.third)
        }

        paymentViewModel.actionOpenActivity.observe(this, Observer {
            when (it) {
                PaymentViewModel.ActivityType.EDIT_BILLING_ADDRESS ->
                    paymentViewModel.billingAddressViewModel.get()?.rawAddress?.let {
                        goTo(AccountEditBillingAddressActivity.createIntent(this, it), EDIT_ADDRESS_REQUEST_CODE)
                    }
                PaymentViewModel.ActivityType.ORDER_RECAP -> {
                    if (!FeatureFlippingConfig.isMkpV2Enabled()) {
                        tagManager.sendOrderConfirmation(orderId = paymentViewModel.orderRecapUseCase.getItmOrderId()
                                ?: "",
                                                         totalPrice = paymentViewModel.totalCommandUseCase.totalPayableValue)
                    }
                    goTo(OrderRecapActivity.createIntent(this))
                }
                PaymentViewModel.ActivityType.PAYLINE_WEBVIEW -> {
                    paymentViewModel.saveLastCheckoutData()
                    openCustomTab(Uri.parse(paymentViewModel.paymentRedirectionUrl))
                }

                PaymentViewModel.ActivityType.PAYMENT_WEBVIEW -> paymentViewModel.paymentRedirectionUrl?.let {
                    goTo(PaymentWebViewActivity.createIntent(this,
                                                             it, paymentViewModel.isCashbackUsed()),
                         ONLINE_PAYMENT_REQUEST_CODE)
                }

                null -> {
                }
            }
            paymentViewModel.actionOpenActivity.postValue(null)
        })

        paymentViewModel.actionOpenUrl.observe(this, Observer {
            if (it != null) {
                openCustomTab(it)
                paymentViewModel.actionOpenUrl.postValue(null)
            }

        })

        paymentViewModel.actionShowExceptionDialog.observe(this, Observer {
            if (it != null) {
                showBusinessExceptionDialog(it)
                paymentViewModel.actionShowExceptionDialog.value = null
            }

        })

        paymentViewModel.actionHandleOrderError.observe(this) { handleError(it) }

        paymentViewModel.eventPlaceOrder.observe(this, Observer {
            if (it) {
                tagGaPayementEvent()
                tagManager.sendPlaceOrder()
                paymentViewModel.eventPlaceOrder.value = false
            }

        })

        manageTags()
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        intent?.let {

            when (it.action) {
                PAYLINE_ORDER_SUCCESS_ACTION -> {
                    if (paymentViewModel.isOnlinePaymentRequested) {
                        paymentViewModel.onlinePaymentDone()
                    } else {
                        displaySnackbar(string.payment_validation_error_drop)
                    }
                }

                PAYLINE_ERROR_INVALID_SNAPSHOT_ACTION -> {
                    showErrorDialog(titleRes = string.payment_validation_error_invalid_snapshot_title,
                                    bodyRes = string.payment_validation_error_invalid_snapshot_desc)
                }

                PAYLINE_ERROR_MEAN_OF_PAYMENT_ACTION -> {
                    showErrorDialog(titleRes = string.payment_validation_error_mean_of_payment_title,
                                    bodyRes = string.payment_validation_error_mean_of_payment_desc)
                }

                PAYLINE_ERROR_SESSION_EXPIRED_ACTION -> {
                    showErrorDialog(titleRes = string.payment_validation_error_session_expired_title,
                                    bodyRes = string.payment_validation_error_session_expired_desc)
                }

                else -> displaySnackbar(string.payment_validation_error_drop)
            }
        }
    }

    private fun showErrorDialog(titleRes: Int, bodyRes: Int) {
        dialog = showAlertDialog {
            setTitle(titleRes)
            setMessage(bodyRes)
            setPositiveButton(string.ok) { dialogInterface, _ ->
                dialogInterface.dismiss()
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode != Activity.RESULT_OK) return

        when (requestCode) {
            EDIT_ADDRESS_REQUEST_CODE -> {
                displaySnackbar(R.string.full_form_submit_success_message, Snackbar.LENGTH_LONG)
            }
            ONLINE_PAYMENT_REQUEST_CODE -> {
                data?.let {
                    val status = it.extras?.get(PaymentWebViewActivity.PAYMENT_STATUS_PARAMETER) as CBPaymentStatus
                    Log.d("testPAYBOX", "PaymentAct::onActResult: status; $status, ordierId: ${it.extras?.getString(PaymentWebViewActivity.PAYMENT_ORDER_ID_PARAMETER)}")
                    when (status) {
                        SUCCESS -> paymentViewModel.onPayboxPaymentDone(it.extras?.getString(PaymentWebViewActivity.PAYMENT_ORDER_ID_PARAMETER))
                        FAIL_SECURITY,
                        FAIL,
                        TIMEOUT,
                        ERROR
                        -> displayPaymentErrorDialog(status)
                        else -> {
                            displaySnackbar(R.string.error_operation_failed, Snackbar.LENGTH_LONG)
                        }
                    }
                }
            }
        }
    }


    override fun onResume() {
        tagContext.updateCheckoutStep(PAIMENT)
        super.onResume()
    }

    override fun onPause() {
        dialog?.dismiss()
        disposables.clear()
        super.onPause()
    }

    override fun onSupportNavigateUp(): Boolean {
        tagManager.sendCancelPaiement()
        return finish().let { true }
    }

    override fun onBackPressed() {
        tagManager.sendCancelPaiement()
        super.onBackPressed()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.checkout_menu, menu)
        return super.onCreateOptionsMenu(menu)
    }

    /* ***************** */
    /*      Private      */
    /* ***************** */

    private fun tagGaPayementEvent() {
        tagManager.tagEvent(this, appellant = getString(R.string.interaction_checkout_loyalty_used), eventLabel = paymentViewModel.cashbackAmount.toString())
        tagManager.tagEvent(this, appellant = getString(R.string.interaction_checkout_voucher_used), eventLabel = paymentViewModel.vouchersAmount.toString())
        tagManager.tagEvent(this, appellant = getString(R.string.interaction_checkout_discount_code_used), eventLabel = paymentViewModel.discountAmount.toString())
    }

    private fun handleError(throwable: Throwable) {
        when (throwable) {
            is UnavailableProductException -> {
                dialog = displayUnsynchronizedCartDialog {
                    leaveFlow(LEAVE_FLOW_RESULT_CODE)
                }
            }
            is StockChangedProductsCheckout -> {
                ShoppingCartStockChangedDialogFragment.newInstance(paymentViewModel.getCheckoutStockChangedProducts(throwable.productsId))
                        .show(supportFragmentManager, this::class.java.simpleName)

            }

            is UnavailableTimeSlotException -> {
                handleUnavailableTimeSlot()
            }

            is LoyaltyBalanceExceededException -> {
                handelLoyaltyExceedError()
            }

            is MaxVolumeExceededException -> {
                handleMaxVolumeExceededException(throwable.formatMaxVolume())
            }

            is MaxAmountExceededException -> {
                handleMaxAmountExceededException(throwable.maxAmount)
            }

            is MinAmountNotReachedException -> {
                handleMinAmountReachedException(throwable.minAmount)
            }

            is OnlinePaymentNotSupportedException -> {
                showErrorDialog(titleRes = string.payment_validation_error_mean_of_payment_title,
                                bodyRes = string.payment_validation_error_mean_of_payment_desc)
            }

            is RefusedPaymentException, is OnlinePaymentUnavailableException -> {
                showErrorDialog(titleRes = string.payment_validation_error_invalid_snapshot_title,
                                bodyRes = string.payment_validation_error_invalid_snapshot_desc)
            }

            is UnavailableServiceException -> {
                goTo(HomeActivity.createIntent(this).apply {
                    action = HomeActivity.SHOW_CHECK_ORDER_STATUS_POPUP
                })
            }

            is OrderErrorNeedReturnToCart -> {
                if (throwable.needToBeTracked) {
                    CrashlyticsExceptionReporter.reportNotFatalException(throwable.throwable, PaymentActivity::class.simpleName.toString())
                }
                displaySnackbar(actionResId = string.error_checkout_common_cta,
                                snackbarType = SnackbarType.ERROR,
                                action = {
                                    leaveFlow(LEAVE_FLOW_RESULT_CODE)
                                },
                                message = throwable.toCommonErrorString(resources = resources, isWriteOperation = true),
                                duration = Snackbar.LENGTH_INDEFINITE)
            }

            else -> {
                handleCommonError(throwable.cause ?: throwable)
            }
        }
    }

    private fun handleCommonError(throwable: Throwable) {
        if (isNetworkErrorCodeDisplayEnabled()) {
            displaySnackbar(message = throwable.toCommonErrorString(resources = resources, isWriteOperation = true),
                            duration = Snackbar.LENGTH_SHORT)
        } else {
            legacyMessage(throwable)
        }
    }

    private fun legacyMessage(throwable: Throwable) {
        val message = throwable.toCommonErrorStringRes(true)
        displaySnackbar(messageResId = message,
                        duration = Snackbar.LENGTH_SHORT)
    }

    private fun handleUnavailableTimeSlot() {
        dialog = showAlertDialog {
            setTitle(R.string.payment_slot_error_dialog_title)
            setMessage(resources.getString(R.string.payment_slot_error_dialog_msg))
            setCancelable(false)
            setPositiveButton(R.string.payment_slot_error_dialog_positive) { dialog, _ ->
                dialog.dismiss()
                goTo(Intent(this@PaymentActivity, DeliveryMethodsActivity::class.java).apply {
                    addFlags(FLAG_ACTIVITY_CLEAR_TOP)
                    addFlags(FLAG_ACTIVITY_SINGLE_TOP)
                    action = DeliveryMethodsActivity.ACTION_REFRESH_STEP_ONE
                })
            }
        }
    }

    private fun handelLoyaltyExceedError() {
        dialog = showAlertDialog {
            setTitle(R.string.information)
            setMessage(WordingServiceImp.getStringByName("loyalty_exceed_error_dialog_message"))
            setPositiveButton(R.string.ok) { dialog, _ ->
                dialog.dismiss()
                paymentViewModel.resetCashback()
                paymentViewModel.scrollToCashback()
            }
        }
    }

    private fun handleMaxVolumeExceededException(maxVolumeValue: String) {
        dialog = showAlertDialog {
            setTitle(R.string.information)
            setMessage(getString(R.string.payment_max_volume_dialog_error_msg, maxVolumeValue))
            setPositiveButton(R.string.ok) { dialog, _ ->
                dialog.dismiss()
                leaveFlow(LEAVE_FLOW_RESULT_CODE)
            }
        }
    }

    private fun handleMaxAmountExceededException(maxAmount: Double) {
        dialog = showAlertDialog {
            setTitle(R.string.information)
            setMessage(getString(R.string.payment_max_amount_dialog_error_msg, PriceFormatter.format(price = maxAmount)))
            setPositiveButton(R.string.ok) { dialog, _ ->
                dialog.dismiss()
                leaveFlow(LEAVE_FLOW_RESULT_CODE)
            }
        }
    }

    private fun handleMinAmountReachedException(minAmount: Double) {
        dialog = showAlertDialog {
            setTitle(R.string.information)
            setMessage(getString(R.string.payment_min_amount_dialog_error_msg, PriceFormatter.format(price = minAmount)))
            setPositiveButton(R.string.ok) { dialog, _ ->
                dialog.dismiss()
                leaveFlow(LEAVE_FLOW_RESULT_CODE)
            }
        }
    }

    private fun displayPaymentErrorDialog(status: CBPaymentStatus) {
        dialog = AlertDialogHelper(this)
                .setTitle(getPaymentDialogTitle(status))
                .setMessage(getPaymentDialogMessage(status))
                .setPositiveButton(R.string.ok) { dialog, _ -> dialog.dismiss() }
                .show()
    }

    private fun getPaymentDialogTitle(status: CBPaymentStatus): Int {
        return when (status) {
            FAIL_SECURITY -> R.string.payment_error_dialog_title_ko_security
            FAIL -> R.string.payment_error_dialog_title_ko
            TIMEOUT -> R.string.payment_error_dialog_title_timeout
            ERROR -> R.string.payment_error_dialog_title_error
            else -> R.string.payment_error_dialog_title_error
        }
    }

    private fun getPaymentDialogMessage(status: CBPaymentStatus): Int {
        return when (status) {
            FAIL_SECURITY -> R.string.payment_error_dialog_desc_ko_security
            FAIL -> R.string.payment_error_dialog_desc_ko
            TIMEOUT -> R.string.payment_error_dialog_desc_timeout
            ERROR -> R.string.payment_error_dialog_desc_error
            else -> R.string.payment_error_dialog_desc_error
        }
    }

    override fun onDismiss(dialog: DialogInterface?) {
        //in case of stock partiel
        leaveFlow(LEAVE_FLOW_RESULT_CODE)
    }

    /***************
     *   Tags
     ***************/
    private fun manageTags() {

        paymentViewModel.orderSuccess.observe(this, Observer {
            it?.orders?.filter { it.seller.id != ITM_SELLER_ID }?.map { order ->
                val isSuccess = order.status == SENT_BO
                tagManager.tagEvent(this, getString(string.interaction_mkp_payment_state), (if (isSuccess) getString(string.interaction_success) else getString(string.interaction_error)) + "::${order.seller.name?.toSlugify()}")
            }
        })

        paymentViewModel.orderFailed.observe(this, Observer {
            if (it is UnavailableServiceException) {
                tagManager.tagEvent(this, getString(string.interaction_mkp_payment_state), getString(string.interaction_timeout))
            }
        })
    }
}
