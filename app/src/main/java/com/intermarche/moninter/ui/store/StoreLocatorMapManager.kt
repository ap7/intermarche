package com.intermarche.moninter.ui.store

import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.intermarche.moninter.data.store.LatLon
import com.intermarche.moninter.data.store.LatLonBounds
import io.reactivex.Observable

class StoreLocatorMapManager {
    private val markers: MutableMap<String, Marker> = mutableMapOf()
    private var map: GoogleMap? = null
        set(value) {
            field = value
            value?.apply {
                uiSettings.apply {
                    isZoomControlsEnabled = false
                    isMyLocationButtonEnabled = false
                }
            }
        }

    fun setGoogleMap(map: GoogleMap) {
        this.map = map
    }

    fun observeMapChange(): Observable<MapUpdate> {
        return Observable.create<MapUpdate> { emitter ->
            try {
                map?.let { map ->
                    map.setOnCameraIdleListener {
                        emitter.onNext(MapUpdate(map.cameraPosition,
                                                 map.projection.visibleRegion.latLngBounds.toLatLonBounds()))
                    }
                }
            } catch (e: Exception) {
                emitter.onError(e)
            }
        }
    }

    fun centerMap(latLon: LatLon) {
        map?.animateCamera(CameraUpdateFactory.newCameraPosition(
                CameraPosition.fromLatLngZoom(LatLng(latLon.latitude, latLon.longitude), 12f)))
    }


    fun addMarker(latLon: LatLon, pos: String, title: String) {
        map?.let { markers[pos] = it.addMarker(MarkerOptions().position(latLon.toLatLng()).title(title)) }
    }

    data class MapUpdate(val cameraPosition: CameraPosition, val latLonBounds: LatLonBounds)

    fun clearMap() {
        markers.clear()
        map?.clear()
    }

    fun purgeMarkers(newMarkers: List<String>) {
        markers.filter { newMarkers.contains(it.key) }
    }

    fun  isNewMarker(pos: String): Boolean {
        return !markers.containsKey(pos)
    }
}
