package com.intermarche.moninter.ui.checkout.payment

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.data.analytics.TagError.ERROR_CHECKOUT_MIN_CART
import com.intermarche.moninter.data.analytics.TagError.ERROR_TIME_SLOTS_REQUEST
import com.intermarche.moninter.data.analytics.TagError.ERROR_UNKOWN
import com.intermarche.moninter.data.network.BusinessException
import com.intermarche.moninter.data.network.CheckoutConflictFoundException
import com.intermarche.moninter.data.network.UnauthorizedException
import com.intermarche.moninter.databinding.PaymentActivityBinding
import com.intermarche.moninter.domain.NeedReLoggingException
import com.intermarche.moninter.domain.account.BillingAddress
import com.intermarche.moninter.domain.checkout.CBPaymentStatus
import com.intermarche.moninter.domain.checkout.CBPaymentStatus.ERROR
import com.intermarche.moninter.domain.checkout.CBPaymentStatus.FAIL
import com.intermarche.moninter.domain.checkout.CBPaymentStatus.FAIL_SECURITY
import com.intermarche.moninter.domain.checkout.CBPaymentStatus.SUCCESS
import com.intermarche.moninter.domain.checkout.CBPaymentStatus.TIMEOUT
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.AlertDialogHelper
import com.intermarche.moninter.ui.account.management.SignOutViewModel
import com.intermarche.moninter.ui.account.management.SignOutViewModelFactory
import com.intermarche.moninter.ui.account.management.address.AccountEditBillingAddressActivity
import com.intermarche.moninter.ui.cart.ShoppingCartViewModel
import com.intermarche.moninter.ui.cart.ShoppingCartViewModel.MinimumOrderAmountNotReachedException
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity.Companion
import com.intermarche.moninter.ui.checkout.CheckoutFlowActivity
import com.intermarche.moninter.ui.checkout.CheckoutViewModel
import com.intermarche.moninter.ui.checkout.OrderRecapActivity
import com.intermarche.moninter.ui.checkout.conflicts.CheckoutConflictActivity
import com.intermarche.moninter.ui.checkout.payment.PaymentViewModel.Listener
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.rootView
import io.reactivex.disposables.CompositeDisposable
import kotlinx.android.synthetic.main.shopping_cart_activity.*
import timber.log.Timber
import javax.inject.Inject

class PaymentActivity : CheckoutFlowActivity(R.layout.payment_activity) {

    companion object {
        fun createIntent(source: Context) = source.intentFor<PaymentActivity>()

        private const val EDIT_ADDRESS_REQUEST_CODE = 1
        private const val ONLINE_PAYMENT_REQUEST_CODE = 2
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
    @Inject lateinit var signOutViewModelFactory: SignOutViewModelFactory
    lateinit var signOutViewModel: SignOutViewModel

    /* ******************* */
    /*      Lifecycle      */
    /* ******************* */

    override fun injectAndInit(savedInstanceState: Bundle?) {
        injector.checkoutComponent().inject(this)
        signOutViewModel = getViewModel { signOutViewModelFactory.supply() }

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
                data?.let {
                    val status = it.extras[PaymentWebViewActivity.PAYMENT_STATUS_PARAMETER] as CBPaymentStatus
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
                            handleError(throwable)
                        }
                )
        tagManager.sendPlaceOrder()
    }


    private fun handleError(throwable: Throwable) {
        if (throwable is NeedReLoggingException) {
            signOutViewModel.signOut {
                showLogoutTab()
            }
            Toast.makeText(this, throwable.toCommonErrorStringRes(), Toast.LENGTH_LONG).show()
            leaveFlow(LEAVE_FLOW_RESULT_CODE)
        } else if (throwable is CheckoutConflictFoundException) {
            dialog = showAlertDialog {
                setTitle(R.string.checkout_conflict_dialog_tunel2_title)
                setMessage(R.string.checkout_conflict_dialog_tunel2_msg)
                setPositiveButton(R.string.checkout_conflict_dialog_tunel2_cta) { dialog, _ ->
                    dialog.dismiss()
                    leaveFlow(LEAVE_FLOW_RESULT_CODE)
                }
            }
        } else {
            val message = throwable.toCommonErrorStringRes()
            displaySnackbar(view = rootView.findViewById(R.id.payment_snackbar_container),
                            messageResId = message,
                            duration = Snackbar.LENGTH_SHORT)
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
                            goTo(PaymentWebViewActivity.createIntent(this, viewModel.orderPaymentRedirection!!.url, viewModel.useCashback, viewModel.orderPaymentRedirection!!.cartItemsSnap, viewModel.orderPaymentRedirection!!.cartId), ONLINE_PAYMENT_REQUEST_CODE)
                        },
                        { throwable ->
                            handleError(throwable)
                        }
                )
        tagManager.sendPlaceOrderWithPayment()
    }

    private fun orderWasPaid() {
        disposables += viewModel.orderWasPaid()
                .subscribeOn(ItmSchedulers.computation())
                .observeOn(ItmSchedulers.mainThread())
                .doOnError(Timber::e)
                .subscribe({ goTo(OrderRecapActivity.createIntent(this)) }, {
                    Timber.e(it)
                    CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.orderWasPaid()")
                })

    }

    private fun isPaymentValid(): Boolean {
        val validationResult = viewModel.validatePaymentOption()
        val paymentCardResult = viewModel.validatePaymentCard().apply { viewManager.showCardSelectionError(!value) }
        return validationResult.value && paymentCardResult.value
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
