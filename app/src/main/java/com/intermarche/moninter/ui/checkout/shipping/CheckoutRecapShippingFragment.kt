package com.intermarche.moninter.ui.checkout.shipping

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.CheckoutRecapFragmentBinding
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.store.delivery.PartnerType.INTERNE
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.account.management.address.AccountEditShippingAddressActivity
import com.intermarche.moninter.ui.checkout.CheckoutRecapFragment
import com.intermarche.moninter.ui.checkout.shipping.CheckoutShippingAddressViewModel.Listener
import com.intermarche.moninter.utils.injector
import timber.log.Timber
import javax.inject.Inject

class CheckoutRecapShippingFragment : CheckoutRecapFragment() {

    @Inject lateinit var shippingViewModel: CheckoutShippingAddressViewModel

    private lateinit var bindings: CheckoutRecapFragmentBinding

    companion object {

        private const val ADDRESS_PICKER_REQUEST_CODE = Activity.RESULT_FIRST_USER + 1
        const val SHOULD_LAUNCH_STEP_ONE_REQUEST_CODE = 1738

        fun newInstance() = CheckoutRecapShippingFragment()
    }

    /* ******************* */
    /*      Lifecycle      */
    /* ******************* */

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        bindings = DataBindingUtil.inflate(inflater, R.layout.checkout_recap_fragment, container, false)
        return bindings.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        bindings.shipping = shippingViewModel
        viewModel.deliveryServiceProviderPicked?.second?.partnerType?.let {
            if (it != INTERNE) {
                shippingViewModel.updateInstructionsSwitch(false)
                shippingViewModel.isShippingPartnerSelected.set(true)
            } else shippingViewModel.isShippingPartnerSelected.set(false)
        } ?: shippingViewModel.isShippingPartnerSelected.set(false)
    }

    override fun onResume() {
        super.onResume()
        shippingViewModel.addListener(shippingListener)
    }

    override fun onPause() {
        shippingViewModel.removeListener(shippingListener)
        super.onPause()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (Activity.RESULT_OK != resultCode) return

        if (requestCode == ADDRESS_PICKER_REQUEST_CODE) {
            requireActivity().apply {
                setResult(SHOULD_LAUNCH_STEP_ONE_REQUEST_CODE)
                shippingViewModel.onMainAddressUpdated()
                finish()
            }
            return
        }
    }

    override fun inject() {
        requireActivity().injector.checkoutComponent().inject(this)
    }
    /* ******************* */
    /*       Methods       */
    /* ******************* */

    override fun initObservers() {
        disposable += shippingViewModel.observeAddress()
                .subscribe({ optionalAddress ->
                               viewModel.updateLocalShippingAddress(optionalAddress.value)
                           }, {
                               Timber.e(it)
                               CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.observeAddress()")

                           })
        disposable += shippingViewModel.observeShippingInstructions()
                .subscribe({ instructions ->
                               viewModel.updateLocalShippingInstructions(instructions)
                           }, {
                               Timber.e(it)
                               CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.observeShippingInstructions()")

                           })

        disposable += shippingViewModel.observeInstructionsSwitch()
                .subscribe({ viewModel.updateLocalShippingInstructionsSwitch(it) }, {
                    Timber.e(it)
                    CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.observeInstructionsSwitch()")

                })
    }

    override fun setUpStoreView() {
        viewManager.showShippingView()
    }

    /* *********************************************
     * ShippingViewModel callbacks
     * *********************************************/
    private val shippingListener = object : Listener {
        override fun onCreateAddress(templateAddress: UserAddress?) {
            startActivityForResult(
                    AccountEditShippingAddressActivity.createIntent(requireContext(), templateAddress, markAsFavorite = true, restrictToCurrentStore = true),
                    ADDRESS_PICKER_REQUEST_CODE
            )
        }

        override fun onChooseAnotherAddress(current: UserAddress?) {
            startActivityForResult(
                    SelectShippingAddressActivity.createIntent(requireContext(), current),
                    ADDRESS_PICKER_REQUEST_CODE
            )
        }
    }
}