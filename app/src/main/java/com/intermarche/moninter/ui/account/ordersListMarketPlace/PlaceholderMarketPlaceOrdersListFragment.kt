package com.intermarche.moninter.ui.account.ordersListMarketPlace

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.intermarche.moninter.R
import com.intermarche.moninter.tools.environmentswitch.UrlEnvConfig
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.utils.injector
import kotlinx.android.synthetic.main.fragment_account_orderds_list_with_market_place.*
import kotlinx.android.synthetic.main.fragment_account_orderds_list_with_market_place.view.*
import javax.inject.Inject

/**
 * A placeholder fragment containing a simple view.
 */
class PlaceholderMarketPlaceOrdersListFragment : Fragment() {

    @Inject lateinit var urlEnvConfig: UrlEnvConfig

    override fun onAttach(context: Context?) {
        super.onAttach(context)
        injector.appComponent().inject(this)
    }

    override fun onCreateView(
            inflater: LayoutInflater, container: ViewGroup?,
            savedInstanceState: Bundle?
    ): View? {
        val root = inflater.inflate(R.layout.fragment_account_orderds_list_with_market_place, container, false)
        root?.goto_partners_orders?.setOnClickListener {
            (activity as AccountOrdersListWithMarketPlaceActivity).openCustomTab(urlEnvConfig.mkpOrders)
        }
        return root
    }

    companion object {

        @JvmStatic
        fun newInstance(): PlaceholderMarketPlaceOrdersListFragment {
            return PlaceholderMarketPlaceOrdersListFragment()
        }
    }
}

