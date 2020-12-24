package com.intermarche.moninter.ui.checkout

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.ui.checkout.shipping.ShippingExtraCostViewModel
import com.intermarche.moninter.ui.store.delivery.TimeSlotsView
import com.intermarche.moninter.ui.store.delivery.UiTimeSlotItem
import com.intermarche.moninter.ui.utils.requiredArguments
import com.intermarche.moninter.utils.PagerAware
import com.intermarche.moninter.utils.injector
import org.threeten.bp.ZonedDateTime

open class DeliverySlotsFragment : CheckoutFlowFragment(), PagerAware {

    interface Callbacks {
        fun onTimeSlotPicked(item: UiTimeSlotItem, showMessageDelete: Boolean = false, accessMode: AccessMode?)
        fun onNeedBagUpdate(newValue: Boolean)
    }

    protected lateinit var viewManager: DeliverySlotsViewManager

    private var callbacks: Callbacks? = null

    protected var isInEmptyState: Boolean = false

    companion object {
        private const val DELIVERY_METHOD_ARG = "DELIVERY_METHOD_ARG"
        private const val IS_SINGLE_ARG = "IS_SINGLE_ARG"
        private const val CART_SUMMARY_ARG = "CART_SUMMARY_ARG"
        private const val BENEFIT_EXPIRATION_DATE_ARG = "BENEFIT_EXPIRATION_DATE_ARG"

        fun newInstance(deliveryMethod: DeliveryMethod,
                        isInSingleMode: Boolean,
                        cartSummary: ShoppingCartSummary,
                        benefitExpirationDate: ZonedDateTime?): DeliverySlotsFragment {
            val bundle = createBundle(deliveryMethod, isInSingleMode, cartSummary, benefitExpirationDate)
            return DeliverySlotsFragment().apply { arguments = bundle }
        }

        fun createBundle(deliveryMethod: DeliveryMethod,
                         isInSingleMode: Boolean,
                         cartSummary: ShoppingCartSummary,
                         benefitExpirationDate: ZonedDateTime?): Bundle {
            return Bundle().apply {
                putParcelable(DELIVERY_METHOD_ARG, deliveryMethod)
                putBoolean(IS_SINGLE_ARG, isInSingleMode)
                putParcelable(CART_SUMMARY_ARG, cartSummary)
                putSerializable(BENEFIT_EXPIRATION_DATE_ARG, benefitExpirationDate)
            }
        }
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is Callbacks) callbacks = context
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.delivery_slots_fragment, container, false)
    }

    override fun onPageSelected() {
        requiredArguments {
            val deliveryMethod: DeliveryMethod = getParcelable(DELIVERY_METHOD_ARG)!!
            tagManager.sendShowTimeSlotsFromCheckout(deliveryMethod)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        requiredArguments {
            val deliveryMethod: DeliveryMethod = getParcelable(DELIVERY_METHOD_ARG)!!
            val isInSingleMode: Boolean = getBoolean(IS_SINGLE_ARG)
            val cartSummary: ShoppingCartSummary = getParcelable(CART_SUMMARY_ARG)!!
            val benefitExpirationDate = getSerializable(BENEFIT_EXPIRATION_DATE_ARG) as ZonedDateTime?
            val deliveryMethodAvailabilityStatus = deliveryMethod.isAvailable(cartSummary.price)

            isInEmptyState = deliveryMethodAvailabilityStatus.isEmptyView()

            viewManager = DeliverySlotsViewManager(view = view,
                                                   timeSlotView = TimeSlotsView(view = view.findViewById(R.id.time_slot_picker_list),
                                                                                accessMode = deliveryMethod.accessMode,
                                                                                days = deliveryMethod.daysList,
                                                                                benefitExpirationDate = benefitExpirationDate,
                                                                                onDeliverySlotSelected = { timeSlot ->
                                                                                    callbacks?.onTimeSlotPicked(timeSlot, accessMode = deliveryMethod.accessMode)
                                                                                },
                                                                                isInSingleMode = isInSingleMode,
                                                                                shippingExtraCostViewModel = ShippingExtraCostViewModel(deliveryMethod),
                                                                                price = cartSummary.price,
                                                                                onNeedBagUpdate = { newValue ->
                                                                                    callbacks?.onNeedBagUpdate(newValue)
                                                                                },
                                                                                isMovingForThePlanet = deliveryMethod.isMovingForThePlanet,
                                                                                tagManager = tagManager),
                                                   emptyView = EmptyDeliveryView(view.findViewById(R.id.delivery_empty_view),
                                                                                 deliveryMethod.toImage(),
                                                                                 deliveryMethodAvailabilityStatus))

            if (isInEmptyState) {
                viewManager.showEmptyView()
                deliveryMethod.let {
                    tagManager.sendMinimumOrderDeliveryMethodMessageView(it,
                                                                         requireContext().getString(R.string.delivery_empty_state_title,
                                                                                                    it.minAmountLabel()))
                }
            }
        }
    }

    override fun onDetach() {
        callbacks = null
        super.onDetach()
    }

    override fun inject() {
        requireActivity().injector.checkoutComponent().inject(this)
    }

}

private fun DeliveryMethod.toImage() = when (accessMode) {
    Store.AccessMode.DRIVE -> R.drawable.img_drive
    Store.AccessMode.DRIVE24 -> R.drawable.img_drive24
    Store.AccessMode.PICKUP -> R.drawable.img_pickup
    Store.AccessMode.SHIPPING -> R.drawable.img_shipping
}
