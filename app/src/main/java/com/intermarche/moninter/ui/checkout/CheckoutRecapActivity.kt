package com.intermarche.moninter.ui.checkout

import android.content.Context
import android.os.Bundle
import android.view.Menu
import androidx.appcompat.app.AlertDialog
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.trackers.google.CHECKOUT_STEP.RECAP
import com.intermarche.moninter.domain.store.Store.AccessMode.SHIPPING
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.checkout.payment.PaymentActivity
import com.intermarche.moninter.ui.checkout.shipping.CheckoutRecapShippingFragment
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.utils.error.toCommonErrorString
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import io.reactivex.disposables.CompositeDisposable
import kotlinx.android.synthetic.main.checkout_recap_activity.*
import javax.inject.Inject

class CheckoutRecapActivity : CheckoutFlowActivity(R.layout.checkout_recap_activity) {
    override var id: Int? = null
    override var screenNamesList: List<String>? = null

    companion object {
        const val PAYMENT_REQUEST_CODE = 1602
        const val SHOW_DELETE_MESSAGE_SNACK_BAR = "show_delete_snack_bar"
        fun createIntent(source: Context, showDeleteMessage: Boolean = true) = source.intentFor<CheckoutRecapActivity>().apply {
            putExtra(SHOW_DELETE_MESSAGE_SNACK_BAR, showDeleteMessage)
        }
    }

    private var dialog: AlertDialog? = null

    var callbacks: OnValidationListener? = null

    private val disposable = CompositeDisposable()

    @Inject override lateinit var viewModel: CheckoutViewModel

    /* ******************* */
    /*      Lifecycle      */
    /* ******************* */

    override fun injectAndInit(savedInstanceState: Bundle?) {
        injector.checkoutComponent().inject(this)
        viewModel.updateFromCheckoutInfosRepository()
        intent?.getBooleanExtra(SHOW_DELETE_MESSAGE_SNACK_BAR, false)?.let {
            if (it) {
                displaySnackbar(message = getString(R.string.rayons_items_delet), view = root_checkout_recap, duration = Snackbar.LENGTH_SHORT)
            }
        }
        initCheckoutFooter(actionNameResource = R.string.delivery_cart_footer_next_action,
                           isDisplayingCartSummary = true,
                           footerAction = ::validateDeliveryMethod)

        viewModel.form.pickedDeliveryMethod?.let { deliveryMethod ->
            if (savedInstanceState == null) {
                val fragment = if (deliveryMethod.accessMode == SHIPPING)
                    CheckoutRecapShippingFragment.newInstance() else CheckoutRecapFragment.newInstance()
                callbacks = fragment
                supportFragmentManager.beginTransaction()
                        .add(R.id.checkout_recap_container, fragment)
                        .commit()
            }

            viewModel.form.pickedSlot?.let {
                tagManager.sendCheckoutDeliveryAndSlot(it.method, it.timeSlot)
            }
        } ?: run {
            CrashlyticsExceptionReporter.reportNotFatalException(Exception("picked delivery method null!\nrcid:${viewModel.onlinePreferences.getAuthProfile()?.accountId}"), "${this::class.java.simpleName}.injectAndInit()")
            finish()
        }

    }

    override fun onPause() {
        dialog?.dismiss()
        super.onPause()
    }

    override fun onResume() {
        tagContext.updateCheckoutStep(RECAP)
        tagContext.updateUserDeliveryPartnerProperties(viewModel.deliveryServiceProviderPicked?.second?.label)
        super.onResume()
    }

    override fun onSupportNavigateUp(): Boolean {
        tagManager.sendCancelValidationCheckout()
        return finish().let { true }
    }

    override fun onBackPressed() {
        tagManager.sendCancelValidationCheckout()
        super.onBackPressed()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.checkout_menu, menu)
        return super.onCreateOptionsMenu(menu)
    }

    /* ***************** */
    /*      Private      */
    /* ***************** */

    private fun validateDeliveryMethod() {
        if (callbacks?.isFormValid() == false) return
        val validationResult = viewModel.validateDeliveryMethod()
        if (validationResult.value) {
            if (viewModel.needsShippingAddressUpdate) {
                disposable += viewModel.updateAddressWithShippingInstructions()
                        .subscribeOn(ItmSchedulers.io())
                        .observeOn(ItmSchedulers.mainThread())
                        .doOnSubscribe { footerView?.startLoading() }
                        .doFinally { footerView?.stopLoading() }
                        .subscribe(::goToPayment, ::onSaveFailed)
            } else {
                goToPayment()
            }
        } else {
            dialog = showAlertDialog {
                setTitle(R.string.delivery_fragment_validation_err_dialog_title)
                setIcon(R.drawable.img_warning)
                setMessage(validationResult.message)
                setPositiveButton(R.string.delivery_fragment_validation_err_dialog_ok) { dialog, _ -> dialog.dismiss() }
            }
        }
    }

    private fun onSaveFailed(throwable: Throwable) {
        displaySnackbar(throwable.toCommonErrorString(resources = resources, isWriteOperation = true), Snackbar.LENGTH_LONG)
    }

    private fun goToPayment() {
        tagManager.sendGoToPayment()
        viewModel.updateToCheckoutInfosRepository()
        goTo(PaymentActivity.createIntent(this), PAYMENT_REQUEST_CODE)
    }

    interface OnValidationListener {
        fun isFormValid(): Boolean
    }
}

