package com.intermarche.moninter.ui

import android.content.Intent
import android.os.Bundle
import android.support.design.widget.Snackbar
import android.support.design.widget.TabLayout
import android.support.design.widget.TabLayout.OnTabSelectedListener
import android.support.design.widget.TabLayout.Tab
import android.support.v4.widget.DrawerLayout
import android.widget.TextView
import com.intermarche.moninter.BaseActivity
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.inflate
import com.intermarche.moninter.utils.tint


abstract class NavigableActivity(private val layoutId: Int, protected var navItemPosition: Int) : BaseActivity(R.layout.navigable_activity), OnTabSelectedListener {

    private val bottomNavigationTab by bindView<TabLayout>(R.id.nav_bar_navigation_tab)
    internal val snackbars = arrayListOf<Snackbar>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (layoutId > 0) inflate(layoutId, findViewById(R.id.nav_bar_view_container), true)
        findViewById<DrawerLayout>(R.id.navigable_drawer_layout)
                .setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED)
        initToolbar()
    }

    override fun startActivity(intent: Intent) {
        intent.apply {
            addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
        }
        super.startActivity(intent)
    }

    override fun onTabReselected(tab: Tab) {}

    override fun onTabUnselected(tab: Tab) {
        (tab.customView as TextView).apply {
            compoundDrawables[1].tint(getColorCompat(R.color.text_light))
            setTextColor(getColorCompat(R.color.text_light))
        }
    }

    override fun onTabSelected(tab: Tab) {
        bottomNavigationTab.postDelayed({ NavigationBehaviour.changeTab(this, tab.position) }, 300)
        (tab.customView as TextView).apply {
            compoundDrawables[1].tint(getColorCompat(R.color.accent))
            setTextColor(getColorCompat(R.color.accent))
        }
    }

    override fun onStart() {
        super.onStart()
        overridePendingTransition(0, 0)
        bottomNavigationTab.apply {
            addOnTabSelectedListener(this@NavigableActivity)
            removeAllTabs()
            rotationX = 180f
            addTab(newTab().setCustomView(createNavBarItem(R.id.bottom_bar_store, R.string.nav_bar_store, R.drawable.ic_store)), navItemPosition == 0)
            addTab(newTab().setCustomView(createNavBarItem(R.id.bottom_bar_shelves, R.string.nav_bar_shelves, R.drawable.ic_shelves)), navItemPosition == 1)
            addTab(newTab().setCustomView(createNavBarItem(R.id.bottom_bar_favourites, R.string.nav_bar_my_products, R.drawable.ic_my_products)), navItemPosition == 2)
            addTab(newTab().setCustomView(createNavBarItem(R.id.bottom_bar_loyalty, R.string.nav_bar_loyalty, R.drawable.ic_loyalty)), navItemPosition == 3)
            addTab(newTab().setCustomView(createNavBarItem(R.id.bottom_bar_account, R.string.nav_bar_account, R.drawable.ic_account)), navItemPosition == 4)
        }

        (bottomNavigationTab.getTabAt(navItemPosition)?.customView as TextView).apply {
            compoundDrawables[1].tint(getColorCompat(R.color.accent))
            setTextColor(getColorCompat(R.color.accent))
        }
    }

    private fun createNavBarItem(viewId:Int, textResId: Int, imgResId: Int): TextView {
        return (inflate(R.layout.nav_bar_item) as TextView).apply {
            id = viewId
            setText(textResId)
            setCompoundDrawablesRelativeWithIntrinsicBounds(0, imgResId, 0, 0)
        }
    }

    override fun onBackPressed() {
        NavigationBehaviour.onBackPressed(this)
    }

    override fun onPause() {
        super.onPause()
        bottomNavigationTab.clearOnTabSelectedListeners()
    }

    fun displaySnackbar(messageResId: Int, actionResId: Int, action: (Snackbar) -> Unit) {
        snackbars += Snackbar.make(findViewById(R.id.nav_bar_view_container), messageResId, Snackbar.LENGTH_INDEFINITE).apply {
            setAction(actionResId) { action(this) }
            setActionTextColor(getColorCompat(R.color.white))
        }.apply { show() }
    }

    fun displaySnackbar(messageResId: Int, duration: Int = Snackbar.LENGTH_INDEFINITE) {
        snackbars += Snackbar.make(findViewById(R.id.nav_bar_view_container), messageResId, duration).apply {
            setActionTextColor(getColorCompat(R.color.white))
        }.apply { show() }
    }
}