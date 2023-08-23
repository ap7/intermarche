package com.intermarche.moninter.ui.account.management.smsoptin

import android.content.Context
import android.os.Bundle
import android.view.ContextThemeWrapper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.AccountPreferencesRequestCellphoneDialogBinding
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.injector
import kotlinx.coroutines.launch
import javax.inject.Inject

class RequestCellPhoneDialogFragment : DialogFragment() {

    companion object {
        fun newInstance() = RequestCellPhoneDialogFragment()
    }

    var callbacks: Callbacks? = null

    lateinit var bindings: AccountPreferencesRequestCellphoneDialogBinding

    @Inject
    lateinit var viewModelFactory: RequestCellPhoneViewModelFactory
    private val viewModel by viewModels<RequestCellPhoneViewModel> { viewModelFactory }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        val contextThemeWrapper =
            ContextThemeWrapper(activity, R.style.AppTheme)
        bindings = DataBindingUtil.inflate(
            inflater.cloneInContext(contextThemeWrapper),
            R.layout.account_preferences_request_cellphone_dialog,
            container,
            false,
        )
        bindings.model = viewModel
        return bindings.root
    }

    override fun onStart() {
        super.onStart()
        dialog?.apply {
            window?.setLayout(MATCH_PARENT, WRAP_CONTENT)
        }
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        injector.appComponent().inject(this)
        callbacks = context as Callbacks
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.singleEvent.collect {
                    when (it) {
                        RequestCellPhoneViewModel.SingleEvent.Cancel -> {
                            callbacks?.onSmsOptinInvalidated()
                            dismiss()
                        }
                        is RequestCellPhoneViewModel.SingleEvent.UpdateFailed -> {
                            viewModel.serverError.set(
                                it.throwable.toCommonErrorStringRes(isWriteOperation = true),
                            )
                        }
                        RequestCellPhoneViewModel.SingleEvent.UpdateSuccessful -> {
                            callbacks?.onSmsOptinValidated()
                            dismiss()
                        }
                    }
                }
            }
        }
    }

    /* ****************************************
     * Exposed callbacks
     * ****************************************/

    interface Callbacks {
        fun onSmsOptinValidated()
        fun onSmsOptinInvalidated()
    }
}
