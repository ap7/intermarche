package com.intermarche.moninter.ui.checkout.delivery

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.ui.checkout.CheckoutFlowFragment
import com.intermarche.moninter.ui.checkout.isAvailable
import com.intermarche.moninter.ui.checkout.minAmountLabel
import com.intermarche.moninter.ui.checkout.shipping.ShippingExtraCostViewModel
import com.intermarche.moninter.ui.store.delivery.TimeSlotsView
import com.intermarche.moninter.ui.store.delivery.toTitle
import com.intermarche.moninter.ui.utils.requiredArguments
import com.intermarche.moninter.utils.PagerAware
import com.intermarche.moninter.utils.injector
import io.reactivex.Single
import timber.log.Timber
import javax.inject.Inject

open class DeliverySlotsFragment : CheckoutFlowFragment(), PagerAware {


    @Inject
    lateinit var viewModelFactory: DeliveryMethodsMainViewModelFactory

    protected val activityViewModel: DeliveryMethodsMainViewModel by activityViewModels() { viewModelFactory }

    protected var viewManager: DeliverySlotsViewManager? = null
    protected lateinit var deliveryMethod: DeliveryMethod

    protected var isInEmptyState: Boolean = false

    companion object {
        private const val DELIVERY_METHOD_ARG = "DELIVERY_METHOD_ARG"
        private const val IS_SINGLE_ARG = "IS_SINGLE_ARG"

        fun newInstance(deliveryMethod: DeliveryMethod,
                        isInSingleMode: Boolean): DeliverySlotsFragment {
            val bundle = createBundle(deliveryMethod, isInSingleMode)
            return DeliverySlotsFragment().apply { arguments = bundle }
        }

        fun createBundle(deliveryMethod: DeliveryMethod,
                         isInSingleMode: Boolean): Bundle {
            return Bundle().apply {
                putParcelable(DELIVERY_METHOD_ARG, deliveryMethod)
                putBoolean(IS_SINGLE_ARG, isInSingleMode)
            }
        }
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
            deliveryMethod = getParcelable(DELIVERY_METHOD_ARG)!!
            val isInSingleMode: Boolean = getBoolean(IS_SINGLE_ARG)
            val deliveryMethodAvailabilityStatus = deliveryMethod.isAvailable(activityViewModel?.getCartPrice()
                                                                                      ?: 0.0)
            isInEmptyState = deliveryMethodAvailabilityStatus.isEmptyView()
            activityViewModel.isBagManagementEnabled()
                    .flatMap {
                        val isBagManagementActive = it && deliveryMethod.accessMode == AccessMode.DRIVE && deliveryMethod.isMovingForThePlanet
                        Single.just(isBagManagementActive)
                    }
                    .onErrorReturn { false }
                    .subscribe({ isBagManagementActive ->
                                   val hideNewBanner = if (isBagManagementActive) activityViewModel.isNewFeatureBannerHidden() else false
                                   viewManager = DeliverySlotsViewManager(view = view,
                                                                          timeSlotView = TimeSlotsView(view = view.findViewById(R.id.time_slot_picker_list),
                                                                                                       accessMode = deliveryMethod.accessMode,
                                                                                                       days = deliveryMethod.daysList,
                                                                                                       onDeliverySlotSelected = { timeSlot ->
                                                                                                           activityViewModel.selectTimeSlot(deliveryMethod.accessMode, timeSlot.slot)
                                                                                                       },
                                                                                                       isInSingleMode = isInSingleMode,
                                                                                                       shippingExtraCostViewModel = ShippingExtraCostViewModel(deliveryMethod),
                                                                                                       price = activityViewModel?.getCartPrice()
                                                                                                               ?: 0.0,
                                                                                                       onNeedBagUpdate = { (isUpdate, hideBanner) ->
                                                                                                           if (hideBanner) {
                                                                                                               activityViewModel.hideNewFeatureBanner()
                                                                                                           }
                                                                                                           activityViewModel.updateNeedBag(isUpdate)
                                                                                                       },
                                                                                                       isBagManagementActive = isBagManagementActive,
                                                                                                       hideNewBanner = hideNewBanner,
                                                                                                       tagManager = tagManager),
                                                                          emptyView = EmptyDeliveryView(view.findViewById(R.id.delivery_empty_view),
                                                                                                        deliveryMethod.toImage(),
                                                                                                        deliveryMethodAvailabilityStatus))
                                   if (isInEmptyState) {
                                       viewManager?.showEmptyView()
                                       deliveryMethod.let {
                                           tagManager.sendMinimumOrderDeliveryMethodMessageView(it,
                                                                                                requireContext().getString(R.string.delivery_empty_state_title,
                                                                                                                           it.minAmountLabel()))
                                       }
                                   }

                                   activityViewModel.selectedTimeSlot.observe(viewLifecycleOwner,
                                                                              Observer { selected: Pair<AccessMode, Int>? ->
                                                                                  val slotId = if (selected?.first == deliveryMethod.accessMode)
                                                                                      selected.second else null
                                                                                  viewManager?.updateSelected(slotId)
                                                                              })
                               }, {
                                   Timber.e(it)
                               })

        }
    }

    override fun onResume() {
        super.onResume()
        context?.let { context ->
            tagManager.tagEvent(context,
                                context.getString(R.string.interaction_checkout_shipping_tab),
                                deliveryMethod.toTitle(context))
        }
        viewManager?.onResume()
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
