package com.intermarche.moninter.ui.checkout

import android.content.Context
import android.os.Bundle
import android.support.design.widget.Snackbar
import android.view.ViewGroup
import com.intermarche.moninter.R
import com.intermarche.moninter.data.network.NetworkUnavailableException
import com.intermarche.moninter.data.network.ServiceUnavailableException
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.FormValidator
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

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.checkoutComponent().inject(this)
        super.onCreate(savedInstanceState)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        initCheckoutFooter(actionNameResource = R.string.payment_footer_action,
                           isDisplayingCartSummary = false) { placeOrder() }
        formValidator.setFormRootView(rootView as ViewGroup)
        viewManager = PaymentViewManager(rootView,
                                         model = viewModel.paymentSummary,
                                         defaultPaymentOption = viewModel.form.paymentMethod) { viewModel.form.paymentMethod = it }
    }

    private fun placeOrder() {
        if (formValidator.validateForm() && viewModel.validatePaymentOption()) {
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
                                    is ServiceUnavailableException -> R.string.error_service_unavailable
                                    else -> R.string.error_unexpected
                                }
                                displaySnackbar(view = rootView.findViewById(R.id.shopping_cart_snackbar_container),
                                                messageResId = message,
                                                duration = Snackbar.LENGTH_SHORT)

                            }
                    )
        }
    }

    override fun onSupportNavigateUp() = finish().let { true }
}