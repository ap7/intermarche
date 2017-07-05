package com.intermarche.moninter.ui.store

import android.content.Context
import com.google.android.gms.maps.GoogleMap
import com.google.maps.android.clustering.ClusterManager

class MapClusterManager(context: Context,
                        map: GoogleMap) : ClusterManager<StoreClusterItem>(context, map) {

    private val displayedStores = arrayListOf<StoreClusterItem>()

    var onCameraIdleListener: (() -> Unit)? = null

    override fun onCameraIdle() {
        onCameraIdleListener?.invoke()
    }

    fun setItems(items: List<StoreClusterItem>) {
        val toDisplay = items.toMutableList().apply { removeAll(displayedStores) }
        val toRemove = displayedStores.toMutableList().apply { removeAll(items) }
        displayedStores.apply {
            clear()
            addAll(toDisplay)
        }
        toRemove.forEach { removeItem(it) }
        addItems(toDisplay)
        cluster()
    }
}