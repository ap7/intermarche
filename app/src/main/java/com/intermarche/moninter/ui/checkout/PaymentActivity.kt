package com.intermarche.moninter.ui.checkout

import android.content.Context
import android.os.Bundle
import android.support.design.widget.Snackbar
import android.support.v7.app.AlertDialog
import android.view.Menu
import android.view.ViewGroup
import com.intermarche.moninter.R
import com.intermarche.moninter.data.network.NetworkUnavailableException
import com.intermarche.moninter.data.network.ServiceNotFoundException
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.FormValidator
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.rootView
import io.reactivex.disposables.CompositeDisposable
import javax.inject.Inject

class PaymentActivity : CheckoutFlowActivity(R.layout.payment_activity) {

    companion object {
        fun createIntent(source: Context) = source.intentFor<PaymentActivity>()
    }

    @Inject override lateinit var viewModel: CheckoutViewModel
    lateinit var viewManager: PaymentViewManager
    private val disposables = CompositeDisposable()
    private val formValidator = FormValidator()
    private var dialog: AlertDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.checkoutComponent().inject(this)
        super.onCreate(savedInstanceState)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        initCheckoutFooter(actionNameResource = R.string.payment_footer_action,
                           isDisplayingCartSummary = false) { validate() }
        formValidator.setFormRootView(rootView as ViewGroup)
        viewManager = PaymentViewManager(rootView,
                                         model = viewModel.paymentSummary(),
                                         defaultPaymentOption = viewModel.form.paymentMethod) { viewModel.form.paymentMethod = it }
    }

    private fun validate() {
        if (!formValidator.validateForm()) return
        if (isPaymentOptionValid()) placeOrder()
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
                            val message = when (throwable) {
                                is NetworkUnavailableException -> R.string.error_no_network
                                is ServiceNotFoundException -> R.string.error_service_unavailable
                                else -> R.string.error_unexpected
                            }
                            displaySnackbar(view = rootView.findViewById(R.id.shopping_cart_snackbar_container),
                                            messageResId = message,
                                            duration = Snackbar.LENGTH_SHORT)

                        }
                )
    }

    private fun isPaymentOptionValid(): Boolean {
        val validationResult = viewModel.validatePaymentOption()
        return if (validationResult.value) {
            true
        } else {
            dialog = showAlertDialog {
                setTitle(R.string.payment_validation_error_title)
                setMessage(validationResult.message)
                setPositiveButton(R.string.delivery_fragment_validation_err_dialog_ok) { dialog, _ -> dialog.dismiss() }
            }
            false
        }
    }

    override fun onSupportNavigateUp() = finish().let { true }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.checkout_menu, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onPause() {
        dialog?.dismiss()
        super.onPause()
    }
}