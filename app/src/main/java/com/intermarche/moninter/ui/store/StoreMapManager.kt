package com.intermarche.moninter.ui.store

import android.graphics.Point
import android.view.MotionEvent
import android.view.View
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.intermarche.moninter.data.store.LatLon
import com.intermarche.moninter.data.store.LatLonBounds
import com.intermarche.moninter.data.store.StoreLight
import com.jakewharton.rxrelay2.PublishRelay
import io.reactivex.Observable
import io.reactivex.Single

class StoreMapManager(private val mapFragment: TouchableMapFragment) {

    private var _map: GoogleMap? = null

    private val mapChangeRelay = PublishRelay.create<MapUpdate>()
    private val mapChangeObservable = mapChangeRelay.distinctUntilChanged().publish().autoConnect(1)
    private var clusterManager: MapClusterManager? = null

    var onMapReady: ((GoogleMap) -> Unit)? = null
    var onTouchMapListener: ((View, MotionEvent) -> Unit)? = null

    val map: Single<GoogleMap> = mapFragment.mapAsObservable
            .doOnSuccess(this::initGoogleMap)
            .cache()

    init {
        mapFragment.setOnTouchListener { view, motionEvent -> onTouchMapListener?.invoke(view, motionEvent) }
    }

    private fun initGoogleMap(map: GoogleMap) {
        _map = map.apply {
            onMapReady?.invoke(this)
            clusterManager = MapClusterManager(mapFragment.context, map).apply {
                onCameraIdleListener = {
                    mapChangeRelay.accept(MapUpdate(map.cameraPosition,
                                                    map.projection.visibleRegion.latLngBounds.toLatLonBounds()))
                }
            }
            setOnCameraIdleListener(clusterManager)
        }
    }


    fun observeMapChange(): Observable<MapUpdate> = mapChangeObservable

    fun scrollMap(xOffset: Float = 0f, yOffset: Float = 0f) {
        _map?.animateCamera(CameraUpdateFactory.scrollBy(xOffset, yOffset))
    }

    fun centerMap(latLon: LatLon, xOffset: Int = 0, yOffset: Int = 0) {
        _map?.let { map ->
            val newCenter = map.projection.let {
                val point = it.toScreenLocation(LatLng(latLon.latitude, latLon.longitude))
                val newPoint = Point(point.x + xOffset, point.y + yOffset)
                it.fromScreenLocation(newPoint)
            }
            map.animateCamera(CameraUpdateFactory.newCameraPosition(CameraPosition.fromLatLngZoom(newCenter, 13f)), 200, null)
        }
    }

    fun setMarkers(stores: Collection<StoreCellLayout.Model>) {
        clusterManager?.setItems(stores.map { StoreClusterItem(it) })
    }

    fun addMarker(store: StoreCellLayout.Model) {
        clusterManager?.apply {
            addItem(StoreClusterItem(store))
            cluster()
        }
    }

    fun clearMap() {
        clusterManager?.clearItems()
    }

    fun visibleRegionBounds(): LatLonBounds? {
        return _map?.projection?.visibleRegion?.latLngBounds?.toLatLonBounds()
    }

    /*
    fun addSeachResultMarker() {
        _map.addMarker(MarkerOptions()

                .position(eventInfo.getLatLong())

                .title(eventInfo.getName())
    }
    */

    fun enableMyLocation(enable: Boolean) {
        _map?.isMyLocationEnabled = enable
    }

    data class MapUpdate(val cameraPosition: CameraPosition, val latLonBounds: LatLonBounds)
}

val SupportMapFragment.mapAsObservable: Single<GoogleMap>
    get() = Single.create<GoogleMap> { emitter ->
        try {
            getMapAsync { emitter.onSuccess(it) }
        } catch (e: Exception) {
            emitter.onError(e)
        }
    }
