package com.intermarche.moninter.ui.account.management.discount

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.AccountDiscountCodesFragmentBinding
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.utils.TitledFragment
import com.intermarche.moninter.utils.getActivityViewModel
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class AccountDiscountCodesFragment : BaseFragment(), TitledFragment {

    override val title: String by lazy {
        getString(R.string.account_discounts_codes_title)
    }

    companion object {
        fun newInstance(): AccountDiscountCodesFragment = AccountDiscountCodesFragment()
    }

    private lateinit var binding: AccountDiscountCodesFragmentBinding

    @Inject
    lateinit var viewModelFactory: AccountDiscountsViewModelFactory
    private lateinit var viewModel: AccountDiscountsViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        binding = DataBindingUtil.inflate(
            inflater,
            R.layout.account_discount_codes_fragment,
            container,
            false,
        )
        return binding.root
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        injector.appComponent().inject(this)
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        viewModel = getActivityViewModel { viewModelFactory.supply() }

        binding.model = viewModel.codes
    }
}
