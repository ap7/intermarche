package com.intermarche.moninter.ui.account.ordersList


import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.BaseFragmentPagerAdapter


/**
 * A [BaseFragmentPagerAdapter] that returns a fragment corresponding to
 * one of the sections/tabs/pages.
 */
class SectionsPagerAdapter(private val listTitles: Array<String>, fm: FragmentManager)
    : BaseFragmentPagerAdapter(fm) {

    override fun getItem(position: Int): Fragment {
        return if (position == 0) InterMarcheOrderListFragment() else if (FeatureFlippingConfig.isMarketplacev2Enabled()) MarketPlaceOrdersListFragment.newInstance() else PlaceholderMarketPlaceOrdersListFragment.newInstance()
    }

    override fun getPageTitle(position: Int): CharSequence? {
        return listTitles[position]
    }

    override fun getCount(): Int {
        return 2
    }
}
