package com.intermarche.moninter.ui.store.shop.view

import android.support.design.widget.TabLayout
import android.support.v4.app.Fragment
import android.support.v4.app.FragmentManager
import android.support.v4.app.FragmentPagerAdapter
import android.support.v4.view.ViewPager
import android.view.View
import android.view.ViewGroup
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.shop.Shop
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.tools.analytics.sendStoreVisited
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.unsafeLazy

class ShopViewManager(view: View,
                      private val supportFragmentManager: FragmentManager,
                      private val tagManager: TagManager) {

    private val tabs by view.bindView<TabLayout>(R.id.families_tabs)
    private val viewPager by unsafeLazy { view.findViewById<ViewPager>(R.id.families_pager).apply { tabs.setupWithViewPager(this) } }
    private var adapter: PagerAdapter? = null
    val currentFragment: ShopCategoryFragment?
        get() = adapter?.currentFragment

    fun setShop(shop: Shop) {
        tagManager.sendStoreVisited(shop.title)
        PagerAdapter(supportFragmentManager, shop).let {
            adapter = it
            viewPager.adapter = it
        }
    }


    /* ***************** */
    /*   Pager Adapter   */
    /* ***************** */

    private class PagerAdapter(
            fragmentManager: FragmentManager,
            private val shop: Shop) : FragmentPagerAdapter(fragmentManager) {

        var currentFragment: ShopCategoryFragment? = null
            private set

        override fun getItem(position: Int): Fragment = ShopCategoryFragment.newInstance(shop, shop.categories[position])

        override fun getCount() = shop.categories.size

        override fun getPageTitle(position: Int) = shop.categories[position].title

        override fun setPrimaryItem(container: ViewGroup?, position: Int, any: Any?) {
            currentFragment = any as ShopCategoryFragment
            super.setPrimaryItem(container, position, any)
        }
    }
}
