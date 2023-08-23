package com.intermarche.moninter.ui.store.storeLocator.map

import android.Manifest
import android.annotation.SuppressLint
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.MapView
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.ktx.awaitMap
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.ItmTextStyles
import com.intermarche.moninter.ui.designsystem.utils.toAnnotatedString
import com.intermarche.moninter.ui.store.storeLocator.address.search.model.StoreLocatorQuery
import com.intermarche.moninter.ui.store.storeLocator.map.utils.StoreClusterManager
import com.intermarche.moninter.ui.store.storeLocator.map.utils.StoreMapPinClusterRenderer
import com.intermarche.moninter.ui.store.storeLocator.storesList.StoreMapPin
import com.intermarche.moninter.ui.store.storeLocator.storesList.StoreMapUiContent
import com.intermarche.moninter.utils.isPermissionGranted

@SuppressLint("MissingPermission")
@Composable
fun MapViewContainer(
    map: MapView,
    latitude: Double,
    longitude: Double,
    content: StoreMapUiContent,
    onZoneSearchRequest: (StoreLocatorQuery.ZonedSearch) -> Unit,
    onPinClickListener: (StoreMapPin) -> Unit,
) {
    val cameraPosition = remember(latitude, longitude) {
        LatLng(latitude, longitude)
    }
    val context = LocalContext.current
    var shouldShowZoneSearchButton by remember { mutableStateOf(false) }
    var clusterManager by remember { mutableStateOf<StoreClusterManager?>(null) }
    var renderer by remember {
        mutableStateOf<StoreMapPinClusterRenderer?>(null)
    }
    val mapBoundsPadding = with(LocalDensity.current) { 16.dp.roundToPx() }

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
        if (content.preferredMapBounds == null) {
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(cameraPosition, DEFAULT_ZOOM))
        } else {
            googleMap.moveCamera(
                CameraUpdateFactory.newLatLngBounds(content.preferredMapBounds, mapBoundsPadding),
            )
        }
        if (clusterManager == null) {
            clusterManager = StoreClusterManager(context.applicationContext, googleMap) {
                shouldShowZoneSearchButton = true
            }.apply {
                renderer =
                    StoreMapPinClusterRenderer(context.applicationContext, googleMap, this)
                this.renderer = renderer
                init()
            }
        }
    }
    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView({ map })
        if (shouldShowZoneSearchButton) {
            MapZoneSearchCompose(
                Modifier.defaultMinSize(32.dp)
                    .align(Alignment.TopCenter),
            ) {
                clusterManager?.getCurrentZonedSearch()?.let {
                    onZoneSearchRequest.invoke(it)
                }
            }
        }
    }
    LaunchedEffect(clusterManager, content.markerList) {
        clusterManager?.setMapMarkers(content.markerList)
    }
    DisposableEffect(renderer, content.selectedStore) {
        renderer?.onPinClickListener = onPinClickListener
        renderer?.selectStore(content.selectedStore)
        onDispose {
            renderer?.onPinClickListener = null
        }
    }
}

@Composable
private fun MapZoneSearchCompose(modifier: Modifier, onClick: () -> Unit) {
    OutlinedButton(
        modifier = modifier,
        onClick = onClick,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = ItmColors.white,
            contentColor = ItmColors.defaultTextColor,
        ),
        border = BorderStroke(1.dp, ItmColors.defaultTextColor),
        shape = RoundedCornerShape(8.dp),
    ) {
        Text(
            style = ItmTextStyles.contentSB,
            text = toAnnotatedString(
                labelRes = R.string.store_locator_map_zone_search_button_label,
            ),
            color = ItmColors.defaultTextColor,
        )
    }
}

private const val DEFAULT_ZOOM = 13f
const val MinZoom = 10f
const val MaxZoom = 20f
