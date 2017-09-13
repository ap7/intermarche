package com.intermarche.moninter.ui

import android.os.Bundle
import android.support.design.widget.TabLayout
import android.support.design.widget.TabLayout.OnTabSelectedListener
import android.support.design.widget.TabLayout.Tab
import android.support.v4.widget.DrawerLayout
import android.widget.TextView
import com.intermarche.moninter.BaseActivity
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.account.AccountActivity
import com.intermarche.moninter.ui.favourite.FavouriteActivity
import com.intermarche.moninter.ui.home.HomeActivity
import com.intermarche.moninter.ui.loyalty.LoyaltyActivity
import com.intermarche.moninter.ui.search.SearchActivity
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.inflate
import com.intermarche.moninter.utils.tint


abstract class NavigableActivity(private val layoutId: Int, private val navItemPosition: Int) : BaseActivity(R.layout.navigable_activity), OnTabSelectedListener {

    private val bottomNavigationTab by bindView<TabLayout>(R.id.nav_bar_navigation_tab)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (layoutId > 0) inflate(layoutId, findViewById(R.id.nav_bar_view_container), true)
        findViewById<DrawerLayout>(R.id.navigable_drawer_layout)
                .setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED)
    }

    override fun onTabReselected(tab: Tab) {}

    override fun onTabUnselected(tab: Tab) {
        (tab.customView as TextView).apply {
            compoundDrawables[1].tint(getColorCompat(R.color.text_light))
            setTextColor(getColorCompat(R.color.text_light))
        }
    }

    override fun onTabSelected(tab: Tab) {
        bottomNavigationTab.postDelayed(
                {
                    when (tab.position) {
                        0 -> if (this !is HomeActivity) HomeActivity.start(this)
                        1 -> if (this !is SearchActivity) SearchActivity.start(this)
                        2 -> if (this !is FavouriteActivity) FavouriteActivity.start(this)
                        3 -> if (this !is LoyaltyActivity) LoyaltyActivity.start(this)
                        4 -> if (this !is AccountActivity) AccountActivity.start(this)
                    }
                    (tab.customView as TextView).apply {
                        compoundDrawables[1].tint(getColorCompat(R.color.accent))
                        setTextColor(getColorCompat(R.color.accent))
                    }
                }, 300)
    }

    override fun onStart() {
        super.onStart()
        overridePendingTransition(0, 0)
        bottomNavigationTab.apply {
            addOnTabSelectedListener(this@NavigableActivity)
            removeAllTabs()
            rotationX = 180f
            addTab(newTab().setCustomView(R.layout.nav_bar_store_item), navItemPosition == 0)
            addTab(newTab().setCustomView(R.layout.nav_bar_shelves_item), navItemPosition == 1)
            addTab(newTab().setCustomView(R.layout.nav_bar_my_products_item), navItemPosition == 2)
            addTab(newTab().setCustomView(R.layout.nav_bar_loyalty_item), navItemPosition == 3)
            addTab(newTab().setCustomView(R.layout.nav_bar_account_item), navItemPosition == 4)
        }

        (bottomNavigationTab.getTabAt(navItemPosition)?.customView as TextView).apply {
            compoundDrawables[1].tint(getColorCompat(R.color.accent))
            setTextColor(getColorCompat(R.color.accent))
        }
    }

    override fun onPause() {
        super.onPause()
        overridePendingTransition(0, 0)
        bottomNavigationTab.clearOnTabSelectedListeners()
    }

}