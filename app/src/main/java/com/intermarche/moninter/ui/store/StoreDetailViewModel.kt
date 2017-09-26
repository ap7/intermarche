package com.intermarche.moninter.ui.store

import com.intermarche.moninter.data.IntermarcheLocalPreferences
import com.intermarche.moninter.data.store.LatLon
import com.intermarche.moninter.data.store.Store
import io.reactivex.Maybe

class StoreDetailViewModel(private val locationSource: LocationSource,
                           private val userPreferences: IntermarcheLocalPreferences) {

    fun observeLastKnownLocation(): Maybe<LatLon> {
        return locationSource.observeCurrentLocation()
    }

    fun saveStore(store: Store) {
        userPreferences.saveStore(store)
    }

    fun getStore(): Store? {
        return userPreferences.getStore()
    }

    fun isLocationEnabled(): Boolean = locationSource.isLocationEnabled()

}