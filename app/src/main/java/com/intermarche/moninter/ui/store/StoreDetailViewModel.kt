package com.intermarche.moninter.ui.store

import com.intermarche.moninter.data.UserPreferences
import com.intermarche.moninter.data.store.LatLon
import io.reactivex.Maybe

class StoreDetailViewModel(private val locationSource: LocationSource,
                           private val userPreferences: UserPreferences) {

    fun observeLastKnownLocation(): Maybe<LatLon> {
        return locationSource.observeCurrentLocation()
    }

    fun saveStore(storeId: String) {
        userPreferences.saveStore(storeId)
    }

    fun getStore(): String? {
        return userPreferences.getStore()
    }

    fun  isLocationEnabled(): Boolean = locationSource.isLocationEnabled()

}