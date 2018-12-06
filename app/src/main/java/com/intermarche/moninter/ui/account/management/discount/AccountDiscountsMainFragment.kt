package com.intermarche.moninter.ui.account.management.discount

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.AccountDiscountsMainFragmentBinding
import com.intermarche.moninter.utils.getActivityViewModel
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class AccountDiscountsMainFragment : Fragment() {
    companion object {
        fun newInstance(): AccountDiscountsMainFragment = AccountDiscountsMainFragment()
    }

    private lateinit var binding: AccountDiscountsMainFragmentBinding

    @Inject lateinit var viewModelFactory: AccountDiscountsViewModelFactory

    private lateinit var model: AccountDiscountsViewModel

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = DataBindingUtil.inflate(inflater, R.layout.account_discounts_main_fragment, container, false)
        return binding.root
    }


    override fun onAttach(context: Context?) {
        super.onAttach(context)
        injector.appComponent().inject(this)
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        model = getActivityViewModel { viewModelFactory.supply() }
        binding.model = model
    }
}
