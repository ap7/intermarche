package com.intermarche.moninter.ui.store

import android.location.Location
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import io.reactivex.Observable

class StoreLocatorMapManager {

    private var map: GoogleMap? = null
        set(value) {
            field = value
            value?.apply {
                isMyLocationEnabled = true
                uiSettings.apply {
                    isZoomControlsEnabled = false
                    isMyLocationButtonEnabled = false
                }
            }
        }

    fun setGoogleMap(map: GoogleMap) {
        this.map = map
    }

    fun observeMapChange(): Observable<CameraPosition> {
        return Observable.create<CameraPosition> { emitter ->
            try {
                map?.let { map -> map.setOnCameraIdleListener { emitter.onNext(map.cameraPosition) } }
            } catch (e: Exception) {
                emitter.onError(e)
            }
        }
    }

    fun centerMap(location: Location) {
        map?.animateCamera(CameraUpdateFactory.newCameraPosition(
                CameraPosition.fromLatLngZoom(LatLng(location.latitude, location.longitude), 12f)))
    }
}
