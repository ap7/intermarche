package com.intermarche.moninter.ui.store.shop.view

import android.content.Context
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.viewpager.widget.ViewPager
import androidx.viewpager.widget.ViewPager.OnPageChangeListener
import com.criteo.storetailsdk.view.managing.StoPageType.StoProductsListPage
import com.google.android.material.tabs.TabLayout
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.store.shop.Shop
import com.intermarche.moninter.tools.criteo.CriteoSdkManager.Companion.SHOP_TRACK_UNIVERS
import com.intermarche.moninter.ui.BaseFragmentPagerAdapter
import com.intermarche.moninter.ui.product.families.view.ProductFamiliesViewManager
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.unsafeLazy

class ShopViewManager(
    private val view: View,
    private val supportFragmentManager: FragmentManager,
    private val tagManager: TagManager
) {

    private val tabs by view.bindView<TabLayout>(R.id.families_tabs)
    private val viewPager by unsafeLazy {
        view.findViewById<ViewPager>(R.id.families_pager).apply { tabs.setupWithViewPager(this) }
    }
    private var adapter: PagerAdapter? = null
    val currentFragment: ShopCategoryFragment?
        get() = adapter?.currentFragment

    fun setShop(shop: Shop) {
        tagManager.sendShopVisited(shop.title)
        tagManager.tagContext.updateBoutiquePageName(shop.categories[0].title)
        if (shop == adapter?.shop) return // Do not reload pager when nothing changed
        if (shop.categories.isNotEmpty()) {
            trackShopCriteo(0, shop)
        }
        PagerAdapter(view.context, supportFragmentManager, shop).let {
            adapter = it
            viewPager.apply {
                addOnPageChangeListener(object : OnPageChangeListener {
                    override fun onPageScrollStateChanged(state: Int) {
                    }

                    override fun onPageScrolled(
                        position: Int,
                        positionOffset: Float,
                        positionOffsetPixels: Int
                    ) {
                    }

                    override fun onPageSelected(position: Int) {
                        tagManager.tagContext.updateBoutiquePageName(shop.categories[position].title)
                        trackShopCriteo(position, shop)
                    }
                })
                adapter = it
            }
        }
    }

    private fun trackShopCriteo(position: Int, shop: Shop) {
        tagManager.trackScreenCriteo(
            StoProductsListPage,
            availableProducts = shop.categories[position].productsCount,
            univers = SHOP_TRACK_UNIVERS,
            shelf = shop.title,
            family = shop.categories[position].title
        )
    }

    fun setTabTitle(categoryId: String, productsCount: Int) {
        adapter?.shop?.categories?.find { it.id == categoryId }?.let { category ->
            adapter?.shop?.categories?.indexOf(category)?.let { index ->
                tabs.getTabAt(index)?.text =
                    ProductFamiliesViewManager.buildTabTitle(category.title, productsCount)
            }
        }
    }

    /* ***************** */
    /*   Pager Adapter   */
    /* ***************** */

    private class PagerAdapter(
        val context: Context,
        fragmentManager: FragmentManager,
        val shop: Shop
    ) : BaseFragmentPagerAdapter(fragmentManager) {

        var currentFragment: ShopCategoryFragment? = null
            private set

        override fun getItem(position: Int): Fragment =
            ShopCategoryFragment.newInstance(shop.shopId, shop.categories[position].id)

        override fun getCount() = shop.categories.size

        override fun getPageTitle(position: Int): String =
            ProductFamiliesViewManager.buildTabTitle(
                shop.categories[position].title,
                shop.categories[position].productsCount
            )

        override fun setPrimaryItem(container: ViewGroup, position: Int, any: Any) {
            currentFragment = any as ShopCategoryFragment
            super.setPrimaryItem(container, position, any)
        }
    }
}
