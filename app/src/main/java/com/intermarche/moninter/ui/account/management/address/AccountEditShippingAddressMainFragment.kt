package com.intermarche.moninter.ui.account.management.address

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.AccountAddressEditMainFragmentBinding
import com.intermarche.moninter.domain.account.UserAddress
import com.intermarche.moninter.ui.account.management.address.AccountEditShippingAddressViewModel.Listener
import com.intermarche.moninter.ui.utils.requiredArguments
import com.intermarche.moninter.utils.getActivityViewModel
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class AccountEditShippingAddressMainFragment : Fragment(), Listener {
    companion object {
        private const val ARG_INITIAL_ADDRESS = "INITIAL_ADDRESS"
        private const val ARG_FORCE_FAVORITE = "FORCE_FAVORITE"
        private const val ARG_RESTRICT_TO_STORE = "RESTRICT_TO_STORE"

        fun newInstance(initialAddress: UserAddress?, forceFavorite: Boolean, restrictToStore: Boolean = false): AccountEditShippingAddressMainFragment =
                AccountEditShippingAddressMainFragment().apply {
                    arguments = Bundle().apply {
                        putParcelable(ARG_INITIAL_ADDRESS, initialAddress)
                        putBoolean(ARG_FORCE_FAVORITE, forceFavorite)
                        putBoolean(ARG_RESTRICT_TO_STORE, restrictToStore)
                    }
                }
    }

    /* *********************************************
     * Callbacks
     * *********************************************/
    interface Callbacks {
        fun onAddressSaved()
        fun onSaveFailed(throwable: Throwable)
        fun onBackToZipcodeRestrictedPart()
    }

    var callbacks: Callbacks? = null

    /* *********************************************
     * Lifecycle
     * *********************************************/

    lateinit var bindings: AccountAddressEditMainFragmentBinding
    @Inject lateinit var vmFactory: AccountEditShippingAddressViewModelFactory

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        DataBindingUtil.inflate<AccountAddressEditMainFragmentBinding>(inflater,
                                                                       R.layout.account_address_edit_main_fragment,
                                                                       container,
                                                                       false).let {
            bindings = it
            return it.root
        }
    }

    lateinit var viewModel: AccountEditShippingAddressViewModel

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        injector.appComponent().inject(this)

        // Depending on the situation, this viewModel may be shared with another fragment inside the same activity
        // => that's why getActivityViewModel()
        requiredArguments {
            viewModel = getActivityViewModel {
                vmFactory.supply(getParcelable(ARG_INITIAL_ADDRESS),
                                 getBoolean(ARG_FORCE_FAVORITE, false),
                                 getBoolean(ARG_RESTRICT_TO_STORE, false))
            }

            bindings.model = viewModel
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.listener = this
    }

    override fun onPause() {
        super.onPause()
        viewModel.listener = null
    }

    override fun onAttach(context: Context?) {
        super.onAttach(context)
        callbacks = context as? Callbacks
    }

    override fun onDetach() {
        super.onDetach()
        callbacks = null
    }

    /* *********************************************
     * View Model Handlers
     * *********************************************/

    override fun onAddressSaved() {
        callbacks?.onAddressSaved()
    }

    override fun onSaveFailed(throwable: Throwable) {
        callbacks?.onSaveFailed(throwable)
    }

    override fun onEditRestrictedPart() {
        if (!arguments!!.getBoolean(ARG_RESTRICT_TO_STORE)) throw IllegalStateException("Not in zipcode-restricted mode !")
        callbacks?.onBackToZipcodeRestrictedPart()
    }
}
