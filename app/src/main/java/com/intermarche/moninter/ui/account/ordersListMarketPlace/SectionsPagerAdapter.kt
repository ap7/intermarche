package com.intermarche.moninter.ui.account.ordersListMarketPlace


import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter


/**
 * A [FragmentPagerAdapter] that returns a fragment corresponding to
 * one of the sections/tabs/pages.
 */
class SectionsPagerAdapter(private val listTitles: Array<String>, fm: FragmentManager)
    : FragmentPagerAdapter(fm) {

    override fun getItem(position: Int): Fragment {
        return if (position == 0) InterMarcheOrderListFragment() else PlaceholderMarketPlaceOrdersListFragment.newInstance()
    }

    override fun getPageTitle(position: Int): CharSequence? {
        return listTitles[position]
    }

    override fun getCount(): Int {
        return 2
    }
}