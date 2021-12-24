package com.intermarche.moninter.ui.account.loyalty.voucher

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.VouchersAvailableFragmentBinding
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.utils.getActivityViewModel
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class AvailableVouchersFragment : BaseFragment() {
    companion object {

        fun newInstance(): AvailableVouchersFragment = AvailableVouchersFragment()
    }

    @Inject
    lateinit var viewModelFactory: UserVouchersViewModelFactory

    private lateinit var bindings: VouchersAvailableFragmentBinding
    private lateinit var viewModel: UserVouchersViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        bindings = DataBindingUtil.inflate(
            inflater,
            R.layout.vouchers_available_fragment,
            container,
            false
        )
        return bindings.root
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        injector.appComponent().inject(this)
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)

        // ViewModel is shared between this fragment and LoadedVouchersFragment
        viewModel = getActivityViewModel { viewModelFactory.supply() }
        bindings.model = viewModel
    }
}
