package com.intermarche.moninter.ui.checkout.delivery

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.DeliveryBenefitWarningDialogBinding
import com.intermarche.moninter.domain.store.Store.AccessMode
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.utils.requiredArguments
import com.intermarche.moninter.utils.getActivityViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class ClosedRayonDialogAlert: DialogFragment() {
    companion object {
        fun newInstance() = ClosedRayonDialogAlert()
    }

    lateinit var binding: DeliveryBenefitWarningDialogBinding

    @Inject lateinit var mainViewModelFactory: DeliveryMethodsMainViewModelFactory
    private val mainViewModel: DeliveryMethodsMainViewModel by activityViewModels()

    private val viewModel by viewModels<ClosedRayonAlertDialogViewModel> {
        DeliveryAlertDialogViewModelFactory(requireContext(), mainViewModel)
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        val activity = requireActivity()
        try {
            activity.injector.checkoutComponent().inject(this)
        } catch (e: UninitializedPropertyAccessException) {
            Log.e(ClosedRayonDialogAlert::class.java.canonicalName, "CheckoutComponent should be initialized before accession")
            activity.goTo(ShoppingCartActivity.createIntent(activity))
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = DataBindingUtil.inflate<DeliveryBenefitWarningDialogBinding>(
                inflater,
                R.layout.delivery_benefit_warning_dialog,
                container,
                false)
        binding.viewModel = viewModel
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.actionDismiss.observe(viewLifecycleOwner, Observer { if (it) dismiss() })
    }
}
