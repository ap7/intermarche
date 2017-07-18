package com.intermarche.moninter.ui.store

import android.support.design.widget.NavigationView
import android.support.v4.widget.DrawerLayout
import android.view.Gravity
import android.widget.CheckBox
import com.intermarche.moninter.R

class FilterDrawerManager(private val filterDrawer: DrawerLayout) {

    init {
        filterDrawer.apply {
            setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED)

            (findViewById(R.id.store_locator_filter_navigation_view) as NavigationView).apply {
                setNavigationItemSelectedListener { item ->
                    val checkBox = item.actionView as CheckBox
                    checkBox.postDelayed({ checkBox.isChecked = !checkBox.isChecked }, 10)
                    true
                }

                getHeaderView(0).findViewById(R.id.store_filter_reset).setOnClickListener {
                    menu.apply {
                        (findItem(R.id.store_locator_filter_drive).actionView as CheckBox).isChecked = false
                        (findItem(R.id.store_locator_filter_drive_pedestrian).actionView as CheckBox).isChecked = false
                        (findItem(R.id.store_locator_filter_drive_24).actionView as CheckBox).isChecked = false
                        (findItem(R.id.store_locator_filter_delivery).actionView as CheckBox).isChecked = false
                        (findItem(R.id.store_locator_filter_fuel).actionView as CheckBox).isChecked = false
                    }

                }
            }
        }
    }

    fun openDrawer(){
        filterDrawer.openDrawer(Gravity.END)
    }

}