package com.intermarche.moninter.ui.store

import com.intermarche.moninter.data.UserProfile
import com.intermarche.moninter.data.store.LatLon
import com.intermarche.moninter.data.store.Store
import com.intermarche.moninter.ui.store.StoreLocatorViewModel.StoreType
import com.intermarche.moninter.ui.store.StoreLocatorViewModel.StoreType.DRIVE
import com.intermarche.moninter.ui.store.StoreLocatorViewModel.StoreType.LOYALTY
import io.reactivex.Maybe

class StoreDetailViewModel(private val locationSource: LocationSource,
                           private val userProfile: UserProfile) {

    fun observeLastKnownLocation(): Maybe<LatLon> {
        return locationSource.observeCurrentLocation()
    }

    fun saveStore(store: Store, storeType: StoreType) {
        when (storeType) {
            DRIVE -> userProfile.saveStore(store)
            LOYALTY -> userProfile.saveLoyaltyStore(store)
        }

    }

    fun getStore(storeType: StoreType): Store? {
        return when (storeType) {
            DRIVE -> userProfile.getStore()
            LOYALTY -> userProfile.getLoyaltyStore() ?: userProfile.getStore()
        }
    }

    fun isLocationEnabled(): Boolean = locationSource.isLocationEnabled()

}