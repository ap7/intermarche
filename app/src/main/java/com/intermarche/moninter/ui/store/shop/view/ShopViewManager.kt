package com.intermarche.moninter.ui.store.shop.view

import android.content.Context
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.viewpager.widget.ViewPager
import com.google.android.material.tabs.TabLayout
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.store.shop.Shop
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

    @Suppress("EmptyFunctionBlock")
    fun setShop(shop: Shop) {
        tagManager.sendShopVisited(shop.title)
        tagManager.tagContext.updateBoutiquePageName(shop.title)
        tagManager.tagContext.updateBoutiquePageCategory(shop.categories[0].title)
        tagManager.tagContext.updateBoutiquePageId(shop.shopId)
        if (shop == adapter?.shop) return // Do not reload pager when nothing changed
        PagerAdapter(view.context, supportFragmentManager, shop).let {
            adapter = it
            viewPager.apply {
                addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
                    override fun onPageScrolled(
                        position: Int,
                        positionOffset: Float,
                        positionOffsetPixels: Int
                    ) {}

                    override fun onPageSelected(position: Int) {
                        position.takeIf { it in 0 until shop.categories.size }?.let {
                            tagManager
                                .tagContext
                                .updateBoutiquePageCategory(shop.categories[it].title)
                        }
                    }

                    override fun onPageScrollStateChanged(state: Int) {}
                })
                adapter = it
            }
        }
    }

    /**
     * setTabTitle is apply into families app bar layout to see category & total product count for each section.
     */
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

        override fun getPageTitle(position: Int): String = shop.categories[position].title

        override fun setPrimaryItem(container: ViewGroup, position: Int, any: Any) {
            currentFragment = any as ShopCategoryFragment
            super.setPrimaryItem(container, position, any)
        }
    }
}
