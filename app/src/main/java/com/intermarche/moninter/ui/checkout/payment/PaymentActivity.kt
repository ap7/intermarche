package com.intermarche.moninter.ui.checkout.payment

import android.app.Activity
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP
import android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP
import android.os.Bundle
import android.view.Menu
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import androidx.databinding.ViewDataBinding
import androidx.databinding.library.baseAdapters.BR
import androidx.lifecycle.Observer
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.analytics.trackers.google.CHECKOUT_STEP.PAIMENT
import com.intermarche.moninter.app.MonInterApplication.Companion.getStringI18N
import com.intermarche.moninter.data.util.toSlugify
import com.intermarche.moninter.domain.checkout.CBPaymentStatus
import com.intermarche.moninter.domain.checkout.newcheckout.OrderResponse.OrderStatus.SENT_BO
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.account.management.address.AccountEditBillingAddressActivity
import com.intermarche.moninter.ui.cart.view.ShoppingCartStockChangedDialogFragment
import com.intermarche.moninter.ui.checkout.CheckoutFlowActivity
import com.intermarche.moninter.ui.checkout.CheckoutViewModel
import com.intermarche.moninter.ui.checkout.delivery.DeliveryMethodsActivity
import com.intermarche.moninter.ui.checkout.payment.PELWebViewActivity.Companion.KEY_ERROR
import com.intermarche.moninter.ui.checkout.payment.PELWebViewActivity.Companion.RESULT_ERROR
import com.intermarche.moninter.ui.checkout.payment.PaymentViewModel.SingleEvent
import com.intermarche.moninter.ui.checkout.recap.OrderRecapActivity
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.shared.composable.InfoCard
import com.intermarche.moninter.ui.shared.composable.MonInterTheme
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.utils.error.toCommonErrorString
import com.intermarche.moninter.utils.SnackbarType
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import io.reactivex.disposables.CompositeDisposable
import javax.inject.Inject

