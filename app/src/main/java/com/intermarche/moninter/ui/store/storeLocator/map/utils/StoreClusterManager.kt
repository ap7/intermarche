package com.intermarche.moninter.ui.store.storeLocator.map.utils

import android.content.Context
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.GoogleMap.OnCameraMoveStartedListener.REASON_GESTURE
import com.google.maps.android.clustering.ClusterManager
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.store.storeLocator.address.search.model.StoreLocatorQuery
import com.intermarche.moninter.ui.store.storeLocator.storesList.StoreMapPin
import com.intermarche.moninter.ui.store.toLatLon
import com.intermarche.moninter.ui.store.toLatLonBounds

class StoreClusterManager(
    context: Context,
    private val map: GoogleMap,
    private val onMapBoundChanged: () -> Unit,
) :
    ClusterManager<StoreMapPin>(context, map),
    GoogleMap.OnCameraMoveStartedListener,
    GoogleMap.OnCameraMoveCanceledListener {

    private var shouldCaptureCameraMove = false

    fun init() {
        map.setOnCameraIdleListener(this)
        if (FeatureFlippingConfig.isStoreLocatorZonedSearchEnabled()) {
            map.setOnCameraMoveStartedListener(this)
            map.setOnCameraMoveCanceledListener(this)
        }
    }

    fun setMapMarkers(pins: List<StoreMapPin>) {
        clearItems()
        addItems(pins)
        cluster()
    }

    fun getCurrentZonedSearch(): StoreLocatorQuery.ZonedSearch {
        val bounds = map.projection.visibleRegion.latLngBounds
        return StoreLocatorQuery.ZonedSearch(
            bounds = bounds.toLatLonBounds(),
            centerPosition = bounds.center.toLatLon(),
        )
    }

    override fun onCameraMoveStarted(event: Int) {
        if (event == REASON_GESTURE) {
            shouldCaptureCameraMove = true
        }
    }

    override fun onCameraMoveCanceled() {
        shouldCaptureCameraMove = false
    }

    override fun onCameraIdle() {
        super.onCameraIdle()
        if (shouldCaptureCameraMove) {
            onMapBoundChanged.invoke()
            shouldCaptureCameraMove = false
        }
    }
}
