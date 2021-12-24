package com.intermarche.moninter.ui.store

import android.widget.CheckBox
import android.widget.CompoundButton
import android.widget.TextView
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.navigation.NavigationView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.store.StoreServiceFilter.StoreService
import com.intermarche.moninter.ui.store.StoreServiceFilter.StoreService.DELIVERY
import com.intermarche.moninter.ui.store.StoreServiceFilter.StoreService.DRIVE
import com.intermarche.moninter.ui.store.StoreServiceFilter.StoreService.DRIVE24
import com.intermarche.moninter.ui.store.StoreServiceFilter.StoreService.FUEL
import com.intermarche.moninter.ui.store.StoreServiceFilter.StoreService.PICKUP

class FilterDrawerManager(private val filterDrawer: DrawerLayout) {

    var onFilterChangedListener: ((List<StoreService>) -> Unit)? = null

    private val navigationView =
        filterDrawer.findViewById<NavigationView>(R.id.store_locator_filter_navigation_view)
    private val driveMenuItem = navigationView.menu.findItem(R.id.store_locator_filter_drive)
    private val driveCheckBox = driveMenuItem.actionView as CheckBox
    private val drivePedestrianMenuItem =
        navigationView.menu.findItem(R.id.store_locator_filter_drive_pedestrian)
    private val drivePedestrianCheckBox = drivePedestrianMenuItem.actionView as CheckBox
    private val drive24MenuItem = navigationView.menu.findItem(R.id.store_locator_filter_drive_24)
    private val drive24CheckBox = drive24MenuItem.actionView as CheckBox
    private val deliveryMenuItem = navigationView.menu.findItem(R.id.store_locator_filter_delivery)
    private val deliveryCheckBox = deliveryMenuItem.actionView as CheckBox
    private val fuelMenuItem = navigationView.menu.findItem(R.id.store_locator_filter_fuel)
    private val fuelCheckBox = fuelMenuItem.actionView as CheckBox
    private val resetButton =
        navigationView.getHeaderView(0).findViewById<TextView>(R.id.store_filter_reset)

    private var invokeListener = true
    private val activeFilters = arrayListOf<StoreService>()

    init {
        filterDrawer.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED)

        navigationView.setNavigationItemSelectedListener { item ->
            val checkBox = item.actionView as CheckBox
            checkBox.postDelayed({ checkBox.isChecked = !checkBox.isChecked }, 10)
            true
        }

        val onCheckedChangeListener =
            CompoundButton.OnCheckedChangeListener { buttonView, isChecked ->
                when (buttonView) {
                    driveCheckBox -> activeFilters.apply {
                        if (isChecked) add(DRIVE) else remove(
                            DRIVE
                        )
                    }
                    drive24CheckBox -> activeFilters.apply {
                        if (isChecked) add(DRIVE24) else remove(
                            DRIVE24
                        )
                    }
                    drivePedestrianCheckBox -> activeFilters.apply {
                        if (isChecked) add(PICKUP) else remove(
                            PICKUP
                        )
                    }
                    deliveryCheckBox -> activeFilters.apply {
                        if (isChecked) add(DELIVERY) else remove(
                            DELIVERY
                        )
                    }
                    fuelCheckBox -> activeFilters.apply { if (isChecked) add(FUEL) else remove(FUEL) }
                }
                if (invokeListener) onFilterChangedListener?.invoke(activeFilters)
            }

        initListeners(onCheckedChangeListener)

        resetButton.setOnClickListener {
            resetFilters()
        }
    }

    fun resetFilters() {
        invokeListener = false
        driveCheckBox.isChecked = false
        drivePedestrianCheckBox.isChecked = false
        drive24CheckBox.isChecked = false
        deliveryCheckBox.isChecked = false
        fuelCheckBox.isChecked = false
        onFilterChangedListener?.invoke(activeFilters)
        invokeListener = true
    }

    fun isDrawerOpen() = filterDrawer.isDrawerOpen(GravityCompat.END)
    fun closeDrawer() {
        filterDrawer.closeDrawer(GravityCompat.END)
    }

    fun openDrawer() {
        filterDrawer.openDrawer(GravityCompat.END)
    }

    private fun initListeners(listener: CompoundButton.OnCheckedChangeListener) {
        driveCheckBox.setOnCheckedChangeListener(listener)
        drivePedestrianCheckBox.setOnCheckedChangeListener(listener)
        drive24CheckBox.setOnCheckedChangeListener(listener)
        deliveryCheckBox.setOnCheckedChangeListener(listener)
        fuelCheckBox.setOnCheckedChangeListener(listener)
    }

    fun setActivatedFilters(activatedFilters: Int) {
        driveMenuItem.isEnabled = StoreService.DRIVE.isAvailable(activatedFilters)
        driveCheckBox.isEnabled = driveMenuItem.isEnabled

        drivePedestrianMenuItem.isEnabled = StoreService.PICKUP.isAvailable(activatedFilters)
        drivePedestrianCheckBox.isEnabled = drivePedestrianMenuItem.isEnabled

        drive24MenuItem.isEnabled = StoreService.DRIVE24.isAvailable(activatedFilters)
        drive24CheckBox.isEnabled = drive24MenuItem.isEnabled

        deliveryMenuItem.isEnabled = StoreService.DELIVERY.isAvailable(activatedFilters)
        deliveryCheckBox.isEnabled = deliveryMenuItem.isEnabled

        fuelMenuItem.isEnabled = StoreService.FUEL.isAvailable(activatedFilters)
        fuelCheckBox.isEnabled = fuelMenuItem.isEnabled
    }
}
