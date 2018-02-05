package com.intermarche.moninter.ui.timeslots

import android.os.Bundle
import android.support.v4.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.checkout.DeliveryMethod
import com.intermarche.moninter.ui.checkout.DeliverySlotsView
import org.parceler.Parcels

class TimeSlotsFragment : Fragment() {

    private var deliveryMethod: DeliveryMethod? = null

    companion object {
        const val DELIVERY_METHOD_ARG = "DELIVERY_METHOD_ARG"
        fun newInstance() = TimeSlotsFragment()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.time_slots_fragment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        deliveryMethod = Parcels.unwrap(arguments.getParcelable(DELIVERY_METHOD_ARG))

        TimeSlotsView(view.findViewById(R.id.time_slot_picker_list),
                                    deliveryMethod!!.daysList)
    }
}
