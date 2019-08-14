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
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod.TimeSlot
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.checkout.BaseDeliveryAlertDialogViewModel.OnDialogClickListener
import com.intermarche.moninter.ui.utils.requiredArguments
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.toJavaArrayList
import javax.inject.Inject


class LoyaltyBenefitExpirationDialogFragment : BaseDeliveryAlertDialog() {


    override fun supplyViewModel(bundle: Bundle): BaseDeliveryAlertDialogViewModel {

        val loyaltyBenefitExpirationItemList: List<ShoppingCart.Item> = bundle.getParcelableArrayList(ITEM_LIST_ARG)
                ?: ArrayList()
        val loyaltyBenefitAmountExpired = bundle.getDouble(BENEFIT_AMOUNT_ARG)
        val selectedSlot: TimeSlot = bundle.getParcelable(SELECTED_SLOT_ARG)

        return viewModelFactory.supplyLoyaltyBenefitExpirationViewModel(loyaltyBenefitExpirationItemList, loyaltyBenefitAmountExpired, selectedSlot, object : OnDialogClickListener {
            override fun onConfirm(timeSlot: TimeSlot, items: List<Item>, isClosedRyaon: Boolean, accessMode: AccessMode?) {
                (activity as OnDialogClickListener).onConfirm(timeSlot, items, false)
                dismiss()
            }

            override fun onCancel() = dismiss()
        })

    }

    companion object {
        fun newInstance(loyaltyBenefitExpirationItemList: List<ShoppingCart.Item>,
                        loyaltyBenefitAmountExpired: Double,
                        selectedSlot: TimeSlot): LoyaltyBenefitExpirationDialogFragment {
            return LoyaltyBenefitExpirationDialogFragment().apply {
                val args = Bundle()
                args.putParcelableArrayList(ITEM_LIST_ARG, loyaltyBenefitExpirationItemList.toJavaArrayList())
                args.putDouble(BENEFIT_AMOUNT_ARG, loyaltyBenefitAmountExpired)
                args.putParcelable(SELECTED_SLOT_ARG, selectedSlot)
                this.arguments = args
            }
        }
    }


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = DataBindingUtil.inflate<DeliveryBenefitWarningDialogBinding>(inflater,
                                                                               R.layout.delivery_benefit_warning_dialog,
                                                                               container,
                                                                               false).apply {
            viewModel = this@LoyaltyBenefitExpirationDialogFragment.viewModel as LoyaltyBenefitExpirationViewModel
        }
        return binding.root
    }
}

private const val ITEM_LIST_ARG = "itemList"
private const val LABELS_LIST_ARG = "labels"
private const val BENEFIT_AMOUNT_ARG = "benefitAmountExpired"
private const val SELECTED_SLOT_ARG = "selectedSlot"
private const val ACCESS_MODE_ARG = "selectedAccesMode"


class ClosedRayonDialogAlert : BaseDeliveryAlertDialog(), OnDialogClickListener {

    override fun onConfirm(timeSlot: TimeSlot, items: List<Item>, isClosedRyaon: Boolean, accessMode: AccessMode?) {
        (activity as OnDialogClickListener).onConfirm(timeSlot, items, true, selectedAccess)
        dismiss()
    }


    override fun onCancel() {
        dismiss()
    }

    companion object {
        fun newInstance(labelsRayons: List<String>,
                        items: List<ShoppingCart.Item>,
                        selectedSlot: TimeSlot,
                        selectedAccess: AccessMode?): ClosedRayonDialogAlert {
            return ClosedRayonDialogAlert().apply {
                val args = Bundle()
                args.putParcelableArrayList(ITEM_LIST_ARG, items.toJavaArrayList())
                args.putStringArrayList(LABELS_LIST_ARG, labelsRayons.toJavaArrayList())
                args.putParcelable(SELECTED_SLOT_ARG, selectedSlot)
                args.putParcelable(ACCESS_MODE_ARG, selectedAccess)
                this.arguments = args
            }
        }

    }

    private var selectedAccess: AccessMode? = null
    override fun supplyViewModel(bundle: Bundle): BaseDeliveryAlertDialogViewModel {
        val items: List<ShoppingCart.Item> = bundle.getParcelableArrayList(ITEM_LIST_ARG) ?: emptyList()

        val labelsRayons: List<String> = bundle.getStringArrayList(LABELS_LIST_ARG) ?: emptyList()

        val selectedSlot: TimeSlot = bundle.getParcelable(SELECTED_SLOT_ARG)
        selectedAccess = bundle.getParcelable<AccessMode>(ACCESS_MODE_ARG)
        return viewModelFactory.supplyClosedRayonAlertDialogViewModel(items = items, rayonsLabel = labelsRayons, selectedSlot = selectedSlot, onDialogClickListener = this)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = DataBindingUtil.inflate<DeliveryBenefitWarningDialogBinding>(inflater,
                                                                               R.layout.delivery_benefit_warning_dialog,
                                                                               container,
                                                                               false).apply {
            viewModel = this@ClosedRayonDialogAlert.viewModel as ClosedRayonAlertDialogViewModel
        }
        return binding.root
    }

}

abstract class BaseDeliveryAlertDialog() : DialogFragment() {

    lateinit var binding: DeliveryBenefitWarningDialogBinding
    lateinit var viewModel: BaseDeliveryAlertDialogViewModel
    @Inject lateinit var viewModelFactory: DeliveryAlertDialogViewModelFactory

    abstract fun supplyViewModel(bundle: Bundle): BaseDeliveryAlertDialogViewModel
    //================================================
    // Lifecycle
    //================================================

    override fun onAttach(context: Context) {
        super.onAttach(context)
        val activity = requireActivity()
        try {
            activity.injector.checkoutComponent().inject(this)
        } catch (e: UninitializedPropertyAccessException) {
            Log.e(BaseDeliveryAlertDialog::class.java.canonicalName, "CheckoutComponent should be initialized before accession")
            activity.goTo(ShoppingCartActivity.createIntent(activity))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requiredArguments {
            viewModel = supplyViewModel(this)
        }
    }

}