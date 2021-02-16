package com.intermarche.moninter.ui.checkout.delivery

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.DeliverySlotsShippingFragmentBinding
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.account.management.address.AccountEditShippingAddressActivity
import com.intermarche.moninter.ui.checkout.CheckoutViewModel
import com.intermarche.moninter.ui.checkout.shipping.CheckoutShippingAddressViewModel
import com.intermarche.moninter.ui.checkout.shipping.CheckoutShippingAddressViewModel.Listener
import com.intermarche.moninter.ui.checkout.shipping.SelectShippingAddressActivity
import com.intermarche.moninter.utils.PagerAware
import com.intermarche.moninter.utils.injector
import io.reactivex.disposables.CompositeDisposable
import org.threeten.bp.ZonedDateTime
import timber.log.Timber
import javax.inject.Inject

class DeliverySlotsShippingFragment : DeliverySlotsFragment(), Listener, PagerAware {

    companion object {
        fun newInstance(deliveryMethod: DeliveryMethod,
                        isInSingleMode: Boolean,
                        benefitExpirationDate: ZonedDateTime?): DeliverySlotsShippingFragment {
            val bundle = createBundle(deliveryMethod, isInSingleMode, benefitExpirationDate)
            return DeliverySlotsShippingFragment().apply { arguments = bundle }
        }

        private const val REQUEST_CODE_CREATE_ADDRESS = 3
        private const val REQUEST_CODE_CHOOSE_ADDRESS = 5
    }

    @Inject lateinit var viewModel: CheckoutShippingAddressViewModel
    @Inject lateinit var checkoutViewModel: CheckoutViewModel

    private lateinit var bindings: DeliverySlotsShippingFragmentBinding

    private val compositeDisposable = CompositeDisposable()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        bindings = DataBindingUtil.inflate(inflater, R.layout.delivery_slots_shipping_fragment, container, false)
        return bindings.root
    }

    override fun onStart() {
        super.onStart()
        bindings.viewModel = viewModel
        viewModel.addListener(this)
        compositeDisposable += viewModel.observeAddress()
                .subscribe({
                               checkoutViewModel.updateLocalShippingAddress(it.value)
                           }, {
                               Timber.e(it)
                               CrashlyticsExceptionReporter.reportNotFatalException(it, "${this::class.java.simpleName}.observeAddress()")

                           })
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshData()
    }

    override fun onStop() {
        super.onStop()
        compositeDisposable.clear()
        viewModel.removeListener(this)
    }

    override fun onPageSelected() {
        super.onPageSelected()
        when (viewModel.emptyState.get()?.titleRes) {
            R.string.delivery_shipping_address_no_address_state -> tagManager.sendNoDeliveryAddressOnCheckoutSlots()
            R.string.delivery_shipping_address_zipcode_not_served -> tagManager.sendAddressNotServedOnCheckoutSlots()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode != Activity.RESULT_OK) return

        when (requestCode) {
            REQUEST_CODE_CHOOSE_ADDRESS -> viewModel.onMainAddressUpdated()
            REQUEST_CODE_CREATE_ADDRESS -> viewModel.refreshData()
        }
    }

    override fun inject() {
        requireActivity().injector.checkoutComponent().inject(this)
    }

    override fun onCreateAddress(templateAddress: UserAddress?) {
        startActivityForResult(AccountEditShippingAddressActivity.createIntent(requireContext(),
                                                                               templateAddress,
                                                                               markAsFavorite = true,
                                                                               restrictToCurrentStore = true),
                               REQUEST_CODE_CREATE_ADDRESS)
    }

    override fun onChooseAnotherAddress(current: UserAddress?) {
        startActivityForResult(SelectShippingAddressActivity.createIntent(requireContext(), current), REQUEST_CODE_CHOOSE_ADDRESS)
    }
}
