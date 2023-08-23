package com.intermarche.moninter.ui.store.restricted

import android.content.Context
import android.os.Bundle
import android.view.ContextThemeWrapper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.DialogFragment
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.StorePrivatePasswordDialogBinding
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ui.store.restricted.PrivateStorePasswordViewModel.Listener
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class PrivateStorePasswordDialogFragment : DialogFragment(), Listener {

    companion object {
        private const val ARG_STORE = "ARG_STORE"

        fun newInstance(store: Store): PrivateStorePasswordDialogFragment {
            return PrivateStorePasswordDialogFragment().apply {
                arguments = Bundle().apply {
                    putParcelable(ARG_STORE, store)
                }
            }
        }
    }

    lateinit var bindings: StorePrivatePasswordDialogBinding

    @Inject
    lateinit var factory: PrivateStorePasswordViewModelFactory
    lateinit var viewModel: PrivateStorePasswordViewModel

    var callbacks: Callbacks? = null

    override fun onAttach(context: Context) {
        super.onAttach(context)
        callbacks = context as Callbacks
        injector.appComponent().inject(this)
    }

    override fun onDetach() {
        super.onDetach()
        callbacks = null
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        val themedInflater = LayoutInflater.from(ContextThemeWrapper(context, R.style.AppTheme))
        bindings = DataBindingUtil.inflate(
            themedInflater,
            R.layout.store_private_password_dialog,
            container,
            false,
        )
        return bindings.root
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        val arguments = this.arguments ?: return
        val store: Store = arguments.getParcelable(ARG_STORE)!!

        viewModel = getViewModel { factory.supply(store) }
        viewModel.listener = this
        bindings.viewModel = viewModel
    }

    /* *********************************************
     * Callbacks
     * *********************************************/

    interface Callbacks {
        fun onStoreSaved(store: Store)
    }

    override fun onStoreSaved(store: Store) {
        callbacks?.onStoreSaved(store)
        dismiss()
    }

    override fun onCancel() {
        dismiss()
    }
}
