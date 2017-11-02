package com.intermarche.moninter.ui.store

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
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
            DRIVE -> userProfile.saveDriveStore(store)
            LOYALTY -> userProfile.saveLoyaltyStore(store)
        }

    }

    fun getStore(storeType: StoreType): Store? {
        return when (storeType) {
            DRIVE -> userProfile.getDriveStore()
            LOYALTY -> userProfile.getLoyaltyStore()
        }
    }

    fun isLocationEnabled(): Boolean = locationSource.isLocationEnabled()

}