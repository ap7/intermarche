package com.intermarche.moninter.ui.product.families.view

import android.support.design.widget.TabLayout
import android.support.v4.app.Fragment
import android.support.v4.app.FragmentManager
import android.support.v4.app.FragmentPagerAdapter
import android.support.v4.view.ViewPager
import android.support.v4.view.ViewPager.OnPageChangeListener
import android.view.View
import android.view.ViewGroup
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.tools.analytics.sendFamilyVisited
import com.intermarche.moninter.ui.product.UiCategory
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.unsafeLazy

class ProductFamiliesViewManager(view: View,
                                 private val supportFragmentManager: FragmentManager,
                                 private val tagManager: TagManager,
                                 private val shelf: ProductCategory,
                                 private val universe: ProductCategory) {

    private val tabs by view.bindView<TabLayout>(R.id.families_tabs)
    private val viewPager by unsafeLazy {
        view.findViewById<ViewPager>(R.id.families_pager)
                .apply {
                    tabs.setupWithViewPager(this)
                    addOnPageChangeListener(object : OnPageChangeListener {
                        override fun onPageScrollStateChanged(state: Int) {
                        }

                        override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {
                        }

                        override fun onPageSelected(position: Int) {
                            tagManager.sendFamilyVisited(familiesAdapter.families[position].name)
                        }
                    })
                }
    }

    private var familiesAdapter = PagerAdapter(supportFragmentManager, shelf = shelf, universe = universe)
    val currentFragment: ProductFamilyFragment?
        get() = familiesAdapter.currentFragment

    fun setFamilies(items: List<UiCategory>) {
        if (items == familiesAdapter.families) return // Do not reload pager when nothing changed

        PagerAdapter(supportFragmentManager, items, shelf, universe).let {
            familiesAdapter = it
            viewPager.adapter = it
        }

        tagManager.sendFamilyVisited(items[viewPager.currentItem].name)
    }


    /* ***************** */
    /*   Pager Adapter   */
    /* ***************** */

    private class PagerAdapter(
            fragmentManager: FragmentManager,
            val families: List<UiCategory> = listOf(),
            private val shelf: ProductCategory,
            private val universe: ProductCategory) : FragmentPagerAdapter(fragmentManager) {

        var currentFragment: ProductFamilyFragment? = null
            private set

        override fun getItem(position: Int): Fragment = ProductFamilyFragment.newInstance(families[position].category, shelf, universe)

        override fun getCount() = families.size

        override fun getPageTitle(position: Int) = families[position].name

        override fun setPrimaryItem(container: ViewGroup?, position: Int, any: Any?) {
            currentFragment = any as ProductFamilyFragment
            super.setPrimaryItem(container, position, any)
        }
    }
}
