package com.intermarche.moninter.ui

import android.os.Bundle
import android.support.design.widget.CoordinatorLayout
import android.support.design.widget.TabLayout
import android.support.design.widget.TabLayout.OnTabSelectedListener
import android.support.design.widget.TabLayout.Tab
import android.support.v4.widget.DrawerLayout
import android.widget.FrameLayout
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.tools.analytics.sendAccountBottomBarNavigationTag
import com.intermarche.moninter.tools.analytics.sendFavouritesBottomBarNavigationTag
import com.intermarche.moninter.tools.analytics.sendLoyaltyBottomBarNavigationTag
import com.intermarche.moninter.tools.analytics.sendShelvesBottomBarNavigationTag
import com.intermarche.moninter.tools.analytics.sendStoreBottomBarNavigationTag
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.findById
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.inflate
import com.intermarche.moninter.utils.tint
import com.intermarche.moninter.utils.unsafeLazy


abstract class NavigableActivity(private val layoutId: Int,
                                 private var type: Type,
                                 private val isRootActivity: Boolean = false,
                                 private val useNavigableCoordinatorLayout: Boolean = true) : BaseActivity(R.layout.navigable_activity), OnTabSelectedListener {

    protected abstract var tagManager: TagManager
    private val bottomNavigationTab by bindView<TabLayout>(R.id.nav_bar_navigation_tab)
    protected val contentView by bindView<CoordinatorLayout>(R.id.navigable_coordinator_layout)
    protected val drawerLayout by bindView<DrawerLayout>(R.id.navigable_drawer_layout)
    protected val navigationDrawerContentView by unsafeLazy { drawerLayout.findById<FrameLayout>(R.id.navigation_drawer_content) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (layoutId > 0) {
            if (useNavigableCoordinatorLayout) {
                inflate(R.layout.navigable_coordinator_layout, findViewById(R.id.nav_bar_view_container), true)
                inflate(layoutId, findViewById(R.id.navigable_coordinator_layout), true)
            } else {
                inflate(layoutId, findViewById(R.id.nav_bar_view_container), true)
            }
        }
        findViewById<DrawerLayout>(R.id.navigable_drawer_layout)
                .setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED)
        initToolbar()
        initBottomBar()
    }

    override fun onResume() {
        super.onResume()
        bottomNavigationTab.selectTabView(type)
    }

    override fun onTabSelected(tab: Tab) {
        sendNavigationTag(tab.position)
        if (type.index != tab.position) goToTab(tab)
    }

    override fun onTabReselected(tab: Tab) {
        sendNavigationTag(tab.position)
    }

    override fun onTabUnselected(tab: Tab) {
        tab.decorateWithUnselectedDrawable()
    }

    private fun createNavBarItem(viewId: Int, textResId: Int, imgResId: Int): TextView {
        return (inflate(R.layout.nav_bar_item) as TextView).apply {
            id = viewId
            setText(textResId)
            setCompoundDrawablesRelativeWithIntrinsicBounds(0, imgResId, 0, 0)
        }
    }

    override fun onBackPressed() {
        if (isRootActivity) {
            NavigationBehaviour.onBackPressed(this)
        } else {
            super.onBackPressed()
        }
    }

    private fun initBottomBar() {
        bottomNavigationTab.apply {
            rotationX = 180f
            addTab(newTab().setCustomView(createNavBarItem(R.id.bottom_bar_store, R.string.nav_bar_store, R.drawable.ic_store)), type == Type.STORE)
            addTab(newTab().setCustomView(createNavBarItem(R.id.bottom_bar_shelves, R.string.nav_bar_shelves, R.drawable.ic_shelves)), type == Type.SHELVES)
            addTab(newTab().setCustomView(createNavBarItem(R.id.bottom_bar_favourites, R.string.nav_bar_my_products, R.drawable.ic_my_products)), type == Type.FAVOURITES)
            addTab(newTab().setCustomView(createNavBarItem(R.id.bottom_bar_loyalty, R.string.nav_bar_loyalty, R.drawable.ic_loyalty)), type == Type.LOYALTY)
            addTab(newTab().setCustomView(createNavBarItem(R.id.bottom_bar_account, R.string.nav_bar_account, R.drawable.ic_account)), type == Type.ACCOUNT)
            addOnTabSelectedListener(this@NavigableActivity)
        }

        bottomNavigationTab.getTabAt(type.index)?.decorateWithSelectedDrawable()
    }


    private fun goToTab(tab: Tab) {
        bottomNavigationTab.postDelayed({ NavigationBehaviour.changeTab(this, tab.position)}, 150)
        tab.decorateWithSelectedDrawable()
    }


    private fun Tab.decorateWithSelectedDrawable() = updateView(R.color.accent)

    private fun TabLayout.selectTabView(type: Type) {
        getTabAt(type.index)?.apply {
            select()
            decorateWithSelectedDrawable()
        }
        Type.values().forEach { if (it != type) getTabAt(it.index)?.decorateWithUnselectedDrawable() }
    }

    private fun Tab.decorateWithUnselectedDrawable() = updateView(R.color.text_light)

    private fun Tab.updateView(colorResId: Int) {
        (customView as TextView).apply {
            val color = getColorCompat(colorResId)
            compoundDrawables[1].tint(color)
            setTextColor(color)
        }
    }

    private fun sendNavigationTag(position: Int) = when (position) {
        Type.STORE.index -> tagManager.sendStoreBottomBarNavigationTag()
        Type.SHELVES.index -> tagManager.sendShelvesBottomBarNavigationTag()
        Type.FAVOURITES.index -> tagManager.sendFavouritesBottomBarNavigationTag()
        Type.LOYALTY.index -> tagManager.sendLoyaltyBottomBarNavigationTag()
        Type.ACCOUNT.index -> tagManager.sendAccountBottomBarNavigationTag()
        else -> Unit
    }

    enum class Type(val index: Int) {
        STORE(0), SHELVES(1), FAVOURITES(2), LOYALTY(3), ACCOUNT(4)
    }
}