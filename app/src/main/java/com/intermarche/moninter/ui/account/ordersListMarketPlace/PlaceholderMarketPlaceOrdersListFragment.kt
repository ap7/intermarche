package com.intermarche.moninter.ui.account.ordersListMarketPlace

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.intermarche.moninter.R

/**
 * A placeholder fragment containing a simple view.
 */
class PlaceholderMarketPlaceOrdersListFragment : Fragment() {


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(
            inflater: LayoutInflater, container: ViewGroup?,
            savedInstanceState: Bundle?
    ): View? {
        val root = inflater.inflate(R.layout.fragment_account_orderds_list_with_market_place, container, false)
        return root
    }

    companion object {

        @JvmStatic
        fun newInstance(): PlaceholderMarketPlaceOrdersListFragment {
            return PlaceholderMarketPlaceOrdersListFragment()
        }
    }
}

