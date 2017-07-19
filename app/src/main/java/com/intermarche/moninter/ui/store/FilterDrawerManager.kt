package com.intermarche.moninter.ui.store

import android.support.design.widget.NavigationView
import android.support.v4.widget.DrawerLayout
import android.view.Gravity
import android.widget.CheckBox
import android.widget.CompoundButton
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.store.StoreServiceFilter.StoreService
import com.intermarche.moninter.ui.store.StoreServiceFilter.StoreService.DELIVERY
import com.intermarche.moninter.ui.store.StoreServiceFilter.StoreService.DRIVE
import com.intermarche.moninter.ui.store.StoreServiceFilter.StoreService.DRIVE24
import com.intermarche.moninter.ui.store.StoreServiceFilter.StoreService.DRIVE_PEDESTRIAN
import com.intermarche.moninter.ui.store.StoreServiceFilter.StoreService.FUEL
import com.intermarche.moninter.ui.store.StoreServiceFilter.StoreService.NONE

class FilterDrawerManager(private val filterDrawer: DrawerLayout) {

    var onFilterChangedListener: ((List<StoreService>) -> Unit)? = null

    private val navigationView = filterDrawer.findViewById(R.id.store_locator_filter_navigation_view) as NavigationView
    private val driveCheckBox = navigationView.menu.findItem(R.id.store_locator_filter_drive).actionView as CheckBox
    private val drivePedestrianCheckBox = navigationView.menu.findItem(R.id.store_locator_filter_drive_pedestrian).actionView as CheckBox
    private val drive24CheckBox = navigationView.menu.findItem(R.id.store_locator_filter_drive_24).actionView as CheckBox
    private val deliveryCheckBox = navigationView.menu.findItem(R.id.store_locator_filter_delivery).actionView as CheckBox
    private val fuelCheckBox = navigationView.menu.findItem(R.id.store_locator_filter_fuel).actionView as CheckBox
    private val resetButton = navigationView.getHeaderView(0).findViewById(R.id.store_filter_reset)


    private var invokeListener = true
    private val activeFilters = arrayListOf<StoreService>()

    init {
        filterDrawer.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED)

        navigationView.setNavigationItemSelectedListener { item ->
            val checkBox = item.actionView as CheckBox
            checkBox.postDelayed({ checkBox.isChecked = !checkBox.isChecked }, 10)
            true
        }

        val onCheckedChangeListener = CompoundButton.OnCheckedChangeListener { buttonView, isChecked ->
            when (buttonView) {
                driveCheckBox-> activeFilters.apply { if (isChecked) add(DRIVE) else remove(DRIVE) }
                drive24CheckBox -> activeFilters.apply { if (isChecked) add(DRIVE24) else remove(DRIVE24) }
                drivePedestrianCheckBox -> activeFilters.apply { if (isChecked) add(DRIVE_PEDESTRIAN) else remove(DRIVE_PEDESTRIAN) }
                deliveryCheckBox -> activeFilters.apply { if (isChecked) add(DELIVERY) else remove(DELIVERY) }
                fuelCheckBox -> activeFilters.apply { if (isChecked) add(FUEL) else remove(FUEL) }
            }
            if (invokeListener) onFilterChangedListener?.invoke(activeFilters)
        }

        initListeners(onCheckedChangeListener)

        resetButton.setOnClickListener {
            invokeListener = false

            driveCheckBox.isChecked = false
            drivePedestrianCheckBox.isChecked = false
            drive24CheckBox.isChecked = false
            deliveryCheckBox.isChecked = false
            fuelCheckBox.isChecked = false

            onFilterChangedListener?.invoke(activeFilters)
            invokeListener = true
        }
    }


    fun openDrawer() {
        filterDrawer.openDrawer(Gravity.END)
    }

    private fun initListeners(listener: CompoundButton.OnCheckedChangeListener) {
        driveCheckBox.setOnCheckedChangeListener(listener)
        drivePedestrianCheckBox.setOnCheckedChangeListener(listener)
        drive24CheckBox.setOnCheckedChangeListener(listener)
        deliveryCheckBox.setOnCheckedChangeListener(listener)
        fuelCheckBox.setOnCheckedChangeListener(listener)
    }

}