package com.intermarche.moninter.ui.checkout.shipping

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.databinding.DataBindingUtil
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.CheckoutRecapFragmentBinding
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.checkout.CheckoutRecapFragment
import com.intermarche.moninter.ui.checkout.shipping.CheckoutShippingAddressViewModel.Listener
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class CheckoutRecapShippingFragment : CheckoutRecapFragment() {

    @Inject lateinit var deliveryShippingViewModelFactory: DeliveryShippingViewModelFactory

    private lateinit var shippingViewModel: CheckoutShippingAddressViewModel

    private lateinit var bindings: CheckoutRecapFragmentBinding

    companion object {

        private const val ADDRESS_PICKER_REQUEST_CODE = Activity.RESULT_FIRST_USER + 1

        fun newInstance() = CheckoutRecapShippingFragment()
    }

    /* ******************* */
    /*      Lifecycle      */
    /* ******************* */

    override fun onAttach(context: Context?) {
        super.onAttach(context)
        activity.injector.checkoutComponent().inject(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        shippingViewModel = getViewModel {
            deliveryShippingViewModelFactory.supply()
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        bindings = DataBindingUtil.inflate(inflater, R.layout.checkout_recap_fragment, container, false)
        return bindings.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        bindings.shipping = shippingViewModel
    }


    override fun onResume() {
        super.onResume()
        shippingViewModel.listener = shippingListener
    }

    override fun onStop() {
        shippingViewModel.listener = null
        super.onStop()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (Activity.RESULT_OK != resultCode) return

        if (requestCode == ADDRESS_PICKER_REQUEST_CODE) {
            data?.getParcelableExtra<UserAddress>(SelectShippingAddressActivity.EXTRA_CURRENT_CHOSEN_ADDRESS)
                    ?.also { shippingViewModel.updateAddress(it) }
        }
    }

    /* ******************* */
    /*       Methods       */
    /* ******************* */

    override fun initObservers() {
        disposable += shippingViewModel.observeAddress()
                .subscribe { address ->
                    viewModel.updateShippingAddress(address)
                }
    }

    override fun setUpStoreView() {
        viewManager.showShippingView()
    }

    private fun initView() {
        viewModel.form.pickedShippingAddress?.let { shippingViewModel.updateAddress(it) }
    }

    /* *********************************************
     * ShippingViewModel callbacks
     * *********************************************/
    private val shippingListener = object : Listener {
        override fun onEditDeliveryAddress(currentAddress: UserAddress?) {
            startActivityForResult(
                    SelectShippingAddressActivity.createIntent(context, currentAddress),
                    ADDRESS_PICKER_REQUEST_CODE
            )
        }
    }
}