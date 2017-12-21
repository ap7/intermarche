package com.intermarche.moninter.ui.product.families.view

import android.support.design.widget.TabLayout
import android.support.v4.app.Fragment
import android.support.v4.app.FragmentManager
import android.support.v4.app.FragmentPagerAdapter
import android.support.v4.view.ViewPager
import android.view.View
import android.view.ViewGroup
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.product.UiCategory
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.unsafeLazy

class ProductFamiliesViewManager(view: View,
                                 private val supportFragmentManager: FragmentManager) {

    private val tabs by view.bindView<TabLayout>(R.id.families_tabs)
    private val viewPager by unsafeLazy { view.findViewById<ViewPager>(R.id.families_pager).apply { tabs.setupWithViewPager(this) } }
    private var adapter = PagerAdapter(supportFragmentManager)
    val currentFragment: ProductFamilyFragment?
        get() = adapter.currentFragment

    fun setFamilies(items: List<UiCategory>) {
        PagerAdapter(supportFragmentManager, items).let {
            adapter = it
            viewPager.adapter = it
        }
    }


    /* ***************** */
    /*   Pager Adapter   */
    /* ***************** */

    private class PagerAdapter(
            fragmentManager: FragmentManager,
            private val families: List<UiCategory> = listOf()) : FragmentPagerAdapter(fragmentManager) {

        var currentFragment: ProductFamilyFragment? = null
            private set

        override fun getItem(position: Int): Fragment = ProductFamilyFragment.newInstance(families[position].category)

        override fun getCount() = families.size

        override fun getPageTitle(position: Int) = families[position].name

        override fun setPrimaryItem(container: ViewGroup?, position: Int, any: Any?) {
            currentFragment = any as ProductFamilyFragment
            super.setPrimaryItem(container, position, any)
        }
    }
}
