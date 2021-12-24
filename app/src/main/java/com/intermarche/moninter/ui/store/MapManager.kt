package com.intermarche.moninter.ui.store

import android.annotation.SuppressLint
import android.view.MotionEvent
import android.view.View
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.CameraPosition
import com.google.maps.android.clustering.algo.NonHierarchicalDistanceBasedAlgorithm
import com.google.maps.android.clustering.algo.PreCachingAlgorithmDecorator
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.LatLonBounds
import com.jakewharton.rxrelay2.PublishRelay
import io.reactivex.Observable
import io.reactivex.Single

class StoreMapManager(private val mapFragment: TouchableMapFragment) {

    private var _map: GoogleMap? = null

    private val mapChangeRelay = PublishRelay.create<MapUpdate>()
    private val mapChangeObservable = mapChangeRelay.distinctUntilChanged().publish().autoConnect(1)
    private val clusterItemSelectedRelay = PublishRelay.create<StoreCellLayout.Model>()
    private val clusterItemSelectedObservable = clusterItemSelectedRelay.publish().autoConnect(1)
    private val mapItemSelectedRelay = PublishRelay.create<StoreCellLayout.Model>()
    private val mapItemSelectedObservable = mapItemSelectedRelay.publish().autoConnect(1)
    private var clusterManager: MapClusterManager? = null

    var onMapReady: ((GoogleMap) -> Unit)? = null
    var onTouchMapListener: ((View, MotionEvent) -> Unit)? = null

    val map: Single<GoogleMap> = mapFragment.mapAsObservable
        .doOnSuccess(this::initGoogleMap)
        .cache()

    init {
        mapFragment.setOnTouchListener { view, motionEvent ->
            onTouchMapListener?.invoke(
                view,
                motionEvent
            )
        }
    }

    private fun initGoogleMap(map: GoogleMap) {
        onMapReady?.invoke(map)

        clusterManager = MapClusterManager(mapFragment.requireContext(), map).apply {
            algorithm =
                PreCachingAlgorithmDecorator<StoreClusterItem>(NonHierarchicalDistanceBasedAlgorithm())
            onCameraIdleListener = {
                mapChangeRelay.accept(
                    MapUpdate(
                        map.cameraPosition,
                        map.projection.visibleRegion.latLngBounds.toLatLonBounds()
                    )
                )
            }
            onClusterItemSelectedListener = {
                clusterItemSelectedRelay.accept(it)
            }
            onMapItemClickedListener = {
                mapItemSelectedRelay.accept(it)
            }
            renderer = MapClusterRenderer(mapFragment.requireContext(), map, this)
        }

        _map = map.apply {
            setOnCameraIdleListener(clusterManager)
            setOnMarkerClickListener(clusterManager)
            setOnInfoWindowClickListener(clusterManager)
        }
    }

    fun observeMapChange(): Observable<MapUpdate> = mapChangeObservable

    fun observeStoreSelection(): Observable<StoreCellLayout.Model> = clusterItemSelectedObservable

    fun observeStoreClicked(): Observable<StoreCellLayout.Model> = mapItemSelectedObservable

    fun centerMap(latLon: LatLon, zoom: Float) {
        _map?.animateCamera(
            CameraUpdateFactory.newCameraPosition(
                CameraPosition.fromLatLngZoom(
                    latLon.toLatLng(),
                    zoom
                )
            ),
            500, null
        )
    }

    fun showMap(latLon: LatLon) {
        _map?.moveCamera(CameraUpdateFactory.newLatLngZoom(latLon.toLatLng(), 15f))
    }

    fun addMarker(latLon: LatLon, isEcommerceOnly: Boolean) =
        clusterManager?.addMarker(latLon.toLatLng(), isEcommerceOnly)

    fun setMarkers(stores: Collection<StoreCellLayout.Model>) {
        clusterManager?.setItems(stores.map { StoreClusterItem(it) })
    }

    fun clearMap() = clusterManager?.clearItems()

    @SuppressLint("MissingPermission")
    fun enableMyLocation(enable: Boolean) {
        _map?.isMyLocationEnabled = enable
    }

    data class MapUpdate(val cameraPosition: CameraPosition, val latLonBounds: LatLonBounds)

    fun reset() = clusterManager?.resetItems()
}

val SupportMapFragment.mapAsObservable: Single<GoogleMap>
    get() = Single.create<GoogleMap> { emitter ->
        try {
            getMapAsync { emitter.onSuccess(it) }
        } catch (e: Exception) {
            emitter.onError(e)
        }
    }
