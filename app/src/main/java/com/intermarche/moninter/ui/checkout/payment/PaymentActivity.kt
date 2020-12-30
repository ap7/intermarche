package com.intermarche.moninter.ui.checkout.payment

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.Intent.ACTION_VIEW
import android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP
import android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import androidx.appcompat.app.AlertDialog
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.analytics.trackers.google.CHECKOUT_STEP.PAIMENT
import com.intermarche.moninter.databinding.PaymentActivityBinding
import com.intermarche.moninter.domain.account.BillingAddress
import com.intermarche.moninter.domain.checkout.CBPaymentStatus
import com.intermarche.moninter.domain.checkout.CBPaymentStatus.ERROR
import com.intermarche.moninter.domain.checkout.CBPaymentStatus.FAIL
import com.intermarche.moninter.domain.checkout.CBPaymentStatus.FAIL_SECURITY
import com.intermarche.moninter.domain.checkout.CBPaymentStatus.SUCCESS
import com.intermarche.moninter.domain.checkout.CBPaymentStatus.TIMEOUT
import com.intermarche.moninter.domain.checkout.OrderRecap
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig.isNetworkErrorCodeDisplayEnabled
import com.intermarche.moninter.domain.loyalty.LoyaltyBalanceExceededException
import com.intermarche.moninter.domain.loyalty.MaxVolumeExceededException
import com.intermarche.moninter.domain.loyalty.UnavailableProductException
import com.intermarche.moninter.domain.loyalty.UnavailableTimeSlotException
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.PaymentValidationActivity
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.tools.wording.WordingServiceImp
import com.intermarche.moninter.ui.AlertDialogHelper
import com.intermarche.moninter.ui.account.management.address.AccountEditBillingAddressActivity
import com.intermarche.moninter.ui.checkout.CheckoutFlowActivity
import com.intermarche.moninter.ui.checkout.CheckoutViewModel
import com.intermarche.moninter.ui.checkout.delivery.DeliveryMethodsActivity
import com.intermarche.moninter.ui.checkout.OrderRecapActivity
import com.intermarche.moninter.ui.checkout.payment.PaymentViewModel.Listener
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.utils.error.toCommonErrorString
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber
import javax.inject.Inject

class PaymentActivity : CheckoutFlowActivity(R.layout.payment_activity) {

    override var id: Int? = null
    override var screenNamesList: List<String>? = listOf(javaClass.simpleName)

    companion object {
        fun createIntent(source: Context) = source.intentFor<PaymentActivity>()

        fun createIntent(source: Context, commandId: String) = source.intentFor<PaymentActivity>().apply {
            putExtra(PAYLINE_PAYMENT_COMMAND_ID, commandId)
        }

        private const val EDIT_ADDRESS_REQUEST_CODE = 1
        private const val ONLINE_PAYMENT_REQUEST_CODE = 2

        const val PAYLINE_PAYMENT_COMMAND_ID = "payline-payment-command-id"
        const val PAYLINE_TOKEN_PARAMETER_NAME = "token"
    }

    /* ****************** */
    /*       Fields       */
    /* ****************** */

    @Inject override lateinit var viewModel: CheckoutViewModel
    @Inject lateinit var paymentViewModelFactory: PaymentViewModelFactory

    private lateinit var paymentViewModel: PaymentViewModel
    private val bindings by bind<PaymentActivityBinding>(R.id.payment_activity)

    lateinit var viewManager: PaymentViewManager
    private val disposables = CompositeDisposable()
    private var dialog: AlertDialog? = null

    //To check that it's the same screen that made the payment request
    private var isOnlinePaymentRequested : Boolean = false

    /* ******************* */
    /*      Lifecycle      */
    /* ******************* */

