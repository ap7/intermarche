package com.intermarche.moninter.ui.checkout

import android.content.Context
import android.os.Bundle
import android.support.v4.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.tools.analytics.sendMinimumOrderDeliveryMethodMessageView
import com.intermarche.moninter.ui.store.delivery.UiTimeSlotItem
import com.intermarche.moninter.utils.injector
import org.threeten.bp.ZonedDateTime
import javax.inject.Inject

class DeliverySlotsFragment : Fragment() {

    interface Callbacks {
        fun onTimeSlotPicked(item: UiTimeSlotItem)
    }

    @Inject lateinit var tagManager: TagManager

    private lateinit var viewManager: DeliverySlotsViewManager

    private var callbacks: Callbacks? = null

    companion object {
        private const val DELIVERY_METHOD_ARG = "DELIVERY_METHOD_ARG"
        private const val IS_SINGLE_ARG = "IS_SINGLE_ARG"
        private const val IS_EMPTY_ARG = "IS_EMPTY_ARG"
        private const val BENEFIT_EXPIRATION_DATE_ARG = "BENEFIT_EXPIRATION_DATE_ARG"

        fun newInstance(deliveryMethod: DeliveryMethod,
                        isInSingleMode: Boolean,
                        isInEmptyMode: Boolean,
                        benefitExpirationDate: ZonedDateTime?): DeliverySlotsFragment {
            val bundle = Bundle().apply {
                putParcelable(DELIVERY_METHOD_ARG, deliveryMethod)
                putBoolean(IS_SINGLE_ARG, isInSingleMode)
                putBoolean(IS_EMPTY_ARG, isInEmptyMode)
                putSerializable(BENEFIT_EXPIRATION_DATE_ARG, benefitExpirationDate)
            }
            return DeliverySlotsFragment().apply { arguments = bundle }
        }
    }

    override fun onAttach(context: Context?) {
        super.onAttach(context)
        activity.injector.checkoutComponent().inject(this)
        if (context is Callbacks) callbacks = context
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.delivery_slots_fragment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val deliveryMethod: DeliveryMethod = arguments.getParcelable(DELIVERY_METHOD_ARG)
        val isInSingleMode: Boolean = arguments.getBoolean(IS_SINGLE_ARG)
        val isInEmptyState: Boolean = arguments.getBoolean(IS_EMPTY_ARG)
        val benefitExpirationDate = arguments.getSerializable(BENEFIT_EXPIRATION_DATE_ARG) as ZonedDateTime?

        viewManager = DeliverySlotsViewManager(view = view,
                                               timeSlotView = DeliverySlotsView(view = view.findViewById(R.id.time_slot_picker_list),
                                                                                days = deliveryMethod.daysList,
                                                                                benefitExpirationDate = benefitExpirationDate,
                                                                                onDeliverySlotSelected = { timeSlot -> callbacks?.onTimeSlotPicked(timeSlot) }),
                                               emptyView = EmptyDeliveryView(view.findViewById(R.id.delivery_empty_view),
                                                                             R.drawable.img_drive, deliveryMethod.minAmountLabel()))


        if (isInEmptyState) {
            viewManager.showEmptyView()
            deliveryMethod.apply {
                tagManager.sendMinimumOrderDeliveryMethodMessageView(this, context.getString(R.string.delivery_empty_state_title, this.minAmountLabel()))
            }
        } else {
            if (isInSingleMode) {
                viewManager.setSubtitle(getString(R.string.delivery_fragment_full_title,
                                                  getString(deliveryMethod.toTitle()),
                                                  getString(deliveryMethod.toSubtitle())))
            } else {
                viewManager.setSubtitle(getString(deliveryMethod.toSubtitle()))
                viewManager.setDetail(deliveryMethod.toDetail())
                viewManager.setImage(deliveryMethod.toIcon())
            }

        }
    }

    override fun onDetach() {
        callbacks = null
        super.onDetach()
    }

}

internal fun DeliveryMethod.toTitle() = when (accessMode) {
    Store.AccessMode.DRIVE -> R.string.delivery_drive_fragment_title
    Store.AccessMode.DRIVE24 -> R.string.delivery_drive24_fragment_title
    Store.AccessMode.PICKUP -> R.string.delivery_pickup_fragment_title
    Store.AccessMode.SHIPPING -> R.string.delivery_shipping_fragment_title
}

private fun DeliveryMethod.toDetail() = when (accessMode) {
    Store.AccessMode.DRIVE -> R.string.delivery_drive_fragment_desc
    Store.AccessMode.DRIVE24 -> R.string.delivery_drive24_fragment_desc
    Store.AccessMode.PICKUP -> R.string.delivery_pickup_fragment_desc
    Store.AccessMode.SHIPPING -> R.string.delivery_shipping_fragment_desc
}

private fun DeliveryMethod.toSubtitle() = when (accessMode) {
    Store.AccessMode.DRIVE -> R.string.delivery_drive_fragment_subtitle
    Store.AccessMode.DRIVE24 -> R.string.delivery_drive24_fragment_subtitle
    Store.AccessMode.PICKUP -> R.string.delivery_pickup_fragment_subtitle
    Store.AccessMode.SHIPPING -> R.string.delivery_shipping_fragment_subtitle
}

private fun DeliveryMethod.toIcon() = when (accessMode) {
    Store.AccessMode.DRIVE -> R.drawable.ic_drive
    Store.AccessMode.DRIVE24 -> R.drawable.ic_drive_24
    Store.AccessMode.PICKUP -> R.drawable.ic_pickup
    Store.AccessMode.SHIPPING -> R.drawable.ic_shipping
}