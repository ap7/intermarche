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

class FilterDrawerManager(private val filterDrawer: DrawerLayout) {

    var onFilterChangedListener: ((List<StoreService>) -> Unit)? = null

    private val navigationView = filterDrawer.findViewById(R.id.store_locator_filter_navigation_view) as NavigationView
    private val driveMenuItem = navigationView.menu.findItem(R.id.store_locator_filter_drive)
    private val driveCheckBox = driveMenuItem.actionView as CheckBox
    private val drivePedestrianMenuItem = navigationView.menu.findItem(R.id.store_locator_filter_drive_pedestrian)
    private val drivePedestrianCheckBox = drivePedestrianMenuItem.actionView as CheckBox
    private val drive24MenuItem = navigationView.menu.findItem(R.id.store_locator_filter_drive_24)
    private val drive24CheckBox = drive24MenuItem.actionView as CheckBox
    private val deliveryMenuItem = navigationView.menu.findItem(R.id.store_locator_filter_delivery)
    private val deliveryCheckBox = deliveryMenuItem.actionView as CheckBox
    private val fuelMenuItem = navigationView.menu.findItem(R.id.store_locator_filter_fuel)
    private val fuelCheckBox = fuelMenuItem.actionView as CheckBox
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
                driveCheckBox -> activeFilters.apply { if (isChecked) add(DRIVE) else remove(DRIVE) }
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


    fun isDrawerOpen() = filterDrawer.isDrawerOpen(Gravity.END)
    fun closeDrawer(){
        filterDrawer.closeDrawer(Gravity.END)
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

    fun setActivatedFilters(activatedFilters: Int) {
        driveMenuItem.isEnabled = StoreService.DRIVE.value and activatedFilters == StoreService.DRIVE.value
        driveCheckBox.isEnabled = driveMenuItem.isEnabled

        drivePedestrianMenuItem.isEnabled = StoreService.DRIVE_PEDESTRIAN.value and activatedFilters == StoreService.DRIVE_PEDESTRIAN.value
        drivePedestrianCheckBox.isEnabled = drivePedestrianMenuItem.isEnabled

        drive24MenuItem.isEnabled = StoreService.DRIVE24.value and activatedFilters == StoreService.DRIVE24.value
        drive24CheckBox.isEnabled = drive24MenuItem.isEnabled

        deliveryMenuItem.isEnabled = StoreService.DELIVERY.value and activatedFilters == StoreService.DELIVERY.value
        deliveryCheckBox.isEnabled = deliveryMenuItem.isEnabled

        fuelMenuItem.isEnabled = StoreService.FUEL.value and activatedFilters == StoreService.FUEL.value
        fuelCheckBox.isEnabled = fuelMenuItem.isEnabled
    }

}