class PaymentActivity :
    CheckoutFlowActivity(
        if (FeatureFlippingConfig.isMkpV2Enabled()) R.layout.payment_activity
        else R.layout.payment_activity_premkpv2
    ),
    DialogInterface.OnDismissListener {

    override var id: Int? = null
    override var screenNamesList: List<String>? = listOf(javaClass.simpleName)

    companion object {
        fun createIntent(source: Context) = source.intentFor<PaymentActivity>()

        private const val EDIT_ADDRESS_REQUEST_CODE = 1
        private const val ONLINE_PAYMENT_REQUEST_CODE = 2

        const val PAYLINE_TOKEN_PARAMETER_NAME = "token"
    }

    /* ****************** */
    /*       Fields       */
    /* ****************** */

    @Deprecated("")
    @Inject
    override lateinit var viewModel: CheckoutViewModel

    @Inject
    lateinit var paymentViewModelFactory: PaymentViewModelFactory

    private val paymentViewModel: PaymentViewModel by viewModels<PaymentViewModel> { paymentViewModelFactory }
    private val bindings by bind<ViewDataBinding>(R.id.payment_activity)

    private val dialogState = mutableStateOf<Boolean>(false)

    private val paylineWebViewActivityLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            when (result.resultCode) {
                RESULT_OK -> paymentViewModel.onlinePaymentDone()
                RESULT_ERROR ->
                    paymentViewModel.handlePaymentError(result.data?.getSerializableExtra(KEY_ERROR) as? Throwable)
                RESULT_CANCELED -> {
                }
            }
        }

    private val payboxWebViewActivityLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            when (result.resultCode) {
                RESULT_OK -> paymentViewModel.onPayboxPaymentDone(
                    result.data?.getStringExtra(PaymentWebViewActivity.PAYMENT_ORDER_ID_PARAMETER)
                )
                RESULT_ERROR -> {
                    paymentViewModel.handlePayboxPaymentError(
                        result.data?.getSerializableExtra(PaymentWebViewActivity.PAYMENT_STATUS_PARAMETER) as CBPaymentStatus
                    )
                }
                RESULT_CANCELED -> {
                }
            }
        }

    private val disposables = CompositeDisposable()

    /* ******************* */
    /*      Lifecycle      */
    /* ******************* */

    override fun injectAndInit(savedInstanceState: Bundle?) {
        injector.checkoutComponent().inject(this)
        if (paymentViewModel.isOldFooter) {
            initCheckoutFooter(
                actionNameResource = R.string.payment_footer_action,
                isDisplayingCartSummary = false
            ) { paymentViewModel.order() }
            paymentViewModel.isLoading.observe(
                this,
                Observer {
                    if (it) footerView?.startLoading() else footerView?.stopLoading()
                }
            )
        }

        bindings.setVariable(BR.viewModel, paymentViewModel)
        bindings.lifecycleOwner = this

        findViewById<ComposeView>(R.id.payment_method_warning_online)?.setContent {
            val isOnlineErrorWarningVisible =
                paymentViewModel.onlineErrorWarning.observeAsState(false)
            MonInterTheme {
                if (isOnlineErrorWarningVisible.value) {
                    InfoCard(
                        R.string.payment_online_error_fallback_warning,
                        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                    )
                }

                PaymentFallbackDialog(
                    dialogState = dialogState,
                    primaryAction = {
                        paymentViewModel.retryPaymentDriveOrder(false)
                    },
                    secondaryAction = {
                        paymentViewModel.retryPaymentDriveOrder(true)
                    }
                )
            }
        }

        paymentViewModel.sendPaymentViewTagBundle?.let {
            tagManager.sendPaymentView(it.first, it.second, it.third)
        }

        paymentViewModel.singleEvent.observe(this) {
            when (it) {
                is SingleEvent.OpenUrl -> openCustomTab(it.url)

                is SingleEvent.GotoEditBillingAddress ->
                    goTo(
                        AccountEditBillingAddressActivity.createIntent(this, it.address),
                        EDIT_ADDRESS_REQUEST_CODE
                    )

                is SingleEvent.GotoOrderRecap -> goTo(OrderRecapActivity.createIntent(this))

                is SingleEvent.GotoPaylineWebview ->
                    paylineWebViewActivityLauncher.launch(
                        PELWebViewActivity.createIntent(
                            this,
                            it.url, it.isCashbackUsed
                        )
                    )
                is SingleEvent.GotoPayboxWebview ->
                    payboxWebViewActivityLauncher.launch(
                        PaymentWebViewActivity.createIntent(
                            this,
                            it.url, it.isCashbackUsed
                        )
                    )
                is SingleEvent.GotoHome -> {
                    val intent = HomeActivity.createIntent(this)
                    it.action?.let { action -> intent.action = action }
                    goTo(intent)
                }

                is SingleEvent.ShowPelIncident ->
                    showBusinessExceptionDialog(
                        getStringI18N(it.title),
                        getStringI18N(it.message),
                        cta = getStringI18N(string.close_dialog),
                        iconId = null
                    )

                is SingleEvent.ShowRetryPaymentDialog -> {
                    dialogState.value = true
                }
                is SingleEvent.ShowUnsynchronizedCartDialog ->
                    displayUnsynchronizedCartDialog { leaveFlow(LEAVE_FLOW_RESULT_CODE) }

                is SingleEvent.ShowShoppingCartStockChangedDialog ->
                    ShoppingCartStockChangedDialogFragment.newInstance(it.sotkcChangedItems)
                        .show(supportFragmentManager, this::class.java.simpleName)

                is SingleEvent.ShowUnavailableTimeSlotDialog -> handleUnavailableTimeSlot()
                is SingleEvent.ShowLoyaltyExceededDialog -> handelLoyaltyExceedError()
                is SingleEvent.ShowBackToCartErrorDialog -> showBackToCartErrorDialog(
                    it.titleRes,
                    it.message
                )
                is SingleEvent.ShowBackToCartError -> displaySnackbar(
                    actionResId = R.string.error_checkout_common_cta,
                    snackbarType = SnackbarType.ERROR,
                    action = {
                        leaveFlow(LEAVE_FLOW_RESULT_CODE)
                    },
                    message = it.throwable.toCommonErrorString(
                        resources = resources,
                        isWriteOperation = true
                    ),
                    duration = Snackbar.LENGTH_INDEFINITE
                )

                is SingleEvent.ShowErrorDialog ->
                    showBusinessExceptionDialog(
                        getStringI18N(it.titleRes),
                        getStringI18N(it.messageRes)
                    )

                is SingleEvent.ShowError -> displaySnackbar(
                    message = it.throwable.toCommonErrorString(
                        resources = resources,
                        isWriteOperation = true
                    ),
                    duration = Snackbar.LENGTH_SHORT
                )

                is SingleEvent.ShowErrorMessage -> displaySnackbar(it.messageRes)

                is SingleEvent.TagPlaceOrder -> {
                    tagGaPayementEvent()
                    tagManager.sendPlaceOrder()
                }
                is SingleEvent.TagOrderFailedTimeout -> tagManager.tagEvent(
                    this,
                    getStringI18N(string.interaction_mkp_payment_state),
                    getStringI18N(string.interaction_timeout)
                )

                is SingleEvent.TagOrderSuccess -> {
                    tagManager.sendOrderConfirmation(
                        itmOrderId = it.itmOrderId,
                        totalPrice = it.totalPrice,
                        orderType = it.orderType,
                        itmOrderValue = it.itmOrderValue,
                        orderId = it.orderId,
                        items = it.cartItmItems
                    )
                    it.orderData?.orders?.filter { it.seller.id != ITM_SELLER_ID }?.map { order ->
                        val isSuccess = order.status == SENT_BO
                        tagManager.tagEvent(
                            this,
                            getStringI18N(string.interaction_mkp_payment_state),
                            "${
                            getStringI18N(
                                if (isSuccess) R.string.interaction_success else R.string.interaction_error
                            )
                            }::${order.seller.name?.toSlugify()}"
                        )
                    }
                }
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
        }
    }

    override fun onResume() {
        tagContext.updateCheckoutStep(PAIMENT)
        super.onResume()
    }

    override fun onPause() {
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
        tagManager.tagEvent(
            this,
            appellant = getString(R.string.interaction_checkout_loyalty_used),
            eventLabel = paymentViewModel.cashbackAmount.toString()
        )
        tagManager.tagEvent(
            this,
            appellant = getString(R.string.interaction_checkout_voucher_used),
            eventLabel = paymentViewModel.vouchersAmount.toString()
        )
        tagManager.tagEvent(
            this,
            appellant = getString(R.string.interaction_checkout_discount_code_used),
            eventLabel = paymentViewModel.discountAmount.toString()
        )
    }

    private fun handleUnavailableTimeSlot() {
        dialog = showAlertDialog {
            setTitle(R.string.payment_slot_error_dialog_title)
            setMessage(resources.getString(R.string.payment_slot_error_dialog_msg))
            setCancelable(false)
            setPositiveButton(R.string.payment_slot_error_dialog_positive) { dialog, _ ->
                dialog.dismiss()
                goTo(
                    Intent(this@PaymentActivity, DeliveryMethodsActivity::class.java).apply {
                        addFlags(FLAG_ACTIVITY_CLEAR_TOP)
                        addFlags(FLAG_ACTIVITY_SINGLE_TOP)
                        action = DeliveryMethodsActivity.ACTION_REFRESH_STEP_ONE
                    }
                )
            }
        }
    }

    private fun handelLoyaltyExceedError() {
        dialog = showAlertDialog {
            setTitle(R.string.information)
            setMessage(getStringI18N(R.string.loyalty_exceed_error_dialog_message))
            setPositiveButton(R.string.ok) { dialog, _ ->
                dialog.dismiss()
                paymentViewModel.resetCashback()
                paymentViewModel.scrollToCashback()
            }
        }
    }

    private fun showBackToCartErrorDialog(@StringRes title: Int, message: String) {
        dialog = showAlertDialog {
            setTitle(title)
            setMessage(message)
            setPositiveButton(R.string.ok) { dialog, _ ->
                dialog.dismiss()
                leaveFlow(LEAVE_FLOW_RESULT_CODE)
            }
        }
    }

    private fun showRetryPaymentDialog() {
        dialog = showAlertDialog {
            setTitle("Retry Paiment")
            setMessage("Réessayer avec :")
            setPositiveButton("Paiement à la reception") { dialog, _ ->
                paymentViewModel.retryPaymentDriveOrder(false)
                dialog.dismiss()
            }
            setNegativeButton("Réessayer paiment en ligne") { dialog, _ ->
                paymentViewModel.retryPaymentDriveOrder(true)
                dialog.dismiss()
            }
        }
    }

    override fun onDismiss(dialog: DialogInterface?) {
        // in case of stock partiel
        leaveFlow(LEAVE_FLOW_RESULT_CODE)
    }
}
