package com.intermarche.moninter.ui.checkout.delivery

import android.app.Activity
import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.text.style.ImageSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication
import com.intermarche.moninter.databinding.DeliverySlotsShippingFragmentBinding
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.ui.account.management.address.AccountEditShippingAddressActivity
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.checkout.shipping.CheckoutShippingAddressViewModel
import com.intermarche.moninter.ui.checkout.shipping.CheckoutShippingAddressViewModel.Listener
import com.intermarche.moninter.ui.checkout.shipping.SelectShippingAddressActivity
import com.intermarche.moninter.utils.PagerAware
import com.intermarche.moninter.utils.SnackbarType
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import io.reactivex.disposables.CompositeDisposable
import javax.inject.Inject

class DeliverySlotsShippingFragment : DeliverySlotsFragment(), Listener, PagerAware {

    companion object {
        fun newInstance(
            deliveryMethod: DeliveryMethod,
            isInSingleMode: Boolean
        ): DeliverySlotsShippingFragment {
            val bundle = createBundle(deliveryMethod, isInSingleMode)
            return DeliverySlotsShippingFragment().apply { arguments = bundle }
        }

        private const val REQUEST_CODE_CREATE_ADDRESS = 3
        private const val REQUEST_CODE_CHOOSE_ADDRESS = 5
    }

    @Inject lateinit var viewModel: CheckoutShippingAddressViewModel

    private lateinit var bindings: DeliverySlotsShippingFragmentBinding

    private val compositeDisposable = CompositeDisposable()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        lifecycle.addObserver(viewModel)
        bindings = DataBindingUtil.inflate(
            inflater,
            R.layout.delivery_slots_shipping_fragment,
            container,
            false
        )
        return bindings.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.goToCartObserver.observe(
            viewLifecycleOwner,
            Observer {
                goTo(
                    ShoppingCartActivity.createIntent(requireActivity()).apply {
                        this.addFlags(FLAG_ACTIVITY_CLEAR_TOP)
                    }
                )
            }
        )

        lifecycleScope.launchWhenStarted {
            if (activityViewModel.isShippingOffered()) {
                val spanBuilder = SpannableStringBuilder()
                spanBuilder.append("  ")
                spanBuilder.setSpan(ImageSpan(requireContext(), R.drawable.ic_shipping_offered), 0, 1, 0)
                spanBuilder.append(MonInterApplication.getStringI18N(R.string.delivery_shipping_offered_message))
                requireActivity().displaySnackbar(
                    message = spanBuilder,
                    duration = Snackbar.LENGTH_LONG,
                    snackbarType = SnackbarType.POSITIVE
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        bindings.viewModel = viewModel
        viewModel.addListener(this)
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
            REQUEST_CODE_CHOOSE_ADDRESS, REQUEST_CODE_CREATE_ADDRESS -> activityViewModel.retryStepOne()
        }
    }

    override fun inject() {
        requireActivity().injector.checkoutComponent().inject(this)
    }

    override fun onCreateAddress(templateAddress: UserAddress?) {
        startActivityForResult(
            AccountEditShippingAddressActivity.createIntent(
                requireContext(),
                templateAddress,
                markAsFavorite = true,
                restrictToCurrentStore = true
            ),
            REQUEST_CODE_CREATE_ADDRESS
        )
    }

    override fun onChooseAnotherAddress(current: UserAddress?) {
        startActivityForResult(
            SelectShippingAddressActivity.createIntent(
                requireContext(),
                current
            ),
            REQUEST_CODE_CHOOSE_ADDRESS
        )
    }
}
