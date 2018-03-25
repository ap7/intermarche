package com.intermarche.moninter.ui

import android.support.design.widget.NavigationView
import android.support.v4.view.MenuItemCompat
import android.support.v7.app.AppCompatActivity
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.widget.FrameLayout
import android.widget.Switch
import com.intermarche.moninter.R
import com.intermarche.moninter.tools.featureflipping.Feature
import com.intermarche.moninter.tools.featureflipping.FeatureEnum
import com.intermarche.moninter.tools.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.inflate


abstract class BuildTypeActivity : AppCompatActivity() {

    override fun setContentView(view: View?) {
        super.setContentView(initializeDebugDrawer(view))
    }

    override fun setContentView(view: View?, params: ViewGroup.LayoutParams?) {
        super.setContentView(initializeDebugDrawer(view), params)
    }

    override fun setContentView(layoutResID: Int) {
        super.setContentView(initializeDebugDrawer(inflate(layoutResID)))
    }

    private fun initializeDebugDrawer(nestedView: View?) = injectDebugDrawerInViewHierarchy(nestedView)

    private fun injectDebugDrawerInViewHierarchy(nestedView: View?): View {
        val debugContainerView = inflate(R.layout.debug_drawer_layout, null, false)
        val debugContentView = debugContainerView.findViewById<FrameLayout>(R.id.debug_content_view)

        nestedView?.let { debugContentView.addView(it, ViewGroup.LayoutParams(MATCH_PARENT, MATCH_PARENT)) }
        initializeFeatureToggleSection(debugContainerView)
        return debugContainerView
    }


    private fun initializeFeatureToggleSection(debugContainerView: View) {
        var i = 0
        val debugNavigationView = debugContainerView.findViewById<NavigationView>(R.id.debug_drawer_navigation)
        while (i < debugNavigationView.menu.size()) {
            val menuItem = debugNavigationView.menu.getItem(i)

            if (menuItem.groupId == R.id.feature_flipping_group) {

                // Add a toggle button to each menu item in the toggle section
                val menuItemSwitchView = Switch(this)
                menuItemSwitchView.setOnClickListener { _ -> toggleFeature(menuItem) }
                MenuItemCompat.setActionView(menuItem, menuItemSwitchView)

                // Display toggled features as checked in the menu
                menuItemSwitchView.isChecked = LocalFeatureFlipping.isFeatureActivated(FeatureEnum.fromFeatureId(menuItem.itemId)!!)
            } else {
                menuItem.setOnMenuItemClickListener { _ ->
                    goTo(StoreLocatorActivity.createIntent(this), 10)
                    true
                }
            }
            i++
        }
    }

    private fun toggleFeature(menuItem: MenuItem) {
        val menuItemSwitchView: Switch = MenuItemCompat.getActionView(menuItem) as Switch
        LocalFeatureFlipping.updateFeature(Feature(FeatureEnum.fromFeatureId(menuItem.itemId)!!, menuItemSwitchView.isChecked))
    }
}
