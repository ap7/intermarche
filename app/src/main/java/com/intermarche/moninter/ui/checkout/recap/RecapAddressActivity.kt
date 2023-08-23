package com.intermarche.moninter.ui.checkout.recap

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.trackers.google.CheckoutStep
import com.intermarche.moninter.databinding.ActivityRecapAddressBinding
import com.intermarche.moninter.domain.account.address.BillingAddress
import com.intermarche.moninter.domain.account.address.UserAddress
import com.intermarche.moninter.system.event.EventObserver
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.account.management.address.AccountEditBillingAddressActivity
import com.intermarche.moninter.ui.account.management.address.EditShippingAddressActivity
import com.intermarche.moninter.ui.cart.view.CheckoutFooter
import com.intermarche.moninter.ui.checkout.CheckoutFlowActivity
import com.intermarche.moninter.ui.checkout.delivery.DeliveryMethodsActivity.Companion.SHOULD_LAUNCH_STEP_ONE_REQUEST_CODE
import com.intermarche.moninter.ui.checkout.payment.PaymentActivity
import com.intermarche.moninter.ui.checkout.recap.RecapAddressRedirections.FinishLaunchStepOne
import com.intermarche.moninter.ui.checkout.shipping.SelectShippingAddressActivity
import com.intermarche.moninter.ui.checkout.shipping.SelectShippingAddressActivity.Companion.EXTRA_CURRENT_CHOSEN_ADDRESS
import com.intermarche.moninter.ui.checkout.shipping.SelectShippingAddressActivity.Companion.EXTRA_REQUEST_UPDATE
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.shared.views.form.FormValidator
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import kotlinx.coroutines.launch
import javax.inject.Inject

class RecapAddressActivity : CheckoutFlowActivity(R.layout.activity_recap_address) {

    override var id: Int? = null
    override var screenNamesList: List<String>? = listOf(javaClass.simpleName)

    @Inject
    lateinit var viewModelFactory: RecapAddressViewModelFactory
    lateinit var recapAddressViewModel: RecapAddressViewModel

    private val bindings by bind<ActivityRecapAddressBinding>(R.id.recap_address_activity)

    private val formValidator = FormValidator()

    companion object {
        fun createIntent(source: Context) = source.intentFor<RecapAddressActivity>()

        private const val CODE_SHIPPING_ADDRESS = 123
        private const val CODE_CREATE_SHIPPING_ADDRESS = 122
        private const val CODE_BILLING_ADDRESS = 124
        private const val PAYMENT_REQUEST_CODE = 1602
    }

    override fun injectAndInit(savedInstanceState: Bundle?) {
        injector.checkoutComponent().inject(this)

        displayUpAsBack(true)
        toolbar?.setNavigationOnClickListener { handleBack() }

        recapAddressViewModel = getViewModel {
            viewModelFactory.supply()
        }

        bindings.model = recapAddressViewModel
        bindings.lifecycleOwner = this

        setupActions()

        formValidator.setFormRootView(findViewById(R.id.recap_address_content))

        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                recapAddressViewModel.doOnStart()
            }
        }

        val bottomSheetBehaviour = BottomSheetBehavior.from(bindings.recapAddressFooter)
        bindings.recapAddressFooter.setContent {
            MonInterTheme {
                val state = recapAddressViewModel.state.collectAsStateWithLifecycle()

                CheckoutFooter(
                    state = state.value,
                    bottomSheetBehaviour = bottomSheetBehaviour,
                )
            }
        }
    }

    override fun onResume() {
        tagContext.updateCheckoutStep(CheckoutStep.RECAP)
        super.onResume()
    }

    private fun setupActions() {
        recapAddressViewModel.actionNext.observe(
            this,
            EventObserver {
                onNext()
            },
        )
        recapAddressViewModel.actionEditShippingAddress.observe(
            this,
            EventObserver {
                editShippingAddress(it)
            },
        )
        recapAddressViewModel.actionEditBillingAddress.observe(
            this,
            EventObserver {
                if (it != null) {
                    editBillingAddress(it)
                }
            },
        )

        recapAddressViewModel.actionRedirection.observe(this, ::onRedirect)
    }

    private fun onRedirect(redirection: RecapAddressRedirections) {
        when (redirection) {
            FinishLaunchStepOne -> {
                setResult(SHOULD_LAUNCH_STEP_ONE_REQUEST_CODE)
                finish()
            }
        }
    }

    private fun onNext() {
        if (formValidator.validateForm()) {
            tagManager.sendCheckoutNext(this::class.java.simpleName)
            recapAddressViewModel.tagReadyForPayment()
            goTo(PaymentActivity.createIntent(this), PAYMENT_REQUEST_CODE)
        }
    }

    private fun editShippingAddress(userAddress: UserAddress?) {
        userAddress?.let {
            goTo(
                SelectShippingAddressActivity.createIntent(
                    this,
                    userAddress,
                    recapAddressViewModel.isAddressRestrictedToCurrentStore(),
                ),
                CODE_SHIPPING_ADDRESS,
            )
        } ?: run {
            goTo(
                EditShippingAddressActivity.createIntent(
                    this,
                    userAddress,
                    isMainAddress = true,
                    restrictToCurrentStore = recapAddressViewModel.isAddressRestrictedToCurrentStore(),
                ),
                CODE_CREATE_SHIPPING_ADDRESS,
            )
        }
    }

    private fun editBillingAddress(billingAddress: BillingAddress) {
        goTo(
            AccountEditBillingAddressActivity.createIntent(this, billingAddress),
            CODE_BILLING_ADDRESS,
        )
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (resultCode == Activity.RESULT_OK) {
            when (requestCode) {
                CODE_CREATE_SHIPPING_ADDRESS -> {
                    recapAddressViewModel.updateShippingAddress(true, null)
                }
                CODE_SHIPPING_ADDRESS -> {
                    recapAddressViewModel.updateShippingAddress(
                        data?.getBooleanExtra(EXTRA_REQUEST_UPDATE, false),
                        data?.getParcelableExtra(EXTRA_CURRENT_CHOSEN_ADDRESS),
                    )
                }
                CODE_BILLING_ADDRESS -> {
                    recapAddressViewModel.updateBillingData()
                }
            }
        }
        super.onActivityResult(requestCode, resultCode, data)
    }
}
