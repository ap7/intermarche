package com.intermarche.moninter.ui.store

import android.graphics.Point
import android.util.Log
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.intermarche.moninter.data.store.LatLon
import com.intermarche.moninter.data.store.LatLonBounds
import com.intermarche.moninter.data.store.StoreLight
import com.jakewharton.rxrelay2.PublishRelay
import io.reactivex.Observable

class StoreLocatorMapManager {
    private val markers = mutableMapOf<String, Marker>()
    private var map: GoogleMap? = null

    private val mapChangeRelay = PublishRelay.create<MapUpdate>()
    private val mapChangeObservable = mapChangeRelay.distinctUntilChanged().publish().autoConnect(1)

    fun setGoogleMap(map: GoogleMap) {
        this.map = map.apply {
            isMyLocationEnabled = false
            uiSettings.apply {
                isZoomControlsEnabled = false
                isMyLocationButtonEnabled = false
            }
            setOnCameraIdleListener {
                mapChangeRelay.accept(MapUpdate(map.cameraPosition,
                                                map.projection.visibleRegion.latLngBounds.toLatLonBounds()))
            }
        }
    }

    fun observeMapChange(): Observable<MapUpdate> = mapChangeObservable

    fun scrollMap(xOffset: Float = 0f, yOffset: Float = 0f) {
        map?.animateCamera(CameraUpdateFactory.scrollBy(xOffset, yOffset))
    }

    fun centerMap(latLon: LatLon, xOffset: Int = 0, yOffset: Int = 0) {
        map?.let { map ->
            Log.w("centerMap", "oldCenter -> $latLon, $xOffset, $yOffset")
            val newCenter = map.projection.let {
                val point = it.toScreenLocation(LatLng(latLon.latitude, latLon.longitude))
                val newPoint = Point(point.x + xOffset, point.y + yOffset)
                it.fromScreenLocation(newPoint)
            }
            Log.w("centerMap", "newCenter -> ${LatLon(newCenter.latitude, newCenter.longitude)}")
            map.animateCamera(CameraUpdateFactory.newCameraPosition(CameraPosition.fromLatLngZoom(newCenter, 13f)), 200, null)
        }
    }

    fun setMarkers(stores: Collection<StoreLight>) {
        clearMap()
        stores.forEach(this::addMarker)
    }

    fun addMarker(store: StoreLight) {
        map?.let {
            markers[store.pos] = it.addMarker(MarkerOptions().position(store.address.latLon.toLatLng())
                                                      .title(store.tradeNameLabel))
        }
    }

    fun clearMap() {
        map?.clear()
    }

    fun enableMyLocation(enable: Boolean) {
        map?.isMyLocationEnabled = enable
    }

    data class MapUpdate(val cameraPosition: CameraPosition, val latLonBounds: LatLonBounds)
}
