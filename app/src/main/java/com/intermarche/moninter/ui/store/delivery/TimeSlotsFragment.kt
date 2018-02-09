package com.intermarche.moninter.ui.store.delivery

import android.os.Bundle
import android.support.v4.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import org.parceler.Parcels

class TimeSlotsFragment : Fragment() {

    companion object {
        private const val DELIVERY_METHOD_ARG = "DELIVERY_METHOD_ARG"
        fun newInstance(deliveryMethod: DeliveryMethod?) : TimeSlotsFragment {
            val bundle = Bundle()
            bundle.putParcelable(DELIVERY_METHOD_ARG, Parcels.wrap(deliveryMethod))
            return TimeSlotsFragment().apply { arguments = bundle }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.time_slots_fragment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val deliveryMethod: DeliveryMethod = Parcels.unwrap(arguments.getParcelable(DELIVERY_METHOD_ARG))
        TimeSlotsView(view.findViewById(R.id.time_slot_picker_list),
                      deliveryMethod.daysList)
    }
}
