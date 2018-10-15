package com.intermarche.moninter.ui.account.management.address

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.AccountAddressEditZipcodeFragmentBinding
import com.intermarche.moninter.ui.account.management.address.EditCityViewModel.Listener
import com.intermarche.moninter.ui.utils.requiredArguments
import com.intermarche.moninter.utils.getActivityViewModel
import com.intermarche.moninter.utils.injector
import io.reactivex.disposables.CompositeDisposable
import kotlinx.android.synthetic.main.account_address_edit_zipcode_fragment.*
import javax.inject.Inject

class AccountEditShippingAddressRestrictZipcodeFragment : Fragment(), Listener {

    companion object {
        private const val ARG_FORCE_FAVORITE = "FORCE_FAVORITE"


        fun newInstance(forceFavorite: Boolean) = AccountEditShippingAddressRestrictZipcodeFragment().apply {
            arguments = Bundle().apply {
                putBoolean(ARG_FORCE_FAVORITE, forceFavorite)
            }
        }
    }

    /* *********************************************
     * Callbacks
     * *********************************************/
    interface Callbacks {
        fun onZipcodeValidated(zipcodeView: View, cityView: View)
    }

    var callbacks: Callbacks? = null

    /* *********************************************
     * Lifecycle
     * *********************************************/

    val compositeDisposable = CompositeDisposable()

    lateinit var binding: AccountAddressEditZipcodeFragmentBinding
    @Inject lateinit var vmFactory: AccountEditShippingAddressViewModelFactory

    lateinit var viewModel: AccountEditShippingAddressViewModel

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        DataBindingUtil.inflate<AccountAddressEditZipcodeFragmentBinding>(inflater,
                                                                          R.layout.account_address_edit_zipcode_fragment,
                                                                          container,
                                                                          false).let {
            binding = it
            return it.root
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        injector.appComponent().inject(this)

        // Depending on the situation, this viewModel may be shared with another fragment inside the same activity
        // => that's why getActivityViewModel()
        requiredArguments {
            viewModel = getActivityViewModel { vmFactory.supply(null, getBoolean(ARG_FORCE_FAVORITE, false), restrictToStore = true) }
        }

        binding.cityViewModel = viewModel.cityViewModel
    }

    override fun onAttach(context: Context?) {
        super.onAttach(context)
        callbacks = context as Callbacks
    }

    override fun onDetach() {
        super.onDetach()
        callbacks = null
    }

    override fun onResume() {
        super.onResume()
        viewModel.cityViewModel.listener = this
    }

    override fun onPause() {
        super.onPause()
        viewModel.cityViewModel.listener = null
    }

    override fun onAddressValidated() {
        callbacks?.onZipcodeValidated(account_address_edit_zipcode, account_address_edit_city)
    }

}