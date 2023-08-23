package com.intermarche.moninter.ui.store.storeLocator.map.utils

import android.content.Context
import androidx.compose.ui.graphics.toArgb
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.maps.android.clustering.Cluster
import com.google.maps.android.clustering.ClusterManager
import com.google.maps.android.clustering.view.DefaultClusterRenderer
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.store.storeLocator.storesList.StoreMapPin

class StoreMapPinClusterRenderer(
    context: Context,
    private val map: GoogleMap,
    private val clusterManager: ClusterManager<StoreMapPin>,
) : DefaultClusterRenderer<StoreMapPin>(context, map, clusterManager) {

    companion object {
        private const val MARKER_BOTTOM_CENTER_ANCHOR_U = 0.5f
        private const val MARKER_BOTTOM_CENTER_ANCHOR_V = 1f
    }

    private val markerBitmapDescriptor by lazy {
        StoreMarkerBitmapDescriptorFactoryLoader(context.applicationContext)
    }
    private val clusterColor: Int by lazy {
        ItmColors.primary.toArgb()
    }
    private var lastSelectedPin: StoreMapPin? = null
    var onPinClickListener: ((StoreMapPin) -> Unit)? = null

    init {
        clusterManager.setOnClusterClickListener {
            map.animateCamera(CameraUpdateFactory.newLatLng(it.position))
            true
        }
        clusterManager.setOnClusterItemClickListener {
            onPinClickListener?.invoke(it)
            true
        }
    }

    override fun onAdd() {
        super.onAdd()
        // not used listener reset to null to resolve leak on maps base impl
        clusterManager.markerCollection.setOnInfoWindowClickListener(null)
        clusterManager.markerCollection.setOnInfoWindowLongClickListener(null)
    }

    fun selectStore(store: StoreMapPin?) {
        if (store == null || lastSelectedPin?.id != store.id) {
            var hasUpdate = false
            lastSelectedPin?.let { oldSelectedPin ->
                oldSelectedPin.isSelected = false
                clusterManager.updateItem(oldSelectedPin)
                hasUpdate = true
            }
            store?.let {
                it.isSelected = true
                clusterManager.updateItem(it)
                hasUpdate = true
            }
            lastSelectedPin = store
            if (hasUpdate) {
                clusterManager.cluster()
            }
        }
    }

    override fun onBeforeClusterItemRendered(item: StoreMapPin, markerOptions: MarkerOptions) {
        kotlin.runCatching {
            markerOptions.icon(getMarkerBitmapDescriptor(item))
                .anchor(MARKER_BOTTOM_CENTER_ANCHOR_U, MARKER_BOTTOM_CENTER_ANCHOR_V)
        }
    }

    override fun onClusterItemUpdated(item: StoreMapPin, marker: Marker) {
        kotlin.runCatching {
            marker.setIcon(getMarkerBitmapDescriptor(item))
            marker.setAnchor(MARKER_BOTTOM_CENTER_ANCHOR_U, MARKER_BOTTOM_CENTER_ANCHOR_V)
        }
    }

    override fun onClusterUpdated(cluster: Cluster<StoreMapPin>, marker: Marker) {
        kotlin.runCatching {
            super.onClusterUpdated(cluster, marker)
        }
    }

    override fun getBucket(cluster: Cluster<StoreMapPin>): Int {
        return cluster.size
    }

    override fun getClusterText(bucket: Int): String {
        return bucket.toString()
    }

    override fun getColor(clusterSize: Int): Int = clusterColor

    private fun getMarkerBitmapDescriptor(item: StoreMapPin): BitmapDescriptor {
        val icon = if (item.isSelected) {
            R.drawable.ic_map_store_marker_selected
        } else {
            R.drawable.ic_map_store_marker
        }
        return markerBitmapDescriptor.get(icon)
    }
}
