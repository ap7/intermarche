package com.intermarche.moninter.ui.store.shop.view

import android.content.Context
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import androidx.viewpager.widget.ViewPager
import com.google.android.material.tabs.TabLayout
import com.intermarche.moninter.R
import com.intermarche.moninter.data.analytics.TagManager
import com.intermarche.moninter.domain.store.shop.Shop
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.unsafeLazy

class ShopViewManager(private val view: View,
                      private val supportFragmentManager: FragmentManager,
                      private val tagManager: TagManager) {

    private val tabs by view.bindView<TabLayout>(R.id.families_tabs)
    private val viewPager by unsafeLazy { view.findViewById<ViewPager>(R.id.families_pager).apply { tabs.setupWithViewPager(this) } }
    private var adapter: PagerAdapter? = null
    val currentFragment: ShopCategoryFragment?
        get() = adapter?.currentFragment

    fun setShop(shop: Shop) {
        tagManager.sendShopVisited(shop.title)
        if (shop == adapter?.shop) return // Do not reload pager when nothing changed
        PagerAdapter(view.context, supportFragmentManager, shop).let {
            adapter = it
            viewPager.adapter = it
        }
    }


    /* ***************** */
    /*   Pager Adapter   */
    /* ***************** */

    private class PagerAdapter(
            val context: Context,
            fragmentManager: FragmentManager,
            val shop: Shop) : FragmentPagerAdapter(fragmentManager) {

        var currentFragment: ShopCategoryFragment? = null
            private set

        override fun getItem(position: Int): Fragment = ShopCategoryFragment.newInstance(shop, shop.categories[position])

        override fun getCount() = shop.categories.size

        override fun getPageTitle(position: Int): String = context.resources.getString(R.string.product_list_families_title, shop.categories[position].title, shop.categories[position].productsCount)

        override fun setPrimaryItem(container: ViewGroup, position: Int, any: Any) {
            currentFragment = any as ShopCategoryFragment
            super.setPrimaryItem(container, position, any)
        }
    }
}
