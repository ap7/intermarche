package com.intermarche.moninter.ui.account.ordersList

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import com.intermarche.moninter.R
import com.intermarche.moninter.tools.environmentswitch.UrlEnvConfig
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class PlaceholderMarketPlaceOrdersListFragment : BaseFragment() {
    @Inject
    lateinit var urlEnvConfig: UrlEnvConfig

    override fun onAttach(context: Context) {
        super.onAttach(context)
        injector.appComponent().inject(this)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val root =
            inflater.inflate(R.layout.fragment_mkp_order_placeholder_layout, container, false)
        root?.findViewById<Button>(R.id.goto_partners_orders)?.setOnClickListener {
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
