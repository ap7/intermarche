package com.intermarche.moninter.ui.account.management.discount

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.AccountDiscountCodeDetailsFragmentBinding
import com.intermarche.moninter.domain.discount.BenefitCode
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.utils.TitledFragment
import com.intermarche.moninter.utils.getActivityViewModel
import com.intermarche.moninter.utils.injector
import timber.log.Timber
import javax.inject.Inject

class AccountDiscountCodeDetailsFragment : BaseFragment(), TitledFragment {

    override val title: String by lazy {
        getString(R.string.account_discounts_codes_title)
    }

    companion object {
        private const val ARG_CODE = "ARG_CODE"

        fun newInstance(code: BenefitCode): AccountDiscountCodeDetailsFragment =
            AccountDiscountCodeDetailsFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_CODE, code.code)
                }
            }
    }

    private lateinit var codeCode: String

    private lateinit var binding: AccountDiscountCodeDetailsFragmentBinding

    @Inject
    lateinit var viewModelFactory: AccountDiscountsViewModelFactory

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        codeCode = arguments?.getString(ARG_CODE)!!
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        injector.appComponent().inject(this)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        binding = DataBindingUtil.inflate(
            inflater,
            R.layout.account_discount_code_details_fragment,
            container,
            false,
        )
        return binding.root
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)

        val globalViewModel = getActivityViewModel { viewModelFactory.supply() }
        val viewModel = globalViewModel.codes.items.firstOrNull { it.code.code == codeCode }
        if (viewModel == null) Timber.w("ViewModel with code $codeCode was not found when showing this page...")
        binding.model = viewModel
    }
}
