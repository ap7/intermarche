package com.intermarche.moninter.ui.checkout.delivery

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.ui.checkout.CheckoutFlowFragment
import com.intermarche.moninter.ui.checkout.minAmountLabel
import com.intermarche.moninter.ui.checkout.shipping.ShippingExtraCostViewModel
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.molecules.ItmDialog
import com.intermarche.moninter.ui.designsystem.organisms.EmptyStateFromModel
import com.intermarche.moninter.ui.designsystem.utils.DialogUIState
import com.intermarche.moninter.ui.store.delivery.TimeSlotsView
import com.intermarche.moninter.ui.store.delivery.toTitle
import com.intermarche.moninter.ui.utils.requiredArguments
import com.intermarche.moninter.utils.PagerAware
import com.intermarche.moninter.utils.injector
import kotlinx.coroutines.launch

open class DeliverySlotsFragment : CheckoutFlowFragment(), PagerAware {

    protected val activityViewModel: DeliveryMethodsMainViewModel by activityViewModels()

    protected var viewManager: DeliverySlotsViewManager? = null
    protected lateinit var deliveryMethod: DeliveryMethod

    protected var isInEmptyState: Boolean = false

    companion object {
        private const val DELIVERY_METHOD_ARG = "DELIVERY_METHOD_ARG"
        private const val IS_SINGLE_ARG = "IS_SINGLE_ARG"

        fun newInstance(
            deliveryMethod: DeliveryMethod,
            isInSingleMode: Boolean
        ): DeliverySlotsFragment {
            val bundle = createBundle(deliveryMethod, isInSingleMode)
            return DeliverySlotsFragment().apply { arguments = bundle }
        }

        fun createBundle(
            deliveryMethod: DeliveryMethod,
            isInSingleMode: Boolean
        ): Bundle {
            return Bundle().apply {
                putParcelable(DELIVERY_METHOD_ARG, deliveryMethod)
                putBoolean(IS_SINGLE_ARG, isInSingleMode)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.delivery_slots_fragment, container, false)
    }

    override fun onPageSelected() {
        requiredArguments {
            val deliveryMethod: DeliveryMethod = getParcelable(DELIVERY_METHOD_ARG)!!
            tagManager.sendShowTimeSlotsFromCheckout(deliveryMethod)
        }
    }

    @SuppressWarnings("LongMethod")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        requiredArguments {
            deliveryMethod = getParcelable(DELIVERY_METHOD_ARG)!!
            val isInSingleMode: Boolean = getBoolean(IS_SINGLE_ARG)
            val invalidState = activityViewModel.getInvalidState(deliveryMethod.accessMode)

            isInEmptyState = invalidState != null

            invalidState?.let {
                view.findViewById<ComposeView>(R.id.delivery_empty_view).setContent {
                    MonInterTheme {
                        EmptyStateFromModel(emptyStateModel = it)
                    }
                }
            }

            view.findViewById<ComposeView>(R.id.delivery_legal_notice_dialog).setContent {
                val state = activityViewModel.state.collectAsStateWithLifecycle()
                MonInterTheme {
                    AnimatedVisibility(visible = state.value.shouldShowLegalNoticeDialog) {
                        ItmDialog(
                            error = DialogUIState(
                                titleRes = R.string.delivery_shipping_legal_notice_dialog_title,
                                messageRes = R.string.delivery_shipping_legal_notice_dialog_desc,
                                primaryActionLabelRes = R.string.ok,
                                primaryAction = { activityViewModel.hideLegalNoticeDialog() }
                            )
                        )
                    }
                }
            }

            viewManager = DeliverySlotsViewManager(
                view = view,
                timeSlotView = TimeSlotsView(
                    view = view.findViewById(R.id.time_slot_picker_list),
                    accessMode = deliveryMethod.accessMode,
                    days = deliveryMethod.daysList,
                    onDeliverySlotSelected = { timeSlot ->
                        activityViewModel.selectTimeSlot(deliveryMethod.accessMode, timeSlot.slot)
                    },
                    isInSingleMode = isInSingleMode,
                    shippingExtraCostViewModel = ShippingExtraCostViewModel(deliveryMethod),
                    price = activityViewModel.getCartPrice(),
                    bagsItemViewModel = activityViewModel.getOwnBagsItemViewModel(deliveryMethod.accessMode),
                    tagManager = tagManager,
                    onLegalNoticeMoreInfo = { activityViewModel.showLegalNoticeDialog() }
                ),

                emptyView = view.findViewById<View>(R.id.delivery_empty_view_container)
            )

            if (isInEmptyState) {
                viewManager?.showEmptyView()
                deliveryMethod.let {
                    tagManager.sendMinimumOrderDeliveryMethodMessageView(
                        it,
                        requireContext().getString(
                            R.string.delivery_error_min_command_title,
                            it.minAmountLabel()
                        )
                    )
                }
            }

            activityViewModel.selectedTimeSlot.observe(viewLifecycleOwner) { selected: Pair<AccessMode, Int>? ->
                val slotId = if (selected?.first == deliveryMethod.accessMode)
                    selected.second else null
                viewManager?.updateSelected(slotId)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        context?.let { context ->
            tagManager.tagEvent(
                context.getString(R.string.interaction_checkout_shipping_tab),
                deliveryMethod.toTitle(context)
            )
        }
        viewManager?.onResume()
        lifecycleScope.launch {
            activityViewModel.setCartFooterVisible(!isInEmptyState)
        }
    }

    override fun inject() {
        requireActivity().injector.checkoutComponent().inject(this)
    }
}
