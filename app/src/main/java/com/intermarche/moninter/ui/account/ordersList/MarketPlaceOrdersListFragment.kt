package com.intermarche.moninter.ui.account.ordersList

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.viewModels
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.FragmentAccountOrderdsListWithMarketPlaceBinding
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.marketplace.MKPOrderDetailActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

/**
 * A placeholder fragment containing a simple view.
 */
class MarketPlaceOrdersListFragment : BaseFragment() {

    @Inject lateinit var  viewModelFactory: MarketPlaceOrdersListFragmentViewModelFactory
    override fun onAttach(context: Context) {
        super.onAttach(context)
        injector.appComponent().inject(this)
    }
    lateinit var binding : FragmentAccountOrderdsListWithMarketPlaceBinding
    val viewModel by  viewModels<MarketPlaceOrdersListFragmentViewModel> { viewModelFactory }
    override fun onCreateView(
            inflater: LayoutInflater, container: ViewGroup?,
            savedInstanceState: Bundle?): View {
        binding = DataBindingUtil.inflate(inflater,R.layout.fragment_account_orderds_list_with_market_place, container, false)
        binding.model=viewModel
        viewModel.getNextPage()
        viewModel.clickForOrder.observe(viewLifecycleOwner, {
            goTo(MKPOrderDetailActivity.createIntent(requireActivity(), it))
        })
        return binding.root
    }

    companion object {

        @JvmStatic
        fun newInstance(): MarketPlaceOrdersListFragment {
            return MarketPlaceOrdersListFragment()
        }
    }
}
