package com.intermarche.moninter.ui.store.storeLocator

import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication.Companion.getStringI18N
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.StoreRepository
import com.intermarche.moninter.ui.store.storeLocator.storesList.UiStoreQuickFilter

object StoreLocatorLocalQuickFilterProvider {

    private const val QUICK_FILTER_DRIVE_PRIORITY = 1
    private const val QUICK_FILTER_SHIPPING_PRIORITY = 10
    private val driveListIds by lazy {
        listOf(
            Store.AccessMode.DRIVE.value,
            Store.AccessMode.DRIVE24.value,
            Store.AccessMode.PICKUP.value,
        )
    }

    fun generateFilter(filtersList: List<StoreRepository.StoreFilter>): List<UiStoreQuickFilter> {
        val listQuickFilters = mutableListOf(
            UiStoreQuickFilter(
                id = Store.AccessMode.SHIPPING.value,
                label = getStringI18N(R.string.store_locator_quick_filter_shipping),
                priority = QUICK_FILTER_SHIPPING_PRIORITY,
                filterIds = listOf(Store.AccessMode.SHIPPING.value),
            ),
        )

        if (filtersList.any { it.id in driveListIds }) {
            listQuickFilters += UiStoreQuickFilter(
                id = Store.AccessMode.DRIVE.value,
                label = getStringI18N(R.string.store_locator_quick_filter_drive),
                priority = QUICK_FILTER_DRIVE_PRIORITY,
                filterIds = driveListIds,
            )
        }
        return listQuickFilters.sortedByDescending { it.priority }
    }
}
