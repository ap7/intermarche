package com.intermarche.moninter.ui.store.storeLocator.map

import android.Manifest
import android.annotation.SuppressLint
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.MapView
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.clustering.ClusterManager
import com.google.maps.android.ktx.awaitMap
import com.intermarche.moninter.ui.store.storeLocator.map.utils.StoreMapPinClusterRenderer
import com.intermarche.moninter.ui.store.storeLocator.storesList.StoreMapPin
import com.intermarche.moninter.utils.isPermissionGranted

@SuppressLint("MissingPermission")
@Composable
fun MapViewContainer(
    map: MapView,
    latitude: Double,
    longitude: Double,
    pins: List<StoreMapPin>,
    selectedStore: StoreMapPin?,
    onPinClickListener: (StoreMapPin) -> Unit,
) {
    val cameraPosition = remember(latitude, longitude) {
        LatLng(latitude, longitude)
    }
    val context = LocalContext.current
    var clusterManager by remember { mutableStateOf<ClusterManager<StoreMapPin>?>(null) }
    var renderer by remember {
        mutableStateOf<StoreMapPinClusterRenderer?>(null)
    }

    LaunchedEffect(map) {
        val googleMap = map.awaitMap()
        googleMap.uiSettings.apply {
            isZoomGesturesEnabled = true
            isScrollGesturesEnabledDuringRotateOrZoom = true
            isMyLocationButtonEnabled = false
            isMapToolbarEnabled = false
        }
        googleMap.apply {
            resetMinMaxZoomPreference()
            setMinZoomPreference(MinZoom)
            setMaxZoomPreference(MaxZoom)
        }
        val isLocationPermissionGranted =
            context.isPermissionGranted(Manifest.permission.ACCESS_COARSE_LOCATION) ||
                context.isPermissionGranted(Manifest.permission.ACCESS_FINE_LOCATION)
        googleMap.isMyLocationEnabled = isLocationPermissionGranted
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(cameraPosition, DEFAULT_ZOOM))
        if (clusterManager == null) {
            clusterManager = ClusterManager<StoreMapPin>(context, googleMap).apply {
                renderer =
                    StoreMapPinClusterRenderer(context, googleMap, this, onPinClickListener)
                this.renderer = renderer
            }
            googleMap.setOnCameraIdleListener(clusterManager)
        }
    }
    AndroidView({ map })
    LaunchedEffect(clusterManager, pins) {
        clusterManager?.apply {
            clearItems()
            addItems(pins)
            cluster()
        }
    }
    LaunchedEffect(renderer, selectedStore) {
        renderer?.selectStore(selectedStore)
    }
}

private const val DEFAULT_ZOOM = 13f
const val MinZoom = 5f
const val MaxZoom = 18f
