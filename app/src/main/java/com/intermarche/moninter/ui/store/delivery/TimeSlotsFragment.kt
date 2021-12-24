package com.intermarche.moninter.ui.store.delivery

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.checkout.shipping.ShippingExtraCostViewModel
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector

class TimeSlotsFragment : BaseFragment() {

    companion object {
        private const val DELIVERY_METHOD_ARG = "DELIVERY_METHOD_ARG"
        private const val IS_IN_SINGLE_MODE_ARG = "IS_IN_SINGLE_MODE_ARG"
        fun newInstance(
            deliveryMethod: DeliveryMethod?,
            isInSingleMode: Boolean
        ): TimeSlotsFragment {
            val bundle = Bundle()
            bundle.putParcelable(DELIVERY_METHOD_ARG, deliveryMethod)
            bundle.putBoolean(IS_IN_SINGLE_MODE_ARG, isInSingleMode)
            return TimeSlotsFragment().apply { arguments = bundle }
        }
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        val activity = requireActivity()
        try {
            activity.injector.appComponent().inject(this)
        } catch (e: UninitializedPropertyAccessException) {
            activity.goTo(HomeActivity.createIntent(activity))
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.time_slots_fragment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val arguments = this.arguments ?: return
        val deliveryMethod: DeliveryMethod = arguments.getParcelable(DELIVERY_METHOD_ARG)!!
        val isInSingleMode = arguments.getBoolean(IS_IN_SINGLE_MODE_ARG)

        TimeSlotsView(
            view = view.findViewById(R.id.time_slot_picker_list),
            accessMode = deliveryMethod.accessMode,
            isInSingleMode = isInSingleMode,
            days = deliveryMethod.daysList,
            shippingExtraCostViewModel = ShippingExtraCostViewModel(deliveryMethod),
            tagManager = tagManager
        )
    }

    override fun onResume() {
        super.onResume()
        tagManager.sendDeleveryOrWithdrawalSlots()
    }
}
