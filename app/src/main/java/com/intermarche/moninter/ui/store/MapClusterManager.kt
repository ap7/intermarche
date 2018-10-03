package com.intermarche.moninter.ui.store

import android.content.Context
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.maps.android.clustering.ClusterManager
import com.google.maps.android.clustering.ClusterManager.OnClusterItemClickListener
import com.intermarche.moninter.ui.store.StoreCellLayout.Model

class MapClusterManager(private val context: Context,
                        private val map: GoogleMap) : ClusterManager<StoreClusterItem>(context, map), OnClusterItemClickListener<StoreClusterItem> {


    private var lastSelectedClusterItem: StoreClusterItem? = null
    private var lastSelectedMarker: Marker? = null

    var onCameraIdleListener: (() -> Unit)? = null

    var onClusterItemSelectedListener: ((StoreCellLayout.Model) -> Unit)? = null

    var onMapItemClickedListener: ((StoreCellLayout.Model) -> Unit)? = null

    init {
        super.setOnClusterItemClickListener(this)
    }

    override fun onCameraIdle() {
        onCameraIdleListener?.invoke()
    }

    override fun onClusterItemClick(item: StoreClusterItem): Boolean {
        lastSelectedMarker?.remove()
        lastSelectedClusterItem?.let { addItem(it) }

        removeItem(item)

        lastSelectedMarker = map.addMarker(MarkerOptions().icon(item, selected = true, context = context)
                                                   .position(item.position))
        lastSelectedMarker?.tag = item.store
        lastSelectedClusterItem = item
        cluster()
        onClusterItemSelectedListener?.invoke(item.store)
        return true
    }

    override fun onMarkerClick(marker: Marker): Boolean {
        if (lastSelectedMarker == marker) {
            onMapItemClickedListener?.invoke(marker.tag as Model)
        } else {
            super.onMarkerClick(marker)
        }
        return true
    }

    fun setItems(items: List<StoreClusterItem>) {
        val toDisplay = items.filterTo(mutableSetOf()) { it != lastSelectedClusterItem }.apply { removeAll(algorithm.items) }
        val toRemove = algorithm.items.toMutableSet().apply {
            removeAll(items)
            lastSelectedClusterItem?.let { add(it) }
        }
        toRemove.forEach { removeItem(it) }
        addItems(toDisplay)
        cluster()
    }

    fun resetItems() {
        lastSelectedMarker?.remove()
        lastSelectedClusterItem?.let { addItem(it) }
        lastSelectedClusterItem = null
        lastSelectedMarker = null
        cluster()
    }

    fun addMarker(latLng: LatLng, isEcommerceOnly: Boolean) {
        map.addMarker(MarkerOptions().icon(if (isEcommerceOnly) ICON_ECOMMERCE_ONLY else ICON_STORE, context)
                              .position(latLng))
    }
}