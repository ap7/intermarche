package com.intermarche.moninter.ui.account.management.smsoptin

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.DialogFragment
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.AccountPreferencesRequestCellphoneDialogBinding
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class RequestCellPhoneDialogFragment : DialogFragment(), RequestCellPhoneViewModel.Listener {

    companion object {
        fun newInstance() = RequestCellPhoneDialogFragment()
    }

    var callbacks: Callbacks? = null

    lateinit var bindings: AccountPreferencesRequestCellphoneDialogBinding
    lateinit var viewModel: RequestCellPhoneViewModel

    @Inject
    lateinit var viewModelFactory: RequestCellPhoneViewModelFactory

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        bindings = DataBindingUtil.inflate(
            inflater,
            R.layout.account_preferences_request_cellphone_dialog,
            container,
            false
        )
        return bindings.root
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        injector.appComponent().inject(this)

        viewModel = getViewModel { viewModelFactory.supply() }.also {
            it.listener = this
        }
        bindings.model = viewModel
    }

    override fun onStart() {
        super.onStart()
        dialog?.apply {
            window?.setLayout(MATCH_PARENT, WRAP_CONTENT)
        }
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        callbacks = context as Callbacks
    }

    override fun onDetach() {
        super.onDetach()
        callbacks = null
    }

    /* ****************************************
     * ViewModel listener
     * ****************************************/
    override fun onCancel() {
        callbacks?.onSmsOptinInvalidated()
        dismiss()
    }

    override fun onSuccess() {
        callbacks?.onSmsOptinValidated()
        dismiss()
    }

    /* ****************************************
     * Exposed callbacks
     * ****************************************/

    interface Callbacks {
        fun onSmsOptinValidated()
        fun onSmsOptinInvalidated()
    }
}
