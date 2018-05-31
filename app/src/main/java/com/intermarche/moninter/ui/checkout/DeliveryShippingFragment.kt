package com.intermarche.moninter.ui.checkout

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.databinding.DataBindingUtil
import android.os.Bundle
import android.support.v4.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.DeliveryShippingFragmentBinding
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.tools.analytics.sendMinimumOrderDeliveryMethodMessageView
import com.intermarche.moninter.ui.checkout.shipping.SelectShippingAddressActivity
import com.intermarche.moninter.ui.checkout.shipping.CheckoutShippingAddressViewModel
import com.intermarche.moninter.ui.checkout.shipping.CheckoutShippingAddressViewModel.Listener
import com.intermarche.moninter.ui.checkout.shipping.DeliveryShippingViewModelFactory
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import io.reactivex.disposables.CompositeDisposable
import javax.inject.Inject

class DeliveryShippingFragment : Fragment() {

    @Inject lateinit var viewModel: CheckoutViewModel
    @Inject lateinit var deliveryShippingViewModelFactory: DeliveryShippingViewModelFactory
    @Inject lateinit var tagManager: TagManager

    private lateinit var shippingViewModel: CheckoutShippingAddressViewModel

    private lateinit var viewManager: DeliveryTabViewManager

    private val disposable = CompositeDisposable()

    private lateinit var bindings: DeliveryShippingFragmentBinding

    companion object {
        private const val SLOT_PICKER_REQUEST_CODE = Activity.RESULT_FIRST_USER + 1
        private const val ADDRESS_PICKER_REQUEST_CODE = Activity.RESULT_FIRST_USER + 2

        fun newInstance() = DeliveryShippingFragment()
    }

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
        bindings = DataBindingUtil.inflate(inflater, R.layout.delivery_shipping_fragment, container, false)
        return bindings.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewManager = DeliveryTabViewManager(view = view,
                                             slotInfoView = SlotInfoView(view.findViewById(R.id.delivery_time_slot_detail),
                                                                         viewModel.shippingDeliveryMethod!!) {
                                                 startActivityForResult(DeliverySlotPickerActivity.createIntent(activity, Store.AccessMode.SHIPPING),
                                                                        SLOT_PICKER_REQUEST_CODE)
                                             },
                                             emptyView = EmptyDeliveryView(view.findViewById(R.id.delivery_empty_view),
                                                                           R.drawable.img_shipping, viewModel.shippingDeliveryMethod!!.minAmountLabel()))

        if (viewModel.isShippingEmptyState) {
            viewManager.showEmptyView()
            viewModel.shippingDeliveryMethod?.apply {
                tagManager.sendMinimumOrderDeliveryMethodMessageView(this, context.getString(R.string.delivery_empty_state_title, this.minAmountLabel()))
            }
        } else {
            if (viewModel.isSingleMode) viewManager.setSubtitle(getString(R.string.delivery_fragment_full_title,
                                                                          getString(R.string.delivery_shipping_fragment_title),
                                                                          getString(R.string.delivery_shipping_fragment_subtitle)))
        }

        bindings.shipping = shippingViewModel
    }

    override fun onResume() {
        super.onResume()
        disposable += viewModel.observeSelectedSlot()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe {
                    if (it.method == Store.AccessMode.SHIPPING) {
                        viewManager.bindSlot(it.timeSlot, it.fees)
                    } else {
                        viewManager.clearSlotView()
                    }
                }
        shippingViewModel.observeAddress()
                .subscribe {address->
                    viewModel.updateShippingAddress(address)
                }
    }

    override fun onStart() {
        super.onStart()
        shippingViewModel.listener = shippingListener
    }

    override fun onStop() {
        disposable.clear()
        shippingViewModel.listener = null
        super.onStop()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (Activity.RESULT_OK != resultCode) return


        when (requestCode) {
            SLOT_PICKER_REQUEST_CODE -> {
                val pickedTimeSlot = data!!.getParcelableExtra<DeliveryMethod.TimeSlot>(DeliverySlotPickerActivity.EXTRA_RESULT_SLOT)
                viewModel.updateSlot(Store.AccessMode.SHIPPING, pickedTimeSlot)
            }
            ADDRESS_PICKER_REQUEST_CODE -> {
                data?.getParcelableExtra<UserAddress>(SelectShippingAddressActivity.EXTRA_CURRENT_CHOSEN_ADDRESS)
                        ?.also { shippingViewModel.updateAddress(it) }
            }
        }
    }

    /* *********************************************
     * ShippingViewModel callbacks
     * *********************************************/
    val shippingListener = object : Listener {
        override fun onEditDeliveryAddress(currentAddress: UserAddress?) {
            startActivityForResult(
                    SelectShippingAddressActivity.createIntent(context, currentAddress),
                    ADDRESS_PICKER_REQUEST_CODE
            )
        }
    }
}