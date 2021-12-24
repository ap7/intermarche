package com.intermarche.moninter.ui.product.families.view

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
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.app.MonInterApplication.Companion.getStringI18N
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.category.SimplifiedProductCategory
import com.intermarche.moninter.ui.BaseFragmentPagerAdapter
import com.intermarche.moninter.ui.product.UiCategory
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.unsafeLazy

class ProductFamiliesViewManager(
    private val view: View,
    private val supportFragmentManager: FragmentManager,
    private val tagManager: TagManager,
    private val shelf: ProductCategory,
    private val universe: ProductCategory,
    private val tagContext: TagContext
) {
    companion object {
        const val SCREEN_NAME_FAMILIES = "ProductFamiliesActivity"

        fun buildTabTitle(categoryTitle: String, productsCount: Int): String {
            return getStringI18N(R.string.product_list_families_title, categoryTitle, productsCount)
        }
    }

    private val tabs by view.bindView<TabLayout>(R.id.families_tabs)
    private val viewPager by unsafeLazy {
        view.findViewById<ViewPager>(R.id.families_pager)
            .apply {
                tabs.setupWithViewPager(this)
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
                        val family = familiesAdapter.families[position]
                        tagContext.updatePageSubSubCategory(family.name)
                        tagManager.tagScreenView(
                            context = view.context,
                            appellant = SCREEN_NAME_FAMILIES
                        )
                        tagManager.trackScreenCriteo(
                            StoProductsListPage,
                            family.category.productCount,
                            univers = universe.name,
                            shelf = shelf.name,
                            family = family.name
                        )
                        tagManager.sendFamilyVisited(familiesAdapter.families[position].name)
                    }
                })
            }
    }

    private var familiesAdapter =
        PagerAdapter(view.context, supportFragmentManager, shelf = shelf, universe = universe)
    val currentFragment: ProductFamilyFragment?
        get() = familiesAdapter.currentFragment

    fun setFamilies(items: List<UiCategory>, familyId: Int? = null) {
        if (items == familiesAdapter.families) return // Do not reload pager when nothing changed
        PagerAdapter(view.context, supportFragmentManager, items, shelf, universe).let {
            familiesAdapter = it
            viewPager.adapter = it
        }
        if (familyId != null) {
            val indexOfFamily = items.map {
                it.category.id
            }.indexOf(familyId)
            if (indexOfFamily != -1) {
                viewPager.setCurrentItem(indexOfFamily, true)
            }
        }

        tagContext.updatePageSubSubCategory(items[viewPager.currentItem].name)
        tagManager.trackScreenCriteo(
            StoProductsListPage,
            items[viewPager.currentItem].category.productCount,
            univers = universe.name,
            shelf = shelf.name,
            family = items[viewPager.currentItem].name
        )
        tagManager.sendFamilyVisited(items[viewPager.currentItem].name)
    }

    fun getCurrentFamilyName(): String = familiesAdapter.families[viewPager.currentItem].name
    fun getCurrentFamily() =
        if (familiesAdapter.families.isNotEmpty()) familiesAdapter.families[viewPager.currentItem] else null

    fun setTabTitle(categoryId: Int, productsCount: Int) {
        val adapter = viewPager.adapter as? PagerAdapter
        adapter?.let {
            adapter.families.find { it.category.id == categoryId }?.let { family ->
                adapter.families.indexOf(family).let { index ->
                    tabs.getTabAt(index)?.text = buildTabTitle(family.category.name, productsCount)
                }
            }
        }
    }

    /* ***************** */
    /*   Pager Adapter   */
    /* ***************** */

    private class PagerAdapter(
        val context: Context,
        fragmentManager: FragmentManager,
        val families: List<UiCategory> = listOf(),
        private val shelf: ProductCategory,
        private val universe: ProductCategory
    ) : BaseFragmentPagerAdapter(fragmentManager) {

        var currentFragment: ProductFamilyFragment? = null
            private set

        override fun getItem(position: Int): Fragment = ProductFamilyFragment.newInstance(
            SimplifiedProductCategory(
                families[position].category.id,
                families[position].category.name
            ),
            SimplifiedProductCategory(shelf.id, shelf.name),
            universe.name,
            universeId = universe.id
        )

        override fun getCount() = families.size

        override fun getPageTitle(position: Int): String = buildTabTitle(
            families[position].name,
            families[position].category.productCount
        )

        override fun setPrimaryItem(container: ViewGroup, position: Int, any: Any) {
            currentFragment = any as ProductFamilyFragment
            super.setPrimaryItem(container, position, any)
        }
    }
}