    override fun injectAndInit(savedInstanceState: Bundle?) {
        injector.checkoutComponent().inject(this)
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

        bindings.viewModel = paymentViewModel

        viewModel.form.pickedSlot?.let { (method, timeSlot) ->
            tagManager.sendPaymentView(method, timeSlot, viewModel.form.orderPhoneOptin)
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        intent?.let {
            it.getStringExtra(PAYLINE_PAYMENT_COMMAND_ID)?.let {
                if (isOnlinePaymentRequested) {
                    viewModel.orderRecap = OrderRecap(it, viewModel.orderPaymentRedirection!!.cartItemsSnap, viewModel.orderPaymentRedirection!!.cartId)
                    orderWasPaid()
                } else {
                    displaySnackbar(string.payment_validation_error_drop)
                }
            }

            if (it.action == PaymentValidationActivity.ACTION_PAYMENT_RETRY){
                displaySnackbar(string.payment_validation_error_retry, Snackbar.LENGTH_LONG)
            }
        }
    }

    override fun onResume() {
        tagContext.updateCheckoutStep(PAIMENT)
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
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != Activity.RESULT_OK) return

        when (requestCode) {
            EDIT_ADDRESS_REQUEST_CODE -> {
                displaySnackbar(R.string.full_form_submit_success_message, Snackbar.LENGTH_LONG)
            }
            ONLINE_PAYMENT_REQUEST_CODE -> {
                data?.let {
                    val status = it.extras?.get(PaymentWebViewActivity.PAYMENT_STATUS_PARAMETER) as CBPaymentStatus
                    when (status) {
                        SUCCESS -> orderWasPaid()
                        FAIL_SECURITY,
                        FAIL,
                        TIMEOUT,
                        ERROR -> displayPaymentErrorDialog(status)
                        else -> {
                            displaySnackbar(R.string.error_operation_failed, Snackbar.LENGTH_LONG)
                        }
                    }
                }
            }
        }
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

    private fun validate() {
        if (!paymentViewModel.validate()) return
        if (FeatureFlippingConfig.isMaxPaymentReachedEnabled()) {
            val maxOrderAmountReachedResult = viewModel.checkMaxAllowedOrderReached()
            if (maxOrderAmountReachedResult.first && maxOrderAmountReachedResult.second != null) {
                showBusinessExceptionDialog(getString(R.string.shopping_cart_validation_warning_max_dialog_msg, maxOrderAmountReachedResult.second))
                return
            }
        }
        if (isPaymentValid()) {
            tagGaPayementEvent()
            if (viewModel.isOnlinePayment()) placeOrderWithPayment()
            else placeOrder()
        }
    }

    private fun tagGaPayementEvent() {
        tagManager.tagEvent(this, appellant = getString(R.string.interaction_checkout_loyalty_used), eventLabel = paymentViewModel.cashback.validatedAmount.value.toString())
        tagManager.tagEvent(this, appellant = getString(R.string.interaction_checkout_voucher_used), eventLabel = paymentViewModel.coupons.validatedAmount.value.toString())
        tagManager.tagEvent(this, appellant = getString(R.string.interaction_checkout_discount_code_used), eventLabel = paymentViewModel.discount.validatedAmount.value.toString())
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
                            handleError(throwable)
                        }
                )
        tagManager.sendPlaceOrder()
    }


    private fun handleError(throwable: Throwable) {

        when (throwable) {
            is UnavailableProductException -> {
                handleUnavailableProducts()
            }

            is UnavailableTimeSlotException -> {
                handleUnavailableTimeSlot()
            }

            is LoyaltyBalanceExceededException -> {
                handelLoyaltyExceedError()
            }

            is MaxVolumeExceededException -> {
                handleMaxVolumeExceededException(throwable.maxVolume)
            }

            else -> {
                handleCommonError(throwable.cause ?: throwable)
            }
        }
    }

    private fun handleCommonError(throwable: Throwable) {
        if (isNetworkErrorCodeDisplayEnabled()) {
            displaySnackbar(view = rootView.findViewById(R.id.payment_snackbar_container),
                            message = throwable.toCommonErrorString(resources = resources, isWriteOperation = true),
                            duration = Snackbar.LENGTH_SHORT)
        } else {
            legacyMessage(throwable)
        }
    }

    private fun legacyMessage(throwable: Throwable) {
        val message = throwable.toCommonErrorStringRes(true)
        displaySnackbar(view = rootView.findViewById(R.id.payment_snackbar_container),
                        messageResId = message,
                        duration = Snackbar.LENGTH_SHORT)
    }

    private fun handleUnavailableTimeSlot() {
        dialog = showAlertDialog {
            setTitle(R.string.payment_slot_error_dialog_title)
            setMessage(resources.getString(R.string.payment_slot_error_dialog_msg))
            setPositiveButton(R.string.payment_slot_error_dialog_positive) { dialog, _ ->
                dialog.dismiss()
                goTo(Intent(this@PaymentActivity, DeliveryMethodsActivity::class.java).apply {
                    addFlags(FLAG_ACTIVITY_CLEAR_TOP)
                    addFlags(FLAG_ACTIVITY_SINGLE_TOP)
                    action = DeliveryMethodsActivity.ACTION_REFRESH_STEP_ONE
                })
            }.setNegativeButton(R.string.payment_slot_error_dialog_negative) { dialog, _ ->
                dialog.dismiss()
                leaveFlow(LEAVE_FLOW_RESULT_CODE)
            }
        }
    }

    private fun handleUnavailableProducts() {
        dialog = showAlertDialog {
            setTitle(R.string.checkout_conflict_dialog_tunel2_title)
            setMessage(resources.getString(R.string.checkout_conflict_dialog_tunel2_msg))
            setPositiveButton(R.string.checkout_conflict_dialog_tunel2_cta) { dialog, _ ->
                dialog.dismiss()
                leaveFlow(LEAVE_FLOW_RESULT_CODE)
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
                viewManager.scrollToCashBack()

            }
        }
    }

    private fun handleMaxVolumeExceededException(maxVolumeValue : String) {
        dialog = showAlertDialog {
            setTitle(R.string.information)
            setMessage(getString(R.string.payment_max_volume_dialog_error_msg, maxVolumeValue))
            setPositiveButton(R.string.ok) { dialog, _ ->
                dialog.dismiss()
                leaveFlow(LEAVE_FLOW_RESULT_CODE)
            }
        }
    }

    private fun placeOrderWithPayment() {
        disposables += viewModel.observePlacingOrderWithPayment()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .doOnSubscribe { footerView?.startLoading() }
                .doFinally { footerView?.stopLoading() }
                .subscribe(
                        {
                            if (viewModel.orderPaymentRedirection!!.url.contains(PAYLINE_TOKEN_PARAMETER_NAME)){
                                isOnlinePaymentRequested = true
                                startActivity(Intent(ACTION_VIEW).apply { data = Uri.parse(viewModel.orderPaymentRedirection!!.url) })
                            } else {
                                goTo(PaymentWebViewActivity.createIntent(this, viewModel.orderPaymentRedirection!!.url, viewModel.useCashback, viewModel.orderPaymentRedirection!!.cartItemsSnap, viewModel.orderPaymentRedirection!!.cartId), ONLINE_PAYMENT_REQUEST_CODE)
                            }
                        },
                        { throwable ->
                            handleError(throwable)
                        }
                )
        tagManager.sendPlaceOrderWithPayment()
    }

    override fun onDestroy() {
        super.onDestroy()
        isOnlinePaymentRequested = false
    }

    private fun orderWasPaid() {
        disposables += viewModel.orderWasPaid()
                .subscribeOn(ItmSchedulers.computation())
                .observeOn(ItmSchedulers.mainThread())
                .doOnError(Timber::e)
                .subscribe({
                               isOnlinePaymentRequested = false
                               goTo(OrderRecapActivity.createIntent(this))
                           }, {
                               isOnlinePaymentRequested = false
                               Timber.e(it)
                               CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.orderWasPaid()")
                           })

    }

    private fun isPaymentValid(): Boolean {
        val validationResult = viewModel.validatePaymentOption()
        val paymentCardResult = viewModel.validatePaymentCard()
        if (!FeatureFlippingConfig.isPaylineEnabled()){
            viewManager.showCardSelectionError(!paymentCardResult.value)
        }
        return validationResult.value && (paymentCardResult.value || FeatureFlippingConfig.isPaylineEnabled())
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

    /* *********************************************
     * Listener
     * *********************************************/
    private val paymentListener = object : Listener {
        override fun onEditBillingAddress(address: BillingAddress) {
            goTo(AccountEditBillingAddressActivity.createIntent(this@PaymentActivity, address), EDIT_ADDRESS_REQUEST_CODE)
        }

        override fun onRequestTermsOfSale(url: String) {
            openCustomTab(url)
        }
    }
}
