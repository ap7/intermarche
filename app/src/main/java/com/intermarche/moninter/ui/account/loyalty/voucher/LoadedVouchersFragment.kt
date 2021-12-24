package com.intermarche.moninter.ui.account.loyalty.voucher

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.VouchersLoadedFragmentBinding
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.utils.getActivityViewModel
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class LoadedVouchersFragment : BaseFragment() {

    companion object {
        fun newInstance(): LoadedVouchersFragment = LoadedVouchersFragment()
    }

    @Inject
    lateinit var viewModelFactory: UserVouchersViewModelFactory
    lateinit var viewModel: UserVouchersViewModel
    lateinit var bindings: VouchersLoadedFragmentBinding

    override fun onAttach(context: Context) {
        super.onAttach(context)
        injector.appComponent().inject(this)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        bindings =
            DataBindingUtil.inflate(inflater, R.layout.vouchers_loaded_fragment, container, false)
        return bindings.root
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        viewModel = getActivityViewModel { viewModelFactory.supply() }
        bindings.model = viewModel
    }
}
