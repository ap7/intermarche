package com.intermarche.moninter.ui.checkout

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.DialogFragment
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.DeliveryBenefitWarningDialogBinding
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.checkout.DeliveryAlertDialogViewModel.OnDialogClickListener
import com.intermarche.moninter.ui.utils.requiredArguments
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.toJavaArrayList
import javax.inject.Inject


class DeliveryAlertDialogFragment : DialogFragment() {

    companion object {
        fun newInstance(loyaltyBenefitExpirationItemList: List<ShoppingCart.Item>,
                        loyaltyBenefitAmountExpired: Double,
                        selectedSlot: TimeSlot): DeliveryAlertDialogFragment {
            return DeliveryAlertDialogFragment().apply {
                val args = Bundle()
                args.putParcelableArrayList(ITEM_LIST_ARG, loyaltyBenefitExpirationItemList.toJavaArrayList())
                args.putDouble(BENEFIT_AMOUNT_ARG, loyaltyBenefitAmountExpired)
                args.putParcelable(SELECTED_SLOT_ARG, selectedSlot)
                this.arguments = args
            }
        }
    }

    //================================================
    // Fields
    //================================================

    private lateinit var binding: DeliveryBenefitWarningDialogBinding
    private lateinit var viewModel: DeliveryAlertDialogViewModel

    @Inject lateinit var viewModelFactory: DeliveryAlertDialogViewModelFactory

    //================================================
    // Lifecycle
    //================================================

    override fun onAttach(context: Context) {
        super.onAttach(context)
        val activity = requireActivity()
        try {
            activity.injector.checkoutComponent().inject(this)
        } catch (e: UninitializedPropertyAccessException) {
            Log.e(DeliveryAlertDialogFragment::class.java.canonicalName, "CheckoutComponent should be initialized before accession")
            activity.goTo(ShoppingCartActivity.createIntent(activity))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requiredArguments {
            val loyaltyBenefitExpirationItemList: List<ShoppingCart.Item> = getParcelableArrayList(ITEM_LIST_ARG)
            val loyaltyBenefitAmountExpired = getDouble(BENEFIT_AMOUNT_ARG)
            val selectedSlot: TimeSlot = getParcelable(SELECTED_SLOT_ARG)

            viewModel = viewModelFactory.supply(loyaltyBenefitExpirationItemList, loyaltyBenefitAmountExpired, selectedSlot, object : OnDialogClickListener {
                override fun onConfirm(timeSlot: TimeSlot) = (activity as OnDialogClickListener).onConfirm(timeSlot)
                override fun onCancel() = dismiss()
            })
        }

    }


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = DataBindingUtil.inflate<DeliveryBenefitWarningDialogBinding>(inflater,
                                                                               R.layout.delivery_benefit_warning_dialog,
                                                                               container,
                                                                               false).apply {
            viewModel = this@DeliveryAlertDialogFragment.viewModel
        }
        return binding.root
    }
}

private const val ITEM_LIST_ARG = "itemList"
private const val BENEFIT_AMOUNT_ARG = "benefitAmountExpired"
private const val SELECTED_SLOT_ARG = "selectedSlot"
