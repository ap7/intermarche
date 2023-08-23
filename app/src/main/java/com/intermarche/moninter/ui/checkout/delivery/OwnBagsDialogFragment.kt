package com.intermarche.moninter.ui.checkout.delivery

import android.os.Bundle
import android.view.ContextThemeWrapper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.activityViewModels
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.DeliveryOwnBagsDialogBinding
import com.intermarche.moninter.ui.checkout.shipping.OwnBagsDialogViewModel

class OwnBagsDialogFragment : DialogFragment() {
    companion object {
        fun newInstance() = OwnBagsDialogFragment()
    }

    private lateinit var bindings: DeliveryOwnBagsDialogBinding

    private val mainViewModel: DeliveryMethodsMainViewModel by activityViewModels()
    private lateinit var viewModel: OwnBagsDialogViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        val contextThemeWrapper =
            ContextThemeWrapper(activity, R.style.AppTheme)
        viewModel = mainViewModel.getOwnBagsDialogViewModel()
        bindings = DeliveryOwnBagsDialogBinding.inflate(
            inflater.cloneInContext(contextThemeWrapper),
            container,
            false,
        )
        isCancelable = false
        bindings.model = viewModel
        bindings.lifecycleOwner = this
        return bindings.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.actionDismiss.observe(this) { dismiss() }
    }
}
